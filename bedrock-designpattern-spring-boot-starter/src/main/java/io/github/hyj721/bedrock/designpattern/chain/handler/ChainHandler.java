package io.github.hyj721.bedrock.designpattern.chain.handler;

public interface ChainHandler<T> {

    /**
     * 处理链节点逻辑。
     *
     * @param context 链上下文，用于节点间传递业务数据
     * @return true 继续执行下一个节点，false 中断链路
     */
    boolean handle(T context);
}