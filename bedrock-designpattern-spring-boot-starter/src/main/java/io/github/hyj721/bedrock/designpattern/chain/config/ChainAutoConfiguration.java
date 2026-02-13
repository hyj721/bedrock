package io.github.hyj721.bedrock.designpattern.chain.config;

import io.github.hyj721.bedrock.designpattern.chain.pipeline.ChainPipelineFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChainAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ChainPipelineFactory chainPipelineFactory(ApplicationContext applicationContext) {
        return new ChainPipelineFactory(applicationContext);
    }
}