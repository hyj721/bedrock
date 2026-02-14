package io.github.hyj721.bedrock.cache.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.hyj721.bedrock.cache.exception.CacheException;

/**
 * 缓存反序列化工具类，统一 Builder 的反序列化逻辑。
 *
 * @author Yijin Hu
 */
public final class CacheDeserializeUtil {

    private CacheDeserializeUtil() {
    }

    /**
     * 将 JSON 字符串反序列化为目标类型。
     *
     * @param value         原始字符串
     * @param key           缓存 key（用于异常日志）
     * @param clazz         目标类型（与 typeReference 二选一）
     * @param typeReference 泛型类型引用（与 clazz 二选一）
     * @param objectMapper  Jackson ObjectMapper
     * @return 反序列化后的对象
     */
    @SuppressWarnings("unchecked")
    public static <T> T deserialize(String value, String key,
                                    Class<T> clazz, TypeReference<T> typeReference,
                                    ObjectMapper objectMapper) {
        if (typeReference != null) {
            try {
                return objectMapper.readValue(value, typeReference);
            } catch (JsonProcessingException e) {
                throw new CacheException("反序列化缓存值失败, key: " + key, e);
            }
        }
        if (clazz != null && String.class.isAssignableFrom(clazz)) {
            return (T) value;
        }
        try {
            return objectMapper.readValue(value, clazz);
        } catch (JsonProcessingException e) {
            throw new CacheException("反序列化缓存值失败, key: " + key, e);
        }
    }
}
