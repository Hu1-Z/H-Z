package com.github.rinorsi.cadeditor.client.screen.controller.selection.color;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ColorSelectionScreenModel;
import com.github.rinorsi.cadeditor.client.screen.view.selection.color.ArmorColorSelectionScreenView;
import com.github.rinorsi.cadeditor.common.ColoredItemHelper;

public class ArmorColorSelectionScreenController extends ColorSelectionScreenController<ArmorColorSelectionScreenView> {
   public ArmorColorSelectionScreenController(ColorSelectionScreenModel model, ArmorColorSelectionScreenView view) {
      super(model, view);
   }

   @Override
   protected void updateExample() {
      super.updateExample();
      this.view
         .getExampleItems()
         .forEach(
            itemView -> this.updateItemColor(
               itemView, Color.fromRGB((int)this.model.getRedValue(), (int)this.model.getGreenValue(), (int)this.model.getBlueValue())
            )
         );
   }

   private void updateItemColor(ItemView itemView, int color) {
      itemView.setItem(ColoredItemHelper.createColoredArmorItem(itemView.getItem(), color));
   }
}
