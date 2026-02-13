package io.github.hyj721.bedrock.designpattern.chain.pipeline;

import io.github.hyj721.bedrock.designpattern.chain.handler.ChainHandler;

import java.util.List;

/**
 * 责任链管道，负责按顺序执行链上的所有节点。
 *
 * @param <T> 上下文类型
 * @author Yijin Hu
 */
public interface ChainPipeline<T> {

    /**
     * 执行责任链。
     * <p>按 order 顺序依次调用每个节点的 handle 方法。
     * 若某个节点返回 false，则中断链路，后续节点不再执行。
     *
     * @param context 链上下文
     * @return true 表示全链执行完毕，false 表示被某个节点中断
     */
    boolean execute(T context);

    /**
     * 获取链上所有节点（已按 order 排序）。
     *
     * @return 节点列表
     */
    List<? extends ChainHandler<T>> handlers();
}