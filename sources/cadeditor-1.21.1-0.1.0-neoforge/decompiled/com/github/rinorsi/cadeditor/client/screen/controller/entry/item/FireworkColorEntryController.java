package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.franckyi.guapi.api.Color;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.LabeledEntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.FireworkColorEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ColorSelectionScreenModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.FireworkColorEntryView;
import com.github.rinorsi.cadeditor.common.ColoredItemHelper;
import net.minecraft.network.chat.Component;

public class FireworkColorEntryController extends LabeledEntryController<FireworkColorEntryModel, FireworkColorEntryView> {
   public FireworkColorEntryController(FireworkColorEntryModel model, FireworkColorEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view
         .getChooseColorButton()
         .onAction(
            () -> ModScreenHandler.openColorSelectionScreen(
               ColorSelectionScreenModel.Target.TEXT, this.model.getValue(), hex -> this.model.setValue(Color.fromHex(hex))
            )
         );
      this.view.getRemoveColorButton().onAction(this.model::remove);
      this.model.valueProperty().addListener(this::updateColorPreview);
      this.updateColorPreview();
   }

   private void updateColorPreview() {
      int color = this.model.getValue();
      this.view.getPreviewItem().setItem(ColoredItemHelper.createFireworkStarItem(color));
      Component label = this.model.hasCustomColor() ? Component.literal(String.format("#%06X", color & 16777215)) : Component.literal("-");
      this.view.getHexLabel().setLabel(label);
   }
}
