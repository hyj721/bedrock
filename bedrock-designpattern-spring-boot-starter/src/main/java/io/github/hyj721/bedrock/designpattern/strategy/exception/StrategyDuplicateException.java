package io.github.hyj721.bedrock.designpattern.strategy.exception;

/**
 * 同一接口下存在重复的策略 key 或多个默认策略时抛出。
 * <p>该异常在 Spring 容器启动阶段触发，属于配置错误，需要开发者修复。
 *
 * @author Yijin Hu
 */
public class StrategyDuplicateException extends RuntimeException {

    public StrategyDuplicateException(String message) {
        super(message);
    }
}
