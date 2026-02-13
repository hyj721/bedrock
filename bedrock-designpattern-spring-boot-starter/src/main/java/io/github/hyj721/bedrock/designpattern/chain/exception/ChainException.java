package io.github.hyj721.bedrock.designpattern.chain.exception;

/**
 * 责任链异常。
 *
 * @author Yijin Hu
 */
public class ChainException extends RuntimeException {

    public ChainException(String message) {
        super(message);
    }

    public ChainException(String message, Throwable cause) {
        super(message, cause);
    }
}