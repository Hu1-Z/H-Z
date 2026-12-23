package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class ChimesWindMotion {
   private static final WeakHashMap<Level, Map<Long, ChimesWindMotion.Motion>> MOTION = new WeakHashMap<>();
   private static final int MAX_MOTIONS = 2048;
   private static final long STALE_NS = 30000000000L;

   private ChimesWindMotion() {
   }

   private static boolean active() {
      return (Boolean)ClientWindConfig.CHIMES_WIND_COMPAT.get() && ClientWindState.hasServerState();
   }

   private static float localWind(BlockPos pos, Level level) {
      if (level == null) {
         return 0.0F;
      }

      float exposed = WindShelter.exposureForStaticAnimation(pos);
      return Math.max(0.0F, ClientWindState.strengthAt(pos.getX(), pos.getY(), pos.getZ()) * Mth.clamp(exposed, 0.0F, 1.0F));
   }

   private static ChimesWindMotion.Motion motionFor(Level level, BlockPos pos, long nowNs) {
      synchronized (MOTION) {
         Map<Long, ChimesWindMotion.Motion> map = MOTION.computeIfAbsent(level, k -> new HashMap<>());
         ChimesWindMotion.Motion motion = map.computeIfAbsent(pos.asLong(), k -> new ChimesWindMotion.Motion());
         motion.lastSeenNs = nowNs;
         if (map.size() > 2048) {
            map.entrySet().removeIf(entryx -> nowNs - ((ChimesWindMotion.Motion)entryx.getValue()).lastSeenNs > 30000000000L);
            if (map.size() > 2048) {
               long oldestKey = 0L;
               long oldestTime = Long.MAX_VALUE;

               for (Entry<Long, ChimesWindMotion.Motion> entry : map.entrySet()) {
                  if (entry.getValue().lastSeenNs < oldestTime) {
                     oldestTime = entry.getValue().lastSeenNs;
                     oldestKey = entry.getKey();
                  }
               }

               map.remove(oldestKey);
            }
         }

         return motion;
      }
   }

   private static boolean lowerHalf(BlockEntity be) {
      return be.getBlockState().hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
         && be.getBlockState().getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;
   }

   public static boolean apply(BlockEntity be, ModelPart[] parts, float[] previousX, float[] previousZ, float parentYaw, ChimesWindMotion.Type type) {
      if (active() && be != null && be.getLevel() != null && parts != null && !((Double)ClientWindConfig.CHIMES_ANIMATION_WIND_MULTIPLIER.get() <= 0.0)) {
         boolean lower = lowerHalf(be);
         BlockPos anchor = lower ? be.getBlockPos().above() : be.getBlockPos();
         float strength = localWind(anchor, be.getLevel());
         float magnitude = Mth.clamp(strength * ((Double)ClientWindConfig.CHIMES_ANIMATION_WIND_MULTIPLIER.get()).floatValue(), 0.0F, 2.5F);
         float gust = Mth.clamp(ClientWindState.gustStrength(), 0.0F, 2.0F);
         float amplitude = 4.0F * Mth.clamp(magnitude * (0.13F + 0.018F * gust), 0.0F, 0.34F);
         float wx = WindMath.windX(amplitude, ClientWindState.directionDegrees());
         float wz = WindMath.windZ(amplitude, ClientWindState.directionDegrees());
         float co = (float)Math.cos(parentYaw);
         float si = (float)Math.sin(parentYaw);
         float targetX;
         float targetZ;
         if (type == ChimesWindMotion.Type.BAMBOO) {
            targetX = -si * wx + co * wz;
            targetZ = co * wx + si * wz;
         } else if (type == ChimesWindMotion.Type.COPPER) {
            float localX = co * wx - si * wz;
            float localZ = si * wx + co * wz;
            targetX = -localZ;
            targetZ = -localX;
         } else if (type != ChimesWindMotion.Type.AMETHYST && type != ChimesWindMotion.Type.IRON) {
            float localX = co * wx - si * wz;
            float localZ = si * wx + co * wz;
            targetX = localZ;
            targetZ = localX;
         } else {
            float localX = co * wx + si * wz;
            float localZ = si * wx - co * wz;
            targetX = localZ;
            targetZ = -localX;
         }

         if (type == ChimesWindMotion.Type.AMETHYST) {
            targetX = -targetX;
            targetZ = -targetZ;
         }

         long now = System.nanoTime();
         ChimesWindMotion.Motion m = motionFor(be.getLevel(), anchor, now);
         if (m.lastNs != 0L && now >= m.lastNs && now - m.lastNs <= 2000000000L) {
            float dt = Mth.clamp((float)(now - m.lastNs) * 1.0E-9F, 0.0F, 0.1F);
            float smoothing = 1.0F - (float)Math.exp(-dt / 0.28F);
            m.x = m.x + (targetX - m.x) * smoothing;
            m.z = m.z + (targetZ - m.z) * smoothing;
            m.phase = (m.phase + dt * (1.1F + Math.min(2.0F, strength) * 0.35F)) % (Math.PI * 2);
         } else {
            m.x = targetX;
            m.z = targetZ;
            m.phase = anchor.getX() * 0.63 + anchor.getZ() * 0.41;
         }

         m.lastNs = now;
         float wave = 0.86F + 0.14F * (float)Math.sin(m.phase);

         for (int i = 0; i < parts.length; i++) {
            ModelPart part = parts[i];
            previousX[i] = part.xRot;
            previousZ[i] = part.zRot;
            float variation = 0.78F + i % 4 * 0.065F;
            float addX = m.x * variation * wave;
            float addZ = m.z * variation * wave;
            part.xRot += addX;
            part.zRot += addZ;
         }

         return true;
      } else {
         return false;
      }
   }

   public static void restore(ModelPart[] parts, float[] previousX, float[] previousZ) {
      for (int i = 0; i < parts.length; i++) {
         ModelPart part = parts[i];
         part.xRot = previousX[i];
         part.zRot = previousZ[i];
      }
   }

   public static float adjustedChance(float vanilla, Level level, BlockPos pos) {
      if (active() && level != null) {
         float intensity = ((Double)ClientWindConfig.CHIMES_SOUND_WIND_MULTIPLIER.get()).floatValue();
         if (intensity <= 0.0F) {
            return vanilla;
         }

         float wind = localWind(pos, level);
         float scale = Mth.clamp(0.2F + wind * 0.85F, 0.04F, 3.2F);
         float factor = Mth.clamp(1.0F + (scale - 1.0F) * intensity, 0.03F, 5.0F);
         return Mth.clamp(vanilla * factor, 1.0E-5F, 0.8F);
      } else {
         return vanilla;
      }
   }

   public static int adjustedDenominator(int original, Level level, BlockPos pos) {
      float prob = adjustedChance(1.0F / original, level, pos);
      return Mth.clamp(Math.round(1.0F / prob), 2, 100000);
   }

   private static final class Motion {
      long lastNs;
      long lastSeenNs;
      double phase;
      float x;
      float z;
   }

   public enum Type {
      BAMBOO,
      AMETHYST,
      COPPER,
      IRON,
      GLASS;
   }
}
