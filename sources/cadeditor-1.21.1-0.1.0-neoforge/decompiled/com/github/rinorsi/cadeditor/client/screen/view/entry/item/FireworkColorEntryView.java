package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.view.entry.LabeledEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class FireworkColorEntryView extends LabeledEntryView {
   private TexturedButton chooseColorButton;
   private TexturedButton removeColorButton;
   private ItemView previewItem;
   private Label hexLabel;

   @Override
   protected Node createLabeledContent() {
      return GuapiHelper.hBox(root -> {
         this.chooseColorButton = GuapiHelper.texturedButton(ModTextures.COLOR_CUSTOM, 16, 16, false).tooltip(ModTexts.choose(ModTexts.CUSTOM_COLOR));
         this.removeColorButton = GuapiHelper.texturedButton(ModTextures.REMOVE, 16, 16, false).tooltip(ModTexts.REMOVE);
         this.previewItem = GuapiHelper.itemView(new ItemStack(Items.FIREWORK_STAR));
         this.hexLabel = GuapiHelper.label("");
         root.add(this.chooseColorButton);
         root.add(this.removeColorButton);
         root.add(this.previewItem);
         root.add(this.hexLabel, 1);
         root.spacing(5);
      });
   }

   public TexturedButton getChooseColorButton() {
      return this.chooseColorButton;
   }

   public TexturedButton getRemoveColorButton() {
      return this.removeColorButton;
   }

   public ItemView getPreviewItem() {
      return this.previewItem;
   }

   public Label getHexLabel() {
      return this.hexLabel;
   }
}
