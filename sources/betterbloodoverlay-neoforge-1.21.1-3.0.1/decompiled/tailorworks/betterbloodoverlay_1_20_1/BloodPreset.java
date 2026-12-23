package tailorworks.betterbloodoverlay_1_20_1;

import java.util.Locale;

public record BloodPreset(
   boolean dripParticles,
   boolean vignette,
   boolean screenSplats,
   boolean groundPools,
   boolean wallSplats,
   boolean bloodyWeapons,
   boolean overlayBlood,
   boolean bloodTrails,
   float vignetteAlpha,
   float intensity,
   float particleScale,
   int renderDistance,
   float bloodAmount
) {
   public static final String CODE_PREFIX = "BBO1";
   public static final int DEFAULT_RENDER_DISTANCE = 24;
   public static final BloodPreset REALISTIC = new BloodPreset(true, true, true, true, true, true, true, true, 0.45F, 1.0F, 1.0F, 24, 1.0F);
   public static final BloodPreset RPG = new BloodPreset(true, true, true, true, false, true, true, true, 0.6F, 1.0F, 1.0F, 24, 1.0F);
   public static final BloodPreset CINEMATIC = new BloodPreset(true, false, false, true, true, true, true, true, 0.45F, 1.25F, 1.5F, 48, 1.6F);
   public static final BloodPreset SOFT = new BloodPreset(false, true, false, false, false, false, true, false, 0.2F, 0.6F, 1.0F, 24, 0.6F);
   public static final BloodPreset MINIMAL = new BloodPreset(false, false, false, false, false, false, true, false, 0.45F, 1.0F, 1.0F, 16, 0.5F);

   public String encode() {
      int flags = (this.dripParticles ? 1 : 0)
         | (this.vignette ? 2 : 0)
         | (this.screenSplats ? 4 : 0)
         | (this.groundPools ? 8 : 0)
         | (this.wallSplats ? 16 : 0)
         | (this.bloodyWeapons ? 32 : 0)
         | (this.overlayBlood ? 64 : 0)
         | (this.bloodTrails ? 128 : 0);
      return "BBO1:"
         + flags
         + ":"
         + Math.round(this.vignetteAlpha * 100.0F)
         + ":"
         + Math.round(this.intensity * 100.0F)
         + ":"
         + Math.round(this.particleScale * 100.0F)
         + ":"
         + this.renderDistance
         + ":"
         + Math.round(this.bloodAmount * 100.0F);
   }

   public static BloodPreset decode(String code) {
      if (code == null) {
         return null;
      }

      String[] parts = code.trim().toUpperCase(Locale.ROOT).split(":");
      if (parts.length >= 3 && parts.length <= 7 && parts[0].equals("BBO1")) {
         try {
            int flags = Integer.parseInt(parts[1]);
            int pct = Integer.parseInt(parts[2]);
            int inten = parts.length >= 4 ? Integer.parseInt(parts[3]) : 100;
            int pScl = parts.length >= 5 ? Integer.parseInt(parts[4]) : 100;
            int rDist = parts.length >= 6 ? Integer.parseInt(parts[5]) : 24;
            int amt = parts.length >= 7 ? Integer.parseInt(parts[6]) : 100;
            if (flags >= 0
               && flags <= 255
               && pct >= 0
               && pct <= 100
               && inten >= 10
               && inten <= 200
               && pScl >= 50
               && pScl <= 300
               && rDist >= 8
               && rDist <= 64
               && amt >= 0
               && amt <= 300) {
               boolean overlay = parts.length == 3 || (flags & 64) != 0;
               boolean trails = (flags & 128) != 0;
               return new BloodPreset(
                  (flags & 1) != 0,
                  (flags & 2) != 0,
                  (flags & 4) != 0,
                  (flags & 8) != 0,
                  (flags & 16) != 0,
                  (flags & 32) != 0,
                  overlay,
                  trails,
                  pct / 100.0F,
                  inten / 100.0F,
                  pScl / 100.0F,
                  rDist,
                  amt / 100.0F
               );
            } else {
               return null;
            }
         } catch (NumberFormatException e) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static BloodPreset fromConfig() {
      return new BloodPreset(
         (Boolean)BloodConfig.CLIENT.dripParticles.get(),
         (Boolean)BloodConfig.CLIENT.vignette.get(),
         (Boolean)BloodConfig.CLIENT.screenSplats.get(),
         (Boolean)BloodConfig.CLIENT.groundPools.get(),
         (Boolean)BloodConfig.CLIENT.wallSplats.get(),
         (Boolean)BloodConfig.CLIENT.bloodyWeapons.get(),
         (Boolean)BloodConfig.CLIENT.overlayLayerBlood.get(),
         (Boolean)BloodConfig.CLIENT.bloodTrails.get(),
         ((Double)BloodConfig.CLIENT.vignetteMaxAlpha.get()).floatValue(),
         ((Double)BloodConfig.CLIENT.bloodIntensity.get()).floatValue(),
         ((Double)BloodConfig.CLIENT.dripParticleScale.get()).floatValue(),
         (Integer)BloodConfig.CLIENT.woundRenderDistance.get(),
         ((Double)BloodConfig.CLIENT.bloodAmount.get()).floatValue()
      );
   }

   public void applyToConfig() {
      BloodConfig.CLIENT.dripParticles.set(this.dripParticles);
      BloodConfig.CLIENT.vignette.set(this.vignette);
      BloodConfig.CLIENT.screenSplats.set(this.screenSplats);
      BloodConfig.CLIENT.groundPools.set(this.groundPools);
      BloodConfig.CLIENT.wallSplats.set(this.wallSplats);
      BloodConfig.CLIENT.bloodyWeapons.set(this.bloodyWeapons);
      BloodConfig.CLIENT.overlayLayerBlood.set(this.overlayBlood);
      BloodConfig.CLIENT.bloodTrails.set(this.bloodTrails);
      BloodConfig.CLIENT.vignetteMaxAlpha.set((double)this.vignetteAlpha);
      BloodConfig.CLIENT.bloodIntensity.set((double)this.intensity);
      BloodConfig.CLIENT.dripParticleScale.set((double)this.particleScale);
      BloodConfig.CLIENT.woundRenderDistance.set(this.renderDistance);
      BloodConfig.CLIENT.bloodAmount.set((double)this.bloodAmount);
      BloodConfig.CLIENT_SPEC.save();
   }
}
