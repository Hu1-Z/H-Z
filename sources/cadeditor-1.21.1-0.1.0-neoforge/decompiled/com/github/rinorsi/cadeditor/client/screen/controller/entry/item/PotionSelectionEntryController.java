package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.franckyi.guapi.api.Color;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.SelectionEntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.PotionSelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ColorSelectionScreenModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.PotionSelectionEntryView;
import com.github.rinorsi.cadeditor.common.ColoredItemHelper;
import net.minecraft.resources.ResourceLocation;

public class PotionSelectionEntryController extends SelectionEntryController<PotionSelectionEntryModel, PotionSelectionEntryView> {
   public PotionSelectionEntryController(PotionSelectionEntryModel model, PotionSelectionEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view
         .getChooseColorButton()
         .onAction(
            () -> ModScreenHandler.openColorSelectionScreen(ColorSelectionScreenModel.Target.POTION, this.model.getCustomColor(), this::updatePotionColor)
         );
      this.view.getRemoveColorButton().onAction(() -> this.model.setCustomColor(Integer.MIN_VALUE));
      this.view.getResetColorButton().onAction(this.model::resetCustomColor);
      this.model.customColorProperty().addListener(this::updatePotionItem);
      this.model.valueProperty().addListener(this::updatePotionItem);
      this.updatePotionItem();
   }

   private void updatePotionItem() {
      this.view
         .getPotionView()
         .setItem(ColoredItemHelper.createColoredPotionItem(ResourceLocation.tryParse(this.model.getValue()), this.model.getCustomColor()));
   }

   private void updatePotionColor(String value) {
      this.model.setCustomColor(Color.fromHex(value));
   }
}
