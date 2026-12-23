package com.github.rinorsi.cadeditor.client.screen.view.entry.entity;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.ChatFormatting;

public class EntityEquipmentEntryView extends EntryView {
   private Label slotLabel;
   private ItemView itemView;
   private Label itemNameLabel;
   private TextField dropChanceField;
   private TexturedButton chooseItemButton;
   private TexturedButton loadVaultButton;
   private TexturedButton clearButton;
   private TexturedButton openEditorButton;
   private TexturedButton openNbtEditorButton;
   private TexturedButton openSnbtEditorButton;

   @Override
   protected Node createContent() {
      return GuapiHelper.hBox(content -> {
         content.add(this.slotLabel = GuapiHelper.label().prefWidth(70));
         content.add(GuapiHelper.hBox(itemBox -> {
            itemBox.add(this.itemView = GuapiHelper.itemView().drawDecorations());
            itemBox.add(this.itemNameLabel = GuapiHelper.label().prefWidth(140));
            itemBox.spacing(6).align(GuapiHelper.CENTER_LEFT);
         }), 1);
         content.add(GuapiHelper.hBox(chanceBox -> {
            chanceBox.add(GuapiHelper.label(ModTexts.DROP_CHANCE.copy().withStyle(ChatFormatting.GRAY)));
            chanceBox.add(this.dropChanceField = GuapiHelper.textField().prefWidth(60));
            chanceBox.spacing(4).align(GuapiHelper.CENTER_LEFT);
         }));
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

   public TextField getDropChanceField() {
      return this.dropChanceField;
   }

   public TexturedButton getClearButton() {
      return this.clearButton;
   }

   public TexturedButton getOpenEditorButton() {
      return this.openEditorButton;
   }

   public TexturedButton getChooseItemButton() {
      return this.chooseItemButton;
   }

   public TexturedButton getLoadVaultButton() {
      return this.loadVaultButton;
   }

   public TexturedButton getOpenNbtEditorButton() {
      return this.openNbtEditorButton;
   }

   public TexturedButton getOpenSnbtEditorButton() {
      return this.openSnbtEditorButton;
   }
}
