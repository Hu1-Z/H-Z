package net.geforcemods.securitycraft.compat.ium;

import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.fml.ModList;

public class IumCompat {
   private static final IumCompat.IumMod NONE = new IumCompat.IumMod() {
      @Override
      public void onChunkStatusAdded(ClientLevel level, int x, int z) {
      }

      @Override
      public void onChunkStatusRemoved(ClientLevel level, int x, int z) {
      }
   };
   private static IumCompat.IumMod activeIumMod;

   private IumCompat() {
   }

   public static IumCompat.IumMod get() {
      if (activeIumMod == null) {
         activeIumMod = getInstalledIumMod();
      }

      return activeIumMod;
   }

   public static boolean isActive() {
      return get() != NONE;
   }

   private static IumCompat.IumMod getInstalledIumMod() {
      if (ModList.get().isLoaded("embeddium")) {
         return new Embeddium();
      } else {
         return ModList.get().isLoaded("sodium") ? new Sodium() : NONE;
      }
   }

   public interface IumMod {
      int FLAG_HAS_BLOCK_DATA = 1;

      void onChunkStatusAdded(ClientLevel var1, int var2, int var3);

      void onChunkStatusRemoved(ClientLevel var1, int var2, int var3);
   }
}
