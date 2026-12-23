package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.EnumButton;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.guapi.api.util.Predicates;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.AttributeModifierEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class AttributeModifierEntryView extends EntryView {
   private TextField attributeNameField;
   private TexturedButton attributeListButton;
   private EnumButton<AttributeModifierEntryModel.Slot> slotButton;
   private EnumButton<AttributeModifierEntryModel.Operation> operationButton;
   private TextField amountField;
   private Label attributePreviewLabel;

   @Override
   public void build() {
      super.build();
      this.operationButton.valueProperty().addListener(this::updateOperationTooltip);
      this.updateOperationTooltip();
   }

   private void updateOperationTooltip() {
      this.operationButton.getTooltip().setAll(this.operationButton.getValue().getTooltip());
   }

   @Override
   protected Node createContent() {
      return GuapiHelper.vBox(
         content -> {
            content.add(GuapiHelper.hBox(top -> {
               top.add(this.attributeNameField = GuapiHelper.textField().prefHeight(16).placeholder(ModTexts.ATTRIBUTE_NAME), 1);
               top.add(this.attributeListButton = GuapiHelper.texturedButton(ModTextures.SEARCH, 16, 16, false).tooltip(ModTexts.choose(ModTexts.ATTRIBUTE)));
               top.add(this.attributePreviewLabel = GuapiHelper.label().prefHeight(16).visible(false));
               top.align(GuapiHelper.CENTER).spacing(2);
            }));
            content.add(
               GuapiHelper.hBox(
                  bottom -> {
                     bottom.add(
                        this.slotButton = GuapiHelper.enumButton(AttributeModifierEntryModel.Slot.values())
                           .textFactory(AttributeModifierEntryModel.Slot::getText)
                           .tooltip(ModTexts.SLOT)
                     );
                     bottom.add(
                        this.operationButton = GuapiHelper.enumButton(AttributeModifierEntryModel.Operation.values())
                           .textFactory(AttributeModifierEntryModel.Operation::getText)
                     );
                     bottom.add(this.amountField = GuapiHelper.textField().validator(Predicates.IS_DOUBLE).tooltip(ModTexts.AMOUNT).prefHeight(16), 1);
                     bottom.align(GuapiHelper.CENTER).spacing(2);
                  }
               )
            );
            content.spacing(2).align(GuapiHelper.CENTER).fillWidth();
         }
      );
   }

   public TextField getAttributeNameField() {
      return this.attributeNameField;
   }

   public TexturedButton getAttributeListButton() {
      return this.attributeListButton;
   }

   public EnumButton<AttributeModifierEntryModel.Slot> getSlotButton() {
      return this.slotButton;
   }

   public EnumButton<AttributeModifierEntryModel.Operation> getOperationButton() {
      return this.operationButton;
   }

   public TextField getAmountField() {
      return this.amountField;
   }

   public Label getAttributePreviewLabel() {
      return this.attributePreviewLabel;
   }
}
