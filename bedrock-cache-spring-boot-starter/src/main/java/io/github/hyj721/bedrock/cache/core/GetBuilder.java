package io.github.hyj721.bedrock.cache.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.hyj721.bedrock.cache.DistributedCache;
import io.github.hyj721.bedrock.cache.config.BedrockCacheProperties;
import io.github.hyj721.bedrock.cache.exception.CacheException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 普通 get 操作的链式构建器。
 *
 * @author Yijin Hu
 */
@Slf4j
public class GetBuilder<T> {

    private final String key;
    private final Class<T> clazz;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final BedrockCacheProperties cacheProperties;
    private final DistributedCache cache;

    private CacheLoader<T> loader;
    private Long timeout;
    private TimeUnit timeUnit;

    public GetBuilder(String key, Class<T> clazz,
                      StringRedisTemplate stringRedisTemplate,
                      ObjectMapper objectMapper,
                      BedrockCacheProperties cacheProperties,
                      DistributedCache cache) {
        this.key = key;
        this.clazz = clazz;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
        this.cacheProperties = cacheProperties;
        this.cache = cache;
    }

    public GetBuilder<T> loader(CacheLoader<T> loader) {
        this.loader = loader;
        return this;
    }

    public GetBuilder<T> timeout(long timeout, TimeUnit timeUnit) {
        this.timeout = timeout;
        this.timeUnit = timeUnit;
        return this;
    }

    public GetBuilder<T> timeout(long timeout) {
        this.timeout = timeout;
        return this;
    }

    public T execute() {
        if (loader == null) {
            throw new IllegalStateException("必须配置数据加载源，请调用 .loader() 方法");
        }

        long actualTimeout = Optional.ofNullable(timeout).orElse(cacheProperties.getValueTimeout());
        TimeUnit actualTimeUnit = Optional.ofNullable(timeUnit).orElse(cacheProperties.getValueTimeUnit());

        T result = readCache();
        if (result != null) {
            return result;
        }

        result = loader.load();
        if (result != null) {
            cache.put(key, result, actualTimeout, actualTimeUnit);
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private T readCache() {
        String value = stringRedisTemplate.opsForValue().get(key);
        if (value == null || cacheProperties.getNullValueSentinel().equals(value)) {
            return null;
        }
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
