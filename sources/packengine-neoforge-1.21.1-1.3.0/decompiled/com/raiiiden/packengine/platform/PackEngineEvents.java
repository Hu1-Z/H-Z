package com.raiiiden.packengine.platform;

import com.raiiiden.packengine.client.ClientUnequipHandler;
import com.raiiiden.packengine.client.MeleeFeedback;
import com.raiiiden.packengine.client.PackEngineClientConfig;
import com.raiiiden.packengine.client.anim.ItemAnimations;
import com.raiiiden.packengine.client.armor.ArmorAnimations;
import com.raiiiden.packengine.client.armor.ArmorIconAtlas;
import com.raiiiden.packengine.client.armor.SkinLayers;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.client.sound.PackEngineSoundManager;
import com.raiiiden.packengine.runtime.ActionTracker;
import com.raiiiden.packengine.runtime.EquipTracker;
import com.raiiiden.packengine.runtime.Hitboxes;
import com.raiiiden.packengine.runtime.LifecycleEventTracker;
import com.raiiiden.packengine.runtime.MeleeAttacks;
import com.raiiiden.packengine.runtime.UseTracker;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class PackEngineEvents {
   private PackEngineEvents() {
   }

   public static void serverPlayerTick(Player player) {
      LifecycleEventTracker.tick(player);
      EquipTracker.tick(player);
      UseTracker.tick(player);
      ActionTracker.tick(player);
      if (player instanceof ServerPlayer serverPlayer) {
         MeleeAttacks.tick(serverPlayer);
      }

      Hitboxes.tick(player);
   }

   public static void playerLogout(UUID player) {
      clearTrackers(player);
      if (Platform.get().isClient()) {
         ClientUnequipHandler.reset();
      }
   }

   public static void playerClone(UUID newPlayer, UUID original) {
      clearTrackers(newPlayer);
      clearTrackers(original);
      if (Platform.get().isClient()) {
         ClientUnequipHandler.reset();
      }
   }

   public static void playerRespawn(UUID player) {
      clearTrackers(player);
      if (Platform.get().isClient()) {
         ClientUnequipHandler.reset();
      }
   }

   private static void clearTrackers(UUID player) {
      LifecycleEventTracker.clear(player);
      EquipTracker.clear(player);
      UseTracker.clear(player);
      ActionTracker.clear(player);
      MeleeAttacks.clear(player);
      Hitboxes.clear(player);
   }

   public static void clientTickEnd() {
      PackEngineSoundManager.prune();
      ItemAnimations.tick();
      ArmorAnimations.tick();
      PackEngineClientConfig.load();
      MeleeFeedback.tick();
   }

   public static void renderTickEnd() {
      PackEngineSoundManager.syncPauseState();
   }

   public static void clientLogout() {
      PackEngineSoundManager.clear();
      ItemAnimations.clear();
      ArmorAnimations.clear();
      ClientUnequipHandler.reset();
      MeleeFeedback.clear();
   }

   public static void clientLevelUnload() {
      PackEngineSoundManager.clear();
      ItemAnimations.clear();
      ArmorAnimations.clear();
      MeleeFeedback.clear();
   }

   public static void resourceReload() {
      GeoAssets.clear();
      ArmorAnimations.clear();
      SkinLayers.clearCache();
      ArmorIconAtlas.invalidate();
   }
}
