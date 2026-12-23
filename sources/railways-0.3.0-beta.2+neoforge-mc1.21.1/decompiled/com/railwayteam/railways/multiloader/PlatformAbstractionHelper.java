package com.railwayteam.railways.multiloader;

import com.mojang.brigadier.arguments.ArgumentType;
import com.railwayteam.railways.multiloader.neoforge.PlatformAbstractionHelperImpl;
import net.minecraft.world.item.Item;

public class PlatformAbstractionHelper {
   public static int getBurnTime(Item item) {
      return PlatformAbstractionHelperImpl.getBurnTime(item);
   }

   public static <T extends Enum<T>> ArgumentType<T> enumArgument(Class<T> enumClass) {
      return PlatformAbstractionHelperImpl.enumArgument(enumClass);
   }
}
