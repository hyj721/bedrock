package io.github.hyj721.bedrock.web.handler;

import io.github.hyj721.bedrock.web.errorcode.BaseErrorCode;
import io.github.hyj721.bedrock.web.exception.AbstractException;
import io.github.hyj721.bedrock.web.result.Result;
import io.github.hyj721.bedrock.web.result.Results;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 全局异常处理器，拦截 Controller 层抛出的异常并转换为统一的 {@link Result} 响应。
 *
 * <p>通过 {@link Results#failure} 系列方法构造统一的失败响应。
 *
 * @author Yijin Hu
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AbstractException.class)
    public Result<Void> handleAbstractException(HttpServletRequest request, AbstractException ex) {
        log.error("[{}] {} - errorCode: {}, errorMessage: {}",
                request.getMethod(), request.getRequestURI(),
                ex.getErrorCode(), ex.getErrorMessage(), ex);
        return Results.failure(ex.getErrorCode(), ex.getErrorMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(HttpServletRequest request,
                                                              MethodArgumentNotValidException ex) {
        String defaultMsg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fieldError -> String.format("[%s] %s", fieldError.getField(), fieldError.getDefaultMessage()))
                .orElse("参数校验失败");
        log.error("[{}] {} - {}", request.getMethod(), request.getRequestURI(), defaultMsg);
        return Results.failure(BaseErrorCode.CLIENT_ERROR.code(), defaultMsg);
    }

    @ExceptionHandler(Throwable.class)
    public Result<Void> handleThrowable(HttpServletRequest request, Throwable ex) {
        log.error("[{}] {} - 系统异常", request.getMethod(), request.getRequestURI(), ex);
        return Results.failure(BaseErrorCode.SERVICE_ERROR.code(), BaseErrorCode.SERVICE_ERROR.message());
    }
}
