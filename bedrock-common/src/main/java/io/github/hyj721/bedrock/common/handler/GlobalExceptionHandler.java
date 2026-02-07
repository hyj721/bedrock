package io.github.hyj721.bedrock.common.handler;

import io.github.hyj721.bedrock.common.exception.BusinessException;
import io.github.hyj721.bedrock.common.result.Result;
import io.github.hyj721.bedrock.common.result.Results;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;

/**
 * Global exception handler for all controllers.
 *
 * @author Yijin Hu
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle business exceptions
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("[BusinessException] uri={}, code={}, message={}", 
                request.getRequestURI(), e.getCode(), e.getMessage());
        return Results.fail(e.getCode(), e.getMessage());
    }

    /**
     * Handle validation exceptions (for @Valid)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult().getAllErrors().stream()
                .findFirst()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .orElse("Validation failed");
        log.warn("[ValidationException] uri={}, message={}", request.getRequestURI(), message);
        return Results.fail("400", message);
    }

    /**
     * Handle bind exceptions (for @RequestParam validation)
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBindException(BindException e, HttpServletRequest request) {
        String message = e.getAllErrors().stream()
                .findFirst()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .orElse("Bind failed");
        log.warn("[BindException] uri={}, message={}", request.getRequestURI(), message);
        return Results.fail("400", message);
    }

    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("[Exception] uri={}, message={}", request.getRequestURI(), e.getMessage(), e);
        return Results.fail("500", "Internal server error");
    }
}
