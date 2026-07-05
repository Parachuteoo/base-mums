package com.base.mums.common.core.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 树形结构构建工具
 */
public final class TreeUtils {

    private TreeUtils() {
    }

    /**
     * 将扁平列表构建为树形结构
     *
     * @param nodes          所有节点
     * @param idGetter       获取节点ID的函数
     * @param parentIdGetter 获取父节点ID的函数
     * @param childrenSetter 设置子节点列表的函数
     * @param rootParentId   根节点的父ID值（通常为0）
     * @param <T>            节点类型
     * @param <K>            ID类型
     * @return 根节点列表
     */
    public static <T, K> List<T> buildTree(
            List<T> nodes,
            Function<T, K> idGetter,
            Function<T, K> parentIdGetter,
            BiConsumer<T, List<T>> childrenSetter,
            K rootParentId) {

        if (nodes == null || nodes.isEmpty()) {
            return new ArrayList<>();
        }

        Map<K, List<T>> parentIdToChildren = nodes.stream()
                .filter(node -> parentIdGetter.apply(node) != null)
                .collect(Collectors.groupingBy(parentIdGetter));

        List<T> roots = new ArrayList<>();

        for (T node : nodes) {
            K parentId = parentIdGetter.apply(node);
            if (rootParentId.equals(parentId)) {
                roots.add(node);
            }
            List<T> children = parentIdToChildren.getOrDefault(idGetter.apply(node), new ArrayList<>());
            childrenSetter.accept(node, children);
        }

        return roots;
    }

    /**
     * 将扁平列表构建为树形结构（根节点父ID默认为0）
     */
    public static <T> List<T> buildTree(
            List<T> nodes,
            Function<T, Long> idGetter,
            Function<T, Long> parentIdGetter,
            BiConsumer<T, List<T>> childrenSetter) {
        return buildTree(nodes, idGetter, parentIdGetter, childrenSetter, 0L);
    }
}
