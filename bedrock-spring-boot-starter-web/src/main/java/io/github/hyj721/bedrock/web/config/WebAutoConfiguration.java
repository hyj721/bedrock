package io.github.hyj721.bedrock.web.config;

import io.github.hyj721.bedrock.web.handler.GlobalExceptionHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
}
