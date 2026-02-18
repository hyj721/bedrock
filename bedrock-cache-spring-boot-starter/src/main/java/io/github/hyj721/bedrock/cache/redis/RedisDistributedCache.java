package io.github.hyj721.bedrock.cache.redis;

import com.fasterxml.jackson.core.type.TypeReference;
import io.github.hyj721.bedrock.cache.DistributedCache;
import io.github.hyj721.bedrock.cache.config.BedrockCacheProperties;
import io.github.hyj721.bedrock.cache.core.CacheLoader;
import io.github.hyj721.bedrock.cache.toolkit.CacheDeserializeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * 分布式缓存的 Redis 实现。
 *
 * @author Yijin Hu
 */
@Slf4j
@RequiredArgsConstructor
public class RedisDistributedCache implements DistributedCache {

    private final StringRedisTemplate stringRedisTemplate;
    private final BedrockCacheProperties cacheProperties;
    private final RedissonClient redissonClient;
    private final CacheDeserializeUtil cacheDeserializeUtil;

    private static final String LUA_PUT_IF_ALL_ABSENT_SCRIPT_PATH = "lua/putIfAllAbsent.lua";
    private final ConcurrentHashMap<String, DefaultRedisScript<?>> scriptCache = new ConcurrentHashMap<>();

    // ==================== 读操作 ====================

    @Override
    public <T> T safeGet(String key, Class<T> clazz, CacheLoader<T> loader) {
        return safeGet(key, clazz, loader,
                cacheProperties.getValueTimeoutMillis(), TimeUnit.MILLISECONDS,
                null, null, null);
    }

    @Override
    public <T> T safeGet(String key, Class<T> clazz, CacheLoader<T> loader,
                          long timeout, TimeUnit timeUnit) {
        return safeGet(key, clazz, loader, timeout, timeUnit, null, null, null);
    }

    @Override
    public <T> T safeGet(String key, Class<T> clazz, CacheLoader<T> loader,
                          long timeout, TimeUnit timeUnit,
                          RBloomFilter<String> bloomFilter, Predicate<String> filter, Consumer<String> ifAbsent) {
        return doSafeGet(key, clazz, null, loader, timeout, timeUnit, bloomFilter, filter, ifAbsent);
    }

    @Override
    public <T> T safeGetByType(String key, TypeReference<T> type, CacheLoader<T> loader) {
        return safeGetByType(key, type, loader,
                cacheProperties.getValueTimeoutMillis(), TimeUnit.MILLISECONDS,
                null, null, null);
    }

    @Override
    public <T> T safeGetByType(String key, TypeReference<T> type, CacheLoader<T> loader,
                                long timeout, TimeUnit timeUnit) {
        return safeGetByType(key, type, loader, timeout, timeUnit, null, null, null);
    }

    @Override
    public <T> T safeGetByType(String key, TypeReference<T> type, CacheLoader<T> loader,
                                long timeout, TimeUnit timeUnit,
                                RBloomFilter<String> bloomFilter, Predicate<String> filter, Consumer<String> ifAbsent) {
        return doSafeGet(key, null, type, loader, timeout, timeUnit, bloomFilter, filter, ifAbsent);
    }

    /**
     * 安全读取缓存的核心实现，含分布式锁防击穿、布隆过滤器防穿透、空值哨兵防穿透。
     */
    private <T> T doSafeGet(String key, Class<T> clazz, TypeReference<T> typeReference,
                             CacheLoader<T> loader, long timeout, TimeUnit timeUnit,
                             RBloomFilter<String> bloomFilter, Predicate<String> filter, Consumer<String> ifAbsent) {
        String sentinel = cacheProperties.getNullValueSentinel();

        // 1. 读缓存（区分 key 不存在 vs 命中哨兵 vs 命中真实值）
        String raw = stringRedisTemplate.opsForValue().get(key);
        if (raw != null) {
            return sentinel.equals(raw) ? null : deserialize(raw, clazz, typeReference);
        }

        // 2. 自定义过滤器拦截
        if (filter != null && filter.test(key)) {
            return null;
        }

        // 3. 布隆过滤器判断
        if (bloomFilter != null && !bloomFilter.contains(key)) {
            return null;
        }

        // 4. 获取分布式锁
        RLock lock = redissonClient.getLock(cacheProperties.getLockKeyPrefix() + key);

        boolean locked = false;
        try {
            locked = lock.tryLock(
                    cacheProperties.getLockTimeoutMillis(),
                    cacheProperties.getLockExpireMillis(),
                    TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[SafeGet] 获取分布式锁被中断, key={}", key);
            return null;
        }

        // 获取锁超时，最后读一次缓存兜底
        if (!locked) {
            raw = stringRedisTemplate.opsForValue().get(key);
            return (raw != null && !sentinel.equals(raw)) ? deserialize(raw, clazz, typeReference) : null;
        }

        try {
            // 5. 双重判定
            raw = stringRedisTemplate.opsForValue().get(key);
            if (raw != null) {
                return sentinel.equals(raw) ? null : deserialize(raw, clazz, typeReference);
            }

            // 6. 回源加载
            T result = loader.load();
            if (result == null) {
                // 缓存空值哨兵，不走 put() 避免叠加 TTL 抖动
                stringRedisTemplate.opsForValue().set(key, sentinel,
                        cacheProperties.getNullValueExpireMillis(), TimeUnit.MILLISECONDS);
                if (ifAbsent != null) {
                    ifAbsent.accept(key);
                }
                return null;
            }
            putWithBloomFilter(key, result, timeout, timeUnit, bloomFilter);
            return result;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private <T> T deserialize(String raw, Class<T> clazz, TypeReference<T> typeReference) {
        return typeReference != null
                ? cacheDeserializeUtil.deserialize(raw, typeReference)
                : cacheDeserializeUtil.deserialize(raw, clazz);
    }

    // ==================== 写操作 ====================

    @Override
    public void put(String key, Object value) {
        put(key, value, cacheProperties.getValueTimeoutMillis(), TimeUnit.MILLISECONDS);
    }

    @Override
    public void put(String key, Object value, long timeout, TimeUnit timeUnit) {
        String actual = cacheDeserializeUtil.serialize(value);
        stringRedisTemplate.opsForValue().set(key, actual, timeout, timeUnit);
    }

    /**
     * {@inheritDoc}
     *
     * <p><strong>注意：</strong>put 和 bloomFilter.add 不是原子操作。
     * 如果 put 成功后、bloomFilter.add 前进程崩溃，缓存中有值但布隆过滤器无记录，
     * 后续 safeGet 可能因布隆过滤器判断不存在而跳过缓存，导致多一次回源查询。
     * 在大多数场景下这是可接受的，不会导致数据不一致。
     */
    @Override
    public void putWithBloomFilter(String key, Object value, long timeout, TimeUnit timeUnit, RBloomFilter<String> bloomFilter) {
        put(key, value, timeout, timeUnit);
        if (bloomFilter != null) {
            bloomFilter.add(key);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Boolean putIfAllAbsent(Collection<String> keys, String value) {
        DefaultRedisScript<Boolean> script = (DefaultRedisScript<Boolean>) scriptCache.computeIfAbsent(
                LUA_PUT_IF_ALL_ABSENT_SCRIPT_PATH, path -> {
                    DefaultRedisScript<Boolean> redisScript = new DefaultRedisScript<>();
                    redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource(path)));
                    redisScript.setResultType(Boolean.class);
                    return redisScript;
                });
        long timeoutMillis = cacheProperties.getValueTimeoutMillis();
        return Boolean.TRUE.equals(
                stringRedisTemplate.execute(script, new ArrayList<>(keys), String.valueOf(timeoutMillis), value));
    }

    // ==================== 删除 ====================

    @Override
    public Boolean delete(String key) {
        return stringRedisTemplate.delete(key);
    }

    @Override
    public Long delete(Collection<String> keys) {
        return stringRedisTemplate.delete(keys);
    }

    // ==================== 查询 ====================

    @Override
    public Boolean hasKey(String key) {
        return stringRedisTemplate.hasKey(key);
    }

    @Override
    public Long countExistingKeys(String... keys) {
        return stringRedisTemplate.countExistingKeys(List.of(keys));
    }

    @Override
    public Object getInstance() {
        return stringRedisTemplate;
    }
}
