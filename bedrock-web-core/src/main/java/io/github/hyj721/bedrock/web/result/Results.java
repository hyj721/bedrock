package io.github.hyj721.bedrock.web.result;

import io.github.hyj721.bedrock.web.errorcode.BaseErrorCode;
import io.github.hyj721.bedrock.web.exception.AbstractException;

/**
 * {@link Result} 工厂类。
 *
 * <p>{@code success} 系列方法供业务层直接使用；
 * {@code failure} 系列方法供框架内部（如全局异常处理器）使用，
 * 业务代码应通过抛异常来表达失败语义，而非直接调用 failure 方法。
 *
 * @author Yijin Hu
 */
public class Results {

    /**
     * 构造一个不携带数据的成功响应。
     */
    public static Result<Void> success() {
        return new Result<Void>()
                .setCode(Result.SUCCESS_CODE);
    }

    /**
     * 构造一个携带数据的成功响应。
     *
     * @param data 响应数据
     * @param <T>  数据类型
     */
    public static <T> Result<T> success(T data) {
        return new Result<T>()
                .setCode(Result.SUCCESS_CODE)
                .setData(data);
    }

    /**
     * 构造一个默认的服务端错误响应。
     */
    public static Result<Void> failure() {
        return new Result<Void>()
                .setCode(BaseErrorCode.SERVICE_ERROR.code())
                .setMessage(BaseErrorCode.SERVICE_ERROR.message());
    }

    /**
     * 根据业务异常构造失败响应，优先使用异常携带的错误码和消息。
     *
     * @param abstractException 业务异常
     */
    public static Result<Void> failure(AbstractException abstractException) {
        String errorCode = abstractException.getErrorCode() != null
                ? abstractException.getErrorCode()
                : BaseErrorCode.SERVICE_ERROR.code();
        String errorMessage = abstractException.getErrorMessage() != null
                ? abstractException.getErrorMessage()
                : BaseErrorCode.SERVICE_ERROR.message();
        return new Result<Void>()
                .setCode(errorCode)
                .setMessage(errorMessage);
    }

    /**
     * 根据指定的错误码和消息构造失败响应。
     *
     * @param errorCode    错误码
     * @param errorMessage 错误消息
     */
    public static Result<Void> failure(String errorCode, String errorMessage) {
        return new Result<Void>()
                .setCode(errorCode)
                .setMessage(errorMessage);
    }
}
