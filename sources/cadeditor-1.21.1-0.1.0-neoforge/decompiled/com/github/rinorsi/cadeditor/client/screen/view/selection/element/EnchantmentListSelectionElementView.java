package com.github.rinorsi.cadeditor.client.screen.view.selection.element;

import com.github.franckyi.guapi.api.node.CheckBox;

public class EnchantmentListSelectionElementView extends ItemListSelectionElementView {
   @Override
   public void build() {
      super.build();
      this.enableSelection();
      this.getRoot().setSpacing(5);
   }

   public CheckBox getCheckBox() {
      return this.getSelectionCheckBox();
   }

   @Override
   public void enableSelection() {
      super.enableSelection();
      this.getRoot().setSpacing(5);
   }
}
