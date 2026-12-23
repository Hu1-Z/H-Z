package com.github.rinorsi.cadeditor.neoforge.loot;

import com.github.rinorsi.cadeditor.common.loot.LootTableIndex;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.ReloadableServerRegistries.Holder;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.jetbrains.annotations.NotNull;

public final class ForgeLootTableTracker {
   private ForgeLootTableTracker() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(ForgeLootTableTracker::onServerStarted);
      NeoForge.EVENT_BUS.addListener(ForgeLootTableTracker::onServerStopping);
      NeoForge.EVENT_BUS.addListener(ForgeLootTableTracker::onAddReloadListener);
   }

   private static void onServerStarted(ServerStartedEvent event) {
      updateIndex(event.getServer());
   }

   private static void onServerStopping(ServerStoppingEvent event) {
      LootTableIndex.updateAll(Collections.emptyList());
   }

   private static void onAddReloadListener(AddReloadListenerEvent event) {
      final ReloadableServerResources resources = event.getServerResources();
      PreparableReloadListener listener = new SimplePreparableReloadListener<Void>() {
         @NotNull
         protected Void prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
            return null;
         }

         protected void apply(@NotNull Void unused, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
            ForgeLootTableTracker.updateIndex(resources);
         }
      };
      event.addListener(listener);
   }

   private static void updateIndex(MinecraftServer server) {
      if (server == null) {
         LootTableIndex.updateAll(Collections.emptyList());
      } else {
         updateIndex(server.reloadableRegistries());
      }
   }

   private static void updateIndex(ReloadableServerResources resources) {
      if (resources == null) {
         LootTableIndex.updateAll(Collections.emptyList());
      } else {
         updateIndex(resources.fullRegistries());
      }
   }

   private static void updateIndex(Holder registries) {
      if (registries == null) {
         LootTableIndex.updateAll(Collections.emptyList());
      } else {
         try {
            Collection<ResourceLocation> keys = registries.getKeys(Registries.LOOT_TABLE);
            LootTableIndex.updateAll(new ArrayList<>(keys));
         } catch (Throwable ignored) {
            LootTableIndex.updateAll(Collections.emptyList());
         }
      }
   }
}
