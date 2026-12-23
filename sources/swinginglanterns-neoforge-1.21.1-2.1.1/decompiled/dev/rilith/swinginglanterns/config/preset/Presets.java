package dev.rilith.swinginglanterns.config.preset;

import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.option.ConfigFields;
import java.util.ArrayList;
import java.util.List;

public final class Presets {
   private static final float ANY = Float.NaN;
   public static final PresetFamily WIND = PresetFamily.builder("wind")
      .presets("still", "breeze", "normal", "windy", "stormy")
      .defaultPreset("normal")
      .pips(0, 1, 2, 3, 4)
      .row(ConfigFields.SPEED, Float.NaN, 0.6F, 1.0F, 1.35F, 1.8F)
      .row(ConfigFields.AMPLITUDE_X, 0.0F, 2.0F, 4.0F, 6.0F, 8.5F)
      .row(ConfigFields.AMPLITUDE_Z, 0.0F, 1.3F, 2.5F, 4.0F, 6.0F)
      .row(ConfigFields.YAW_AMPLITUDE, 0.0F, 0.6F, 1.3F, 2.0F, 3.0F)
      .row(ConfigFields.SPIN_AMPLITUDE, 0.0F, 0.3F, 0.6F, 1.0F, 1.5F)
      .row(ConfigFields.WIND_ROTATION_MULTIPLIER, Float.NaN, 0.8F, 1.0F, 1.3F, 1.8F)
      .row(ConfigFields.WIND_DIRECTIONAL_LEAN, Float.NaN, 1.0F, 1.7F, 1.9F, 2.0F)
      .row(ConfigFields.WIND_SNOW_BOOST, Float.NaN, 0.05F, 0.1F, 0.2F, 0.4F)
      .build();
   public static final PresetFamily WEIGHT = PresetFamily.builder("weight")
      .physicsOnly()
      .presets("light", "normal", "heavy")
      .defaultPreset("normal")
      .pips(1, 2, 3)
      .row(ConfigFields.PHYSICS_PENDULUM_GRAVITY, 1.0F, 1.36F, 1.8F)
      .row(ConfigFields.PHYSICS_PENDULUM_DAMPING, 0.04F, 0.058F, 0.09F)
      .build();
   public static final PresetFamily PERFORMANCE = PresetFamily.builder("performance")
      .presets("fastest", "fast", "balanced", "fancy")
      .defaultPreset("balanced")
      .pips(4, 3, 2, 1)
      .row(ConfigFields.PHYSICS_SIMULATION_DISTANCE, 24.0F, 40.0F, 64.0F, 128.0F)
      .row(
         ConfigFields.WIND_SAMPLE_RATE,
         LanternConfig.WindSampleRate.LOW,
         LanternConfig.WindSampleRate.LOW,
         LanternConfig.WindSampleRate.MEDIUM,
         LanternConfig.WindSampleRate.HIGH
      )
      .row(ConfigFields.WIND_RAYCAST_LENGTH, 6.0F, 8.0F, 12.0F, 20.0F)
      .row(ConfigFields.PHYSICS_WAKE_TICKS, 60.0F, 100.0F, 140.0F, 200.0F)
      .build();
   public static final String KEY_CAPTION = "preset.swinginglanterns.caption";
   public static final String KEY_CUSTOM = "preset.swinginglanterns.custom";
   public static final String KEY_CUSTOM_BASED = "preset.swinginglanterns.custom.based";
   public static final String KEY_CUSTOM_BASED_ONE = "preset.swinginglanterns.custom.based.one";
   public static final String KEY_CUSTOM_DIFF = "preset.swinginglanterns.custom.diff";
   public static final String KEY_BACK_TO = "preset.swinginglanterns.back_to";
   private static final List<PresetFamily> ALL = List.of(WIND, WEIGHT, PERFORMANCE);
   private static final List<PresetFamily> COMPILED_IN = compiledInFamilies();

   private Presets() {
   }

   public static List<PresetFamily> families() {
      return COMPILED_IN;
   }

   public static List<PresetFamily> all() {
      return ALL;
   }

   public static PresetFamily family(String id) {
      for (PresetFamily family : ALL) {
         if (family.id().equals(id)) {
            return family;
         }
      }

      return null;
   }

   private static List<PresetFamily> compiledInFamilies() {
      List<PresetFamily> families = new ArrayList<>();

      for (PresetFamily family : ALL) {
         if (family.compiledIn()) {
            families.add(family);
         }
      }

      return List.copyOf(families);
   }
}
