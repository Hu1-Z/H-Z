package starlight_lnk.tacz_x_guns_lights_addon.integration.tacz;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import org.slf4j.Logger;
import starlight_lnk.tacz_x_guns_lights_addon.Config;
import starlight_lnk.tacz_x_guns_lights_addon.api.GunsLightsAPI;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightColor;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightHandle;

@EventBusSubscriber(modid = "tacz_x_guns_lights_addon", value = Dist.CLIENT)
public final class BulletLightTracker {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Int2ObjectMap<LightHandle> TRACKED = new Int2ObjectOpenHashMap();
   private static final int PURGE_INTERVAL_TICKS = 100;
   private static int tickCounter = 0;

   private BulletLightTracker() {
   }

   private static boolean isTaczBullet(Entity e) {
      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
      if (id == null) {
         return false;
      } else {
         return !"tacz".equals(id.getNamespace()) ? false : id.getPath().contains("bullet");
      }
   }

   @SubscribeEvent
   public static void onEntityJoin(EntityJoinLevelEvent event) {
      if (event.getLevel().isClientSide()) {
         Entity ent = event.getEntity();
         if (isTaczBullet(ent)) {
            if ((Boolean)Config.BULLET_LIGHTING_ENABLED.get()) {
               if (GunsLightsAPI.isReady()) {
                  int entityId = ent.getId();
                  if (!TRACKED.containsKey(entityId)) {
                     int rawLevel = (Integer)Config.BULLET_TRACER_LIGHT_LEVEL.get();
                     int sparkLevel = Config.applyBrightnessScale(rawLevel);
                     if (sparkLevel > 0) {
                        int sparkTtl = (Integer)Config.BULLET_TRACER_TTL_TICKS.get();
                        double step = (Double)Config.BULLET_TRACER_STEP_BLOCKS.get();
                        BulletTrailEmitter emitter = new BulletTrailEmitter(ent, sparkLevel, sparkTtl, step, LightColor.ORANGE);
                        LightHandle handle = GunsLightsAPI.spawn(emitter);
                        TRACKED.put(entityId, handle);
                        LOGGER.debug("[GunLights] Trail emitter registered for bullet entityId={} (tracked={})", entityId, TRACKED.size());
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onEntityLeave(EntityLeaveLevelEvent event) {
      if (event.getLevel().isClientSide()) {
         Entity ent = event.getEntity();
         if (isTaczBullet(ent)) {
            LightHandle handle = (LightHandle)TRACKED.remove(ent.getId());
            if (handle != null && handle.isAlive()) {
               handle.remove();
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      if (++tickCounter >= 100) {
         tickCounter = 0;
         if (!TRACKED.isEmpty()) {
            purgeDead();
         }
      }
   }

   private static void purgeDead() {
      Iterator<Entry<LightHandle>> it = TRACKED.int2ObjectEntrySet().iterator();
      int removed = 0;

      while (it.hasNext()) {
         Entry<LightHandle> e = it.next();
         if (!((LightHandle)e.getValue()).isAlive()) {
            it.remove();
            removed++;
         }
      }

      if (removed > 0) {
         LOGGER.debug("[GunLights] BulletLightTracker.purgeDead: removed {} stale entries (left={})", removed, TRACKED.size());
      }
   }

   public static void clearAll() {
      ObjectIterator var0 = TRACKED.values().iterator();

      while (var0.hasNext()) {
         LightHandle h = (LightHandle)var0.next();
         if (h.isAlive()) {
            h.remove();
         }
      }

      TRACKED.clear();
      tickCounter = 0;
   }
}
