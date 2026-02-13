package io.github.hyj721.bedrock.designpattern.config;

import io.github.hyj721.bedrock.designpattern.chain.config.ChainAutoConfiguration;
import io.github.hyj721.bedrock.designpattern.strategy.config.StrategyAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * 设计模式组件自动配置入口。
 *
 * <p>可通过 {@code bedrock.designpattern.enabled=false} 整体关闭。
 *
 * @author Yijin Hu
 */
@Configuration
@ConditionalOnProperty(prefix = "bedrock.designpattern", name = "enabled",
        havingValue = "true", matchIfMissing = true)
@Import({StrategyAutoConfiguration.class, ChainAutoConfiguration.class})
public class DesignPatternAutoConfiguration {
}
