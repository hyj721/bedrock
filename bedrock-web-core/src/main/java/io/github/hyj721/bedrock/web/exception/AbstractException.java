package io.github.hyj721.bedrock.web.exception;

import io.github.hyj721.bedrock.web.errorcode.IErrorCode;
import lombok.Getter;

/**
 * 业务异常基类，所有自定义异常均应继承此类。
 *
 * <p>携带 {@link #errorCode} 和 {@link #errorMessage} 两个字段，
 * 由 {@link IErrorCode} 提供默认值；若构造时传入了非空 message，则以传入值为准。
 *
 * @author Yijin Hu
 * @see ClientException
 * @see ServiceException
 * @see RemoteException
 */
@Getter
public abstract class AbstractException extends RuntimeException {

    private final String errorCode;
    private final String errorMessage;

    public AbstractException(String message, Throwable throwable, IErrorCode errorCode) {
        super(message, throwable);
        this.errorCode = errorCode.code();
        this.errorMessage = (message != null && !message.isEmpty())
                ? message
                : errorCode.message();
    }
}
