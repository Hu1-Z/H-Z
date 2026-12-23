package net.geforcemods.securitycraft.misc;

import net.geforcemods.securitycraft.api.IOwnable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.entity.player.Player;

public enum TintMode {
   ALL("all"),
   NONE("none") {
      @Override
      public boolean shouldTint(Player player, IOwnable ownable) {
         return false;
      }
   },
   OWNED("owned") {
      @Override
      public boolean shouldTint(Player player, IOwnable ownable) {
         return ownable.isOwnedBy(player);
      }
   },
   UNOWNED("unowned") {
      @Override
      public boolean shouldTint(Player player, IOwnable ownable) {
         return !ownable.isOwnedBy(player);
      }
   };

   private static int currentTintColor;
   private static TintMode currentTintMode;
   private final String translationKey;

   TintMode(String name) {
      this.translationKey = "gui.securitycraft:blockReinforcer.tintMode." + name;
   }

   public boolean shouldTint(Player player, IOwnable ownable) {
      return true;
   }

   public static int tint(Player player, int baseTint, IOwnable ownable) {
      return mode().shouldTint(player, ownable) ? ARGB32.multiply(baseTint, 0xFF000000 | color()) : baseTint;
   }

   public final Component translate() {
      return Component.translatable(this.translationKey);
   }

   public final Component tooltip() {
      return Component.translatable(this.translationKey + ".tooltip");
   }

   public static int color() {
      return currentTintColor;
   }

   public static TintMode mode() {
      return currentTintMode;
   }

   public static void setColor(int tintColor) {
      currentTintColor = tintColor;
   }

   public static void setMode(TintMode tintMode) {
      currentTintMode = tintMode;
   }
}
