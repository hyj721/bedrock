package io.github.hyj721.bedrock.cache.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.hyj721.bedrock.cache.redis.RedisDistributedCache;
import io.github.hyj721.bedrock.cache.redis.RedisKeySerializer;
import io.github.hyj721.bedrock.cache.toolkit.CacheDeserializeUtil;
import lombok.AllArgsConstructor;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * @author Yijin Hu
 */
@Configuration
@AllArgsConstructor
@EnableConfigurationProperties(BedrockCacheProperties.class)
@ConditionalOnClass({StringRedisTemplate.class, RedissonClient.class})
@ConditionalOnBean({RedisConnectionFactory.class, RedissonClient.class, ObjectMapper.class})
@ConditionalOnProperty(prefix = "bedrock.cache", name = "enabled",
        havingValue = "true", matchIfMissing = true)
public class CacheAutoConfiguration {

    private final BedrockCacheProperties cacheProperties;

    @Bean
    public RedisKeySerializer redisKeySerializer() {
        return new RedisKeySerializer(cacheProperties.getKeyPrefix(), cacheProperties.getPrefixCharset());
    }

    @Bean
    public CacheDeserializeUtil cacheDeserializeUtil(ObjectMapper objectMapper) {
        return new CacheDeserializeUtil(objectMapper);
    }

    @Bean
    public StringRedisTemplate bedrockRedisTemplate(RedisConnectionFactory redisConnectionFactory,
                                                    RedisKeySerializer redisKeySerializer) {
        StringRedisTemplate template = new StringRedisTemplate(redisConnectionFactory);
        template.setKeySerializer(redisKeySerializer);
        return template;
    }

    @Bean
    public RedisDistributedCache redisDistributedCache(@Qualifier("bedrockRedisTemplate") StringRedisTemplate bedrockRedisTemplate,
                                                       RedissonClient redissonClient,
                                                       CacheDeserializeUtil cacheDeserializeUtil) {
        return new RedisDistributedCache(bedrockRedisTemplate, cacheProperties, redissonClient, cacheDeserializeUtil);
    }

}
