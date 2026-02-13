package io.github.hyj721.bedrock.cache.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.hyj721.bedrock.cache.redis.RedisDistributedCache;
import io.github.hyj721.bedrock.cache.redis.RedisKeySerializer;
import lombok.AllArgsConstructor;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * @author Yijin Hu
 */
@Configuration
@AllArgsConstructor
@EnableConfigurationProperties(BedrockCacheProperties.class)
@ConditionalOnProperty(prefix = "bedrock.cache", name = "enabled",
        havingValue = "true", matchIfMissing = true)
public class CacheAutoConfiguration {

    private final BedrockCacheProperties cacheProperties;

    @Bean
    public RedisKeySerializer redisKeySerializer() {
        return new RedisKeySerializer(cacheProperties.getKeyPrefix(), cacheProperties.getPrefixCharset());
    }

    @Bean
    public RedisDistributedCache redisDistributedCache(RedisKeySerializer redisKeySerializer,
                                                       StringRedisTemplate stringRedisTemplate,
                                                       RedissonClient redissonClient,
                                                       ObjectMapper objectMapper) {
        stringRedisTemplate.setKeySerializer(redisKeySerializer);
        return new RedisDistributedCache(stringRedisTemplate, cacheProperties, redissonClient, objectMapper);
    }
}
