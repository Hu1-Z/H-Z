package org.admany.taczt.platform.forge.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientAmmoIndex;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class BulletRenderLookupCache {
   private static final int MAX_DISPLAY_ENTRIES = 512;
   private static final int MAX_AMMO_ENTRIES = 512;
   private static final int MAX_ATTACHMENT_ENTRIES = 512;
   private static final Map<ResourceLocation, Map<ResourceLocation, Optional<GunDisplayInstance>>> DISPLAY_CACHE = new HashMap<>();
   private static final Map<ResourceLocation, Optional<ClientAmmoIndex>> AMMO_CACHE = new HashMap<>();
   private static final Map<ResourceLocation, Optional<ClientAttachmentIndex>> ATTACHMENT_CACHE = new HashMap<>();
   private static int displayEntries;

   private BulletRenderLookupCache() {
   }

   public static Optional<GunDisplayInstance> getGunDisplay(ResourceLocation displayId, ResourceLocation gunId) {
      if (!RenderReloadLifecycle.isReloading() && RenderSystem.isOnRenderThread()) {
         Map<ResourceLocation, Optional<GunDisplayInstance>> byGun = DISPLAY_CACHE.get(displayId);
         if (byGun != null) {
            Optional<GunDisplayInstance> cached = byGun.get(gunId);
            if (cached != null) {
               return cached;
            }
         }

         Optional<GunDisplayInstance> resolved = TimelessAPI.getGunDisplay(displayId, gunId);
         if (resolved.isPresent() && displayEntries < 512) {
            if (byGun == null) {
               byGun = new HashMap<>();
               DISPLAY_CACHE.put(displayId, byGun);
            }

            if (!byGun.containsKey(gunId)) {
               byGun.put(gunId, resolved);
               displayEntries++;
            }
         }

         return resolved;
      } else {
         return TimelessAPI.getGunDisplay(displayId, gunId);
      }
   }

   public static Optional<GunDisplayInstance> getGunDisplay(ItemStack stack) {
      return TimelessAPI.getGunDisplay(stack);
   }

   public static Optional<ClientAmmoIndex> getAmmoIndex(ResourceLocation ammoId) {
      if (!RenderReloadLifecycle.isReloading() && RenderSystem.isOnRenderThread()) {
         Optional<ClientAmmoIndex> cached = AMMO_CACHE.get(ammoId);
         if (cached != null) {
            return cached;
         }

         Optional<ClientAmmoIndex> resolved = TimelessAPI.getClientAmmoIndex(ammoId);
         cachePresent(AMMO_CACHE, ammoId, resolved, 512);
         return resolved;
      } else {
         return TimelessAPI.getClientAmmoIndex(ammoId);
      }
   }

   public static Optional<ClientAttachmentIndex> getAttachmentIndex(ResourceLocation attachmentId) {
      if (!RenderReloadLifecycle.isReloading() && RenderSystem.isOnRenderThread()) {
         Optional<ClientAttachmentIndex> cached = ATTACHMENT_CACHE.get(attachmentId);
         if (cached != null) {
            return cached;
         }

         Optional<ClientAttachmentIndex> resolved = TimelessAPI.getClientAttachmentIndex(attachmentId);
         cachePresent(ATTACHMENT_CACHE, attachmentId, resolved, 512);
         return resolved;
      } else {
         return TimelessAPI.getClientAttachmentIndex(attachmentId);
      }
   }

   static <K, V> boolean cachePresent(Map<K, Optional<V>> cache, K key, Optional<V> value, int limit) {
      if (!value.isEmpty() && cache.size() < limit && !cache.containsKey(key)) {
         cache.put(key, value);
         return true;
      } else {
         return false;
      }
   }

   public static void clear() {
      DISPLAY_CACHE.clear();
      AMMO_CACHE.clear();
      ATTACHMENT_CACHE.clear();
      displayEntries = 0;
   }
}
