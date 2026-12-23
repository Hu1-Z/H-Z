package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Box;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.guapi.api.node.VBox;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.view.entry.SelectionEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class PotionSelectionEntryView extends SelectionEntryView {
   private VBox root;
   private TexturedButton resetPotionButton;
   private TexturedButton resetColorButton;
   private TexturedButton chooseColorButton;
   private ItemView potionView;
   private TexturedButton removeColorButton;
   private final TexturedButton dummyUpButton = GuapiHelper.texturedButton(null, false);
   private final TexturedButton dummyDownButton = GuapiHelper.texturedButton(null, false);
   private final TexturedButton dummyDeleteButton = GuapiHelper.texturedButton(null, false);

   @Override
   public void build() {
      this.root = GuapiHelper.vBox(
         root -> {
            root.add(GuapiHelper.hBox(potion -> {
               potion.add(this.createContent(), 1);
               potion.add(GuapiHelper.hBox(right -> {
                  right.add(this.createLabeledContent(), 1);
                  right.add(GuapiHelper.hBox(buttons -> {
                     buttons.add(this.resetPotionButton = GuapiHelper.texturedButton(ModTextures.RESET, 16, 16, false).tooltip(ModTexts.RESET));
                     buttons.spacing(2);
                  }));
                  right.spacing(5).align(GuapiHelper.CENTER_RIGHT);
               }), 2);
               potion.fillHeight().spacing(5).align(GuapiHelper.CENTER);
            }), 1);
            root.add(
               GuapiHelper.hBox(
                  color -> {
                     color.add(GuapiHelper.label(ModTexts.POTION_COLOR).padding(GuapiHelper.right(5)).textAlign(GuapiHelper.CENTER_RIGHT), 1);
                     color.add(
                        GuapiHelper.hBox(
                           right -> {
                              right.add(
                                 GuapiHelper.hBox(
                                    content -> {
                                       content.add(
                                          this.chooseColorButton = GuapiHelper.texturedButton(ModTextures.COLOR_CUSTOM, 16, 16, false)
                                             .tooltip(ModTexts.choose(ModTexts.CUSTOM_COLOR))
                                       );
                                       content.add(
                                          this.removeColorButton = GuapiHelper.texturedButton(ModTextures.REMOVE, 16, 16, false)
                                             .tooltip(ModTexts.REMOVE_CUSTOM_COLOR)
                                       );
                                       content.add(this.potionView = GuapiHelper.itemView());
                                       content.spacing(5);
                                    }
                                 ),
                                 1
                              );
                              right.add(GuapiHelper.hBox(buttons -> {
                                 buttons.add(this.resetColorButton = GuapiHelper.texturedButton(ModTextures.RESET, 16, 16, false).tooltip(ModTexts.RESET));
                                 buttons.spacing(2);
                              }));
                              right.spacing(5).align(GuapiHelper.CENTER_RIGHT);
                           }
                        ),
                        2
                     );
                     color.fillHeight().spacing(5).align(GuapiHelper.CENTER);
                  }
               ),
               1
            );
            root.spacing(5).fillWidth();
         }
      );
   }

   @Override
   public void setListButtonsVisible(boolean visible) {
   }

   @Override
   public Box getRoot() {
      return this.root;
   }

   @Override
   public TexturedButton getUpButton() {
      return this.dummyUpButton;
   }

   @Override
   public TexturedButton getDownButton() {
      return this.dummyDownButton;
   }

   @Override
   public TexturedButton getDeleteButton() {
      return this.dummyDeleteButton;
   }

   @Override
   public TexturedButton getResetButton() {
      return this.resetPotionButton;
   }

   public TexturedButton getRemoveColorButton() {
      return this.removeColorButton;
   }

   public TexturedButton getChooseColorButton() {
      return this.chooseColorButton;
   }

   public TexturedButton getResetColorButton() {
      return this.resetColorButton;
   }

   public ItemView getPotionView() {
      return this.potionView;
   }
}
