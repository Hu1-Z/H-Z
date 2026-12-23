package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.common.block.IKeyLockable;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.mehvahdjukaar.supplementaries.integration.platform.TrinketsCompatImpl;
import net.minecraft.world.entity.player.Player;

public class TrinketsCompat {
   public static void init() {
      TrinketsCompatImpl.init();
   }

   static IKeyLockable.KeyStatus getKey(Player var0, String var1) {
      return TrinketsCompatImpl.getKey(var0, var1);
   }

   static SlotReference getQuiver(Player var0) {
      return TrinketsCompatImpl.getQuiver(var0);
   }
}
