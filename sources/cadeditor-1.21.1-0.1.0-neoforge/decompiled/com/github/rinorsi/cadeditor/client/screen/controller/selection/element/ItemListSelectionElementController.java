package com.github.rinorsi.cadeditor.client.screen.controller.selection.element;

import com.github.rinorsi.cadeditor.client.screen.model.selection.element.EnchantmentListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ItemListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.selection.element.ItemListSelectionElementView;

public class ItemListSelectionElementController<M extends ItemListSelectionElementModel, V extends ItemListSelectionElementView>
   extends ListSelectionElementController<M, V> {
   public ItemListSelectionElementController(M model, V view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getItemView().setItem(this.model.getItem());
      if (this.model instanceof EnchantmentListSelectionElementModel) {
         this.view.getItemView().setDrawTooltip(false);
      }
   }
}
