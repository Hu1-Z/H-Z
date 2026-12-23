package com.github.rinorsi.cadeditor.client.screen.view.selection.element;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.ItemView;

public class ItemListSelectionElementView extends ListSelectionElementView {
   private ItemView itemView;

   @Override
   public void build() {
      super.build();
      this.getRoot().getChildren().add(0, this.itemView = GuapiHelper.itemView());
   }

   public ItemView getItemView() {
      return this.itemView;
   }
}
