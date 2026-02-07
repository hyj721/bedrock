package io.github.hyj721.bedrock.common.config;

import io.github.hyj721.bedrock.common.handler.GlobalExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration for bedrock-common module.
 * This configuration will be automatically loaded by Spring Boot.
 *
 * @author Yijin Hu
 */
@Configuration
public class BedrockCommonAutoConfiguration {

    @Bean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }
}
