package starlight_lnk.tacz_x_guns_lights_addon.internal;

import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.slf4j.Logger;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.ILightSource;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightHandle;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightSourceType;
import starlight_lnk.tacz_x_guns_lights_addon.core.LightPositionRegistry;

public final class LightManager implements LightHandle.IHandleOwner {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int SANITY_LIMIT = 4096;
   private static final int WARN_EVERY = 100;
   private static final LightManager INSTANCE = new LightManager();
   private final ConcurrentHashMap<LightHandle, ILightSource> sources = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<LightHandle, Long> lastPos = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<UUID, LightHandle> byId = new ConcurrentHashMap<>();
   private int sanityHitCount = 0;

   public static LightManager get() {
      return INSTANCE;
   }

   private LightManager() {
   }

   @Override
   public boolean isAlive(UUID id) {
      return id == null ? false : this.byId.containsKey(id);
   }

   @Override
   public void remove(UUID id) {
      if (id != null) {
         LightHandle target = this.byId.get(id);
         if (target != null) {
            this.removeInternal(target);
         }
      }
   }

   private static void pokeEngine(long packedPos) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      if (level != null) {
         LevelLightEngine engine = level.getLightEngine();
         engine.checkBlock(BlockPos.of(packedPos));
      }
   }

   public LightHandle register(ILightSource source) {
      if (source == null) {
         throw new IllegalArgumentException("source must not be null");
      }

      if (this.sources.size() >= 4096) {
         this.handleSanityLimit();
      }

      UUID id = source.getId();
      if (id == null) {
         id = UUID.randomUUID();
      }

      LightHandle handle = new LightHandle(id, this);
      this.sources.put(handle, source);
      this.byId.put(id, handle);
      BlockPos pos = source.getBlockPos();
      int level = source.getLightLevel();
      if (level > 0 && pos != null) {
         long packed = pos.asLong();
         LightPositionRegistry.put(packed, level);
         this.lastPos.put(handle, packed);
         pokeEngine(packed);
      }

      try {
         source.onSpawn(handle);
      } catch (Throwable t) {
         LOGGER.error("[GunLights] onSpawn() threw for {}: {}", source.getClass().getSimpleName(), t.toString());
      }

      LOGGER.debug(
         "[GunLights] LightManager.register id={} type={} pos={} level={} (total={})", new Object[]{id, source.getType(), pos, level, this.sources.size()}
      );
      return handle;
   }

   public LightHandle spawn(ILightSource source) {
      return this.register(source);
   }

   private void removeInternal(LightHandle handle) {
      ILightSource source = this.sources.remove(handle);
      if (source != null) {
         this.byId.remove(handle.getId());
         Long packed = this.lastPos.remove(handle);
         if (packed != null) {
            LightPositionRegistry.remove(packed);
            pokeEngine(packed);
         }

         try {
            source.onRemoved();
         } catch (Throwable t) {
            LOGGER.warn("[GunLights] onRemoved() threw: {}", t.toString());
         }

         LOGGER.debug("[GunLights] LightManager.removeInternal id={} packedPos={} (total={})", new Object[]{handle.getId(), packed, this.sources.size()});
      }
   }

   public void tick() {
      if (!this.sources.isEmpty()) {
         this.tickSources();
      }

      LightPositionRegistry.tickSparks();
   }

   private void tickSources() {
      Iterator<Entry<LightHandle, ILightSource>> it = this.sources.entrySet().iterator();

      while (it.hasNext()) {
         Entry<LightHandle, ILightSource> e = it.next();
         LightHandle handle = e.getKey();
         ILightSource source = e.getValue();

         boolean dead;
         try {
            dead = source.tick();
         } catch (Throwable t) {
            LOGGER.error("[GunLights] tick() threw for {}: {}", source.getClass().getSimpleName(), t.toString());
            dead = true;
         }

         BlockPos newPos = source.getBlockPos();
         int level = source.getLightLevel();
         Long oldPacked = this.lastPos.get(handle);
         boolean alreadyUnregistered = false;
         if (level > 0 && newPos != null) {
            long newPacked = newPos.asLong();
            if (oldPacked == null) {
               LightPositionRegistry.put(newPacked, level);
               this.lastPos.put(handle, newPacked);
               pokeEngine(newPacked);
            } else if (oldPacked != newPacked) {
               LightPositionRegistry.remove(oldPacked);
               LightPositionRegistry.put(newPacked, level);
               this.lastPos.put(handle, newPacked);
               pokeEngine(oldPacked);
               pokeEngine(newPacked);
            }
         } else if (oldPacked != null) {
            LightPositionRegistry.remove(oldPacked);
            this.lastPos.remove(handle);
            pokeEngine(oldPacked);
            alreadyUnregistered = true;
         }

         if (dead) {
            if (!alreadyUnregistered) {
               Long packed = this.lastPos.remove(handle);
               if (packed != null) {
                  LightPositionRegistry.remove(packed);
                  pokeEngine(packed);
               }
            }

            try {
               source.onRemoved();
            } catch (Throwable t) {
               LOGGER.warn("[GunLights] onRemoved() threw: {}", t.toString());
            }

            this.byId.remove(handle.getId());
            it.remove();
         }
      }
   }

   public int removeAll(Predicate<ILightSource> filter) {
      if (filter == null) {
         throw new IllegalArgumentException("filter must not be null");
      }

      if (this.sources.isEmpty()) {
         return 0;
      }

      int removed = 0;
      Iterator<Entry<LightHandle, ILightSource>> it = this.sources.entrySet().iterator();

      while (it.hasNext()) {
         Entry<LightHandle, ILightSource> e = it.next();
         LightHandle handle = e.getKey();
         ILightSource source = e.getValue();

         boolean matches;
         try {
            matches = filter.test(source);
         } catch (Throwable t) {
            LOGGER.warn("[GunLights] removeAll filter threw: {}", t.toString());
            continue;
         }

         if (matches) {
            Long packed = this.lastPos.remove(handle);
            if (packed != null) {
               LightPositionRegistry.remove(packed);
               pokeEngine(packed);
            }

            try {
               source.onRemoved();
            } catch (Throwable t) {
               LOGGER.warn("[GunLights] onRemoved() threw during removeAll: {}", t.toString());
            }

            this.byId.remove(handle.getId());
            it.remove();
            removed++;
         }
      }

      if (removed > 0) {
         LOGGER.debug("[GunLights] LightManager.removeAll removed {} sources (remaining={})", removed, this.sources.size());
      }

      return removed;
   }

   public boolean removeById(UUID id) {
      if (id == null) {
         return false;
      }

      LightHandle target = this.byId.get(id);
      if (target == null) {
         return false;
      }

      this.removeInternal(target);
      return true;
   }

   public void clear() {
      int n = this.sources.size();
      LOGGER.debug("[GunLights] LightManager.clear() removing {} sources", n);

      for (Entry<LightHandle, ILightSource> e : this.sources.entrySet()) {
         Long packed = this.lastPos.get(e.getKey());
         if (packed != null) {
            LightPositionRegistry.remove(packed);
            pokeEngine(packed);
         }

         try {
            e.getValue().onRemoved();
         } catch (Throwable t) {
            LOGGER.warn("[GunLights] onRemoved() threw during clear: {}", t.toString());
         }
      }

      this.sources.clear();
      this.lastPos.clear();
      this.byId.clear();
      this.sanityHitCount = 0;
   }

   public int size() {
      return this.sources.size();
   }

   public int activeCount() {
      return this.sources.size();
   }

   public int count(Predicate<ILightSource> filter) {
      if (filter == null) {
         return 0;
      }

      if (this.sources.isEmpty()) {
         return 0;
      }

      int n = 0;

      for (ILightSource s : this.sources.values()) {
         try {
            if (filter.test(s)) {
               n++;
            }
         } catch (Throwable t) {
            LOGGER.warn("[GunLights] count() filter threw: {}", t.toString());
         }
      }

      return n;
   }

   public int countByType(LightSourceType type) {
      return type == null ? 0 : this.count(s -> s.getType() == type);
   }

   private void handleSanityLimit() {
      this.sanityHitCount++;
      if (this.sanityHitCount % 100 == 1) {
         LOGGER.warn(
            "[GunLights] LightManager sanity-limit hit: {} sources active (limit={}). Some ILightSource implementation is likely leaking. Forcing cleanup.",
            this.sources.size(),
            4096
         );
      }

      this.tickSources();
      if (this.sources.size() >= 4096) {
         int toRemove = this.sources.size() - 2048;

         for (Iterator<Entry<LightHandle, ILightSource>> it = this.sources.entrySet().iterator(); it.hasNext() && toRemove > 0; toRemove--) {
            Entry<LightHandle, ILightSource> e = it.next();
            LightHandle handle = e.getKey();
            Long packed = this.lastPos.remove(handle);
            if (packed != null) {
               LightPositionRegistry.remove(packed);
               pokeEngine(packed);
            }

            try {
               e.getValue().onRemoved();
            } catch (Throwable var7) {
            }

            this.byId.remove(handle.getId());
            it.remove();
         }

         LOGGER.warn("[GunLights] LightManager force-cleared, now {} sources left", this.sources.size());
      }
   }
}
