package io.github.hyj721.bedrock.designpattern.strategy.exception;

/**
 * 根据 key 找不到对应策略实现时抛出。
 *
 * @author Yijin Hu
 */
public class StrategyNotFoundException extends RuntimeException {

    private final String strategyKey;
    private final Class<?> strategyType;

    public StrategyNotFoundException(String strategyKey, Class<?> strategyType) {
        super(String.format("No strategy found for key [%s] in type [%s], " +
                "and no default strategy is configured.", strategyKey, strategyType.getName()));
        this.strategyKey = strategyKey;
        this.strategyType = strategyType;
    }

    public String getStrategyKey() {
        return strategyKey;
    }

    public Class<?> getStrategyType() {
        return strategyType;
    }
}
