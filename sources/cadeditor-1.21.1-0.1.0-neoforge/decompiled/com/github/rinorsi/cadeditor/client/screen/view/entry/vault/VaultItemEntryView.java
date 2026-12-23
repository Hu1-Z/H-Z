package com.github.rinorsi.cadeditor.client.screen.view.entry.vault;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class VaultItemEntryView extends EntryView {
   private ItemView itemView;
   private Label label;
   private TexturedButton giveItemButton;
   private TexturedButton openEditorButton;
   private TexturedButton openNBTEditorButton;
   private TexturedButton openSNBTEditorButton;

   @Override
   protected Node createContent() {
      return GuapiHelper.hBox(content -> {
         content.add(this.itemView = GuapiHelper.itemView().drawDecorations());
         content.add(this.label = GuapiHelper.label(), 1);
         content.add(this.giveItemButton = GuapiHelper.texturedButton(ModTextures.ADD, 16, 16, false).tooltip(ModTexts.give(ModTexts.ITEM)));
         content.add(GuapiHelper.hBox(buttons -> {
            buttons.add(this.openEditorButton = GuapiHelper.texturedButton(ModTextures.EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_EDITOR));
            buttons.add(this.openNBTEditorButton = GuapiHelper.texturedButton(ModTextures.NBT_EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_NBT_EDITOR));
            buttons.add(this.openSNBTEditorButton = GuapiHelper.texturedButton(ModTextures.SNBT_EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_SNBT_EDITOR));
            buttons.spacing(2);
         }));
         content.align(GuapiHelper.CENTER).spacing(5);
      });
   }

   public ItemView getItemView() {
      return this.itemView;
   }

   public Label getLabel() {
      return this.label;
   }

   public TexturedButton getGiveItemButton() {
      return this.giveItemButton;
   }

   public TexturedButton getOpenEditorButton() {
      return this.openEditorButton;
   }

   public TexturedButton getOpenNBTEditorButton() {
      return this.openNBTEditorButton;
   }

   public TexturedButton getOpenSNBTEditorButton() {
      return this.openSNBTEditorButton;
   }
}
