package starlight_lnk.tacz_x_guns_lights_addon.core;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.Long2LongMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.slf4j.Logger;

public final class LightPositionRegistry {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Long2IntMap MAP = new Long2IntOpenHashMap();
   private static final Long2LongMap SPARKS = new Long2LongOpenHashMap();
   private static long currentTick = 0L;
   private static final LongArrayList EXPIRED_BUF = new LongArrayList(64);

   private LightPositionRegistry() {
   }

   public static void put(long packedPos, int level) {
      MAP.put(packedPos, level);
   }

   public static void remove(long packedPos) {
      MAP.remove(packedPos);
   }

   public static boolean putSpark(long packedPos, int level, int ttlTicks) {
      if (level > 0 && ttlTicks > 0) {
         if (level > 15) {
            level = 15;
         }

         long expiry = currentTick + ttlTicks;
         long newPacked = (long)level << 32 | expiry & 4294967295L;
         long existing = SPARKS.get(packedPos);
         if (existing != 0L) {
            int existingLevel = (int)(existing >>> 32);
            long existingExpiry = existing & 4294967295L;
            int bestLevel = Math.max(existingLevel, level);
            long bestExpiry = Math.max(existingExpiry, expiry);
            long bestPacked = (long)bestLevel << 32 | bestExpiry & 4294967295L;
            if (bestPacked == existing) {
               return false;
            }

            SPARKS.put(packedPos, bestPacked);
            return true;
         } else {
            SPARKS.put(packedPos, newPacked);
            return true;
         }
      } else {
         return false;
      }
   }

   public static void tickSparks() {
      currentTick++;
      if (!SPARKS.isEmpty()) {
         long now = currentTick;
         EXPIRED_BUF.clear();
         ObjectIterator mc = SPARKS.long2LongEntrySet().iterator();

         while (mc.hasNext()) {
            Entry e = (Entry)mc.next();
            long packed = e.getLongValue();
            long expiry = packed & 4294967295L;
            if (expiry <= now) {
               EXPIRED_BUF.add(e.getLongKey());
            }
         }

         if (!EXPIRED_BUF.isEmpty()) {
            Minecraft mcx = Minecraft.getInstance();
            ClientLevel level = mcx.level;
            LevelLightEngine engine = level != null ? level.getLightEngine() : null;

            for (int i = 0; i < EXPIRED_BUF.size(); i++) {
               long key = EXPIRED_BUF.getLong(i);
               SPARKS.remove(key);
               if (engine != null) {
                  engine.checkBlock(BlockPos.of(key));
               }
            }

            EXPIRED_BUF.clear();
         }
      }
   }

   public static int getOrMinusOne(long packedPos) {
      int permanent = MAP.get(packedPos);
      long sparkPacked = SPARKS.get(packedPos);
      if (sparkPacked != 0L) {
         long expiry = sparkPacked & 4294967295L;
         if (expiry > currentTick) {
            int sparkLevel = (int)(sparkPacked >>> 32);
            return Math.max(permanent, sparkLevel);
         }
      }

      return permanent;
   }

   public static void clear() {
      MAP.clear();
      SPARKS.clear();
      EXPIRED_BUF.clear();
      currentTick = 0L;
      LOGGER.debug("[GunLights] LightPositionRegistry cleared");
   }

   public static int permanentCount() {
      return MAP.size();
   }

   public static int sparkCount() {
      return SPARKS.size();
   }

   static {
      MAP.defaultReturnValue(-1);
      SPARKS.defaultReturnValue(0L);
   }
}
