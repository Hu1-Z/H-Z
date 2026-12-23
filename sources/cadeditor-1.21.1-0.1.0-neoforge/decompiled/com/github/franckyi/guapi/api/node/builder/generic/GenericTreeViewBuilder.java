package com.github.franckyi.guapi.api.node.builder.generic;

import com.github.franckyi.guapi.api.node.TreeView;

public interface GenericTreeViewBuilder<E extends TreeView.TreeItem<E>, N extends TreeView<E>> extends TreeView<E>, GenericListNodeBuilder<E, N> {
   default N root(E value) {
      return this.with(n -> n.setRoot(value));
   }

   default N showRoot(boolean value) {
      return this.with(n -> n.setShowRoot(value));
   }

   default N showRoot() {
      return this.showRoot(true);
   }

   default N childrenIncrement(int value) {
      return this.with(n -> n.setChildrenIncrement(value));
   }
}
