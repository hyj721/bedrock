package io.github.hyj721.bedrock.designpattern.strategy.selector;


import io.github.hyj721.bedrock.designpattern.strategy.exception.StrategyNotFoundException;

import java.util.*;

/**
 * 默认策略选择器实现。
 *
 * @param <T> 策略接口类型
 * @author Yijin Hu
 */
public class DefaultStrategySelector<T> implements StrategySelector<T> {

    private final Class<T> strategyType;
    private final Map<String, T> strategyMap;
    private final T defaultStrategy;

    public DefaultStrategySelector(Class<T> strategyType, Map<String, T> strategyMap, T defaultStrategy) {
        this.strategyType = strategyType;
        this.strategyMap = Collections.unmodifiableMap(strategyMap);
        this.defaultStrategy = defaultStrategy;
    }

    @Override
    public T choose(String key) {
        return chooseOptional(key).orElseThrow(
                () -> new StrategyNotFoundException(key, strategyType)
        );
    }

    @Override
    public Optional<T> chooseOptional(String key) {
        T strategy = strategyMap.get(key);
        if (strategy != null) {
            return Optional.of(strategy);
        }
        return Optional.ofNullable(defaultStrategy);
    }

    @Override
    public Collection<String> keys() {
        return strategyMap.keySet();
    }

    @Override
    public Class<T> strategyType() {
        return strategyType;
    }
}