package dev.rilith.swinginglanterns.config.option;

import dev.rilith.swinginglanterns.config.LanternConfig;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ConfigFields {
   public static final ConfigField SPEED = ConfigField.decimal("speed", "speed", 0.1F, 3.0F, 0.05F, c -> c.speed, (c, v) -> c.speed = v);
   public static final ConfigField AMPLITUDE_X = ConfigField.decimal(
      "amplitude_x", "amplitudeX", 0.0F, 10.0F, 0.1F, c -> c.amplitudeX, (c, v) -> c.amplitudeX = v
   );
   public static final ConfigField AMPLITUDE_Z = ConfigField.decimal(
      "amplitude_z", "amplitudeZ", 0.0F, 10.0F, 0.1F, c -> c.amplitudeZ, (c, v) -> c.amplitudeZ = v
   );
   public static final ConfigField YAW_AMPLITUDE = ConfigField.decimal(
      "yaw", "yawAmplitude", 0.0F, 5.0F, 0.1F, c -> c.yawAmplitude, (c, v) -> c.yawAmplitude = v
   );
   public static final ConfigField SPIN_AMPLITUDE = ConfigField.decimal(
      "spin", "spinAmplitude", 0.0F, 5.0F, 0.1F, c -> c.spinAmplitude, (c, v) -> c.spinAmplitude = v
   );
   public static final ConfigField WIND_SWING_CHAINS = ConfigField.toggle(
      "wind_swing_chains", "windSwingChains", c -> c.windSwingChains, (c, v) -> c.windSwingChains = v
   );
   public static final ConfigField WIND_ROTATION_MULTIPLIER = ConfigField.decimal(
      "wind_rotation_multiplier", "windRotationMultiplier", 0.0F, 2.0F, 0.05F, c -> c.windRotationMultiplier, (c, v) -> c.windRotationMultiplier = v
   );
   public static final ConfigField WEATHER_EFFECT_MODE = ConfigField.choice(
         "weather_effect", "weatherEffectMode", LanternConfig.WeatherEffectMode.class, c -> c.weatherEffectMode, (c, v) -> c.weatherEffectMode = v
      )
      .asSwitch()
      .readingAs(mode -> mode == LanternConfig.WeatherEffectMode.EVERYWHERE ? LanternConfig.WeatherEffectMode.OUTDOOR_ONLY : mode);
   public static final ConfigField WIND_DIRECTIONAL_LEAN = ConfigField.decimal(
      "wind_directional_lean", "windDirectionalLean", 0.0F, 2.0F, 0.05F, c -> c.windDirectionalLean, (c, v) -> c.windDirectionalLean = v
   );
   public static final ConfigField WIND_SNOW_BOOST = ConfigField.decimal(
      "wind_snow_boost", "windSnowBoost", 0.0F, 0.6F, 0.01F, c -> c.windSnowBoost, (c, v) -> c.windSnowBoost = v
   );
   public static final ConfigField WIND_NIGHT_BOOST = ConfigField.toggle(
      "wind_night_boost", "windNightBoost", c -> c.windNightBoost, (c, v) -> c.windNightBoost = v
   );
   public static final ConfigField WIND_MOVE_INDOORS = ConfigField.toggle(
      "wind_move_indoors", "windMoveIndoors", c -> c.windMoveIndoors, (c, v) -> c.windMoveIndoors = v
   );
   public static final ConfigField WIND_INDOOR_INTENSITY = ConfigField.decimal(
      "wind_indoor_intensity", "windIndoorIntensity", 0.0F, 2.0F, 0.05F, c -> c.windIndoorIntensity, (c, v) -> c.windIndoorIntensity = v
   );
   public static final ConfigField WIND_INDOOR_SPEED = ConfigField.decimal(
      "wind_indoor_speed", "windIndoorSpeed", 0.0F, 2.0F, 0.05F, c -> c.windIndoorSpeed, (c, v) -> c.windIndoorSpeed = v
   );
   public static final ConfigField WIND_WEATHER_BOOST_INDOORS = ConfigField.toggle(
      "wind_weather_boost_indoors", "windWeatherBoostIndoors", c -> c.windWeatherBoostIndoors, (c, v) -> c.windWeatherBoostIndoors = v
   );
   public static final ConfigField WIND_SMOOTHING = ConfigField.stops(
      "wind_smoothing", "windSmoothing", 0.0F, 1.0F, c -> c.windSmoothing, (c, v) -> c.windSmoothing = v
   );
   public static final ConfigField WIND_EXPOSURE_TRANSITION_SECONDS = ConfigField.decimal(
      "wind_exposure_transition",
      "windExposureTransitionSeconds",
      0.0F,
      10.0F,
      0.5F,
      c -> c.windExposureTransitionSeconds,
      (c, v) -> c.windExposureTransitionSeconds = v
   );
   public static final ConfigField PHYSICS_ENABLED = ConfigField.toggle(
         "physics_enabled", "physicsEnabled", c -> c.physicsEnabled, (c, v) -> c.physicsEnabled = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField HIT_SWING_FORCE_MULTIPLIER = ConfigField.decimal(
         "hit_swing_force_multiplier", "hitSwingForceMultiplier", 0.0F, 2.0F, 0.05F, c -> c.hitSwingForceMultiplier, (c, v) -> c.hitSwingForceMultiplier = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_REMOTE_PLAYER_HITS = ConfigField.toggle(
         "physics_remote_player_hits", "physicsRemotePlayerHits", c -> c.physicsRemotePlayerHits, (c, v) -> c.physicsRemotePlayerHits = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PLAYER_PASS_THROUGH_LANTERN_COLLIDERS = ConfigField.toggle(
         "player_pass_through_lantern_colliders",
         "playerPassThroughLanternColliders",
         c -> c.playerPassThroughLanternColliders,
         (c, v) -> c.playerPassThroughLanternColliders = v
      )
      .onlyWith(ConfigField.Gate.PASS_THROUGH);
   public static final ConfigField PHYSICS_EXPLOSION_BURST_ENABLED = ConfigField.toggle(
         "physics_explosion_burst_enabled", "physicsExplosionBurstEnabled", c -> c.physicsExplosionBurstEnabled, (c, v) -> c.physicsExplosionBurstEnabled = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_EXPLOSION_BURST_FORCE = ConfigField.decimal(
         "physics_explosion_burst_force",
         "physicsExplosionBurstForce",
         0.0F,
         3.0F,
         0.05F,
         c -> c.physicsExplosionBurstForce,
         (c, v) -> c.physicsExplosionBurstForce = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_EXPLOSION_BURST_RADIUS = ConfigField.decimal(
         "physics_explosion_burst_radius",
         "physicsExplosionBurstRadius",
         0.0F,
         3.0F,
         0.05F,
         c -> c.physicsExplosionBurstRadius,
         (c, v) -> c.physicsExplosionBurstRadius = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_PENDULUM_GRAVITY = ConfigField.decimal(
         "physics_pendulum_gravity", "physicsPendulumGravity", 0.3F, 3.0F, 0.01F, c -> c.physicsPendulumGravity, (c, v) -> c.physicsPendulumGravity = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_PENDULUM_DAMPING = ConfigField.decimal(
         "physics_pendulum_damping", "physicsPendulumDamping", 0.01F, 0.25F, 0.001F, c -> c.physicsPendulumDamping, (c, v) -> c.physicsPendulumDamping = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_CHAIN_VELOCITY_TO_RELATIVE_LAG = ConfigField.decimal(
         "physics_chain_velocity_to_relative_lag",
         "physicsChainVelocityToRelativeLag",
         0.0F,
         0.15F,
         0.001F,
         c -> c.physicsChainVelocityToRelativeLag,
         (c, v) -> c.physicsChainVelocityToRelativeLag = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_LANTERN_RELATIVE_DAMPING_MULTIPLIER = ConfigField.decimal(
         "physics_lantern_relative_damping_multiplier",
         "physicsLanternRelativeDampingMultiplier",
         0.25F,
         1.5F,
         0.01F,
         c -> c.physicsLanternRelativeDampingMultiplier,
         (c, v) -> c.physicsLanternRelativeDampingMultiplier = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_BLOCK_HIT_IMPULSE = ConfigField.decimal(
         "physics_block_hit_impulse", "physicsBlockHitImpulse", 0.5F, 9.0F, 0.05F, c -> c.physicsBlockHitImpulse, (c, v) -> c.physicsBlockHitImpulse = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_HIT_KNOCKBACK_PER_LEVEL = ConfigField.decimal(
         "physics_hit_knockback_per_level",
         "physicsHitKnockbackPerLevel",
         0.0F,
         5.0F,
         0.25F,
         c -> c.physicsHitKnockbackPerLevel,
         (c, v) -> c.physicsHitKnockbackPerLevel = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_HAND_HIT_OSCILLATION_DECAY_PER_TICK = ConfigField.decimal(
         "physics_hand_hit_oscillation_decay_per_tick",
         "physicsHandHitOscillationDecayPerTick",
         0.001F,
         0.04F,
         5.0E-4F,
         c -> c.physicsHandHitOscillationDecayPerTick,
         (c, v) -> c.physicsHandHitOscillationDecayPerTick = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_HAND_HIT_DAMPING_MIN_SCALE = ConfigField.decimal(
         "physics_hand_hit_damping_min_scale",
         "physicsHandHitDampingMinScale",
         0.1F,
         1.0F,
         0.01F,
         c -> c.physicsHandHitDampingMinScale,
         (c, v) -> c.physicsHandHitDampingMinScale = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_HAND_HIT_RELATIVE_DAMPING_MIN_SCALE = ConfigField.decimal(
         "physics_hand_hit_relative_damping_min_scale",
         "physicsHandHitRelativeDampingMinScale",
         0.1F,
         1.0F,
         0.01F,
         c -> c.physicsHandHitRelativeDampingMinScale,
         (c, v) -> c.physicsHandHitRelativeDampingMinScale = v
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_SIMULATION_DISTANCE = ConfigField.integer(
         "physics_simulation_distance",
         "physicsSimulationDistance",
         16,
         256,
         8,
         c -> c.physicsSimulationDistance,
         (c, v) -> c.physicsSimulationDistance = Math.round(v)
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField PHYSICS_WAKE_TICKS = ConfigField.integer(
         "physics_wake_ticks", "physicsWakeTicks", 20, 400, 10, c -> c.physicsWakeTicks, (c, v) -> c.physicsWakeTicks = Math.round(v)
      )
      .onlyWith(ConfigField.Gate.PHYSICS);
   public static final ConfigField WIND_SAMPLE_RATE = ConfigField.choice(
      "wind_sample_rate", "windSampleRate", LanternConfig.WindSampleRate.class, c -> c.windSampleRate, (c, v) -> c.windSampleRate = v
   );
   public static final ConfigField WIND_SKYLIGHT_CHECK = ConfigField.toggle(
      "wind_skylight_check", "windSkylightCheck", c -> c.windSkylightCheck, (c, v) -> c.windSkylightCheck = v
   );
   public static final ConfigField WIND_RAYCAST_LENGTH = ConfigField.decimal(
      "wind_raycast_length", "windRaycastLength", 4.0F, 40.0F, 1.0F, c -> c.windRaycastLength, (c, v) -> c.windRaycastLength = v
   );
   public static final ConfigField DEBUG_OVERLAY_KEYBIND_ENABLED = ConfigField.toggle(
         "debug_overlay_key", "debugOverlayKeybindEnabled", c -> c.debugOverlayKeybindEnabled, (c, v) -> c.debugOverlayKeybindEnabled = v
      )
      .onlyWith(ConfigField.Gate.DEBUG_OVERLAY);
   public static final List<ConfigField> ALL = List.of(
      SPEED,
      AMPLITUDE_X,
      AMPLITUDE_Z,
      YAW_AMPLITUDE,
      SPIN_AMPLITUDE,
      WIND_SWING_CHAINS,
      WIND_ROTATION_MULTIPLIER,
      WEATHER_EFFECT_MODE,
      WIND_DIRECTIONAL_LEAN,
      WIND_SNOW_BOOST,
      WIND_NIGHT_BOOST,
      WIND_MOVE_INDOORS,
      WIND_INDOOR_INTENSITY,
      WIND_INDOOR_SPEED,
      WIND_WEATHER_BOOST_INDOORS,
      WIND_SMOOTHING,
      WIND_EXPOSURE_TRANSITION_SECONDS,
      PHYSICS_ENABLED,
      HIT_SWING_FORCE_MULTIPLIER,
      PHYSICS_REMOTE_PLAYER_HITS,
      PLAYER_PASS_THROUGH_LANTERN_COLLIDERS,
      PHYSICS_EXPLOSION_BURST_ENABLED,
      PHYSICS_EXPLOSION_BURST_FORCE,
      PHYSICS_EXPLOSION_BURST_RADIUS,
      PHYSICS_PENDULUM_GRAVITY,
      PHYSICS_PENDULUM_DAMPING,
      PHYSICS_CHAIN_VELOCITY_TO_RELATIVE_LAG,
      PHYSICS_LANTERN_RELATIVE_DAMPING_MULTIPLIER,
      PHYSICS_BLOCK_HIT_IMPULSE,
      PHYSICS_HIT_KNOCKBACK_PER_LEVEL,
      PHYSICS_HAND_HIT_OSCILLATION_DECAY_PER_TICK,
      PHYSICS_HAND_HIT_DAMPING_MIN_SCALE,
      PHYSICS_HAND_HIT_RELATIVE_DAMPING_MIN_SCALE,
      PHYSICS_SIMULATION_DISTANCE,
      PHYSICS_WAKE_TICKS,
      WIND_SAMPLE_RATE,
      WIND_SKYLIGHT_CHECK,
      WIND_RAYCAST_LENGTH,
      DEBUG_OVERLAY_KEYBIND_ENABLED
   );
   public static final List<String> FILE_ONLY_FIELD_NAMES = List.of(
      "schemaVersion", "physicsAuroraWallLanterns", "physicsMacawsWallLanterns", "performanceOverlayKeybindEnabled"
   );
   private static final Map<String, ConfigField> BY_ID = indexById();

   private ConfigFields() {
   }

   public static ConfigField byId(String id) {
      return BY_ID.get(id);
   }

   public static int order(ConfigField field) {
      return ALL.indexOf(field);
   }

   private static Map<String, ConfigField> indexById() {
      Map<String, ConfigField> byId = new LinkedHashMap<>();

      for (ConfigField field : ALL) {
         if (byId.put(field.id(), field) != null) {
            throw new IllegalStateException("Two config fields share the id " + field.id());
         }
      }

      return Map.copyOf(byId);
   }
}
