package io.github.hyj721.bedrock.cache.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.hyj721.bedrock.cache.DistributedCache;
import io.github.hyj721.bedrock.cache.config.BedrockCacheProperties;
import io.github.hyj721.bedrock.cache.core.GetBuilder;
import io.github.hyj721.bedrock.cache.core.SafeGetBuilder;
import io.github.hyj721.bedrock.cache.exception.CacheException;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * 分布式缓存的 Redis 实现。
 *
 * @author Yijin Hu
 */
@RequiredArgsConstructor
public class RedisDistributedCache implements DistributedCache {

    private final StringRedisTemplate stringRedisTemplate;
    private final BedrockCacheProperties cacheProperties;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;

    private static final String LUA_PUT_IF_ALL_ABSENT_SCRIPT_PATH = "lua/putIfAllAbsent.lua";
    private final ConcurrentHashMap<String, DefaultRedisScript<?>> scriptCache = new ConcurrentHashMap<>();

    // ==================== 读操作 ====================

    @Override
    public <T> GetBuilder<T> buildGet(String key, Class<T> clazz) {
        return new GetBuilder<>(key, clazz, stringRedisTemplate, objectMapper, cacheProperties, this);
    }

    @Override
    public <T> SafeGetBuilder<T> buildSafeGet(String key, Class<T> clazz) {
        return new SafeGetBuilder<>(key, clazz, stringRedisTemplate, objectMapper, cacheProperties, redissonClient, this);
    }

    // ==================== 写操作 ====================

    @Override
    public void put(String key, Object value) {
        put(key, value, cacheProperties.getValueTimeout());
    }

    @Override
    public void put(String key, Object value, long timeout) {
        put(key, value, timeout, cacheProperties.getValueTimeUnit());
    }

    @Override
    public void put(String key, Object value, long timeout, TimeUnit timeUnit) {
        String actual = serialize(key, value);
        long jitterSeconds = cacheProperties.getJitterSeconds();
        if (jitterSeconds > 0) {
            long jitterMillis = TimeUnit.SECONDS.toMillis(
                    ThreadLocalRandom.current().nextLong(0, jitterSeconds));
            long timeoutMillis = timeUnit.toMillis(timeout) + jitterMillis;
            stringRedisTemplate.opsForValue().set(key, actual, timeoutMillis, TimeUnit.MILLISECONDS);
        } else {
            stringRedisTemplate.opsForValue().set(key, actual, timeout, timeUnit);
        }
    }

    @Override
    public void safePut(String key, Object value, long timeout, RBloomFilter<String> bloomFilter) {
        safePut(key, value, timeout, cacheProperties.getValueTimeUnit(), bloomFilter);
    }

    @Override
    public void safePut(String key, Object value, long timeout, TimeUnit timeUnit, RBloomFilter<String> bloomFilter) {
        put(key, value, timeout, timeUnit);
        if (bloomFilter != null) {
            bloomFilter.add(key);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Boolean putIfAllAbsent(Collection<String> keys) {
        DefaultRedisScript<Boolean> script = (DefaultRedisScript<Boolean>) scriptCache.computeIfAbsent(
                LUA_PUT_IF_ALL_ABSENT_SCRIPT_PATH, path -> {
                    DefaultRedisScript<Boolean> redisScript = new DefaultRedisScript<>();
                    redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource(path)));
                    redisScript.setResultType(Boolean.class);
                    return redisScript;
                });
        return Boolean.TRUE.equals(
                stringRedisTemplate.execute(script, new ArrayList<>(keys), cacheProperties.getValueTimeout().toString()));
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

    // ==================== private ====================

    private String serialize(String key, Object value) {
        if (value instanceof String str) {
            return str;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new CacheException("序列化缓存值失败, key: " + key, e);
        }
    }
}
