package io.github.hyj721.bedrock.designpattern.chain.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface ChainNode {

    /**
     * 节点执行顺序，值越小越先执行。
     * <p>order 相同时，执行顺序不保证。建议预留间隔（如 10, 20, 30），方便后续插入节点。
     */
    int order() default 0;
}