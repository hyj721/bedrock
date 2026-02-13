package io.github.hyj721.bedrock.cache.exception;

/**
 * @author Yijin Hu
 */
public class CacheException extends RuntimeException {

    public CacheException(String message) {
        super(message);
    }

    public CacheException(String message, Throwable cause) {
        super(message, cause);
    }
}
