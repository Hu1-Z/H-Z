package com.tacz.guns.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ClientRegistryAccess {
   private ClientRegistryAccess() {
   }

   public static Provider registries() {
      ClientLevel level = Minecraft.getInstance().level;
      return (Provider)(level == null ? RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY) : level.registryAccess());
   }
}
