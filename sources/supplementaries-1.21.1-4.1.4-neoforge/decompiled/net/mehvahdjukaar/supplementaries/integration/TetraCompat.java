package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.integration.platform.TetraCompatImpl;
import net.minecraft.world.item.Item;

public class TetraCompat {
   public static boolean isTetraSword(Item var0) {
      return TetraCompatImpl.isTetraSword(var0);
   }

   public static boolean isTetraTool(Item var0) {
      return TetraCompatImpl.isTetraTool(var0);
   }
}
