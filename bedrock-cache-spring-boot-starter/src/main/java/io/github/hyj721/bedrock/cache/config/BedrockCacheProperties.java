package io.github.hyj721.bedrock.cache.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author Yijin Hu
 */
@Data
@ConfigurationProperties(prefix = "bedrock.cache")
public class BedrockCacheProperties {

    /** 缓存 key 前缀 */
    private String keyPrefix = "";

    /** key 前缀字符集 */
    private String prefixCharset = "UTF-8";

    /** 默认缓存超时时间（毫秒） */
    private long valueTimeoutMillis = 30_000;

    /** 空值缓存过期时间（毫秒） */
    private long nullValueExpireMillis = 60_000;

    /** 空值哨兵标记，读取时识别到该值直接返回 null */
    private String nullValueSentinel = "BEDROCK_CACHE_NULL";

    /** 分布式锁等待超时时间（毫秒） */
    private long lockTimeoutMillis = 3_000;

    /** 分布式锁自动释放时间（毫秒），防死锁 */
    private long lockExpireMillis = 10_000;

    /** 分布式锁 key 前缀 */
    private String lockKeyPrefix = "safe_get_distributed_lock:";
}
