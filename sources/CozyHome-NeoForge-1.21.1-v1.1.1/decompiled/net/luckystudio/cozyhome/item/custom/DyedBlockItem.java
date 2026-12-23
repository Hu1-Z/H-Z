package net.luckystudio.cozyhome.item.custom;

import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Block;

public class DyedBlockItem extends BlockItem {
   public DyedBlockItem(Block block, Properties settings) {
      super(block, settings);
   }

   public Component getName(ItemStack stack) {
      int color = DyedItemColor.getOrDefault(stack, -393218);
      Component colorName = ModColorHandler.getColorName(color);
      return colorName.copy().append(Component.literal(" ")).append(super.getName(stack));
   }
}
