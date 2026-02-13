package io.github.hyj721.bedrock.designpattern.strategy.config;

import io.github.hyj721.bedrock.designpattern.strategy.selector.StrategySelectorFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StrategyAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public StrategySelectorFactory strategySelectorFactory(ApplicationContext applicationContext) {
        return new StrategySelectorFactory(applicationContext);
    }
}