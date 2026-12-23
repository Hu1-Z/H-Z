package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class ParticularLeafCompat {
   private static final ThreadLocal<ParticularLeafCompat.SpawnContext> CURRENT = new ThreadLocal<>();
   private static final ThreadLocal<Boolean> CREATING_EXTRA = ThreadLocal.withInitial(() -> false);

   private ParticularLeafCompat() {
   }

   public static boolean beginCreate(ParticleOptions options, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
      if (Boolean.TRUE.equals(CREATING_EXTRA.get())) {
         return true;
      } else {
         ResourceLocation id = BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType());
         if (!ParticleWindFilter.isParticularLeaf(id)) {
            CURRENT.remove();
            return true;
         } else if (!ParticleWindFilter.shouldSpawnParticularLeaves()) {
            CURRENT.remove();
            return false;
         } else {
            float multiplier = ParticleWindFilter.particularLeafSpawnMultiplier(id);
            if (Math.abs(multiplier - 1.0F) < 1.0E-4F) {
               CURRENT.remove();
               return true;
            } else {
               CURRENT.set(new ParticularLeafCompat.SpawnContext(id, options, x, y, z, xSpeed, ySpeed, zSpeed, multiplier));
               return true;
            }
         }
      }
   }

   public static boolean allowCurrentAdd() {
      if (Boolean.TRUE.equals(CREATING_EXTRA.get())) {
         return true;
      } else {
         ParticularLeafCompat.SpawnContext ctx = CURRENT.get();
         if (ctx == null) {
            return true;
         } else {
            float multiplier = ctx.multiplier;
            if (multiplier >= 1.0F) {
               ctx.accepted = true;
               return true;
            } else {
               boolean accept = ThreadLocalRandom.current().nextFloat() < Math.max(0.0F, multiplier);
               ctx.accepted = accept;
               return accept;
            }
         }
      }
   }

   public static void finishCreate(ParticleEngine engine, @Nullable Particle original) {
      if (!Boolean.TRUE.equals(CREATING_EXTRA.get())) {
         ParticularLeafCompat.SpawnContext ctx = CURRENT.get();
         CURRENT.remove();
         if (ctx != null && ctx.accepted && original != null && !(ctx.multiplier <= 1.0F)) {
            float extraExpected = ctx.multiplier - 1.0F;
            int extras = Mth.floor(extraExpected);
            float fraction = extraExpected - extras;
            if (ThreadLocalRandom.current().nextFloat() < fraction) {
               extras++;
            }

            extras = Mth.clamp(extras, 0, 7);
            if (extras > 0) {
               int tint = sourceLeafColor(ctx.x, ctx.y, ctx.z);
               float red = (tint >> 16 & 0xFF) / 255.0F;
               float green = (tint >> 8 & 0xFF) / 255.0F;
               float blue = (tint & 0xFF) / 255.0F;
               CREATING_EXTRA.set(true);

               try {
                  ThreadLocalRandom random = ThreadLocalRandom.current();

                  for (int i = 0; i < extras; i++) {
                     double jitterX = (random.nextDouble() - 0.5) * 0.22;
                     double jitterY = (random.nextDouble() - 0.5) * 0.06;
                     double jitterZ = (random.nextDouble() - 0.5) * 0.22;
                     Particle extra = engine.createParticle(ctx.options, ctx.x + jitterX, ctx.y + jitterY, ctx.z + jitterZ, ctx.xSpeed, ctx.ySpeed, ctx.zSpeed);
                     if (extra != null) {
                        extra.setColor(red, green, blue);
                     }
                  }
               } finally {
                  CREATING_EXTRA.set(false);
               }
            }
         }
      }
   }

   private static int sourceLeafColor(double x, double y, double z) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      if (level == null) {
         return 16777215;
      }

      BlockPos source = BlockPos.containing(x, y + 0.1, z);
      BlockState state = level.getBlockState(source);
      return WindFoliageColorCache.leafColor(state, level, source, level.getRandom(), (Boolean)ClientWindConfig.LEAF_TEXTURE_COLORS.get());
   }

   private static final class SpawnContext {
      final ResourceLocation id;
      final ParticleOptions options;
      final double x;
      final double y;
      final double z;
      final double xSpeed;
      final double ySpeed;
      final double zSpeed;
      final float multiplier;
      boolean accepted = true;

      SpawnContext(ResourceLocation id, ParticleOptions options, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, float multiplier) {
         this.id = id;
         this.options = options;
         this.x = x;
         this.y = y;
         this.z = z;
         this.xSpeed = xSpeed;
         this.ySpeed = ySpeed;
         this.zSpeed = zSpeed;
         this.multiplier = multiplier;
      }
   }
}
