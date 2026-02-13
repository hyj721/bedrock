package io.github.hyj721.bedrock.designpattern.strategy.selector;

import java.util.Collection;
import java.util.Optional;

/**
 * 策略选择器，用于根据 key 选择对应的策略实现。
 *
 * <p>使用示例：
 * <pre>{@code
 * StrategySelector<PaymentStrategy> selector = factory.selector(PaymentStrategy.class);
 * PaymentStrategy strategy = selector.choose("WECHAT");
 * strategy.pay(order);
 * }</pre>
 *
 * @param <T> 策略接口类型
 * @author Yijin Hu
 */
public interface StrategySelector<T> {

    /**
     * 根据 key 选择策略。
     * <p>如果找不到对应 key 的策略，优先返回兜底策略；
     * 如果没有兜底策略，则抛出 StrategyNotFoundException。
     *
     * @param key 策略路由 key
     * @return 匹配的策略实现
     */
    T choose(String key);

    /**
     * 根据 key 选择策略，返回 Optional。
     * <p>如果找不到对应 key 的策略，优先返回兜底策略；
     * 如果没有兜底策略，返回 Optional.empty()。
     *
     * @param key 策略路由 key
     * @return Optional 包装的策略实现
     */
    Optional<T> chooseOptional(String key);

    /**
     * 获取当前策略接口下所有已注册的策略 key 集合。
     *
     * @return 策略 key 集合
     */
    Collection<String> keys();

    /**
     * 获取当前策略接口类型。
     *
     * @return 策略接口 Class
     */
    Class<T> strategyType();
}