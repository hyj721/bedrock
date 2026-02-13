package io.github.hyj721.bedrock.cache.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.hyj721.bedrock.cache.DistributedCache;
import io.github.hyj721.bedrock.cache.config.BedrockCacheProperties;
import io.github.hyj721.bedrock.cache.exception.CacheException;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * 安全 get 操作的链式构建器，含分布式锁和布隆过滤器。
 *
 * @author Yijin Hu
 */
@Slf4j
public class SafeGetBuilder<T> {

    private final String key;
    private final Class<T> clazz;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final BedrockCacheProperties cacheProperties;
    private final RedissonClient redissonClient;
    private final DistributedCache cache;

    private CacheLoader<T> loader;
    private RBloomFilter<String> bloomFilter;
    private Predicate<String> filter;
    private Consumer<String> ifAbsent;
    private Long timeout;
    private TimeUnit timeUnit;

    public SafeGetBuilder(String key, Class<T> clazz,
                          StringRedisTemplate stringRedisTemplate,
                          ObjectMapper objectMapper,
                          BedrockCacheProperties cacheProperties,
                          RedissonClient redissonClient,
                          DistributedCache cache) {
        this.key = key;
        this.clazz = clazz;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
        this.cacheProperties = cacheProperties;
        this.redissonClient = redissonClient;
        this.cache = cache;
    }

    public SafeGetBuilder<T> loader(CacheLoader<T> loader) {
        this.loader = loader;
        return this;
    }

    public SafeGetBuilder<T> bloomFilter(RBloomFilter<String> bloomFilter) {
        this.bloomFilter = bloomFilter;
        return this;
    }

    /** 返回 true 表示跳过回源，直接返回空 */
    public SafeGetBuilder<T> filter(Predicate<String> filter) {
        this.filter = filter;
        return this;
    }

    /** 缓存和回源均为空时的回调 */
    public SafeGetBuilder<T> ifAbsent(Consumer<String> ifAbsent) {
        this.ifAbsent = ifAbsent;
        return this;
    }

    public SafeGetBuilder<T> timeout(long timeout, TimeUnit timeUnit) {
        this.timeout = timeout;
        this.timeUnit = timeUnit;
        return this;
    }

    public SafeGetBuilder<T> timeout(long timeout) {
        this.timeout = timeout;
        return this;
    }

    public T execute() {
        if (loader == null) {
            throw new IllegalStateException("必须配置数据加载源，请调用 .loader() 方法");
        }

        long actualTimeout = Optional.ofNullable(timeout).orElse(cacheProperties.getValueTimeout());
        TimeUnit actualTimeUnit = Optional.ofNullable(timeUnit).orElse(cacheProperties.getValueTimeUnit());
        String sentinel = cacheProperties.getNullValueSentinel();

        // 1. 读缓存（区分 key 不存在 vs 命中哨兵 vs 命中真实值）
        String raw = stringRedisTemplate.opsForValue().get(key);
        if (raw != null) {
            return sentinel.equals(raw) ? null : deserialize(raw);
        }

        // 2. 自定义过滤器拦截
        if (filter != null && filter.test(key)) {
            return null;
        }

        // 3. 布隆过滤器判断
        if (bloomFilter != null && !bloomFilter.contains(key)) {
            return null;
        }

        // 4. 获取分布式锁（tryLock + 自旋重试）
        RLock lock = redissonClient.getLock(cacheProperties.getLockKeyPrefix() + key);

        long lockTimeout = cacheProperties.getLockTimeoutMillis();
        long retryInterval = cacheProperties.getLockRetryIntervalMillis();
        long leaseTime = cacheProperties.getLockExpireSeconds() * 1000;
        long deadline = System.currentTimeMillis() + lockTimeout;

        boolean locked = false;
        try {
            do {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) break;
                locked = lock.tryLock(
                        Math.min(retryInterval, remaining), leaseTime, TimeUnit.MILLISECONDS);
            } while (!locked);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[SafeGet] 获取分布式锁被中断, key={}", key);
            return null;
        }

        // 获取锁超时，最后读一次缓存兜底
        if (!locked) {
            raw = stringRedisTemplate.opsForValue().get(key);
            return (raw != null && !sentinel.equals(raw)) ? deserialize(raw) : null;
        }

        try {
            // 5. 双重判定
            raw = stringRedisTemplate.opsForValue().get(key);
            if (raw != null) {
                return sentinel.equals(raw) ? null : deserialize(raw);
            }

            // 6. 回源加载
            T result = loader.load();
            if (result == null) {
                // 缓存空值哨兵，不走 put() 避免叠加 TTL 抖动
                stringRedisTemplate.opsForValue().set(key, sentinel,
                        cacheProperties.getNullValueExpireSeconds(), TimeUnit.SECONDS);
                Optional.ofNullable(ifAbsent).ifPresent(each -> each.accept(key));
                return null;
            }
            cache.safePut(key, result, actualTimeout, actualTimeUnit, bloomFilter);
            return result;
        } finally {
            lock.unlock();
        }
    }

    @SuppressWarnings("unchecked")
    private T deserialize(String value) {
        if (String.class.isAssignableFrom(clazz)) {
            return (T) value;
        }
        try {
            return objectMapper.readValue(value, clazz);
        } catch (JsonProcessingException e) {
            throw new CacheException("反序列化缓存值失败, key: " + key, e);
        }
    }
}
