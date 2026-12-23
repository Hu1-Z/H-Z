package com.railwayteam.railways.content.smokestack;

import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.smokestack.particles.legacy.SmokeParticleData;
import com.railwayteam.railways.content.smokestack.particles.puffs.PuffSmokeParticleData;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public record SmokeEmissionParams(Vec3 particleSpawnOffset, Vec3 particleSpawnDelta, double particleSpawnChance, int minParticles, int maxParticles) {
   public SmokeEmissionParams(double xOffset, double yOffset, double zOffset) {
      this(new Vec3(xOffset, yOffset, zOffset));
   }

   public SmokeEmissionParams(Vec3 particleSpawnOffset) {
      this(particleSpawnOffset, new Vec3(0.3, 2.0, 0.3));
   }

   public SmokeEmissionParams(Vec3 particleSpawnOffset, Vec3 particleSpawnDelta) {
      this(particleSpawnOffset, particleSpawnDelta, 2, 4);
   }

   public SmokeEmissionParams(Vec3 particleSpawnOffset, Vec3 particleSpawnDelta, int minParticles, int maxParticles) {
      this(particleSpawnOffset, particleSpawnDelta, 1.0, minParticles, maxParticles);
   }

   public void makeParticles(
      Level level,
      Vec3 pos,
      boolean isSignalFire,
      double speedMultiplier,
      boolean stationary,
      @Nullable DyeColor color,
      @Nullable Boolean small,
      boolean isSoul
   ) {
      RandomSource random = level.getRandom();
      SmokeType smokeType = (SmokeType)CRConfigs.client().smokeType.get();
      if (small == null) {
         small = random.nextDouble() < 0.33;
      }

      switch (smokeType) {
         case VANILLA:
            SimpleParticleType particleType = isSignalFire ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE;
            level.addAlwaysVisibleParticle(
               particleType,
               true,
               pos.x() + this.particleSpawnOffset.x + random.nextDouble() * this.particleSpawnDelta.x * (random.nextBoolean() ? 1 : -1),
               pos.y() + random.nextDouble() * this.particleSpawnDelta.y + this.particleSpawnOffset.y,
               pos.z() + this.particleSpawnOffset.z + random.nextDouble() * this.particleSpawnDelta.z * (random.nextBoolean() ? 1 : -1),
               0.0,
               0.07 * speedMultiplier / (stationary ? 1.0 : 25.0),
               0.0
            );
            break;
         case OLD:
            ParticleOptions particleType;
            if (color != null) {
               int colorValue = color.getTextColor();
               float r = (colorValue >> 16 & 0xFF) / 255.0F;
               float g = (colorValue >> 8 & 0xFF) / 255.0F;
               float b = (colorValue & 0xFF) / 255.0F;
               particleType = new SmokeParticleData(stationary, r, g, b);
            } else {
               particleType = new SmokeParticleData(stationary);
            }

            level.addAlwaysVisibleParticle(
               particleType,
               true,
               pos.x() + this.particleSpawnOffset.x + random.nextDouble() * this.particleSpawnDelta.x * (random.nextDouble() * 2.0 - 1.0),
               pos.y() + random.nextDouble() * this.particleSpawnDelta.y + this.particleSpawnOffset.y + 0.5,
               pos.z() + this.particleSpawnOffset.z + random.nextDouble() * this.particleSpawnDelta.z * (random.nextDouble() * 2.0 - 1.0),
               0.0,
               0.07 * speedMultiplier * (stationary ? 25 : 1),
               0.0
            );
            break;
         case CARTOON:
            ParticleOptions particleType;
            if (isSoul) {
               particleType = PuffSmokeParticleData.create(small, stationary, -2.0F, -2.0F, -2.0F);
            } else if (color != null) {
               particleType = PuffSmokeParticleData.create(small, stationary, color);
            } else {
               particleType = PuffSmokeParticleData.create(small, stationary);
            }

            level.addAlwaysVisibleParticle(
               particleType,
               true,
               pos.x() + this.particleSpawnOffset.x + random.nextDouble() * this.particleSpawnDelta.x * (random.nextDouble() * 2.0 - 1.0),
               pos.y() + random.nextDouble() * this.particleSpawnDelta.y + this.particleSpawnOffset.y + 0.5,
               pos.z() + this.particleSpawnOffset.z + random.nextDouble() * this.particleSpawnDelta.z * (random.nextDouble() * 2.0 - 1.0),
               0.0,
               Mth.equal(speedMultiplier, -1.0) ? 42.0 : 2.1,
               0.0
            );
      }

      if (smokeType != SmokeType.CARTOON) {
         level.addParticle(
            ParticleTypes.SMOKE,
            pos.x() + this.particleSpawnOffset.x + random.nextDouble() * this.particleSpawnDelta.x * 0.75 * (random.nextBoolean() ? 1 : -1),
            pos.y() + this.particleSpawnOffset.y - 0.1,
            pos.z() + this.particleSpawnOffset.z + random.nextDouble() * this.particleSpawnDelta.z * 0.75 * (random.nextBoolean() ? 1 : -1),
            0.0,
            0.005 * speedMultiplier,
            0.0
         );
      }
   }
}
