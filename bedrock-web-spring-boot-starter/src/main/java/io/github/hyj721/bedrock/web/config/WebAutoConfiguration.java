package io.github.hyj721.bedrock.web.config;

import io.github.hyj721.bedrock.web.advice.GlobalResultResponseAdvice;
import io.github.hyj721.bedrock.web.handler.GlobalExceptionHandler;
import io.github.hyj721.bedrock.web.interceptor.RequestIdInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 模块自动配置入口。
 *
 * <p>仅在 Servlet Web 环境下生效，可通过 {@code bedrock.web.enabled=false} 整体关闭。
 *
 * @author Yijin Hu
 */
@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "bedrock.web", name = "enabled", havingValue = "true", matchIfMissing = true)
public class WebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "bedrock.web.exception-handler", name = "enabled",
            havingValue = "true", matchIfMissing = true)
    public GlobalExceptionHandler globalExceptionHandler(MessageSource messageSource) {
        return new GlobalExceptionHandler(messageSource);
    }

    /**
     * 请求 ID 追踪自动配置。
     *
     * <p>注册 {@link RequestIdInterceptor} 生成/传播请求 ID 并写入 MDC，
     * 注册 {@link GlobalResultResponseAdvice} 将请求 ID 自动填充到 {@code Result} 中。
     *
     * <p>可通过 {@code bedrock.web.request-id.enabled=false} 关闭。
     */
    @Configuration
    @ConditionalOnProperty(prefix = "bedrock.web.request-id", name = "enabled",
            havingValue = "true", matchIfMissing = true)
    static class RequestIdAutoConfiguration implements WebMvcConfigurer {

        @Bean
        @ConditionalOnMissingBean
        public GlobalResultResponseAdvice globalResultResponseAdvice() {
            return new GlobalResultResponseAdvice();
        }

        @Override
        public void addInterceptors(InterceptorRegistry registry) {
            registry.addInterceptor(new RequestIdInterceptor());
        }
    }
}
