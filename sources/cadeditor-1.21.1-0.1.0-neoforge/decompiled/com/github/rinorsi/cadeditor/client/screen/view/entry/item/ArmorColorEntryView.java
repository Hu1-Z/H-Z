package com.github.rinorsi.cadeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.screen.view.entry.LabeledEntryView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ArmorColorEntryView extends LabeledEntryView {
   private TexturedButton chooseColorButton;
   private TexturedButton removeColorButton;
   private List<ItemView> itemViews;

   @Override
   protected Node createLabeledContent() {
      this.itemViews = Arrays.asList(
         GuapiHelper.itemView(new ItemStack(Items.LEATHER_HELMET)),
         GuapiHelper.itemView(new ItemStack(Items.LEATHER_CHESTPLATE)),
         GuapiHelper.itemView(new ItemStack(Items.LEATHER_LEGGINGS)),
         GuapiHelper.itemView(new ItemStack(Items.LEATHER_BOOTS)),
         GuapiHelper.itemView(new ItemStack(Items.LEATHER_HORSE_ARMOR))
      );
      return GuapiHelper.hBox(root -> {
         root.add(this.chooseColorButton = GuapiHelper.texturedButton(ModTextures.COLOR_CUSTOM, 16, 16, false).tooltip(ModTexts.choose(ModTexts.CUSTOM_COLOR)));
         root.add(this.removeColorButton = GuapiHelper.texturedButton(ModTextures.REMOVE, 16, 16, false).tooltip(ModTexts.REMOVE_CUSTOM_COLOR));
         root.getChildren().addAll(this.itemViews);
         root.spacing(5);
      });
   }

   public TexturedButton getChooseColorButton() {
      return this.chooseColorButton;
   }

   public TexturedButton getRemoveColorButton() {
      return this.removeColorButton;
   }

   public List<ItemView> getItemViews() {
      return this.itemViews;
   }
}
