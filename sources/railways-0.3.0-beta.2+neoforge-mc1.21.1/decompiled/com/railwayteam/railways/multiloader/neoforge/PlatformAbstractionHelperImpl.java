package com.railwayteam.railways.multiloader.neoforge;

import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.neoforged.neoforge.server.command.EnumArgument;

public class PlatformAbstractionHelperImpl {
   public static int getBurnTime(Item item) {
      ItemStack stack = item.getDefaultInstance();
      int burn = item.getBurnTime(stack, null);
      return burn >= 0 ? burn : AbstractFurnaceBlockEntity.getFuel().getOrDefault(item, 0);
   }

   public static <T extends Enum<T>> ArgumentType<T> enumArgument(Class<T> enumClass) {
      return EnumArgument.enumArgument(enumClass);
   }
}
