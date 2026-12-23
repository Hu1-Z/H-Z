package net.mehvahdjukaar.supplementaries.common.utils;

import net.mehvahdjukaar.supplementaries.common.utils.platform.FlowerPotUtilsImpl;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;

public class FlowerPotUtils {
   public static void setup() {
      registerFlowerPots();
   }

   public static Block getEmptyPot(FlowerPotBlock var0) {
      return FlowerPotUtilsImpl.getEmptyPot(var0);
   }

   public static Block getFullPot(FlowerPotBlock var0, Block var1) {
      return FlowerPotUtilsImpl.getFullPot(var0, var1);
   }

   public static boolean isEmptyPot(Block var0) {
      return FlowerPotUtilsImpl.isEmptyPot(var0);
   }

   public static void registerFlowerPots() {
      FlowerPotUtilsImpl.registerFlowerPots();
   }
}
