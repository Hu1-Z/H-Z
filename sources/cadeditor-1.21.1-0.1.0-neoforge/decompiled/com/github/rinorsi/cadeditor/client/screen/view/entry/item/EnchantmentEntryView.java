package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.guapi.api.node.builder.HBoxBuilder;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.view.entry.SelectionEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class EnchantmentEntryView extends SelectionEntryView {
   private TextField levelField;
   private TexturedButton plusButton;
   private TexturedButton minusButton;
   private ItemView previewItemView;
   private Label previewLabel;
   private HBox previewBox;

   @Override
   public void build() {
      super.build();
      this.getTextField().setPlaceholder(ModTexts.ENCHANTMENT);
      this.previewBox = GuapiHelper.hBox(preview -> {
         preview.add(this.previewItemView = GuapiHelper.itemView().prefSize(16, 16));
         preview.add(this.previewLabel = GuapiHelper.label().prefHeight(16));
         preview.align(GuapiHelper.CENTER_LEFT).spacing(4);
      });
      this.setPreview(this.previewBox);
      this.setPreviewVisible(false);
   }

   @Override
   protected Node createLabeledContent() {
      HBoxBuilder box = (HBoxBuilder)super.createLabeledContent();
      box.add(this.levelField = GuapiHelper.textField().prefSize(30, 16).tooltip(ModTexts.LEVEL));
      box.add(
         GuapiHelper.vBox(
            2,
            this.plusButton = GuapiHelper.texturedButton(ModTextures.LEVEL_ADD, 11, 7, false).tooltip(ModTexts.LEVEL_ADD),
            this.minusButton = GuapiHelper.texturedButton(ModTextures.LEVEL_REMOVE, 11, 7, false).tooltip(ModTexts.LEVEL_REMOVE)
         )
      );
      return box;
   }

   public TextField getLevelField() {
      return this.levelField;
   }

   public TexturedButton getPlusButton() {
      return this.plusButton;
   }

   public TexturedButton getMinusButton() {
      return this.minusButton;
   }

   public ItemView getPreviewItemView() {
      return this.previewItemView;
   }

   public Label getPreviewLabel() {
      return this.previewLabel;
   }

   public HBox getPreviewBox() {
      return this.previewBox;
   }
}
