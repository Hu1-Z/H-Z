package dev.fieldmed;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class BackRiflePolicy {
   private BackRiflePolicy() {
   }

   public static boolean showSlot(int var0, int var1, boolean var2, boolean var3) {
      return var2 && var3 && var0 >= 0 && var0 < 9 && var1 >= 0 && var1 < 2 && var1 != var0;
   }

   public static boolean show(int var0, boolean var1, boolean var2) {
      return showSlot(var0, 0, var1, var2) || showSlot(var0, 1, var1, var2);
   }

   public static BackRifleSync.State snapshot(Player var0, boolean var1) {
      boolean var2 = !var0.isSpectator();
      return new BackRifleSync.State(var0.getUUID().toString(), var2, visible(var0, 0, var2, var1), visible(var0, 1, var2, var1));
   }

   private static ItemStack visible(Player var0, int var1, boolean var2, boolean var3) {
      if (!showSlot(var0.getInventory().selected, var1, var2, var0.isAlive())) {
         return ItemStack.EMPTY;
      } else {
         ItemStack var4 = var0.getInventory().getItem(var1);
         return Pockets.gun(var4) ? (var3 ? var4.copy() : var4) : ItemStack.EMPTY;
      }
   }
}
