package io.github.hyj721.bedrock.designpattern.strategy.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface StrategyHandler {

    /**
     * 策略路由 key，在同一策略接口下必须唯一。
     */
    String value();

    /**
     * 是否为兜底策略。
     * <p>当通过 key 找不到匹配的策略时，会使用标记了 isDefault=true 的实现。
     * <p>同一策略接口下最多只能有一个默认策略，否则启动时将抛出异常。
     */
    boolean isDefault() default false;
}

