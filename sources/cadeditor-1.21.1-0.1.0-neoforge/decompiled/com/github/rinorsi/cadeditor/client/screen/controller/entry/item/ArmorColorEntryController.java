package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.LabeledEntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.ArmorColorEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ColorSelectionScreenModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.ArmorColorEntryView;
import com.github.rinorsi.cadeditor.common.ColoredItemHelper;

public class ArmorColorEntryController extends LabeledEntryController<ArmorColorEntryModel, ArmorColorEntryView> {
   public ArmorColorEntryController(ArmorColorEntryModel model, ArmorColorEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view
         .getChooseColorButton()
         .onAction(
            () -> ModScreenHandler.openColorSelectionScreen(
               ColorSelectionScreenModel.Target.LEATHER_ARMOR, this.model.getValue(), hex -> this.model.setValue(Color.fromHex(hex))
            )
         );
      this.view.getRemoveColorButton().onAction(() -> this.model.setValue(Integer.MIN_VALUE));
      this.model.valueProperty().addListener(this::updateColor);
      this.updateColor();
   }

   private void updateColor() {
      this.view.getItemViews().forEach(itemView -> this.updateItemColor(itemView, this.model.getValue()));
   }

   private void updateItemColor(ItemView itemView, int color) {
      itemView.setItem(ColoredItemHelper.createColoredArmorItem(itemView.getItem(), color));
   }
}
