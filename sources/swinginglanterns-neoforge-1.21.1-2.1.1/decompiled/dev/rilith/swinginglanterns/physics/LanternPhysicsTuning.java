package dev.rilith.swinginglanterns.physics;

import dev.rilith.swinginglanterns.config.LanternConfig;

public record LanternPhysicsTuning(
   float blockHitImpulse,
   float pendulumGravity,
   float pendulumDamping,
   float chainVelocityToRelativeLag,
   float lanternRelativeDampingMultiplier,
   float handHitOscillationDecayPerTick,
   float handHitDampingMinScale,
   float handHitRelativeDampingMinScale,
   int wakeTicks
) {
   public static LanternPhysicsTuning fromConfig(LanternConfig config) {
      if (config == null) {
         throw new IllegalArgumentException("config must not be null");
      } else {
         return new LanternPhysicsTuning(
            clamp(config.physicsBlockHitImpulse, 0.5F, 9.0F),
            clamp(config.physicsPendulumGravity, 0.3F, 3.0F),
            clamp(config.physicsPendulumDamping, 0.01F, 0.25F),
            clamp(config.physicsChainVelocityToRelativeLag, 0.0F, 0.15F),
            clamp(config.physicsLanternRelativeDampingMultiplier, 0.25F, 1.5F),
            clamp(config.physicsHandHitOscillationDecayPerTick, 0.001F, 0.04F),
            clamp(config.physicsHandHitDampingMinScale, 0.1F, 1.0F),
            clamp(config.physicsHandHitRelativeDampingMinScale, 0.1F, 1.0F),
            clamp(config.physicsWakeTicks, 20, 400)
         );
      }
   }

   public boolean matches(LanternConfig config) {
      return config != null
         && sameFloat(this.blockHitImpulse, clamp(config.physicsBlockHitImpulse, 0.5F, 9.0F))
         && sameFloat(this.pendulumGravity, clamp(config.physicsPendulumGravity, 0.3F, 3.0F))
         && sameFloat(this.pendulumDamping, clamp(config.physicsPendulumDamping, 0.01F, 0.25F))
         && sameFloat(this.chainVelocityToRelativeLag, clamp(config.physicsChainVelocityToRelativeLag, 0.0F, 0.15F))
         && sameFloat(this.lanternRelativeDampingMultiplier, clamp(config.physicsLanternRelativeDampingMultiplier, 0.25F, 1.5F))
         && sameFloat(this.handHitOscillationDecayPerTick, clamp(config.physicsHandHitOscillationDecayPerTick, 0.001F, 0.04F))
         && sameFloat(this.handHitDampingMinScale, clamp(config.physicsHandHitDampingMinScale, 0.1F, 1.0F))
         && sameFloat(this.handHitRelativeDampingMinScale, clamp(config.physicsHandHitRelativeDampingMinScale, 0.1F, 1.0F))
         && this.wakeTicks == clamp(config.physicsWakeTicks, 20, 400);
   }

   private static boolean sameFloat(float first, float second) {
      return Float.floatToIntBits(first) == Float.floatToIntBits(second);
   }

   private static float clamp(float value, float min, float max) {
      return value < min ? min : Math.min(value, max);
   }

   private static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(value, max));
   }
}
