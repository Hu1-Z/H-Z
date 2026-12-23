package net.geforcemods.securitycraft.items;

import net.geforcemods.securitycraft.SecurityCraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;

public class LensItem extends Item {
   public static final ResourceLocation COLOR_PROPERTY = SecurityCraft.resLoc("colored");

   public LensItem(Properties properties) {
      super(properties);
   }

   public String getDescriptionId(ItemStack stack) {
      return stack.has(DataComponents.DYED_COLOR) ? "item.securitycraft.colored_lens" : super.getDescriptionId(stack);
   }
}
