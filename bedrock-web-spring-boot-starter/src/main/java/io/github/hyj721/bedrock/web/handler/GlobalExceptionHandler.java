package io.github.hyj721.bedrock.web.handler;

import io.github.hyj721.bedrock.web.errorcode.BaseErrorCode;
import io.github.hyj721.bedrock.web.exception.AbstractException;
import io.github.hyj721.bedrock.web.result.Result;
import io.github.hyj721.bedrock.web.result.Results;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 全局异常处理器，拦截 Controller 层抛出的异常并转换为统一的 {@link Result} 响应。
 *
 * <p>通过 {@link Results#failure} 系列方法构造统一的失败响应。
 *
 * <p>支持 i18n：根据请求的 {@code Accept-Language} 头自动解析本地化错误消息，
 * 消息 key 约定为 {@code error.{errorCode}}（如 {@code error.A000001}），
 * 未匹配时回退到异常自身携带的默认消息。
 *
 * @author Yijin Hu
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(AbstractException.class)
    public Result<Void> handleAbstractException(HttpServletRequest request, AbstractException ex) {
        log.error("[{}] {} - errorCode: {}, errorMessage: {}",
                request.getMethod(), request.getRequestURI(),
                ex.getErrorCode(), ex.getErrorMessage(), ex);
        String message = resolveMessage(ex.getErrorCode(), ex.getErrorMessage());
        return Results.failure(ex.getErrorCode(), message);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(HttpServletRequest request,
                                                              MethodArgumentNotValidException ex) {
        String defaultMsg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fieldError -> String.format("[%s] %s", fieldError.getField(), fieldError.getDefaultMessage()))
                .orElse("参数校验失败");
        log.error("[{}] {} - {}", request.getMethod(), request.getRequestURI(), defaultMsg);
        String message = resolveMessage(BaseErrorCode.CLIENT_ERROR.code(), defaultMsg);
        return Results.failure(BaseErrorCode.CLIENT_ERROR.code(), message);
    }

    @ExceptionHandler(Throwable.class)
    public Result<Void> handleThrowable(HttpServletRequest request, Throwable ex) {
        log.error("[{}] {} - 系统异常", request.getMethod(), request.getRequestURI(), ex);
        String message = resolveMessage(BaseErrorCode.SERVICE_ERROR.code(), BaseErrorCode.SERVICE_ERROR.message());
        return Results.failure(BaseErrorCode.SERVICE_ERROR.code(), message);
    }

    /**
     * 根据错误码查找本地化消息，查找 key 为 {@code error.{code}}。
     * 未配置对应 key 时回退到 {@code defaultMessage}。
     *
     * @param code           错误码
     * @param defaultMessage 回退消息
     * @return 本地化后的消息
     */
    protected String resolveMessage(String code, String defaultMessage) {
        return messageSource.getMessage(
                "error." + code, null, defaultMessage, LocaleContextHolder.getLocale());
    }
}
