package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableList;
import java.util.stream.Stream;

public interface TreeView<E extends TreeView.TreeItem<E>> extends ListNode<E> {
   default E getRoot() {
      return this.rootItemProperty().getValue();
   }

   ObjectProperty<E> rootItemProperty();

   default void setRoot(E value) {
      this.rootItemProperty().setValue(value);
   }

   default boolean isShowRoot() {
      return this.showRootProperty().getValue();
   }

   BooleanProperty showRootProperty();

   default void setShowRoot(boolean value) {
      this.showRootProperty().setValue(value);
   }

   default int getChildrenIncrement() {
      return this.childrenIncrementProperty().getValue();
   }

   IntegerProperty childrenIncrementProperty();

   default void setChildrenIncrement(int value) {
      this.childrenIncrementProperty().setValue(value);
   }

   interface TreeItem<E extends TreeView.TreeItem<E>> {
      ObservableList<E> getChildren();

      default boolean isExpanded() {
         return this.expandedProperty().getValue();
      }

      BooleanProperty expandedProperty();

      default void setExpanded(boolean value) {
         this.expandedProperty().setValue(value);
      }

      default E getParent() {
         return this.parentProperty().getValue();
      }

      ObjectProperty<E> parentProperty();

      default void setParent(E value) {
         this.parentProperty().setValue(value);
      }

      default boolean isChildrenChanged() {
         return this.childrenChangedProperty().getValue();
      }

      BooleanProperty childrenChangedProperty();

      default void setChildrenChanged(boolean value) {
         this.childrenChangedProperty().setValue(value);
      }

      default Stream<TreeView.TreeItem<E>> flattened() {
         return Stream.concat(Stream.of(this), this.getChildren().stream().flatMap(TreeView.TreeItem::flattened));
      }

      default E getRoot() {
         return (E)(this.getParent() == null ? this : this.getParent().getRoot());
      }
   }
}
