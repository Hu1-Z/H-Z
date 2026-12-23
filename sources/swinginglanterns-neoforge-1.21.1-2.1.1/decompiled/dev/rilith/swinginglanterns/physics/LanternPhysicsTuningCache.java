package dev.rilith.swinginglanterns.physics;

import dev.rilith.swinginglanterns.config.LanternConfig;

public final class LanternPhysicsTuningCache {
   private final LanternPhysicsTuning fallback;
   private volatile LanternPhysicsTuning cached;

   public LanternPhysicsTuningCache(LanternPhysicsTuning fallback) {
      if (fallback == null) {
         throw new IllegalArgumentException("fallback must not be null");
      }

      this.fallback = fallback;
      this.cached = fallback;
   }

   public LanternPhysicsTuning get(LanternConfig config) {
      if (config == null) {
         return this.fallback;
      }

      LanternPhysicsTuning snapshot = this.cached;
      if (snapshot.matches(config)) {
         return snapshot;
      }

      snapshot = LanternPhysicsTuning.fromConfig(config);
      this.cached = snapshot;
      return snapshot;
   }
}
