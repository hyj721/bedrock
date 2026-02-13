package io.github.hyj721.bedrock.designpattern.chain.pipeline;

import io.github.hyj721.bedrock.designpattern.chain.handler.ChainHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;

/**
 * 默认责任链管道实现。
 *
 * @param <T> 上下文类型
 * @author Yijin Hu
 */
public class DefaultChainPipeline<T> implements ChainPipeline<T> {

    private static final Logger log = LoggerFactory.getLogger(DefaultChainPipeline.class);

    private final Class<?> chainType;
    private final List<ChainHandler<T>> handlers;

    public DefaultChainPipeline(Class<?> chainType, List<ChainHandler<T>> handlers) {
        this.chainType = chainType;
        this.handlers = Collections.unmodifiableList(handlers);
    }

    @Override
    public boolean execute(T context) {
        for (ChainHandler<T> handler : handlers) {
            log.debug("Bedrock Chain | Executing [{}] in chain [{}]",
                    handler.getClass().getSimpleName(), chainType.getSimpleName());

            boolean continueChain = handler.handle(context);

            if (!continueChain) {
                log.info("Bedrock Chain | Chain [{}] interrupted by [{}]",
                        chainType.getSimpleName(), handler.getClass().getSimpleName());
                return false;
            }
        }
        return true;
    }

    @Override
    public List<? extends ChainHandler<T>> handlers() {
        return handlers;
    }
}