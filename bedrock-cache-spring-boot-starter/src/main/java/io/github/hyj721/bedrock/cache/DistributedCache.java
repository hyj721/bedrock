package io.github.hyj721.bedrock.cache;

import io.github.hyj721.bedrock.cache.core.GetBuilder;
import io.github.hyj721.bedrock.cache.core.SafeGetBuilder;
import org.redisson.api.RBloomFilter;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * 分布式缓存接口。
 *
 * @author Yijin Hu
 */
public interface DistributedCache {

    // ==================== 读操作 ====================

    <T> GetBuilder<T> buildGet(String key, Class<T> clazz);

    <T> SafeGetBuilder<T> buildSafeGet(String key, Class<T> clazz);

    // ==================== 写操作 ====================

    void put(String key, Object value);

    void put(String key, Object value, long timeout);

    void put(String key, Object value, long timeout, TimeUnit timeUnit);

    void safePut(String key, Object value, long timeout, RBloomFilter<String> bloomFilter);

    void safePut(String key, Object value, long timeout, TimeUnit timeUnit, RBloomFilter<String> bloomFilter);

    Boolean putIfAllAbsent(Collection<String> keys);

    // ==================== 删除 ====================

    Boolean delete(String key);

    Long delete(Collection<String> keys);

    // ==================== 查询 ====================

    Boolean hasKey(String key);

    Long countExistingKeys(String... keys);

    Object getInstance();
}
