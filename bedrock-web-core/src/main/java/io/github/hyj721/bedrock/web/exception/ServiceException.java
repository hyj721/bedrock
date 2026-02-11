package io.github.hyj721.bedrock.web.exception;

import io.github.hyj721.bedrock.web.errorcode.BaseErrorCode;
import io.github.hyj721.bedrock.web.errorcode.IErrorCode;

import java.util.Optional;

/**
 * 服务端异常，对应 HTTP 5xx 语义。
 *
 * <p>默认错误码为 {@link BaseErrorCode#SERVICE_ERROR}（B000001）。
 *
 * @author Yijin Hu
 */
public class ServiceException extends AbstractException {

    public ServiceException(String message) {
        this(message, null, BaseErrorCode.SERVICE_ERROR);
    }

    public ServiceException(IErrorCode errorCode) {
        this(null, errorCode);
    }

    public ServiceException(String message, IErrorCode errorCode) {
        this(message, null, errorCode);
    }

    public ServiceException(String message, Throwable throwable, IErrorCode errorCode) {
        super(Optional.ofNullable(message).orElse(errorCode.message()), throwable, errorCode);
    }

    @Override
    public String toString() {
        return "ServiceException{code='" + getErrorCode() + "', message='" + getErrorMessage() + "'}";
    }
}
