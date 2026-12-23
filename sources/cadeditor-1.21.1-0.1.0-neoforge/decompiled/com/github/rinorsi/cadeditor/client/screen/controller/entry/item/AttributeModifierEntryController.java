package com.github.rinorsi.cadeditor.client.screen.controller.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.screen.controller.entry.EntryController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.AttributeModifierEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.item.AttributeModifierEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;

public class AttributeModifierEntryController extends EntryController<AttributeModifierEntryModel, AttributeModifierEntryView> {
   public AttributeModifierEntryController(AttributeModifierEntryModel model, AttributeModifierEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getAmountField().textProperty().addListener(value -> {
         if (this.view.getAmountField().isValid()) {
            this.model.setAmount(Double.parseDouble(value));
         }
      });
      this.model.amountProperty().addListener(value -> this.view.getAmountField().setText(Double.toString(value)));
      this.view.getAttributeNameField().textProperty().bindBidirectional(this.model.attributeNameProperty());
      this.view.getSlotButton().valueProperty().bindBidirectional(this.model.slotProperty());
      this.view.getOperationButton().valueProperty().bindBidirectional(this.model.operationProperty());
      this.view.getAmountField().setText(Double.toString(this.model.getAmount()));
      this.view.getAmountField().validProperty().addListener(this.model::setValid);
      this.view.getAttributeNameField().getSuggestions().setAll(ClientCache.getAttributeSuggestions());
      this.view.getAttributeListButton().onAction(this::openAttributeList);
      this.model.attributeNameProperty().addListener(this::updateAttributePreview);
      this.updateAttributePreview(this.model.getAttributeName());
   }

   private void openAttributeList() {
      ModScreenHandler.openListSelectionScreen(
         ModTexts.ATTRIBUTE,
         this.model.getAttributeName().contains(":") ? this.model.getAttributeName() : "minecraft:" + this.model.getAttributeName(),
         ClientCache.getAttributeSelectionItems(),
         this.model::setAttributeName
      );
   }

   private void updateAttributePreview(String value) {
      ResourceLocation id = ClientUtil.parseResourceLocation(value);
      if (id == null) {
         this.view.getAttributePreviewLabel().setVisible(false);
      } else {
         ClientCache.findAttributeSelectionItem(id).ifPresentOrElse(item -> {
            this.view.getAttributePreviewLabel().setLabel(GuapiHelper.translated(item.getName()).withStyle(ChatFormatting.GRAY));
            this.view.getAttributePreviewLabel().setVisible(true);
         }, () -> this.view.getAttributePreviewLabel().setVisible(false));
      }
   }
}
