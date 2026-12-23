package com.copycatsplus.copycats.compat.neoforge;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;

public class ModsImpl {
   public static boolean getLoaded(String id) {
      return ModList.get() == null ? FMLLoader.getLoadingModList().getMods().stream().anyMatch(mod -> mod.getModId().equals(id)) : ModList.get().isLoaded(id);
   }
}
