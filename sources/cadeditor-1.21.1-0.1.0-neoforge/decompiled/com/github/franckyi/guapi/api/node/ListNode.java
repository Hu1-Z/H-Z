package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;

public interface ListNode<E> extends Node, Parent {
   default boolean isChildrenFocusable() {
      return this.childrenFocusableProperty().getValue();
   }

   BooleanProperty childrenFocusableProperty();

   default void setChildrenFocusable(boolean value) {
      this.childrenFocusableProperty().setValue(value);
   }

   default E getFocusedElement() {
      return this.focusedElementProperty().getValue();
   }

   ObjectProperty<E> focusedElementProperty();

   default void setFocusedElement(E value) {
      this.focusedElementProperty().setValue(value);
   }

   default E getScrollTo() {
      return this.scrollToProperty().getValue();
   }

   ObjectProperty<E> scrollToProperty();

   default void setScrollTo(E value) {
      this.scrollToProperty().setValue(value);
   }

   default int getItemHeight() {
      return this.itemHeightProperty().getValue();
   }

   IntegerProperty itemHeightProperty();

   default void setItemHeight(int value) {
      this.itemHeightProperty().setValue(value);
   }

   default int getFullWidth() {
      return this.fullWidthProperty().getValue();
   }

   IntegerProperty fullWidthProperty();

   default void setFullWidth(int value) {
      this.fullWidthProperty().setValue(value);
   }

   default int getFullHeight() {
      return this.fullHeightProperty().getValue();
   }

   IntegerProperty fullHeightProperty();

   default void setFullHeight(int value) {
      this.fullHeightProperty().setValue(value);
   }

   default int getBaseX() {
      return this.baseXProperty().getValue();
   }

   IntegerProperty baseXProperty();

   default void setBaseX(int value) {
      this.baseXProperty().setValue(value);
   }

   default int getBaseY() {
      return this.baseYProperty().getValue();
   }

   IntegerProperty baseYProperty();

   default void setBaseY(int value) {
      this.baseYProperty().setValue(value);
   }

   default ListNode.Renderer<E> getRenderer() {
      return this.rendererProperty().getValue();
   }

   ObjectProperty<ListNode.Renderer<E>> rendererProperty();

   default void setRenderer(ListNode.Renderer<E> renderer) {
      this.rendererProperty().setValue(renderer);
   }

   interface Renderer<E> {
      Node getView(E var1);
   }
}
