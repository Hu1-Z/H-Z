package com.railwayteam.railways.content.custom_tracks.phantom;

import com.railwayteam.railways.mixin_interfaces.IPotentiallyInvisibleSpriteContents;
import com.railwayteam.railways.registry.CRTags;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

public abstract class PhantomSpriteManager {
   private static final Map<ResourceLocation, WeakReference<SpriteContents>> map = new ConcurrentHashMap<>();
   private static boolean lastVisible = false;
   public static boolean firstRun = true;
   public static boolean hasChanged = false;
   private static boolean visible = false;

   public static boolean isVisible() {
      return visible;
   }

   public static boolean register(SpriteContents sprite) {
      if (sprite.name().getNamespace().equals("railways") && sprite.name().getPath().startsWith("block/track/phantom/")) {
         map.put(sprite.name(), new WeakReference<>(sprite));
         firstRun = true;
         return true;
      } else {
         return false;
      }
   }

   public static void tick(Minecraft mc) {
      visible = mc.player != null
         && (
            CRTags.AllItemTags.PHANTOM_TRACK_REVEALING.matches(mc.player.getItemBySlot(EquipmentSlot.MAINHAND).getItem())
               || CRTags.AllItemTags.PHANTOM_TRACK_REVEALING.matches(mc.player.getItemBySlot(EquipmentSlot.OFFHAND).getItem())
         );
      if (visible != lastVisible || firstRun) {
         firstRun = false;
         lastVisible = visible;
         hasChanged = true;
         List<ResourceLocation> expired = new ArrayList<>();

         for (Entry<ResourceLocation, WeakReference<SpriteContents>> entry : map.entrySet()) {
            if (entry.getValue().get() == null) {
               expired.add(entry.getKey());
            }
         }

         for (ResourceLocation key : expired) {
            map.remove(key);
         }
      }
   }

   public static void renderTick() {
      if (hasChanged) {
         hasChanged = false;

         for (WeakReference<SpriteContents> ref : map.values()) {
            SpriteContents sprite = ref.get();
            if (sprite != null) {
               ((IPotentiallyInvisibleSpriteContents)sprite).railways$uploadFrame(lastVisible);
            }
         }
      }
   }
}
