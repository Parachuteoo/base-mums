package com.base.mums.common.core.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TreeUtils 树形结构构建")
class TreeUtilsTest {

    @Data
    @AllArgsConstructor
    static class MenuNode {
        private Long id;
        private Long parentId;
        private String name;
        private List<MenuNode> children;
    }

    /**
     * 构建测试用的扁平菜单列表：
     * 系统管理(id=1, pid=0)
     *   ├── 用户管理(id=2, pid=1)
     *   │   └── 添加用户(id=5, pid=2)
     *   └── 角色管理(id=3, pid=1)
     * 内容管理(id=4, pid=0)
     */
    private List<MenuNode> buildFlatMenuList() {
        List<MenuNode> list = new ArrayList<>();
        list.add(new MenuNode(1L, 0L, "系统管理", new ArrayList<>()));
        list.add(new MenuNode(2L, 1L, "用户管理", new ArrayList<>()));
        list.add(new MenuNode(3L, 1L, "角色管理", new ArrayList<>()));
        list.add(new MenuNode(4L, 0L, "内容管理", new ArrayList<>()));
        list.add(new MenuNode(5L, 2L, "添加用户", new ArrayList<>()));
        return list;
    }

    @Nested
    @DisplayName("buildTree 基本功能")
    class BuildTreeTests {

        @Test
        @DisplayName("空列表返回空列表")
        void emptyListReturnsEmpty() {
            List<MenuNode> result = TreeUtils.buildTree(
                    Collections.emptyList(),
                    MenuNode::getId,
                    MenuNode::getParentId,
                    MenuNode::setChildren);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("null 输入返回空列表")
        void nullInputReturnsEmpty() {
            List<MenuNode> result = TreeUtils.buildTree(
                    null,
                    MenuNode::getId,
                    MenuNode::getParentId,
                    MenuNode::setChildren);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("正确构建两层树形结构")
        void buildTwoLevelTree() {
            List<MenuNode> result = TreeUtils.buildTree(
                    buildFlatMenuList(),
                    MenuNode::getId,
                    MenuNode::getParentId,
                    MenuNode::setChildren);

            // 根节点数 = 2（系统管理、内容管理）
            assertThat(result).hasSize(2);
            assertThat(result).extracting("name").containsExactly("系统管理", "内容管理");

            // 系统管理的子节点
            MenuNode sysMgmt = result.get(0);
            assertThat(sysMgmt.getChildren()).hasSize(2);
            assertThat(sysMgmt.getChildren()).extracting("name")
                    .containsExactly("用户管理", "角色管理");

            // 用户管理的子节点
            MenuNode userMgmt = sysMgmt.getChildren().get(0);
            assertThat(userMgmt.getChildren()).hasSize(1);
            assertThat(userMgmt.getChildren().get(0).getName()).isEqualTo("添加用户");

            // 内容管理无子节点
            MenuNode content = result.get(1);
            assertThat(content.getChildren()).isEmpty();
        }
    }

    @Nested
    @DisplayName("buildTree 自定义 rootParentId")
    class CustomRootParentIdTests {

        @Test
        @DisplayName("使用 -1 作为根 parentId")
        void customRootParentId() {
            List<MenuNode> nodes = List.of(
                    new MenuNode(1L, -1L, "根菜单", new ArrayList<>()),
                    new MenuNode(2L, 1L, "子菜单", new ArrayList<>())
            );

            List<MenuNode> result = TreeUtils.buildTree(
                    nodes,
                    MenuNode::getId,
                    MenuNode::getParentId,
                    MenuNode::setChildren,
                    -1L);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getName()).isEqualTo("根菜单");
            assertThat(result.get(0).getChildren()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("buildTree 边界情况")
    class EdgeCaseTests {

        @Test
        @DisplayName("单节点（父ID=0）→ 返回单根节点无子节点")
        void singleRootNode() {
            List<MenuNode> nodes = List.of(
                    new MenuNode(1L, 0L, "唯一菜单", new ArrayList<>())
            );

            List<MenuNode> result = TreeUtils.buildTree(
                    nodes,
                    MenuNode::getId,
                    MenuNode::getParentId,
                    MenuNode::setChildren);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getChildren()).isEmpty();
        }

        @Test
        @DisplayName("孤立节点（无父节点但有子节点引用它）正常处理")
        void orphanChildNode() {
            // 子节点引用了一个不存在的父节点
            List<MenuNode> nodes = List.of(
                    new MenuNode(2L, 999L, "孤儿节点", new ArrayList<>())
            );

            List<MenuNode> result = TreeUtils.buildTree(
                    nodes,
                    MenuNode::getId,
                    MenuNode::getParentId,
                    MenuNode::setChildren);

            // 不在任何根下，不应出现在结果中
            assertThat(result).isEmpty();
        }
    }
}
