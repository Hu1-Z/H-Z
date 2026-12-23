package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.client.access.WindParticleAccess;
import com.macatmovie.livingwind.wind.WindMath;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public final class SkyLandsParticleWindCompat {
   private static final ResourceLocation BIG_CLOUD = ResourceLocation.tryParse("skylands:cloud_barrier_3");
   private static final ResourceLocation SMALL_CLOUD = ResourceLocation.tryParse("skylands:cloud");
   private static final ResourceLocation STAFF = ResourceLocation.tryParse("skylands:cloud_staff");
   private static final ResourceLocation CLOUD_BLOCK = ResourceLocation.tryParse("skylands:cloud_block");
   private static final ResourceLocation SOLERO = ResourceLocation.tryParse("skylands:solero_cactus");
   private static final ResourceLocation LUNERO = ResourceLocation.tryParse("skylands:lunero_cactus");
   private static final ResourceLocation VANILLA_FLAME = ResourceLocation.tryParse("minecraft:flame");
   private static final ResourceLocation VANILLA_SNOWFLAKE = ResourceLocation.tryParse("minecraft:snowflake");
   private static final ResourceLocation CACTUS_PIXEL = ResourceLocation.tryParse("skylands:cactus_warm_pixel");
   private static final ResourceLocation STORM_SMOKE = ResourceLocation.tryParse("skylands:cloud_smoke");
   private static final ResourceLocation STORM_SMOKE_1 = ResourceLocation.tryParse("skylands:cloud_smoke_1");
   private static final Map<SkyLandsParticleWindCompat.CactusProbe, Boolean> cactusProbeCache = new HashMap<>();
   private static ClientLevel cachedLevel;
   private static long cachedEpoch = Long.MIN_VALUE;

   private SkyLandsParticleWindCompat() {
   }

   public static boolean isCloud(@Nullable ResourceLocation id) {
      return BIG_CLOUD.equals(id) || SMALL_CLOUD.equals(id);
   }

   public static boolean sourceAnchoredAtSpawn(@Nullable ResourceLocation id, double x, double y, double z, double vx, double vy, double vz) {
      if ((STORM_SMOKE.equals(id) || STORM_SMOKE_1.equals(id)) && Math.abs(vy - 0.08) < 1.0E-5 && Math.abs(Math.hypot(vx, vz) - 0.65) < 1.0E-5) {
         return true;
      }

      if (!SMALL_CLOUD.equals(id) && !VANILLA_FLAME.equals(id) && !VANILLA_SNOWFLAKE.equals(id)) {
         return false;
      }

      if (!BuiltInRegistries.PARTICLE_TYPE.containsKey(CACTUS_PIXEL)) {
         return false;
      }

      Minecraft mc = Minecraft.getInstance();
      if (!mc.isSameThread()) {
         return false;
      }

      ClientLevel level = mc.level;
      if (level == null) {
         return false;
      }

      BlockPos origin = BlockPos.containing(x, y, z);
      if (SMALL_CLOUD.equals(id)) {
         if (mc.player == null || !STAFF.equals(BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()))) {
            return false;
         } else {
            return !level.hasChunkAt(origin) ? false : CLOUD_BLOCK.equals(BuiltInRegistries.BLOCK.getKey(level.getBlockState(origin).getBlock()));
         }
      } else {
         boolean flame = VANILLA_FLAME.equals(id);
         ResourceLocation matching = flame ? SOLERO : LUNERO;
         long epoch = level.getGameTime() / 10L;
         if (level != cachedLevel || epoch != cachedEpoch) {
            cachedLevel = level;
            cachedEpoch = epoch;
            cactusProbeCache.clear();
         }

         SkyLandsParticleWindCompat.CactusProbe probe = new SkyLandsParticleWindCompat.CactusProbe(origin.getX(), origin.getY(), origin.getZ(), flame);
         Boolean cached = cactusProbeCache.get(probe);
         if (cached != null) {
            return cached;
         }

         MutableBlockPos cursor = new MutableBlockPos();

         for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
               for (int dz = -2; dz <= 2; dz++) {
                  cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                  if (level.hasChunkAt(cursor) && matching.equals(BuiltInRegistries.BLOCK.getKey(level.getBlockState(cursor).getBlock()))) {
                     cacheCactusProbe(probe, true);
                     return true;
                  }
               }
            }
         }

         cacheCactusProbe(probe, false);
         return false;
      }
   }

   private static void cacheCactusProbe(SkyLandsParticleWindCompat.CactusProbe probe, boolean near) {
      if (cactusProbeCache.size() >= 384) {
         cactusProbeCache.clear();
      }

      cactusProbeCache.put(probe, near);
   }

   public static double replacementX(@Nullable ResourceLocation id, @Nullable Particle particle) {
      return replacement(id, particle, true);
   }

   public static double replacementZ(@Nullable ResourceLocation id, @Nullable Particle particle) {
      return replacement(id, particle, false);
   }

   private static double replacement(@Nullable ResourceLocation id, @Nullable Particle particle, boolean xAxis) {
      if (isCloud(id)
         && particle != null
         && particle instanceof WindParticleAccess access
         && !access.livingwind$isSkylandsSourceAnchored()
         && ClientWindState.hasServerState()
         && !ClientWindState.dimensionWindDisabled()
         && ParticleWindFilter.shouldAffect(id, particle)
         && !ParticleWaterProtection.isSubmerged(access.livingwind$getPositionX(), access.livingwind$getPositionY(), access.livingwind$getPositionZ())) {
         double px = access.livingwind$getPositionX();
         double py = access.livingwind$getPositionY();
         double pz = access.livingwind$getPositionZ();
         double vx = ClientWindState.windXAt(px, py, pz);
         double vz = ClientWindState.windZAt(px, py, pz);
         double length = Math.hypot(vx, vz);
         boolean bigCloud = BIG_CLOUD.equals(id);
         if (length < 1.0E-4) {
            if (!bigCloud) {
               return 0.0;
            }

            vx = WindMath.windX(1.0F, ClientWindState.directionDegrees());
            vz = WindMath.windZ(1.0F, ClientWindState.directionDegrees());
            length = Math.hypot(vx, vz);
            if (length < 1.0E-4) {
               return 0.0;
            }
         }

         double windStrength = Math.hypot(ClientWindState.windXAt(px, py, pz), ClientWindState.windZAt(px, py, pz));
         double response = Math.max(0.0, ParticleWindFilter.skylandsParticleResponse(id));
         double speed = bigCloud ? (0.02 + 0.085 * Mth.clamp(windStrength, 0.0, 3.0)) * response : Mth.clamp(windStrength, 0.0, 1.7) * 0.009 * response;
         speed = Math.min(speed, bigCloud ? 0.15 : 0.014);
         return (xAxis ? vx : vz) / length * speed;
      } else {
         return Double.NaN;
      }
   }

   private record CactusProbe(int x, int y, int z, boolean flame) {
   }
}
