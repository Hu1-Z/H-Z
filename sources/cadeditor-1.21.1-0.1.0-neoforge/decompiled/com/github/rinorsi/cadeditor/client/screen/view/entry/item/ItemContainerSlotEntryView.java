package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class ItemContainerSlotEntryView extends EntryView {
   private Label slotLabel;
   private ItemView itemView;
   private Label itemNameLabel;
   private TexturedButton chooseItemButton;
   private TexturedButton openEditorButton;
   private TexturedButton openSnbtEditorButton;
   private TexturedButton clearButton;
   private TexturedButton loadVaultButton;

   @Override
   protected Node createContent() {
      return GuapiHelper.hBox(content -> {
         content.add(this.slotLabel = GuapiHelper.label().prefWidth(50));
         content.add(GuapiHelper.hBox(itemBox -> {
            itemBox.add(this.itemView = GuapiHelper.itemView().drawDecorations());
            itemBox.add(this.itemNameLabel = GuapiHelper.label().prefWidth(160));
            itemBox.spacing(6).align(GuapiHelper.CENTER_LEFT);
         }), 1);
         content.spacing(8).align(GuapiHelper.CENTER_LEFT);
      });
   }

   @Override
   public void build() {
      super.build();
      HBox buttonBox = this.getButtonBox();
      buttonBox.getChildren().add(this.chooseItemButton = GuapiHelper.texturedButton(ModTextures.SEARCH, 16, 16, false).tooltip(ModTexts.CHOOSE_ITEM));
      buttonBox.getChildren().add(this.loadVaultButton = GuapiHelper.texturedButton(ModTextures.PASTE, 16, 16, false).tooltip(ModTexts.LOAD_VAULT));
      buttonBox.getChildren().add(this.openEditorButton = GuapiHelper.texturedButton(ModTextures.EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_EDITOR));
      buttonBox.getChildren()
         .add(this.openSnbtEditorButton = GuapiHelper.texturedButton(ModTextures.SNBT_EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_SNBT_EDITOR));
      buttonBox.getChildren().add(this.clearButton = GuapiHelper.texturedButton(ModTextures.REMOVE, 16, 16, false).tooltip(ModTexts.REMOVE));
   }

   public Label getSlotLabel() {
      return this.slotLabel;
   }

   public ItemView getItemView() {
      return this.itemView;
   }

   public Label getItemNameLabel() {
      return this.itemNameLabel;
   }

   public TexturedButton getChooseItemButton() {
      return this.chooseItemButton;
   }

   public TexturedButton getOpenEditorButton() {
      return this.openEditorButton;
   }

   public TexturedButton getOpenSnbtEditorButton() {
      return this.openSnbtEditorButton;
   }

   public TexturedButton getClearButton() {
      return this.clearButton;
   }

   public TexturedButton getLoadVaultButton() {
      return this.loadVaultButton;
   }
}
