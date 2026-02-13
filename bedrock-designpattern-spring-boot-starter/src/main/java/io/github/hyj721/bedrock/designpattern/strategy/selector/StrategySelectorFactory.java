package io.github.hyj721.bedrock.designpattern.strategy.selector;

import io.github.hyj721.bedrock.designpattern.strategy.annotation.StrategyHandler;
import io.github.hyj721.bedrock.designpattern.strategy.exception.StrategyDuplicateException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.AnnotationUtils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 策略选择器工厂，业务方通过此工厂获取对应策略接口的 Selector。
 *
 * <p>使用示例：
 * <pre>{@code
 * @Autowired
 * private StrategySelectorFactory factory;
 *
 * public void doSomething() {
 *     StrategySelector<PaymentStrategy> selector = factory.selector(PaymentStrategy.class);
 *     selector.choose("WECHAT").pay(order);
 * }
 * }</pre>
 *
 * <p>内部会缓存已构建的 Selector，同一策略接口多次调用不会重复扫描。
 *
 * @author Yijin Hu
 */
public class StrategySelectorFactory {

    private static final Logger log = LoggerFactory.getLogger(StrategySelectorFactory.class);

    private final ApplicationContext applicationContext;

    /**
     * 缓存已构建的 Selector，避免重复扫描。
     */
    private final Map<Class<?>, StrategySelector<?>> selectorCache = new ConcurrentHashMap<>();

    public StrategySelectorFactory(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 获取指定策略接口的选择器。
     *
     * @param strategyType 策略接口 Class
     * @param <T>          策略接口类型
     * @return 策略选择器
     */
    @SuppressWarnings("unchecked")
    public <T> StrategySelector<T> selector(Class<T> strategyType) {
        return (StrategySelector<T>) selectorCache.computeIfAbsent(strategyType, this::buildSelector);
    }

    @SuppressWarnings("unchecked")
    private <T> StrategySelector<T> buildSelector(Class<T> strategyType) {
        Map<String, Object> beansWithAnnotation = applicationContext.getBeansWithAnnotation(StrategyHandler.class);

        Map<String, T> strategyMap = new HashMap<>();
        T defaultStrategy = null;

        for (Object bean : beansWithAnnotation.values()) {
            // 只收集实现了目标策略接口的 bean
            if (!strategyType.isInstance(bean)) {
                continue;
            }

            // 使用 AnnotationUtils 兼容 CGLIB 代理场景，自动往父类/接口上查找注解
            StrategyHandler annotation = AnnotationUtils.findAnnotation(bean.getClass(), StrategyHandler.class);
            if (annotation == null) {
                continue;
            }

            String key = annotation.value();
            T strategy = (T) bean;

            // 检查 key 重复
            if (strategyMap.containsKey(key)) {
                throw new StrategyDuplicateException(String.format(
                        "Duplicate strategy key [%s] for strategy type [%s]. " +
                                "Conflicting beans: [%s] and [%s].",
                        key, strategyType.getName(),
                        strategyMap.get(key).getClass().getName(),
                        bean.getClass().getName()
                ));
            }

            strategyMap.put(key, strategy);

            // 处理兜底策略
            if (annotation.isDefault()) {
                if (defaultStrategy != null) {
                    throw new StrategyDuplicateException(String.format(
                            "Multiple default strategies found for strategy type [%s]. " +
                                    "Conflicting beans: [%s] and [%s].",
                            strategyType.getName(),
                            defaultStrategy.getClass().getName(),
                            bean.getClass().getName()
                    ));
                }
                defaultStrategy = strategy;
            }
        }

        log.info("Bedrock Strategy | Registered {} strategies for [{}], keys={}, hasDefault={}",
                strategyMap.size(), strategyType.getSimpleName(),
                strategyMap.keySet(), defaultStrategy != null);

        return new DefaultStrategySelector<>(strategyType, strategyMap, defaultStrategy);
    }
}