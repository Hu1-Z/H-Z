package net.mehvahdjukaar.supplementaries.common.items;

import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;

public class TrappedPresentItem extends PresentItem {
   private final Item normal = ModRegistry.PRESENTS.get(this.getColor()).get().asItem();

   public TrappedPresentItem(Block block, Properties properties) {
      super(block, properties);
   }

   public Component getName(ItemStack stack) {
      return stack.has(DataComponents.CONTAINER) ? this.normal.getName(stack) : super.getName(stack);
   }
}
