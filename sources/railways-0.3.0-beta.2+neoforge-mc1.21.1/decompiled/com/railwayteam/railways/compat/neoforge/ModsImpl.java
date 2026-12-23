package com.railwayteam.railways.compat.neoforge;

import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.fml.loading.moddiscovery.ModInfo;
import org.jetbrains.annotations.Nullable;

public class ModsImpl {
   public static boolean isModLoaded(String id, @Nullable String fabricId) {
      for (ModInfo mod : LoadingModList.get().getMods()) {
         if (mod.getModId().equals(id) || fabricId != null && mod.getModId().equals(fabricId)) {
            return true;
         }
      }

      return false;
   }
}
