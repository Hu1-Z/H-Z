package tailorworks.betterbloodoverlay_1_20_1;

public class BloodVisuals {
   private static volatile BloodPreset override;

   public static void setOverride(BloodPreset preset) {
      override = preset;
   }

   public static void clearOverride() {
      override = null;
   }

   public static boolean hasOverride() {
      return override != null;
   }

   public static boolean dripParticles() {
      BloodPreset o = override;
      return o != null ? o.dripParticles() : (Boolean)BloodConfig.CLIENT.dripParticles.get();
   }

   public static boolean vignette() {
      BloodPreset o = override;
      return o != null ? o.vignette() : (Boolean)BloodConfig.CLIENT.vignette.get();
   }

   public static boolean screenSplats() {
      BloodPreset o = override;
      return o != null ? o.screenSplats() : (Boolean)BloodConfig.CLIENT.screenSplats.get();
   }

   public static boolean bloodScreen() {
      return (Boolean)BloodConfig.CLIENT.bloodScreen.get();
   }

   public static boolean bloodWriting() {
      return (Boolean)BloodConfig.CLIENT.bloodWriting.get();
   }

   public static boolean groundPools() {
      BloodPreset o = override;
      return o != null ? o.groundPools() : (Boolean)BloodConfig.CLIENT.groundPools.get();
   }

   public static boolean wallSplats() {
      BloodPreset o = override;
      return o != null ? o.wallSplats() : (Boolean)BloodConfig.CLIENT.wallSplats.get();
   }

   public static boolean bloodyWeapons() {
      BloodPreset o = override;
      return o != null ? o.bloodyWeapons() : (Boolean)BloodConfig.CLIENT.bloodyWeapons.get();
   }

   public static float vignetteMaxAlpha() {
      BloodPreset o = override;
      return o != null ? o.vignetteAlpha() : ((Double)BloodConfig.CLIENT.vignetteMaxAlpha.get()).floatValue();
   }

   public static float particleScale() {
      BloodPreset o = override;
      return o != null ? o.particleScale() : ((Double)BloodConfig.CLIENT.dripParticleScale.get()).floatValue();
   }

   public static boolean overlayBlood() {
      BloodPreset o = override;
      return o != null ? o.overlayBlood() : (Boolean)BloodConfig.CLIENT.overlayLayerBlood.get();
   }

   public static boolean bloodTrails() {
      BloodPreset o = override;
      return o != null ? o.bloodTrails() : (Boolean)BloodConfig.CLIENT.bloodTrails.get();
   }

   public static int renderDistance() {
      BloodPreset o = override;
      return o != null ? o.renderDistance() : (Integer)BloodConfig.CLIENT.woundRenderDistance.get();
   }

   public static float bloodIntensity() {
      BloodPreset o = override;
      return o != null ? o.intensity() : ((Double)BloodConfig.CLIENT.bloodIntensity.get()).floatValue();
   }

   public static float bloodAmount() {
      BloodPreset o = override;
      return o != null ? o.bloodAmount() : ((Double)BloodConfig.CLIENT.bloodAmount.get()).floatValue();
   }

   public static float bloodLifetime() {
      return ((Double)BloodConfig.CLIENT.bloodLifetime.get()).floatValue();
   }

   public static boolean epicFightWounds() {
      return (Boolean)BloodConfig.CLIENT.epicFightWounds.get();
   }

   public static boolean healSmoke() {
      return (Boolean)BloodConfig.CLIENT.healSmoke.get();
   }

   public static boolean meleeKillFeedback() {
      return (Boolean)BloodConfig.CLIENT.meleeKillFeedback.get();
   }

   public static float limbChance(Limb limb) {
      double pct = switch (limb) {
         case HEAD -> BloodConfig.CLIENT.limbHead.get();
         case TORSO -> BloodConfig.CLIENT.limbTorso.get();
         case LEFT_ARM -> BloodConfig.CLIENT.limbLeftArm.get();
         case RIGHT_ARM -> BloodConfig.CLIENT.limbRightArm.get();
         case LEFT_LEG -> BloodConfig.CLIENT.limbLeftLeg.get();
         case RIGHT_LEG -> BloodConfig.CLIENT.limbRightLeg.get();
      };
      return (float)(pct / 100.0);
   }
}
