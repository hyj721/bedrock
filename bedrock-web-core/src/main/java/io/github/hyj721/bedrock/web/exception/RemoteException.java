package io.github.hyj721.bedrock.web.exception;

import io.github.hyj721.bedrock.web.errorcode.BaseErrorCode;
import io.github.hyj721.bedrock.web.errorcode.IErrorCode;

import java.util.Optional;

/**
 * 远程调用异常，表示调用第三方服务时出错。
 *
 * <p>默认错误码为 {@link BaseErrorCode#REMOTE_ERROR}（C000001）。
 *
 * @author Yijin Hu
 */
public class RemoteException extends AbstractException {

    public RemoteException(String message) {
        this(message, null, BaseErrorCode.REMOTE_ERROR);
    }

    public RemoteException(IErrorCode errorCode) {
        this(null, errorCode);
    }

    public RemoteException(String message, IErrorCode errorCode) {
        this(message, null, errorCode);
    }

    public RemoteException(String message, Throwable throwable, IErrorCode errorCode) {
        super(Optional.ofNullable(message).orElse(errorCode.message()), throwable, errorCode);
    }

    @Override
    public String toString() {
        return "RemoteException{code='" + getErrorCode() + "', message='" + getErrorMessage() + "'}";
    }
}
