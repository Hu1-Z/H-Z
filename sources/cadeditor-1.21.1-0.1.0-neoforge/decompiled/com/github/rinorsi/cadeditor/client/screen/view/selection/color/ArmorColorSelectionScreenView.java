package com.github.rinorsi.cadeditor.client.screen.view.selection.color;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Node;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ArmorColorSelectionScreenView extends ColorSelectionScreenView {
   private List<ItemView> exampleItems;

   @Override
   protected Node createExample() {
      this.exampleItems = Arrays.asList(
         GuapiHelper.itemView(new ItemStack(Items.LEATHER_HELMET)),
         GuapiHelper.itemView(new ItemStack(Items.LEATHER_CHESTPLATE)),
         GuapiHelper.itemView(new ItemStack(Items.LEATHER_LEGGINGS)),
         GuapiHelper.itemView(new ItemStack(Items.LEATHER_BOOTS)),
         GuapiHelper.itemView(new ItemStack(Items.LEATHER_HORSE_ARMOR))
      );
      return GuapiHelper.hBox(this.exampleItems).spacing(5);
   }

   public List<ItemView> getExampleItems() {
      return this.exampleItems;
   }
}
