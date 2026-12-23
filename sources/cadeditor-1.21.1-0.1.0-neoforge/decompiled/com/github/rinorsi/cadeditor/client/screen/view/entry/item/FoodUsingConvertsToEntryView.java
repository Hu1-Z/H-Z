package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.view.entry.SelectionEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class FoodUsingConvertsToEntryView extends SelectionEntryView {
   private ItemView itemPreview;
   private TexturedButton loadVaultButton;
   private TexturedButton openEditorButton;
   private TexturedButton openSnbtEditorButton;

   @Override
   public void build() {
      super.build();
      this.itemPreview = GuapiHelper.itemView().drawDecorations();
      this.setPreview(this.itemPreview);
      this.setPreviewVisible(false);
      HBox selectionBox = this.getSelectionBox();
      int searchIndex = selectionBox.getChildren().indexOf(this.getSelectionScreenButton());
      int insertIndex = searchIndex + 1;
      selectionBox.getChildren()
         .add(insertIndex++, this.loadVaultButton = GuapiHelper.texturedButton(ModTextures.PASTE, 16, 16, false).tooltip(ModTexts.LOAD_VAULT));
      selectionBox.getChildren()
         .add(insertIndex++, this.openEditorButton = GuapiHelper.texturedButton(ModTextures.EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_EDITOR));
      selectionBox.getChildren()
         .add(insertIndex, this.openSnbtEditorButton = GuapiHelper.texturedButton(ModTextures.SNBT_EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_SNBT_EDITOR));
   }

   public ItemView getItemPreview() {
      return this.itemPreview;
   }

   public TexturedButton getLoadVaultButton() {
      return this.loadVaultButton;
   }

   public TexturedButton getOpenEditorButton() {
      return this.openEditorButton;
   }

   public TexturedButton getOpenSnbtEditorButton() {
      return this.openSnbtEditorButton;
   }
}
