package io.github.hyj721.bedrock.cache.toolkit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.hyj721.bedrock.cache.exception.CacheException;
import lombok.RequiredArgsConstructor;

/**
 * 缓存序列化/反序列化工具类。
 *
 * @author Yijin Hu
 */
@RequiredArgsConstructor
public class CacheDeserializeUtil {

    private final ObjectMapper objectMapper;

    /**
     * 将对象序列化为 JSON 字符串。
     *
     * @param value 目标对象
     * @return JSON 字符串
     */
    public String serialize(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String str) {
            return str;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new CacheException("序列化缓存值失败", e);
        }
    }

    /**
     * 将 JSON 字符串反序列化为指定 Class 类型。
     *
     * @param value 原始字符串
     * @param clazz 目标 Class
     * @param <T>   泛型
     * @return 反序列化后的对象
     */
    @SuppressWarnings("unchecked")
    public <T> T deserialize(String value, Class<T> clazz) {
        if (value == null) {
            return null;
        }
        if (clazz != null && String.class.isAssignableFrom(clazz)) {
            return (T) value;
        }
        try {
            return objectMapper.readValue(value, clazz);
        } catch (JsonProcessingException e) {
            throw new CacheException("反序列化缓存值失败", e);
        }
    }

    /**
     * 将 JSON 字符串反序列化为指定 TypeReference 类型。
     *
     * @param value         原始字符串
     * @param typeReference 目标泛型类型引用
     * @param <T>           泛型
     * @return 反序列化后的对象
     */
    public <T> T deserialize(String value, TypeReference<T> typeReference) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.readValue(value, typeReference);
        } catch (JsonProcessingException e) {
            throw new CacheException("反序列化缓存值失败", e);
        }
    }
}
