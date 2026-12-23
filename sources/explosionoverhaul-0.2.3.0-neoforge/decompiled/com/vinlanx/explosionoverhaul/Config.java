package com.vinlanx.explosionoverhaul;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.EnumValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;
import org.apache.commons.lang3.tuple.Pair;

public class Config {
   public static final ModConfigSpec CLIENT_SPEC;
   public static final Config.Client CLIENT;
   public static final ModConfigSpec COMMON_SPEC;
   public static final Config.Common COMMON;

   public static boolean isFirstLaunch() {
      if ((Boolean)CLIENT.firstLaunchComplete.get()) {
         return false;
      }

      try {
         Boolean fileVal = readFirstLaunchFromFile();
         if (fileVal != null && fileVal) {
            CLIENT.firstLaunchComplete.set(true);
            return false;
         }
      } catch (Exception var1) {
      }

      return true;
   }

   public static void markFirstLaunchComplete() {
      CLIENT.firstLaunchComplete.set(true);
      CLIENT_SPEC.save();
   }

   private static Boolean readFirstLaunchFromFile() {
      Path configPath = FMLPaths.CONFIGDIR.get().resolve("explosionoverhaul").resolve("explosionoverhaul-client.toml");
      if (!Files.exists(configPath)) {
         return null;
      }

      String line;
      try (BufferedReader reader = Files.newBufferedReader(configPath)) {
         while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.startsWith("firstLaunchComplete")) {
               int eq = trimmed.indexOf(61);
               if (eq > 0) {
                  String val = trimmed.substring(eq + 1).trim();
                  if (val.startsWith("\"") && val.endsWith("\"")) {
                     val = val.substring(1, val.length() - 1);
                  }

                  return Boolean.parseBoolean(val);
               }
            }
         }
      } catch (IOException var9) {
      }

      return null;
   }

   static {
      Pair<Config.Client, ModConfigSpec> clientSpecPair = new Builder().configure(Config.Client::new);
      CLIENT_SPEC = (ModConfigSpec)clientSpecPair.getRight();
      CLIENT = (Config.Client)clientSpecPair.getLeft();
      Pair<Config.Common, ModConfigSpec> commonSpecPair = new Builder().configure(Config.Common::new);
      COMMON_SPEC = (ModConfigSpec)commonSpecPair.getRight();
      COMMON = (Config.Common)commonSpecPair.getLeft();
   }

   public static class Client {
      public final EnumValue<Config.Client.GlowTextureQuality> glowTextureQuality;
      public final EnumValue<Config.Client.ParticleRenderMode> particleRenderMode;
      public final DoubleValue particleSizeScale;
      public final BooleanValue firstLaunchComplete;
      public final BooleanValue enableGroundDustEffect;
      public final DoubleValue groundDustQuality;
      public final IntValue groundDustRaycastFrequency;
      public final BooleanValue enableGroundMistEffect;
      public final DoubleValue groundMistQuality;
      public final IntValue groundMistRaycastFrequency;
      public final BooleanValue enableExplosionParticles;
      public final BooleanValue enablePlasmaParticles;
      public final BooleanValue enablePlasmaSmokeTrail;
      public final DoubleValue plasmaSmokeFrequency;
      public final IntValue plasmaSmokeCount;
      public final BooleanValue enableFlashEffect;
      public final DoubleValue flashMaxOpacity;
      public final BooleanValue enableLineSparks;
      public final DoubleValue lineSparkAmountMultiplier;
      public final BooleanValue enableCameraShake;
      public final DoubleValue cameraShakeAmplifier;
      public final BooleanValue enableShockwaveEffect;
      public final BooleanValue showWindControls;
      public final DoubleValue windVisualizationOpacity;
      public final BooleanValue enableWindEffect;
      public final DoubleValue windSpeedMultiplier;
      public final BooleanValue enableConcussion;
      public final DoubleValue concussionDurationMultiplier;
      public final DoubleValue concussionChanceMultiplier;
      public final BooleanValue enableHeartbeatPulse;
      public final BooleanValue enableCameraSway;
      public final DoubleValue cameraSwayIntensity;
      public final BooleanValue enableDeafness;
      public final BooleanValue enableLowPass;
      public final DoubleValue deafnessChanceMultiplier;
      public final DoubleValue lowPassChanceMultiplier;
      public final BooleanValue showHeartbeatHUD;

      Client(Builder builder) {
         builder.comment("Visual effect settings (client-side only)").push("Render Settings");
         this.glowTextureQuality = builder.comment(
               new String[]{
                  "Quality of the main explosion fireball textures (glow, glow_2, sglow).",
                  "Lower quality (64p) can significantly improve performance on systems with less VRAM.",
                  "Requires a resource pack reload (F3+T) to apply the change."
               }
            )
            .defineEnum("glowTextureQuality", Config.Client.GlowTextureQuality.QUALITY_256);
         this.particleRenderMode = builder.comment(
               new String[]{
                  "Particle rendering system mode:",
                  "REALISTIC - Uses animated sprite sheets with complex textures (current system)",
                  "VANILA - Vanilla-like simple textures with color phases (better performance)"
               }
            )
            .defineEnum("particleRenderMode", Config.Client.ParticleRenderMode.VANILA);
         this.particleSizeScale = builder.comment(
               new String[]{
                  "Scales the size of all explosion particles across all render modes.", "1.0 = default size, 0.1 = 10% of default, 5.0 = 500% of default."
               }
            )
            .defineInRange("particleSizeScale", 1.0, 0.1, 5.0);
         this.firstLaunchComplete = builder.comment("Internal flag: marks whether the first-time setup screen has been shown.")
            .define("firstLaunchComplete", false);
         builder.comment("\nCore explosion visual effects");
         this.enableExplosionParticles = builder.comment(
               "Enables the main fiery glow particles (glow, glow_2, sglow). Disabling this can significantly improve performance."
            )
            .define("enableExplosionParticles", true);
         builder.comment("\nPlasma particle effects");
         this.enablePlasmaParticles = builder.comment("Enables or disables plasma sparks entirely.").define("enablePlasmaParticles", true);
         this.enablePlasmaSmokeTrail = builder.comment("Enables the smoke trail that follows plasma sparks.").define("enablePlasmaSmokeTrail", true);
         this.plasmaSmokeFrequency = builder.comment(
               "Frequency of plasma smoke spawning. 0.0 = no smoke, 0.7 = default chance (70%), 1.0 = always spawn smoke."
            )
            .defineInRange("plasmaSmokeFrequency", 0.25, 0.0, 1.0);
         this.plasmaSmokeCount = builder.comment("Number of smoke particles spawned per plasma particle tick. Default was 2.")
            .defineInRange("plasmaSmokeCount", 1, 0, 5);
         this.enableFlashEffect = builder.comment("Enables the flash overlay effect on explosions.").define("enableFlashEffect", true);
         this.flashMaxOpacity = builder.comment("Maximum opacity of the flash effect overlay. 0.0 = no flash, 1.0 = full opacity.")
            .defineInRange("flashMaxOpacity", 0.5, 0.0, 1.0);
         builder.comment("\nConfiguration for the electrical spark effects");
         this.enableLineSparks = builder.comment("Enables or disables the electrical line sparks that shoot out from explosions.")
            .define("enableLineSparks", true);
         this.lineSparkAmountMultiplier = builder.comment(
               new String[]{
                  "Multiplier for the number of sparks generated by an explosion.",
                  "0.0 = no sparks, 1.0 = default amount, 2.0 = double amount.",
                  "Higher values can impact performance."
               }
            )
            .defineInRange("lineSparkAmountMultiplier", 1.0, 0.0, 5.0);
         builder.comment("\nConfiguration for the ground dust cloud effect");
         this.enableGroundDustEffect = builder.comment("Enables or disables the dust cloud effect from explosions.").define("enableGroundDustEffect", true);
         this.groundDustQuality = builder.comment(
               new String[]{
                  "Quality of the dust cloud effect. Affects particle count and duration.",
                  "Lower values can improve performance on weaker PCs.",
                  "0.0 = minimum particles, 1.0 = default quality."
               }
            )
            .defineInRange("groundDustQuality", 1.0, 0.0, 1.0);
         this.groundDustRaycastFrequency = builder.comment(
               new String[]{
                  "Dust Propagation Quality. Controls how often dust particles check for the ground beneath them.",
                  "A value of 1 means every particle checks (highest quality, high performance cost).",
                  "A value of 10 means every 10th particle checks (default performance)."
               }
            )
            .defineInRange("groundDustRaycastFrequency", 10, 1, 20);
         builder.comment("\nConfiguration for the ground mist effect");
         this.enableGroundMistEffect = builder.comment("Enables or disables the mist cloud effect from explosions.").define("enableGroundMistEffect", true);
         this.groundMistQuality = builder.comment(
               new String[]{
                  "Quality of the mist cloud effect. Affects particle count and duration.",
                  "Lower values can improve performance on weaker PCs.",
                  "0.0 = minimum particles, 1.0 = default quality."
               }
            )
            .defineInRange("groundMistQuality", 1.0, 0.0, 1.0);
         this.groundMistRaycastFrequency = builder.comment(
               new String[]{
                  "Mist Propagation Quality. Controls how often mist particles check for the ground beneath them.",
                  "A value of 1 means every particle checks (highest quality, high performance cost).",
                  "A value of 10 means every 10th particle checks (default performance)."
               }
            )
            .defineInRange("groundMistRaycastFrequency", 10, 1, 20);
         builder.comment("\nConfiguration for the shockwave effect");
         this.enableShockwaveEffect = builder.comment("Enables or disables the shockwave particle effect from explosions.")
            .define("enableShockwaveEffect", true);
         builder.pop();
         builder.comment("\nCamera shake settings").push("Camera Shake");
         this.enableCameraShake = builder.comment("Enables or disables the camera shake effect from explosions.").define("enableCameraShake", true);
         this.cameraShakeAmplifier = builder.comment("Amplifier for the camera shake intensity. 0.0 = no shake, 1.0 = default, 10.0 = maximum shake.")
            .defineInRange("cameraShakeAmplifier", 1.0, 0.0, 10.0);
         builder.pop();
         builder.comment("\nWind Effect Settings").push("Wind System");
         this.enableWindEffect = builder.comment(
               new String[]{
                  "Enables or disables the wind effect that moves explosion particles (dust and glow).",
                  "When disabled, particles will not be affected by wind and will behave as they originally did."
               }
            )
            .define("enableWindEffect", true);
         this.windSpeedMultiplier = builder.comment(
               new String[]{
                  "Speed multiplier for the wind effect on particles.",
                  "1.0 = default wind speed, 1.5 = 50% faster, 2.0 = double speed.",
                  "Supports precise values like 1.01, 1.25, 1.75, etc.",
                  "Higher values make particles move faster in the wind direction."
               }
            )
            .defineInRange("windSpeedMultiplier", 1.0, 1.0, 2.0);
         builder.comment("\nWind Visualization").push("Wind Visualization");
         this.showWindControls = builder.comment(
               new String[]{
                  "Shows additional wind control information in debug screens or overlays.",
                  "This is a client-only visual setting that doesn't affect gameplay."
               }
            )
            .define("showWindControls", false);
         this.windVisualizationOpacity = builder.comment(
               new String[]{"Opacity of wind direction visualization effects (if any are implemented).", "0.0 = invisible, 1.0 = fully opaque."}
            )
            .defineInRange("windVisualizationOpacity", 0.3, 0.0, 1.0);
         builder.pop();
         builder.comment("\nConcussion Effect Settings").push("Concussion");
         this.enableConcussion = builder.comment("Enables or disables the concussion system (blur, deafness, heartbeat, etc.)")
            .define("enableConcussion", true);
         this.concussionDurationMultiplier = builder.comment("Multiplier for the duration of concussion effects.")
            .defineInRange("concussionDurationMultiplier", 1.0, 0.0, 5.0);
         this.concussionChanceMultiplier = builder.comment("General chance multiplier for all concussion effects.")
            .defineInRange("concussionChanceMultiplier", 1.0, 0.0, 5.0);
         this.enableHeartbeatPulse = builder.comment("Enables or disables the visual screen pulse and audio heartbeat (lub-dub).")
            .define("enableHeartbeatPulse", true);
         this.enableCameraSway = builder.comment("Enables or disables the camera sway (disorientation) effect.").define("enableCameraSway", true);
         this.cameraSwayIntensity = builder.comment("Intensity (radius) multiplier for camera sway.").defineInRange("cameraSwayIntensity", 1.0, 0.0, 5.0);
         this.enableDeafness = builder.comment("Enables or disables the high-pitched ringing (deafness) effect.").define("enableDeafness", true);
         this.enableLowPass = builder.comment("Enables or disables the low-pass (muffled sound) effect.").define("enableLowPass", true);
         this.deafnessChanceMultiplier = builder.comment("Multiplier for the chance of deafness occurring.")
            .defineInRange("deafnessChanceMultiplier", 1.0, 0.0, 5.0);
         this.lowPassChanceMultiplier = builder.comment("Multiplier for the chance of low-pass effect occurring.")
            .defineInRange("lowPassChanceMultiplier", 1.0, 0.0, 5.0);
         this.showHeartbeatHUD = builder.comment("Whether to show the Heartbeat BPM/BPS HUD in the top-right corner.").define("showHeartbeatHUD", false);
         builder.pop();
         builder.pop();
      }

      public enum GlowTextureQuality {
         QUALITY_256,
         QUALITY_64;
      }

      public enum ParticleRenderMode {
         REALISTIC,
         REALISTIC_2,
         VANILA;
      }
   }

   public static class Common {
      public final BooleanValue enablePlayerShake;
      public final DoubleValue playerShakeAmplifier;
      public final BooleanValue enableCraterDestruction;
      public final BooleanValue enableFallingBlocks;
      public final BooleanValue enableExplosionClustering;
      public final IntValue maxClusterPower;
      public final BooleanValue enableGlassBreaking;
      public final BooleanValue enableAsyncCrater;
      public final IntValue craterMaxThreads;
      public final IntValue craterApplyBlocksPerTick;
      public final IntValue craterMaxFallingBlocksPerTick;
      public final BooleanValue enableDirectChunkWrites;
      public final IntValue craterChunksPerTick;
      public final IntValue glassBreakingIntervalTicks;
      public final IntValue glassBlocksPerCycle;
      public final DoubleValue craterSizeMultiplier;
      public final DoubleValue craterCoreRatio;
      public final BooleanValue enableLampFlicker;
      public final IntValue lampFlickerSearchRadius;
      public final BooleanValue enableDripstoneFalling;
      public final IntValue dripstoneFallingSearchRadius;
      public final BooleanValue enableAdvancedSoundSpeed;
      public final Config.Common.Ambient ambient;
      public final Config.Common.Scan scan;

      Common(Builder builder) {
         builder.comment("Sound system settings").push("Sounds");
         this.enableAdvancedSoundSpeed = builder.comment("Enable advanced sound speed system for explosions. If disabled, sound always travels at 343 m/s.")
            .define("enableAdvancedSoundSpeed", false);
         builder.pop();
         builder.comment("\nPlayer shake settings").push("Player Shake");
         this.enablePlayerShake = builder.comment("Enables or disables the player shake effect from explosions.").define("enablePlayerShake", true);
         this.playerShakeAmplifier = builder.comment("Amplifier for the player shake intensity. 0.0 = no shake, 1.0 = default, 10.0 = maximum shake.")
            .defineInRange("playerShakeAmplifier", 1.0, 0.0, 10.0);
         builder.pop();
         builder.comment("Common settings that will be synced from server to client.").push("General");
         this.enableFallingBlocks = builder.comment(
               new String[]{
                  "Enables or disables blocks being launched from explosions.",
                  "If false, explosions will still destroy blocks but won't create falling block entities."
               }
            )
            .define("enableFallingBlocks", true);
         this.enableExplosionClustering = builder.comment(
               new String[]{
                  "Enables or disables the clustering of nearby explosives into a single, more powerful explosion.",
                  "If true, multiple TNT blocks/entities close together will merge into one explosion with increased power."
               }
            )
            .define("enableExplosionClustering", true);
         this.maxClusterPower = builder.comment(
               new String[]{
                  "Maximum total power for clustered TNT explosions.",
                  "4 = minimum (single TNT), 100 = default, 1000 = extreme (high crash risk).",
                  "WARNING: Values above 150 may cause rendering lag. Values above 500 risk game crashes."
               }
            )
            .defineInRange("maxClusterPower", 100, 4, 1000);
         this.enableDripstoneFalling = builder.comment("Enables or disables the falling effect for pointed dripstone near explosions.")
            .define("enableDripstoneFalling", true);
         this.enableCraterDestruction = builder.comment(
               new String[]{
                  "Enables or disables the destruction of blocks, creating craters.",
                  "If false, explosions will still cause visual and sound effects, but won't break blocks."
               }
            )
            .define("enableCraterDestruction", true);
         this.enableGlassBreaking = builder.comment("Enables or disables glass being shattered by the explosion's shockwave.")
            .define("enableGlassBreaking", true);
         this.enableLampFlicker = builder.comment("Enables or disables the flickering effect on Redstone Lamps near explosions.")
            .define("enableLampFlicker", true);
         builder.pop();
         builder.comment("\nDripstone Falling").push("Dripstone Falling");
         this.dripstoneFallingSearchRadius = builder.comment(
               new String[]{
                  "The radius around the explosion in which to search for pointed dripstone to fall.",
                  "Warning: High values on servers with many players and dripstones can cause lag."
               }
            )
            .defineInRange("dripstoneFallingSearchRadius", 50, 1, 100);
         builder.pop();
         builder.comment("\nFine-tuning for the glass breaking effect. High values can impact performance.").push("Glass Breaking");
         this.glassBreakingIntervalTicks = builder.comment(
               new String[]{
                  "The interval in game ticks between each glass breaking cycle.",
                  "1 tick = 0.05 seconds. Lower values make the effect smoother but use more server resources.",
                  "Default: 1"
               }
            )
            .defineInRange("glassBreakingIntervalTicks", 1, 1, 20);
         this.glassBlocksPerCycle = builder.comment(
               new String[]{
                  "The maximum number of glass blocks that can be broken in a single processing cycle.",
                  "This prevents server lag from massive explosions. Higher values can handle large glass structures better but may cause spikes.",
                  "Default: 70"
               }
            )
            .defineInRange("glassBlocksPerCycle", 70, 10, 500);
         builder.pop();
         builder.comment("\nCrater Customization").push("Crater Settings");
         this.craterSizeMultiplier = builder.comment(
               new String[]{
                  "Multiplier for the radius of the explosion crater.",
                  "Affects both crater size and the number of generated particles.",
                  "1.0 = default size."
               }
            )
            .defineInRange("craterSizeMultiplier", 1.0, 0.1, 50.0);
         this.craterCoreRatio = builder.comment(
               new String[]{
                  "For explosions with power 40+, this controls the shape of the crater.",
                  "Determines the size of the solid 'core' relative to the total radius.",
                  "0.1 = very ray-like, 0.95 = almost a perfect sphere.",
                  "Default: 0.7 (70%)"
               }
            )
            .defineInRange("craterCoreRatio", 0.7, 0.1, 0.95);
         builder.pop();
         int availableThreadsForCrater = Runtime.getRuntime().availableProcessors();
         int maxThreadsForSystemCrater = Math.min(32, availableThreadsForCrater);
         builder.comment("\nAsync crater pipeline (off-thread ray geometry + main-thread batched application)").push("Async Crater");
         this.enableAsyncCrater = builder.comment(
               new String[]{
                  "Enable the asynchronous crater pipeline.",
                  "Compute crater geometry off-thread and apply block changes in small batches per tick to keep TPS smooth on large explosions.",
                  "",
                  "WARNING: When asynchronous and multi-threaded mode is enabled - destruction of VS objects - does not work."
               }
            )
            .define("enableAsyncCrater", true);
         this.craterMaxThreads = builder.comment(
               new String[]{
                  "Maximum number of threads for off-thread crater geometry precomputation.",
                  "0 = Auto (use all available: " + availableThreadsForCrater + ")",
                  "1 = Single-threaded",
                  "2-" + maxThreadsForSystemCrater + " = Custom thread count for this system"
               }
            )
            .defineInRange("craterMaxThreads", 0, 0, maxThreadsForSystemCrater);
         this.craterApplyBlocksPerTick = builder.comment(
               new String[]{
                  "Maximum number of blocks to evaluate/apply per server tick when building a crater.",
                  "Higher values complete faster but can cause small TPS dips.",
                  "Lower values keep TPS flatter but take longer."
               }
            )
            .defineInRange("craterApplyBlocksPerTick", 50000, 0, 150000);
         this.craterMaxFallingBlocksPerTick = builder.comment(
               new String[]{
                  "Limit of falling block entities to spawn per tick during crater application (visual debris).",
                  "Set to 0 to disable spawning via the async pipeline."
               }
            )
            .defineInRange("craterMaxFallingBlocksPerTick", 500, 0, 2000);
         this.enableDirectChunkWrites = builder.comment(
               new String[]{
                  "Directly write block states into chunk sections during crater application (much faster).",
                  "When enabled, bypasses Level#setBlock and updates heightmaps/light manually.",
                  "Note: This skips Forge block events and neighbor updates."
               }
            )
            .define("enableDirectChunkWrites", true);
         this.craterChunksPerTick = builder.comment(
               new String[]{"Maximum number of chunks to process per tick when direct writes are enabled.", "Used along with block budget to smooth TPS."}
            )
            .defineInRange("craterChunksPerTick", 120, 0, 500);
         builder.pop();
         builder.comment("\nRedstone Lamp Flickering").push("Lamp Flickering");
         this.lampFlickerSearchRadius = builder.comment(
               new String[]{
                  "The radius around the player in which to search for lamps to flicker.",
                  "Warning: High values on servers with many players and lamps can cause lag."
               }
            )
            .defineInRange("lampFlickerSearchRadius", 50, 1, 100);
         builder.pop();
         this.ambient = new Config.Common.Ambient(builder);
         this.scan = new Config.Common.Scan(builder);
      }

      public static class Ambient {
         public final BooleanValue enableAmbientExplosions;
         public final IntValue minTimeBetweenExplosions;
         public final IntValue maxTimeBetweenExplosions;
         public final IntValue minExplosionDistance;
         public final IntValue maxExplosionDistance;
         public final DoubleValue maxAmbientExplosionPower;
         public final Config.Common.Ambient.Scenarios scenarios;
         public final Config.Common.Ambient.PowerTiers powerTiers;
         public final Config.Common.Ambient.SoundTypes soundTypes;

         Ambient(Builder builder) {
            builder.comment("Settings for the ambient explosion system, creating a 'battlefield' atmosphere.").push("Ambient");
            this.enableAmbientExplosions = builder.comment("Globally enables or disables the ambient explosion sound system.")
               .define("enableAmbientExplosions", false);
            this.minTimeBetweenExplosions = builder.comment("Minimum time in ticks between ambient explosion events (20 ticks = 1 second).")
               .defineInRange("minTimeBetweenExplosions", 1200, 100, 72000);
            this.maxTimeBetweenExplosions = builder.comment("Maximum time in ticks between ambient explosion events.")
               .defineInRange("maxTimeBetweenExplosions", 6000, 200, 72000);
            this.minExplosionDistance = builder.comment("Minimum distance in blocks from the player where an ambient sound can originate.")
               .defineInRange("minExplosionDistance", 501, 100, 10000);
            this.maxExplosionDistance = builder.comment("Maximum distance in blocks from the player where an ambient sound can originate.")
               .defineInRange("maxExplosionDistance", 5001, 200, 10000);
            this.maxAmbientExplosionPower = builder.comment("The maximum power a random 'Cataclysm' tier explosion can have.")
               .defineInRange("maxAmbientExplosionPower", 80.0, 40.0, 200.0);
            this.scenarios = new Config.Common.Ambient.Scenarios(builder);
            this.powerTiers = new Config.Common.Ambient.PowerTiers(builder);
            this.soundTypes = new Config.Common.Ambient.SoundTypes(builder);
            builder.pop();
         }

         public static class PowerTiers {
            public final IntValue tier1_weight;
            public final IntValue tier2_weight;
            public final IntValue tier3_weight;
            public final IntValue tier4_weight;
            public final IntValue tier5_weight;

            PowerTiers(Builder builder) {
               builder.comment(
                     new String[]{
                        "\nWeighted chances for explosion power tiers (for single and shelling events).",
                        "The chance for a tier is (its_weight / sum_of_all_weights). Set a weight to 0 to disable that tier."
                     }
                  )
                  .push("Power_Tiers_Weight");
               this.tier1_weight = builder.comment("Weight for 'Background Noise' (Power 1-4)").defineInRange("tier1_weight", 50, 0, 1000);
               this.tier2_weight = builder.comment("Weight for 'Local Skirmish' (Power 5-15)").defineInRange("tier2_weight", 25, 0, 1000);
               this.tier3_weight = builder.comment("Weight for 'Serious Battle' (Power 16-40)").defineInRange("tier3_weight", 15, 0, 1000);
               this.tier4_weight = builder.comment("Weight for 'Epicenter' (Power 41-80)").defineInRange("tier4_weight", 8, 0, 1000);
               this.tier5_weight = builder.comment("Weight for 'Cataclysm' (Power 81+)").defineInRange("tier5_weight", 2, 0, 1000);
               builder.pop();
            }
         }

         public static class Scenarios {
            public final IntValue singleExplosionWeight;
            public final IntValue chainReactionWeight;
            public final IntValue shellingWeight;
            public final IntValue minChainReactionShots;
            public final IntValue maxChainReactionShots;
            public final IntValue minTimeBetweenChainShots;
            public final IntValue maxTimeBetweenChainShots;
            public final IntValue minShellingDelay;
            public final IntValue maxShellingDelay;

            Scenarios(Builder builder) {
               builder.comment(
                     new String[]{
                        "\nConfiguration for different ambient event scenarios.", "The chance for a scenario is (its_weight / sum_of_all_scenario_weights)."
                     }
                  )
                  .push("Scenarios");
               this.singleExplosionWeight = builder.comment("Weight for a standard, single explosion event.")
                  .defineInRange("singleExplosionWeight", 70, 0, 1000);
               this.chainReactionWeight = builder.comment("Weight for a 'Chain Reaction' event (a series of increasingly powerful explosions).")
                  .defineInRange("chainReactionWeight", 15, 0, 1000);
               this.shellingWeight = builder.comment("Weight for an 'Artillery Shelling' event (a quiet shot followed by a delayed, loud impact).")
                  .defineInRange("shellingWeight", 15, 0, 1000);
               builder.comment("\nSettings for the 'Chain Reaction' scenario.").push("ChainReaction");
               this.minChainReactionShots = builder.defineInRange("minChainReactionShots", 3, 2, 20);
               this.maxChainReactionShots = builder.defineInRange("maxChainReactionShots", 7, 2, 20);
               this.minTimeBetweenChainShots = builder.defineInRange("minTimeBetweenChainShots", 10, 5, 200);
               this.maxTimeBetweenChainShots = builder.defineInRange("maxTimeBetweenChainShots", 40, 10, 400);
               builder.pop();
               builder.comment("\nSettings for the 'Artillery Shelling' scenario.").push("Shelling");
               this.minShellingDelay = builder.comment("Minimum delay in ticks between the 'shot' sound and the 'impact' sound (20 ticks = 1s).")
                  .defineInRange("minShellingDelay", 40, 20, 400);
               this.maxShellingDelay = builder.comment("Maximum delay in ticks between the 'shot' and 'impact' sounds.")
                  .defineInRange("maxShellingDelay", 140, 20, 400);
               builder.pop();
               builder.pop();
            }
         }

         public static class SoundTypes {
            public final BooleanValue enableSurfaceSounds;
            public final BooleanValue enableCaveSounds;
            public final BooleanValue enableAmbientCaveDust;

            SoundTypes(Builder builder) {
               builder.comment("\nEnable or disable specific types of ambient sound environments.").push("Sound_Types");
               this.enableSurfaceSounds = builder.comment("Surface: A clear explosion sound in an open area.").define("enableSurfaceSounds", true);
               this.enableCaveSounds = builder.comment("Cave: A loud, reverberating sound when both player and explosion are in a cave.")
                  .define("enableCaveSounds", true);
               this.enableAmbientCaveDust = builder.comment("If enabled, an ambient cave explosion will cause a visual dust effect to fall from the ceiling.")
                  .define("enableAmbientCaveDust", true);
               builder.pop();
            }
         }
      }

      public static class Scan {
         public final IntValue maxScanThreads;
         public final IntValue cpuUsagePercent;
         public final BooleanValue enableBlockIndexing;
         public final BooleanValue showScanProgressHUD;

         Scan(Builder builder) {
            int availableThreads = Runtime.getRuntime().availableProcessors();
            builder.comment(
                  new String[]{
                     "Settings for chunk scanning and block indexing system.",
                     "System detected: " + availableThreads + " CPU threads available",
                     "Configuration ranges are automatically adjusted for your system"
                  }
               )
               .push("Scan");
            int maxThreadsForSystem = Math.min(32, availableThreads);
            this.maxScanThreads = builder.comment(
                  new String[]{
                     "Maximum number of threads to use for chunk scanning.",
                     "Available range for your system: 0-" + maxThreadsForSystem + " threads",
                     "0 = Auto-detect (recommended): uses all " + availableThreads + " available threads",
                     "1 = Single-threaded (slowest but safest)",
                     "2-" + maxThreadsForSystem + " = Custom thread count for this system",
                     "Your system supports up to " + availableThreads + " concurrent threads"
                  }
               )
               .defineInRange("maxScanThreads", 0, 0, maxThreadsForSystem);
            this.cpuUsagePercent = builder.comment(
                  new String[]{
                     "How much CPU power to use for chunk scanning (1-100%).",
                     "100% = Maximum speed, uses all available threads intensively",
                     "50% = Balanced, leaves room for other server processes",
                     "25% = Conservative, minimal impact on server performance",
                     "Lower values add delays between chunk processing to reduce CPU load."
                  }
               )
               .defineInRange("cpuUsagePercent", 75, 1, 100);
            this.enableBlockIndexing = builder.comment(
                  new String[]{
                     "Enables or disables the block indexing system.",
                     "When enabled, chunks are automatically scanned for Redstone Lamps and Pointed Dripstone.",
                     "When disabled, only manual registration/unregistration of blocks will occur.",
                     "This affects Redstone Lamp flickering and Pointed Dripstone falling effects near explosions."
                  }
               )
               .define("enableBlockIndexing", true);
            this.showScanProgressHUD = builder.comment(
                  new String[]{
                     "Controls visibility of the scanning progress HUD.",
                     "When disabled, no progress bar will be shown even if scanning is enabled.",
                     "Shows percentage of chunks scanned during world initialization and automatically hides when complete."
                  }
               )
               .define("showScanProgressHUD", true);
            builder.pop();
         }
      }
   }
}
