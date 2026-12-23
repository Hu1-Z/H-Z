package com.github.franckyi.guapi.api.node.builder.generic;

import com.github.franckyi.guapi.api.node.ListNode;

public interface GenericListNodeBuilder<E, N extends ListNode<E>> extends ListNode<E>, GenericNodeBuilder<N> {
   default N childrenFocusable(boolean value) {
      return this.with(n -> n.setChildrenFocusable(value));
   }

   default N childrenFocusable() {
      return this.childrenFocusable(true);
   }

   default N focusedElement(E value) {
      return this.with(n -> n.setFocusedElement(value));
   }

   default N itemHeight(int value) {
      return this.with(n -> n.setItemHeight(value));
   }

   default N fullWidth(int value) {
      return this.with(n -> {
         n.fullWidthProperty().unbind();
         n.setFullWidth(value);
      });
   }

   default N fullHeight(int value) {
      return this.with(n -> {
         n.fullHeightProperty().unbind();
         n.setFullHeight(value);
      });
   }

   default N baseX(int value) {
      return this.with(n -> {
         n.baseXProperty().unbind();
         n.setBaseX(value);
      });
   }

   default N baseY(int value) {
      return this.with(n -> {
         n.baseYProperty().unbind();
         n.setBaseY(value);
      });
   }

   default N renderer(ListNode.Renderer<E> value) {
      return this.with(n -> n.setRenderer(value));
   }
}
