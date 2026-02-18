package io.github.hyj721.bedrock.cache;

import com.fasterxml.jackson.core.type.TypeReference;
import io.github.hyj721.bedrock.cache.core.CacheLoader;
import org.redisson.api.RBloomFilter;

import java.util.Collection;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * 分布式缓存接口。
 *
 * @author Yijin Hu
 */
public interface DistributedCache {

    // ==================== 读操作 ====================

    <T> T safeGet(String key, Class<T> clazz, CacheLoader<T> loader);

    <T> T safeGet(String key, Class<T> clazz, CacheLoader<T> loader,
                  long timeout, TimeUnit timeUnit);

    <T> T safeGet(String key, Class<T> clazz, CacheLoader<T> loader,
                  long timeout, TimeUnit timeUnit,
                  RBloomFilter<String> bloomFilter, Predicate<String> filter, Consumer<String> ifAbsent);

    <T> T safeGetByType(String key, TypeReference<T> type, CacheLoader<T> loader);

    <T> T safeGetByType(String key, TypeReference<T> type, CacheLoader<T> loader,
                        long timeout, TimeUnit timeUnit);

    <T> T safeGetByType(String key, TypeReference<T> type, CacheLoader<T> loader,
                        long timeout, TimeUnit timeUnit,
                        RBloomFilter<String> bloomFilter, Predicate<String> filter, Consumer<String> ifAbsent);

    // ==================== 写操作 ====================

    void put(String key, Object value);

    void put(String key, Object value, long timeout, TimeUnit timeUnit);

    void putWithBloomFilter(String key, Object value, long timeout, TimeUnit timeUnit, RBloomFilter<String> bloomFilter);

    /**
     * 当且仅当所有 key 都不存在时，原子地创建这些 key 并设置过期时间。
     *
     * <p><strong>Redis Cluster 限制：</strong>该方法使用 Lua 脚本操作多个 key，
     * 在 Redis Cluster 模式下，所有 key 必须落在同一个 slot 上，否则会抛出 CROSSSLOT 异常。
     * 建议使用 hash tag（如 {@code {user}:key1}, {@code {user}:key2}）确保 key 分布在同一 slot。
     *
     * @param keys  需要创建的 key 集合
     * @param value 写入每个 key 的值
     * @return 所有 key 都不存在且创建成功返回 true，否则返回 null
     */
    Boolean putIfAllAbsent(Collection<String> keys, String value);

    // ==================== 删除 ====================

    Boolean delete(String key);

    Long delete(Collection<String> keys);

    // ==================== 查询 ====================

    Boolean hasKey(String key);

    Long countExistingKeys(String... keys);

    Object getInstance();
}
