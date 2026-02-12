package io.github.hyj721.bedrock.web.interceptor;

import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;

/**
 * 请求 ID 拦截器。
 *
 * <p>在每个请求开始时生成或复用请求 ID，写入 MDC 供日志追踪，
 * 并通过 {@code X-Request-Id} 响应头回传给客户端。
 *
 * <ul>
 *   <li>请求头携带 {@code X-Request-Id} → 复用该值</li>
 *   <li>未携带 → 自动生成 32 位 UUID（无连字符）</li>
 * </ul>
 *
 * @author Yijin Hu
 */
public class RequestIdInterceptor implements HandlerInterceptor {

    public static final String HEADER_NAME = "X-Request-Id";
    public static final String MDC_KEY = "requestId";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String requestId = request.getHeader(HEADER_NAME);
        if (requestId == null || requestId.isEmpty()) {
            requestId = UUID.randomUUID().toString().replace("-", "");
        }
        MDC.put(MDC_KEY, requestId);
        response.setHeader(HEADER_NAME, requestId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        MDC.remove(MDC_KEY);
    }
}
