package io.github.hyj721.bedrock.cache.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.concurrent.TimeUnit;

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
    private Long valueTimeout = 30000L;

    /** 默认超时时间单位 */
    private TimeUnit valueTimeUnit = TimeUnit.MILLISECONDS;

    /** 空值缓存过期时间（秒） */
    private long nullValueExpireSeconds = 60;

    /** 空值哨兵标记，读取时识别到该值直接返回 null */
    private String nullValueSentinel = "BEDROCK_CACHE_NULL";

    /** 分布式锁总超时时间（毫秒） */
    private long lockTimeoutMillis = 3000;

    /** 分布式锁自动释放时间（秒），防死锁 */
    private long lockExpireSeconds = 10;

    /** 获取锁失败后重试间隔（毫秒） */
    private long lockRetryIntervalMillis = 50;

    /** 分布式锁 key 前缀 */
    private String lockKeyPrefix = "safe_get_distributed_lock:";

    /** TTL 随机抖动最大值（秒），0 表示关闭 */
    private long jitterSeconds = 0;
}
