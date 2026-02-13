package io.github.hyj721.bedrock.designpattern.chain.pipeline;

import io.github.hyj721.bedrock.designpattern.chain.annotation.ChainNode;
import io.github.hyj721.bedrock.designpattern.chain.handler.ChainHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.AnnotationUtils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ChainPipelineFactory {

    private static final Logger log = LoggerFactory.getLogger(ChainPipelineFactory.class);

    private final ApplicationContext applicationContext;

    private final Map<Class<?>, ChainPipeline<?>> pipelineCache = new ConcurrentHashMap<>();

    public ChainPipelineFactory(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 获取指定链接口的管道。
     *
     * @param chainType 链接口 Class（必须继承 ChainHandler）
     * @param <T>       上下文类型
     * @return 责任链管道
     */
    @SuppressWarnings("unchecked")
    public <T> ChainPipeline<T> pipeline(Class<? extends ChainHandler<T>> chainType) {
        return (ChainPipeline<T>) pipelineCache.computeIfAbsent(chainType, this::buildPipeline);
    }

    @SuppressWarnings("unchecked")
    private <T> ChainPipeline<T> buildPipeline(Class<?> chainType) {
        Map<String, Object> beansWithAnnotation = applicationContext.getBeansWithAnnotation(ChainNode.class);

        List<ChainHandler<T>> handlers = beansWithAnnotation.values().stream()
                // 只收集实现了目标链接口的 bean
                .filter(chainType::isInstance)
                .sorted((a, b) -> {
                    // 使用 AnnotationUtils 兼容 CGLIB 代理场景
                    ChainNode nodeA = AnnotationUtils.findAnnotation(a.getClass(), ChainNode.class);
                    ChainNode nodeB = AnnotationUtils.findAnnotation(b.getClass(), ChainNode.class);
                    int orderA = (nodeA != null) ? nodeA.order() : 0;
                    int orderB = (nodeB != null) ? nodeB.order() : 0;
                    return Integer.compare(orderA, orderB);
                })
                .map(bean -> (ChainHandler<T>) bean)
                .collect(Collectors.toList());

        log.info("Bedrock Chain | Registered {} nodes for [{}], execution order: [{}]",
                handlers.size(), chainType.getSimpleName(),
                handlers.stream()
                        .map(h -> h.getClass().getSimpleName())
                        .collect(Collectors.joining(" -> ")));

        return new DefaultChainPipeline<>(chainType, handlers);
    }
}