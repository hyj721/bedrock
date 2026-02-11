package io.github.hyj721.bedrock.web.exception;

import io.github.hyj721.bedrock.web.errorcode.BaseErrorCode;
import io.github.hyj721.bedrock.web.errorcode.IErrorCode;

import java.util.Optional;

/**
 * 客户端异常，对应 HTTP 4xx 语义。
 *
 * <p>默认错误码为 {@link BaseErrorCode#CLIENT_ERROR}（A000001）。
 *
 * @author Yijin Hu
 */
public class ClientException extends AbstractException {

    public ClientException(String message) {
        this(message, null, BaseErrorCode.CLIENT_ERROR);
    }

    public ClientException(IErrorCode errorCode) {
        this(null, errorCode);
    }

    public ClientException(String message, IErrorCode errorCode) {
        this(message, null, errorCode);
    }

    public ClientException(String message, Throwable throwable, IErrorCode errorCode) {
        super(Optional.ofNullable(message).orElse(errorCode.message()), throwable, errorCode);
    }

    @Override
    public String toString() {
        return "ClientException{code='" + getErrorCode() + "', message='" + getErrorMessage() + "'}";
    }
}
