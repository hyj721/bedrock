package io.github.hyj721.bedrock.web.advice;

import io.github.hyj721.bedrock.web.interceptor.RequestIdInterceptor;
import io.github.hyj721.bedrock.web.result.Result;
import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 统一在 {@link Result} 响应体中填充 requestId。
 *
 * <p>从 MDC 中读取由 {@link RequestIdInterceptor} 设置的请求 ID，
 * 自动注入到 {@link Result#setRequestId(String)}，开发者无需手动设置。
 *
 * @author Yijin Hu
 */
@RestControllerAdvice
public class GlobalResultResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        if (body instanceof Result) {
            Result<?> result = (Result<?>) body;
            if (result.getRequestId() == null) {
                result.setRequestId(MDC.get(RequestIdInterceptor.MDC_KEY));
            }
        }
        return body;
    }
}
