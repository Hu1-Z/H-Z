package com.alcatrazescapee.primalwinter.util;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public final class NewWorldSavedData extends SavedData {
   public static void onlyForNewWorlds(ServerLevel level, Runnable action) {
      level.getDataStorage().computeIfAbsent(new Factory(() -> {
         action.run();
         return new NewWorldSavedData();
      }, (tag, provider) -> new NewWorldSavedData(), null), "primalwinter");
   }

   public boolean isDirty() {
      return true;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      return tag;
   }
}
