package io.github.hyj721.bedrock.cache.core;

/**
 * 缓存未命中时的回源加载器。
 *
 * @author Yijin Hu
 */
@FunctionalInterface
public interface CacheLoader<T> {

    T load();
}
