package com.alcatrazescapee.primalwinter.platform;

import com.alcatrazescapee.primalwinter.util.Helpers;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.core.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class ForgePlatform implements XPlatform {
   private final ForgeConfig config = new ForgeConfig();

   public static void runBiomeModifiers(MinecraftServer server) {
      try {
         Method method = ServerLifecycleHooks.class.getDeclaredMethod("runModifiers", MinecraftServer.class);
         method.setAccessible(true);
         method.invoke(null, server);
      } catch (InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
         Helpers.throwAsUnchecked(e);
      }
   }

   @Override
   public <T> RegistryInterface<T> registryInterface(Registry<T> registry) {
      return new ForgeRegistryInterface<>(registry);
   }

   @Override
   public Builder creativeTab() {
      return CreativeModeTab.builder();
   }

   @Override
   public Config config() {
      return this.config;
   }
}
