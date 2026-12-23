package dev.rilith.swinginglanterns.config;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import dev.rilith.swinginglanterns.SwingingLanterns;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

public final class LanternConfig {
   public static final boolean PHYSICS_OPTIONS_ENABLED = true;
   public static final boolean PLAYER_PASS_THROUGH_OPTION_ENABLED = true;
   public static final boolean DEBUG_OVERLAY_OPTION_ENABLED = false;
   private static final Set<String> PHYSICS_OPTION_FIELDS = Set.of(
      "physicsEnabled",
      "physicsBlockHitImpulse",
      "physicsHitKnockbackPerLevel",
      "physicsRemotePlayerHits",
      "physicsAuroraWallLanterns",
      "physicsMacawsWallLanterns",
      "physicsPendulumGravity",
      "physicsPendulumDamping",
      "physicsChainVelocityToRelativeLag",
      "physicsLanternRelativeDampingMultiplier",
      "physicsHandHitOscillationDecayPerTick",
      "physicsHandHitDampingMinScale",
      "physicsHandHitRelativeDampingMinScale",
      "physicsWakeTicks",
      "physicsExplosionBurstEnabled",
      "physicsExplosionBurstForce",
      "physicsExplosionBurstRadius",
      "physicsSimulationDistance"
   );
   private static final String PASS_THROUGH_FIELD = "playerPassThroughLanternColliders";
   private static final String DEBUG_OVERLAY_FIELD = "debugOverlayKeybindEnabled";
   private static final Gson GSON = buildGson();
   static final Path CONFIG_DIR = Path.of("config", "swinginglanterns");
   private static final Path CONFIG_PATH = CONFIG_DIR.resolve("swinginglanterns.json");
   private static final Path LEGACY_CONFIG_PATH = Path.of("config", "swinginglanterns.json");
   private static final int CURRENT_VERSION = 26;
   private static final String[] CLIENT_ONLY_KEYS = new String[]{
      "amplitudeX",
      "amplitudeZ",
      "yawAmplitude",
      "spinAmplitude",
      "speed",
      "windSmoothing",
      "windRotationMultiplier",
      "windDirectionalLean",
      "hitSwingForceMultiplier",
      "physicsEnabled",
      "physicsBlockHitImpulse",
      "physicsHitKnockbackPerLevel",
      "physicsRemotePlayerHits",
      "physicsAuroraWallLanterns",
      "physicsMacawsWallLanterns",
      "physicsPendulumGravity",
      "physicsPendulumDamping",
      "physicsChainVelocityToRelativeLag",
      "physicsLanternRelativeDampingMultiplier",
      "physicsHandHitOscillationDecayPerTick",
      "physicsHandHitDampingMinScale",
      "physicsHandHitRelativeDampingMinScale",
      "physicsWakeTicks",
      "physicsExplosionBurstEnabled",
      "physicsExplosionBurstForce",
      "physicsExplosionBurstRadius",
      "physicsSimulationDistance",
      "windSwingChains",
      "windMoveIndoors",
      "windWeatherBoostIndoors",
      "windIndoorIntensity",
      "windIndoorSpeed",
      "windNightBoost",
      "windSnowBoost",
      "windRaycastLength",
      "windSkylightCheck",
      "windSampleRate",
      "windExposureTransitionSeconds",
      "debugOverlayKeybindEnabled",
      "performanceOverlayKeybindEnabled",
      "weatherEffectMode"
   };
   public static final float DEFAULT_WIND_SNOW_BOOST = 0.1F;
   public static final float MAX_WIND_ROTATION_MULTIPLIER = 2.0F;
   public static final float MAX_HIT_SWING_FORCE_MULTIPLIER = 2.0F;
   public static final float DEFAULT_HIT_SWING_FORCE_MULTIPLIER = 1.0F;
   public static final boolean DEFAULT_PHYSICS_ENABLED = true;
   public static final float DEFAULT_PHYSICS_BLOCK_HIT_IMPULSE = 4.6F;
   public static final float DEFAULT_PHYSICS_PENDULUM_GRAVITY = 1.36F;
   public static final float DEFAULT_PHYSICS_PENDULUM_DAMPING = 0.058F;
   public static final float DEFAULT_PHYSICS_CHAIN_VELOCITY_TO_RELATIVE_LAG = 0.043F;
   public static final float DEFAULT_PHYSICS_LANTERN_RELATIVE_DAMPING_MULTIPLIER = 0.96F;
   public static final float DEFAULT_PHYSICS_HAND_HIT_OSCILLATION_DECAY_PER_TICK = 0.0055F;
   public static final float DEFAULT_PHYSICS_HAND_HIT_DAMPING_MIN_SCALE = 0.3F;
   public static final float DEFAULT_PHYSICS_HAND_HIT_RELATIVE_DAMPING_MIN_SCALE = 0.28F;
   public static final int DEFAULT_PHYSICS_WAKE_TICKS = 140;
   public static final boolean DEFAULT_PHYSICS_EXPLOSION_BURST_ENABLED = true;
   public static final float DEFAULT_PHYSICS_EXPLOSION_BURST_FORCE = 1.0F;
   public static final float DEFAULT_PHYSICS_EXPLOSION_BURST_RADIUS = 1.0F;
   public static final float MIN_PHYSICS_EXPLOSION_BURST_SCALE = 0.0F;
   public static final float MAX_PHYSICS_EXPLOSION_BURST_SCALE = 3.0F;
   public static final int DEFAULT_PHYSICS_SIMULATION_DISTANCE = 64;
   public static final int MIN_PHYSICS_SIMULATION_DISTANCE = 16;
   public static final int MAX_PHYSICS_SIMULATION_DISTANCE = 256;
   public static final float MIN_PHYSICS_BLOCK_HIT_IMPULSE = 0.5F;
   public static final float MAX_PHYSICS_BLOCK_HIT_IMPULSE = 9.0F;
   public static final float DEFAULT_PHYSICS_HIT_KNOCKBACK_PER_LEVEL = 2.75F;
   public static final float MIN_PHYSICS_HIT_KNOCKBACK_PER_LEVEL = 0.0F;
   public static final float MAX_PHYSICS_HIT_KNOCKBACK_PER_LEVEL = 5.0F;
   public static final boolean DEFAULT_PHYSICS_REMOTE_PLAYER_HITS = true;
   public static final boolean DEFAULT_PHYSICS_AURORA_WALL_LANTERNS = true;
   public static final boolean DEFAULT_PHYSICS_MACAWS_WALL_LANTERNS = true;
   public static final float MIN_PHYSICS_PENDULUM_GRAVITY = 0.3F;
   public static final float MAX_PHYSICS_PENDULUM_GRAVITY = 3.0F;
   public static final float MIN_PHYSICS_PENDULUM_DAMPING = 0.01F;
   public static final float MAX_PHYSICS_PENDULUM_DAMPING = 0.25F;
   public static final float MIN_PHYSICS_CHAIN_VELOCITY_TO_RELATIVE_LAG = 0.0F;
   public static final float MAX_PHYSICS_CHAIN_VELOCITY_TO_RELATIVE_LAG = 0.15F;
   public static final float MIN_PHYSICS_LANTERN_RELATIVE_DAMPING_MULTIPLIER = 0.25F;
   public static final float MAX_PHYSICS_LANTERN_RELATIVE_DAMPING_MULTIPLIER = 1.5F;
   public static final float MIN_PHYSICS_HAND_HIT_OSCILLATION_DECAY_PER_TICK = 0.001F;
   public static final float MAX_PHYSICS_HAND_HIT_OSCILLATION_DECAY_PER_TICK = 0.04F;
   public static final float MIN_PHYSICS_HAND_HIT_DAMPING_MIN_SCALE = 0.1F;
   public static final float MAX_PHYSICS_HAND_HIT_DAMPING_MIN_SCALE = 1.0F;
   public static final float MIN_PHYSICS_HAND_HIT_RELATIVE_DAMPING_MIN_SCALE = 0.1F;
   public static final float MAX_PHYSICS_HAND_HIT_RELATIVE_DAMPING_MIN_SCALE = 1.0F;
   public static final int MIN_PHYSICS_WAKE_TICKS = 20;
   public static final int MAX_PHYSICS_WAKE_TICKS = 400;
   public int schemaVersion = 26;
   public float amplitudeX = 4.0F;
   public float amplitudeZ = 2.5F;
   public float yawAmplitude = 1.3F;
   public float spinAmplitude = 0.6F;
   public float speed = 1.0F;
   public float windSmoothing = 0.12F;
   public float windRotationMultiplier = 1.0F;
   public float windDirectionalLean = 1.7F;
   public float hitSwingForceMultiplier = 1.0F;
   public boolean physicsEnabled = true;
   public float physicsBlockHitImpulse = 4.6F;
   public float physicsHitKnockbackPerLevel = 2.75F;
   public boolean physicsRemotePlayerHits = true;
   public boolean physicsAuroraWallLanterns = true;
   public boolean physicsMacawsWallLanterns = true;
   public float physicsPendulumGravity = 1.36F;
   public float physicsPendulumDamping = 0.058F;
   public float physicsChainVelocityToRelativeLag = 0.043F;
   public float physicsLanternRelativeDampingMultiplier = 0.96F;
   public float physicsHandHitOscillationDecayPerTick = 0.0055F;
   public float physicsHandHitDampingMinScale = 0.3F;
   public float physicsHandHitRelativeDampingMinScale = 0.28F;
   public int physicsWakeTicks = 140;
   public boolean physicsExplosionBurstEnabled = true;
   public float physicsExplosionBurstForce = 1.0F;
   public float physicsExplosionBurstRadius = 1.0F;
   public int physicsSimulationDistance = 64;
   public static final boolean DEFAULT_PLAYER_PASS_THROUGH = true;
   public boolean playerPassThroughLanternColliders = true;
   public boolean windSwingChains = true;
   public boolean windMoveIndoors = true;
   public boolean windWeatherBoostIndoors = false;
   public float windIndoorIntensity = 0.2F;
   public float windIndoorSpeed = 0.7F;
   public boolean windNightBoost = false;
   public float windSnowBoost = 0.1F;
   public float windRaycastLength = 12.0F;
   public boolean windSkylightCheck = true;
   public LanternConfig.WindSampleRate windSampleRate = LanternConfig.WindSampleRate.MEDIUM;
   public float windExposureTransitionSeconds = 2.0F;
   public boolean debugOverlayKeybindEnabled = false;
   public boolean performanceOverlayKeybindEnabled = false;
   public LanternConfig.WeatherEffectMode weatherEffectMode = LanternConfig.WeatherEffectMode.OUTDOOR_ONLY;

   static Gson buildGson() {
      ExclusionStrategy disabledFeatureFields = new ExclusionStrategy() {
         public boolean shouldSkipField(FieldAttributes field) {
            String name = field.getName();
            return "debugOverlayKeybindEnabled".equals(name);
         }

         public boolean shouldSkipClass(Class<?> type) {
            return false;
         }
      };
      return new GsonBuilder()
         .setPrettyPrinting()
         .addSerializationExclusionStrategy(disabledFeatureFields)
         .addDeserializationExclusionStrategy(disabledFeatureFields)
         .create();
   }

   public void resetToDefaults() {
      this.schemaVersion = 26;
      this.amplitudeX = 4.0F;
      this.amplitudeZ = 2.5F;
      this.yawAmplitude = 1.3F;
      this.spinAmplitude = 0.6F;
      this.speed = 1.0F;
      this.windSmoothing = 0.12F;
      this.windRotationMultiplier = 1.0F;
      this.windDirectionalLean = 1.7F;
      this.hitSwingForceMultiplier = 1.0F;
      this.physicsEnabled = true;
      this.physicsBlockHitImpulse = 4.6F;
      this.physicsHitKnockbackPerLevel = 2.75F;
      this.physicsRemotePlayerHits = true;
      this.physicsAuroraWallLanterns = true;
      this.physicsMacawsWallLanterns = true;
      this.physicsPendulumGravity = 1.36F;
      this.physicsPendulumDamping = 0.058F;
      this.physicsChainVelocityToRelativeLag = 0.043F;
      this.physicsLanternRelativeDampingMultiplier = 0.96F;
      this.physicsHandHitOscillationDecayPerTick = 0.0055F;
      this.physicsHandHitDampingMinScale = 0.3F;
      this.physicsHandHitRelativeDampingMinScale = 0.28F;
      this.physicsWakeTicks = 140;
      this.physicsExplosionBurstEnabled = true;
      this.physicsExplosionBurstForce = 1.0F;
      this.physicsExplosionBurstRadius = 1.0F;
      this.physicsSimulationDistance = 64;
      this.playerPassThroughLanternColliders = true;
      this.windSwingChains = true;
      this.windMoveIndoors = true;
      this.windWeatherBoostIndoors = false;
      this.windIndoorIntensity = 0.2F;
      this.windIndoorSpeed = 0.7F;
      this.windNightBoost = false;
      this.windSnowBoost = 0.1F;
      this.windRaycastLength = 12.0F;
      this.windSkylightCheck = true;
      this.windSampleRate = LanternConfig.WindSampleRate.MEDIUM;
      this.windExposureTransitionSeconds = 2.0F;
      this.debugOverlayKeybindEnabled = false;
      this.performanceOverlayKeybindEnabled = false;
      this.weatherEffectMode = LanternConfig.WeatherEffectMode.OUTDOOR_ONLY;
   }

   public void copyFrom(LanternConfig other) {
      this.schemaVersion = other.schemaVersion;
      this.amplitudeX = other.amplitudeX;
      this.amplitudeZ = other.amplitudeZ;
      this.yawAmplitude = other.yawAmplitude;
      this.spinAmplitude = other.spinAmplitude;
      this.speed = other.speed;
      this.windSmoothing = other.windSmoothing;
      this.windRotationMultiplier = other.windRotationMultiplier;
      this.windDirectionalLean = other.windDirectionalLean;
      this.hitSwingForceMultiplier = other.hitSwingForceMultiplier;
      this.physicsEnabled = other.physicsEnabled;
      this.physicsBlockHitImpulse = other.physicsBlockHitImpulse;
      this.physicsHitKnockbackPerLevel = other.physicsHitKnockbackPerLevel;
      this.physicsRemotePlayerHits = other.physicsRemotePlayerHits;
      this.physicsAuroraWallLanterns = other.physicsAuroraWallLanterns;
      this.physicsMacawsWallLanterns = other.physicsMacawsWallLanterns;
      this.physicsPendulumGravity = other.physicsPendulumGravity;
      this.physicsPendulumDamping = other.physicsPendulumDamping;
      this.physicsChainVelocityToRelativeLag = other.physicsChainVelocityToRelativeLag;
      this.physicsLanternRelativeDampingMultiplier = other.physicsLanternRelativeDampingMultiplier;
      this.physicsHandHitOscillationDecayPerTick = other.physicsHandHitOscillationDecayPerTick;
      this.physicsHandHitDampingMinScale = other.physicsHandHitDampingMinScale;
      this.physicsHandHitRelativeDampingMinScale = other.physicsHandHitRelativeDampingMinScale;
      this.physicsWakeTicks = other.physicsWakeTicks;
      this.physicsExplosionBurstEnabled = other.physicsExplosionBurstEnabled;
      this.physicsExplosionBurstForce = other.physicsExplosionBurstForce;
      this.physicsExplosionBurstRadius = other.physicsExplosionBurstRadius;
      this.physicsSimulationDistance = other.physicsSimulationDistance;
      this.playerPassThroughLanternColliders = other.playerPassThroughLanternColliders;
      this.windSwingChains = other.windSwingChains;
      this.windMoveIndoors = other.windMoveIndoors;
      this.windWeatherBoostIndoors = other.windWeatherBoostIndoors;
      this.windIndoorIntensity = other.windIndoorIntensity;
      this.windIndoorSpeed = other.windIndoorSpeed;
      this.windNightBoost = other.windNightBoost;
      this.windSnowBoost = other.windSnowBoost;
      this.windRaycastLength = other.windRaycastLength;
      this.windSkylightCheck = other.windSkylightCheck;
      this.windSampleRate = other.windSampleRate;
      this.windExposureTransitionSeconds = other.windExposureTransitionSeconds;
      this.debugOverlayKeybindEnabled = other.debugOverlayKeybindEnabled;
      this.performanceOverlayKeybindEnabled = other.performanceOverlayKeybindEnabled;
      this.weatherEffectMode = other.weatherEffectMode;
   }

   public LanternConfig copy() {
      LanternConfig copy = new LanternConfig();
      copy.copyFrom(this);
      return copy;
   }

   public boolean contentEquals(LanternConfig other) {
      return other == this
         ? true
         : other != null
            && this.schemaVersion == other.schemaVersion
            && Float.compare(this.amplitudeX, other.amplitudeX) == 0
            && Float.compare(this.amplitudeZ, other.amplitudeZ) == 0
            && Float.compare(this.yawAmplitude, other.yawAmplitude) == 0
            && Float.compare(this.spinAmplitude, other.spinAmplitude) == 0
            && Float.compare(this.speed, other.speed) == 0
            && Float.compare(this.windSmoothing, other.windSmoothing) == 0
            && Float.compare(this.windRotationMultiplier, other.windRotationMultiplier) == 0
            && Float.compare(this.windDirectionalLean, other.windDirectionalLean) == 0
            && Float.compare(this.hitSwingForceMultiplier, other.hitSwingForceMultiplier) == 0
            && this.physicsEnabled == other.physicsEnabled
            && Float.compare(this.physicsBlockHitImpulse, other.physicsBlockHitImpulse) == 0
            && Float.compare(this.physicsHitKnockbackPerLevel, other.physicsHitKnockbackPerLevel) == 0
            && this.physicsRemotePlayerHits == other.physicsRemotePlayerHits
            && this.physicsAuroraWallLanterns == other.physicsAuroraWallLanterns
            && this.physicsMacawsWallLanterns == other.physicsMacawsWallLanterns
            && Float.compare(this.physicsPendulumGravity, other.physicsPendulumGravity) == 0
            && Float.compare(this.physicsPendulumDamping, other.physicsPendulumDamping) == 0
            && Float.compare(this.physicsChainVelocityToRelativeLag, other.physicsChainVelocityToRelativeLag) == 0
            && Float.compare(this.physicsLanternRelativeDampingMultiplier, other.physicsLanternRelativeDampingMultiplier) == 0
            && Float.compare(this.physicsHandHitOscillationDecayPerTick, other.physicsHandHitOscillationDecayPerTick) == 0
            && Float.compare(this.physicsHandHitDampingMinScale, other.physicsHandHitDampingMinScale) == 0
            && Float.compare(this.physicsHandHitRelativeDampingMinScale, other.physicsHandHitRelativeDampingMinScale) == 0
            && this.physicsWakeTicks == other.physicsWakeTicks
            && this.physicsExplosionBurstEnabled == other.physicsExplosionBurstEnabled
            && Float.compare(this.physicsExplosionBurstForce, other.physicsExplosionBurstForce) == 0
            && Float.compare(this.physicsExplosionBurstRadius, other.physicsExplosionBurstRadius) == 0
            && this.physicsSimulationDistance == other.physicsSimulationDistance
            && this.playerPassThroughLanternColliders == other.playerPassThroughLanternColliders
            && this.windSwingChains == other.windSwingChains
            && this.windMoveIndoors == other.windMoveIndoors
            && this.windWeatherBoostIndoors == other.windWeatherBoostIndoors
            && Float.compare(this.windIndoorIntensity, other.windIndoorIntensity) == 0
            && Float.compare(this.windIndoorSpeed, other.windIndoorSpeed) == 0
            && this.windNightBoost == other.windNightBoost
            && Float.compare(this.windSnowBoost, other.windSnowBoost) == 0
            && Float.compare(this.windRaycastLength, other.windRaycastLength) == 0
            && this.windSkylightCheck == other.windSkylightCheck
            && this.windSampleRate == other.windSampleRate
            && Float.compare(this.windExposureTransitionSeconds, other.windExposureTransitionSeconds) == 0
            && this.debugOverlayKeybindEnabled == other.debugOverlayKeybindEnabled
            && this.performanceOverlayKeybindEnabled == other.performanceOverlayKeybindEnabled
            && this.weatherEffectMode == other.weatherEffectMode;
   }

   public static LanternConfig load() {
      JsonObject rawJson = null;
      boolean changed = false;
      LanternConfig cfg = null;
      Path loadPath = CONFIG_PATH;
      boolean legacyLoaded = false;
      if (!Files.exists(CONFIG_PATH) && Files.exists(LEGACY_CONFIG_PATH)) {
         loadPath = LEGACY_CONFIG_PATH;
         legacyLoaded = true;
      }

      if (Files.exists(loadPath)) {
         try (Reader reader = Files.newBufferedReader(loadPath)) {
            rawJson = JsonParser.parseReader(reader).getAsJsonObject();
            cfg = (LanternConfig)GSON.fromJson(rawJson, LanternConfig.class);
            if (cfg != null) {
               changed = applyMissingDefaults(cfg, rawJson);
               if (isDedicatedServerEnvironment() && hasClientOnlyEntries(rawJson)) {
                  changed = true;
               }

               if (changed || legacyLoaded) {
                  cfg.save();
               }

               return cfg;
            }
         } catch (IOException | JsonSyntaxException e) {
            SwingingLanterns.LOGGER.warn("Unable to read config, using defaults", e);
         }
      }

      cfg = new LanternConfig();
      cfg.save();
      return cfg;
   }

   public boolean save() {
      try {
         Files.createDirectories(CONFIG_DIR);

         try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
            if (isDedicatedServerEnvironment()) {
               JsonObject serverConfig = new JsonObject();
               serverConfig.addProperty("schemaVersion", 26);
               serverConfig.addProperty("playerPassThroughLanternColliders", this.playerPassThroughLanternColliders);
               GSON.toJson(serverConfig, writer);
               return true;
            }

            GSON.toJson(this, writer);
         }

         return true;
      } catch (IOException | JsonIOException e) {
         SwingingLanterns.LOGGER.warn("Unable to save config", e);
         return false;
      }
   }

   static boolean applyMissingDefaults(LanternConfig cfg, JsonObject rawJson) {
      boolean changed = false;
      int rawVersion = rawJson != null && rawJson.has("schemaVersion") ? rawJson.get("schemaVersion").getAsInt() : 0;
      boolean dedicatedServer = isDedicatedServerEnvironment();
      boolean missingWindSmoothing = rawJson == null || !rawJson.has("windSmoothing");
      boolean missingWindRotationMultiplier = rawJson == null || !rawJson.has("windRotationMultiplier");
      boolean missingWindDirectionalLean = rawJson == null || !rawJson.has("windDirectionalLean");
      boolean missingHitSwingForceMultiplier = rawJson == null || !rawJson.has("hitSwingForceMultiplier");
      boolean missingPhysicsEnabled = rawJson == null || !rawJson.has("physicsEnabled");
      boolean missingPhysicsBlockHitImpulse = rawJson == null || !rawJson.has("physicsBlockHitImpulse");
      boolean missingPhysicsHitKnockbackPerLevel = rawJson == null || !rawJson.has("physicsHitKnockbackPerLevel");
      boolean missingPhysicsRemotePlayerHits = rawJson == null || !rawJson.has("physicsRemotePlayerHits");
      boolean missingPhysicsAuroraWallLanterns = rawJson == null || !rawJson.has("physicsAuroraWallLanterns");
      boolean missingPhysicsMacawsWallLanterns = rawJson == null || !rawJson.has("physicsMacawsWallLanterns");
      boolean missingPhysicsPendulumGravity = rawJson == null || !rawJson.has("physicsPendulumGravity");
      boolean missingPhysicsPendulumDamping = rawJson == null || !rawJson.has("physicsPendulumDamping");
      boolean missingPhysicsChainVelocityToRelativeLag = rawJson == null || !rawJson.has("physicsChainVelocityToRelativeLag");
      boolean missingPhysicsLanternRelativeDampingMultiplier = rawJson == null || !rawJson.has("physicsLanternRelativeDampingMultiplier");
      boolean missingPhysicsHandHitOscillationDecayPerTick = rawJson == null || !rawJson.has("physicsHandHitOscillationDecayPerTick");
      boolean missingPhysicsHandHitDampingMinScale = rawJson == null || !rawJson.has("physicsHandHitDampingMinScale");
      boolean missingPhysicsHandHitRelativeDampingMinScale = rawJson == null || !rawJson.has("physicsHandHitRelativeDampingMinScale");
      boolean missingPhysicsWakeTicks = rawJson == null || !rawJson.has("physicsWakeTicks");
      boolean missingPlayerPassThroughLanternColliders = rawJson == null || !rawJson.has("playerPassThroughLanternColliders");
      boolean missingWindSwingChains = rawJson == null || !rawJson.has("windSwingChains");
      boolean missingWindMoveIndoors = rawJson == null || !rawJson.has("windMoveIndoors");
      boolean missingWindWeatherBoostIndoors = rawJson == null || !rawJson.has("windWeatherBoostIndoors");
      boolean missingWindIndoorIntensity = rawJson == null || !rawJson.has("windIndoorIntensity");
      boolean missingWindIndoorSpeed = rawJson == null || !rawJson.has("windIndoorSpeed");
      boolean missingWindNightBoost = rawJson == null || !rawJson.has("windNightBoost");
      boolean missingWindSnowBoost = rawJson == null || !rawJson.has("windSnowBoost");
      boolean missingWindRaycastLength = rawJson == null || !rawJson.has("windRaycastLength");
      boolean missingWindSkylightCheck = rawJson == null || !rawJson.has("windSkylightCheck");
      boolean missingWindSampleRate = rawJson == null || !rawJson.has("windSampleRate");
      boolean missingWindExposureTransitionSeconds = rawJson == null || !rawJson.has("windExposureTransitionSeconds");
      boolean missingDebugOverlayKeybindEnabled = rawJson == null || !rawJson.has("debugOverlayKeybindEnabled");
      boolean missingPerformanceOverlayKeybindEnabled = rawJson == null || !rawJson.has("performanceOverlayKeybindEnabled");
      boolean missingWeatherEffectMode = rawJson == null || !rawJson.has("weatherEffectMode");
      if (missingPlayerPassThroughLanternColliders) {
         cfg.playerPassThroughLanternColliders = true;
         changed = true;
      }

      if (!dedicatedServer) {
         if (missingWindSmoothing) {
            cfg.windSmoothing = 0.12F;
            changed = true;
         }

         if (missingWindRotationMultiplier) {
            cfg.windRotationMultiplier = 1.0F;
            changed = true;
         } else if (cfg.windRotationMultiplier < 0.0F || cfg.windRotationMultiplier > 2.0F) {
            cfg.windRotationMultiplier = Math.max(0.0F, Math.min(2.0F, cfg.windRotationMultiplier));
            changed = true;
         }

         if (missingWindDirectionalLean) {
            cfg.windDirectionalLean = 1.7F;
            changed = true;
         } else if (cfg.windDirectionalLean < 0.0F || cfg.windDirectionalLean > 2.0F) {
            cfg.windDirectionalLean = Math.max(0.0F, Math.min(2.0F, cfg.windDirectionalLean));
            changed = true;
         }

         if (missingHitSwingForceMultiplier) {
            cfg.hitSwingForceMultiplier = 1.0F;
            changed = true;
         } else if (cfg.hitSwingForceMultiplier < 0.0F || cfg.hitSwingForceMultiplier > 2.0F) {
            cfg.hitSwingForceMultiplier = Math.max(0.0F, Math.min(2.0F, cfg.hitSwingForceMultiplier));
            changed = true;
         }

         if (missingPhysicsEnabled) {
            cfg.physicsEnabled = true;
            changed = true;
         }

         if (missingPhysicsBlockHitImpulse) {
            cfg.physicsBlockHitImpulse = 4.6F;
            changed = true;
         } else if (cfg.physicsBlockHitImpulse < 0.5F || cfg.physicsBlockHitImpulse > 9.0F) {
            cfg.physicsBlockHitImpulse = Math.max(0.5F, Math.min(9.0F, cfg.physicsBlockHitImpulse));
            changed = true;
         }

         if (missingPhysicsHitKnockbackPerLevel) {
            cfg.physicsHitKnockbackPerLevel = 2.75F;
            changed = true;
         } else if (cfg.physicsHitKnockbackPerLevel < 0.0F || cfg.physicsHitKnockbackPerLevel > 5.0F) {
            cfg.physicsHitKnockbackPerLevel = Math.max(0.0F, Math.min(5.0F, cfg.physicsHitKnockbackPerLevel));
            changed = true;
         }

         if (missingPhysicsRemotePlayerHits) {
            cfg.physicsRemotePlayerHits = true;
            changed = true;
         }

         if (missingPhysicsAuroraWallLanterns) {
            cfg.physicsAuroraWallLanterns = true;
            changed = true;
         }

         if (missingPhysicsMacawsWallLanterns) {
            cfg.physicsMacawsWallLanterns = true;
            changed = true;
         }

         if (missingPhysicsPendulumGravity) {
            cfg.physicsPendulumGravity = 1.36F;
            changed = true;
         } else if (cfg.physicsPendulumGravity < 0.3F || cfg.physicsPendulumGravity > 3.0F) {
            cfg.physicsPendulumGravity = Math.max(0.3F, Math.min(3.0F, cfg.physicsPendulumGravity));
            changed = true;
         }

         if (missingPhysicsPendulumDamping) {
            cfg.physicsPendulumDamping = 0.058F;
            changed = true;
         } else if (cfg.physicsPendulumDamping < 0.01F || cfg.physicsPendulumDamping > 0.25F) {
            cfg.physicsPendulumDamping = Math.max(0.01F, Math.min(0.25F, cfg.physicsPendulumDamping));
            changed = true;
         }

         if (missingPhysicsChainVelocityToRelativeLag) {
            cfg.physicsChainVelocityToRelativeLag = 0.043F;
            changed = true;
         } else if (cfg.physicsChainVelocityToRelativeLag < 0.0F || cfg.physicsChainVelocityToRelativeLag > 0.15F) {
            cfg.physicsChainVelocityToRelativeLag = Math.max(0.0F, Math.min(0.15F, cfg.physicsChainVelocityToRelativeLag));
            changed = true;
         }

         if (missingPhysicsLanternRelativeDampingMultiplier) {
            cfg.physicsLanternRelativeDampingMultiplier = 0.96F;
            changed = true;
         } else if (cfg.physicsLanternRelativeDampingMultiplier < 0.25F || cfg.physicsLanternRelativeDampingMultiplier > 1.5F) {
            cfg.physicsLanternRelativeDampingMultiplier = Math.max(0.25F, Math.min(1.5F, cfg.physicsLanternRelativeDampingMultiplier));
            changed = true;
         }

         if (missingPhysicsHandHitOscillationDecayPerTick) {
            cfg.physicsHandHitOscillationDecayPerTick = 0.0055F;
            changed = true;
         } else if (cfg.physicsHandHitOscillationDecayPerTick < 0.001F || cfg.physicsHandHitOscillationDecayPerTick > 0.04F) {
            cfg.physicsHandHitOscillationDecayPerTick = Math.max(0.001F, Math.min(0.04F, cfg.physicsHandHitOscillationDecayPerTick));
            changed = true;
         }

         if (missingPhysicsHandHitDampingMinScale) {
            cfg.physicsHandHitDampingMinScale = 0.3F;
            changed = true;
         } else if (cfg.physicsHandHitDampingMinScale < 0.1F || cfg.physicsHandHitDampingMinScale > 1.0F) {
            cfg.physicsHandHitDampingMinScale = Math.max(0.1F, Math.min(1.0F, cfg.physicsHandHitDampingMinScale));
            changed = true;
         }

         if (missingPhysicsHandHitRelativeDampingMinScale) {
            cfg.physicsHandHitRelativeDampingMinScale = 0.28F;
            changed = true;
         } else if (cfg.physicsHandHitRelativeDampingMinScale < 0.1F || cfg.physicsHandHitRelativeDampingMinScale > 1.0F) {
            cfg.physicsHandHitRelativeDampingMinScale = Math.max(0.1F, Math.min(1.0F, cfg.physicsHandHitRelativeDampingMinScale));
            changed = true;
         }

         if (missingPhysicsWakeTicks) {
            cfg.physicsWakeTicks = 140;
            changed = true;
         } else if (cfg.physicsWakeTicks < 20 || cfg.physicsWakeTicks > 400) {
            cfg.physicsWakeTicks = Math.max(20, Math.min(400, cfg.physicsWakeTicks));
            changed = true;
         }

         if (missingWindSwingChains) {
            cfg.windSwingChains = true;
            changed = true;
         }

         if (missingWindMoveIndoors) {
            cfg.windMoveIndoors = true;
            changed = true;
         }

         if (missingWindWeatherBoostIndoors) {
            cfg.windWeatherBoostIndoors = false;
            changed = true;
         }

         if (missingWindIndoorIntensity) {
            cfg.windIndoorIntensity = 0.2F;
            changed = true;
         } else if (cfg.windIndoorIntensity < 0.0F || cfg.windIndoorIntensity > 2.0F) {
            cfg.windIndoorIntensity = Math.max(0.0F, Math.min(2.0F, cfg.windIndoorIntensity));
            changed = true;
         }

         if (missingWindIndoorSpeed) {
            cfg.windIndoorSpeed = 0.7F;
            changed = true;
         } else if (cfg.windIndoorSpeed < 0.0F || cfg.windIndoorSpeed > 2.0F) {
            cfg.windIndoorSpeed = Math.max(0.0F, Math.min(2.0F, cfg.windIndoorSpeed));
            changed = true;
         }

         if (missingWindNightBoost) {
            cfg.windNightBoost = false;
            changed = true;
         }

         if (missingWindSnowBoost) {
            cfg.windSnowBoost = 0.1F;
            changed = true;
         } else if (cfg.windSnowBoost < 0.0F || cfg.windSnowBoost > 0.6F) {
            cfg.windSnowBoost = Math.max(0.0F, Math.min(0.6F, cfg.windSnowBoost));
            changed = true;
         }

         if (missingWindRaycastLength) {
            cfg.windRaycastLength = 12.0F;
            changed = true;
         } else if (cfg.windRaycastLength < 4.0F || cfg.windRaycastLength > 40.0F) {
            cfg.windRaycastLength = Math.max(4.0F, Math.min(40.0F, cfg.windRaycastLength));
            changed = true;
         }

         if (missingWindSkylightCheck) {
            cfg.windSkylightCheck = true;
            changed = true;
         }

         if (missingWindSampleRate || cfg.windSampleRate == null) {
            cfg.windSampleRate = LanternConfig.WindSampleRate.MEDIUM;
            changed = true;
         }

         if (missingWindExposureTransitionSeconds) {
            cfg.windExposureTransitionSeconds = 2.0F;
            changed = true;
         } else if (cfg.windExposureTransitionSeconds < 0.0F || cfg.windExposureTransitionSeconds > 10.0F) {
            cfg.windExposureTransitionSeconds = Math.max(0.0F, Math.min(10.0F, cfg.windExposureTransitionSeconds));
            changed = true;
         }

         if (missingDebugOverlayKeybindEnabled) {
            cfg.debugOverlayKeybindEnabled = false;
            changed = true;
         }

         if (missingPerformanceOverlayKeybindEnabled) {
            cfg.performanceOverlayKeybindEnabled = false;
            changed = true;
         }

         if (missingWeatherEffectMode || cfg.weatherEffectMode == null) {
            cfg.weatherEffectMode = LanternConfig.WeatherEffectMode.OUTDOOR_ONLY;
            changed = true;
         } else if (cfg.weatherEffectMode == LanternConfig.WeatherEffectMode.EVERYWHERE) {
            cfg.weatherEffectMode = LanternConfig.WeatherEffectMode.OUTDOOR_ONLY;
            changed = true;
         }
      }

      if (rawVersion != 26) {
         cfg.schemaVersion = 26;
         changed = true;
      }

      return changed;
   }

   private static boolean hasClientOnlyEntries(JsonObject rawJson) {
      if (rawJson == null) {
         return false;
      }

      for (String key : CLIENT_ONLY_KEYS) {
         if (rawJson.has(key)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isDedicatedServerEnvironment() {
      return SwingingLanterns.DEDICATED_SERVER;
   }

   public enum WeatherEffectMode {
      OFF,
      OUTDOOR_ONLY,
      EVERYWHERE;
   }

   public enum WindSampleRate {
      LOW,
      MEDIUM,
      HIGH;
   }
}
