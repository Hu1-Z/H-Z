package com.github.rinorsi.cadeditor.client.screen.view.entry;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.mvc.View;
import com.github.franckyi.guapi.api.node.Box;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.common.ModTexts;

public abstract class EntryView implements View {
   private HBox root;
   private HBox right;
   private HBox buttonBox;
   private HBox listButtons;
   private TexturedButton upButton;
   private TexturedButton downButton;
   private TexturedButton deleteButton;
   private TexturedButton resetButton;

   @Override
   public void build() {
      this.listButtons = GuapiHelper.hBox(listButtons -> {
         listButtons.add(this.upButton = GuapiHelper.texturedButton(ModTextures.MOVE_UP, 16, 16, false).tooltip(ModTexts.MOVE_UP));
         listButtons.add(this.downButton = GuapiHelper.texturedButton(ModTextures.MOVE_DOWN, 16, 16, false).tooltip(ModTexts.MOVE_DOWN));
         listButtons.add(this.deleteButton = GuapiHelper.texturedButton(ModTextures.REMOVE, 16, 16, false).tooltip(ModTexts.REMOVE));
         listButtons.spacing(2);
      });
      this.root = GuapiHelper.hBox(root -> {
         root.add(this.createContent(), 1);
         root.add(this.right = GuapiHelper.hBox(right -> {
            right.add(this.buttonBox = GuapiHelper.hBox(buttons -> {
               buttons.add(this.resetButton = GuapiHelper.texturedButton(ModTextures.RESET, 16, 16, false).tooltip(ModTexts.RESET));
               buttons.spacing(2);
            }));
            right.spacing(5).align(GuapiHelper.CENTER_RIGHT);
         }));
         root.spacing(5).align(GuapiHelper.CENTER);
      });
   }

   protected abstract Node createContent();

   public void setListButtonsVisible(boolean visible) {
      if (visible && this.buttonBox.getChildren().size() <= 1) {
         this.buttonBox.getChildren().add(0, this.listButtons);
      } else if (!visible && this.buttonBox.getChildren().size() > 1) {
         this.buttonBox.getChildren().remove(0);
      }
   }

   protected HBox getRight() {
      return this.right;
   }

   public Box getRoot() {
      return this.root;
   }

   public HBox getButtonBox() {
      return this.buttonBox;
   }

   public TexturedButton getUpButton() {
      return this.upButton;
   }

   public TexturedButton getDownButton() {
      return this.downButton;
   }

   public TexturedButton getDeleteButton() {
      return this.deleteButton;
   }

   public TexturedButton getResetButton() {
      return this.resetButton;
   }

   public void disableDeleteButton() {
      if (this.listButtons != null && this.deleteButton != null) {
         this.listButtons.getChildren().remove(this.deleteButton);
      }
   }
}
