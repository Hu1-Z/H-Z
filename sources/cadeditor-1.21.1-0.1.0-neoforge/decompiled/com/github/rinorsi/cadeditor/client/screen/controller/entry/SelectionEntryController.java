package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.model.entry.SelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.SelectionEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.resources.ResourceLocation;

public class SelectionEntryController<M extends SelectionEntryModel, V extends SelectionEntryView> extends StringEntryController<M, V> {
   public SelectionEntryController(M model, V view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getTextField().setPlaceholder(this.model.getSelectionScreenTitle());
      this.view.getTextField().getSuggestions().setAll(this.model.getSuggestions());
      this.view.getSelectionScreenButton().getTooltip().add(ModTexts.choose(this.model.getSelectionScreenTitle()));
      this.view.getSelectionScreenButton().onAction(this::openSelectionScreen);
      if (this.model.getLabel() == null) {
         this.view.getRoot().getChildren().remove(this.view.getLabel());
      }
   }

   protected void openSelectionScreen() {
      ModScreenHandler.openListSelectionScreen(
         this.model.getSelectionScreenTitle(),
         this.model.getValue().contains(":") ? this.model.getValue() : "minecraft:" + this.model.getValue(),
         this.model.getSelectionItems(),
         this.model::setValue
      );
   }

   protected ResourceLocation parseResourceLocation(String value) {
      return ClientUtil.parseResourceLocation(value);
   }
}
