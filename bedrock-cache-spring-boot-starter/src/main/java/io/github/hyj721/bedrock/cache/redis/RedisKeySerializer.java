package io.github.hyj721.bedrock.cache.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

import java.nio.charset.Charset;

/**
 * 自动为 key 拼接配置前缀的序列化器。
 *
 * @author Yijin Hu
 */
@RequiredArgsConstructor
public class RedisKeySerializer implements InitializingBean, RedisSerializer<String> {

    private final String keyPrefix;
    private final String charsetName;
    private Charset charset;

    @Override
    public byte[] serialize(String key) throws SerializationException {
        if (key == null) {
            return new byte[0];
        }
        String builderKey = keyPrefix + key;
        return builderKey.getBytes(charset);
    }

    @Override
    public String deserialize(byte[] bytes) throws SerializationException {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        String fullKey = new String(bytes, charset);
        // 剥离前缀，保持 serialize / deserialize 对称
        if (!keyPrefix.isEmpty() && fullKey.startsWith(keyPrefix)) {
            return fullKey.substring(keyPrefix.length());
        }
        return fullKey;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        charset = Charset.forName(charsetName);
    }
}
