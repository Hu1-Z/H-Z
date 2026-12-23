package com.github.rinorsi.cadeditor.client.screen.view.entry;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class EntityEntryView extends LabeledEntryView {
   private TextField entityField;
   private TexturedButton selectEntityButton;
   private TexturedButton loadVaultButton;
   private TexturedButton openEditorButton;
   private TexturedButton openNbtEditorButton;
   private TexturedButton openSnbtEditorButton;
   private Label entityNameLabel;
   private ItemView entityIconView;

   @Override
   protected Node createLabeledContent() {
      return GuapiHelper.hBox(content -> {
         content.add(this.entityIconView = GuapiHelper.itemView().prefWidth(18).prefHeight(18));
         content.add(this.entityNameLabel = GuapiHelper.label());
         content.add(this.entityField = GuapiHelper.textField().prefHeight(16), 1);
         content.add(this.selectEntityButton = GuapiHelper.texturedButton(ModTextures.SEARCH, 16, 16, false).tooltip(ModTexts.SEARCH));
         content.spacing(4).align(GuapiHelper.CENTER);
      });
   }

   @Override
   public void build() {
      super.build();
      HBox buttons = this.getButtonBox();
      buttons.getChildren().add(this.loadVaultButton = GuapiHelper.texturedButton(ModTextures.PASTE, 16, 16, false).tooltip(ModTexts.LOAD_VAULT));
      buttons.getChildren().add(this.openEditorButton = GuapiHelper.texturedButton(ModTextures.EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_EDITOR));
      buttons.getChildren().add(this.openNbtEditorButton = GuapiHelper.texturedButton(ModTextures.NBT_EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_NBT_EDITOR));
      buttons.getChildren()
         .add(this.openSnbtEditorButton = GuapiHelper.texturedButton(ModTextures.SNBT_EDITOR, 16, 16, false).tooltip(ModTexts.OPEN_SNBT_EDITOR));
   }

   public TextField getEntityField() {
      return this.entityField;
   }

   public TexturedButton getSelectEntityButton() {
      return this.selectEntityButton;
   }

   public TexturedButton getOpenEditorButton() {
      return this.openEditorButton;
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

   public Label getEntityNameLabel() {
      return this.entityNameLabel;
   }

   public ItemView getEntityIconView() {
      return this.entityIconView;
   }
}
