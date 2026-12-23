package net.karto.mc2.mc2_interactivefoliage;

import com.github.razorplay01.sway.config.SwayConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class FoliageSettings {
   public static final float MIN_WAVING_INTENSITY = 0.5F;
   public static final float DEFAULT_WAVING_INTENSITY = 1.0F;
   public static final float MAX_WAVING_INTENSITY = 2.0F;
   public static final float MIN_INTERACTION_RADIUS = 8.0F;
   public static final float DEFAULT_INTERACTION_RADIUS = 16.0F;
   public static final float MAX_INTERACTION_RADIUS = 32.0F;
   public static final float INTERACTION_RADIUS_STEP = 4.0F;
   private static final float SWAY_DEFAULT_RADIUS = 8.0F;
   private static final Path PATH = ModTemplate.xplat().configDir().resolve("mc2_interactivefoliage.json");
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static FoliageSettings.Values values = load();

   private FoliageSettings() {
   }

   public static boolean gpuRenderer() {
      return values.gpuRenderer || !cpuRendererAvailable();
   }

   public static boolean cpuRendererAvailable() {
      return true;
   }

   public static void setGpuRenderer(boolean enabled) {
      values.gpuRenderer = enabled;
   }

   public static FoliageSettings.GpuDistance gpuDistance() {
      return values.gpuDistance;
   }

   public static void setGpuDistance(FoliageSettings.GpuDistance distance) {
      values.gpuDistance = distance;
   }

   public static List<String> windWalls() {
      return Collections.unmodifiableList(values.windWalls);
   }

   public static boolean weatherWind() {
      return values.weatherWind;
   }

   public static void setWeatherWind(boolean enabled) {
      values.weatherWind = enabled;
   }

   public static FoliageSettings.GpuDistance weatherWindDistance() {
      return values.weatherWindDistance;
   }

   public static void setWeatherWindDistance(FoliageSettings.GpuDistance distance) {
      values.weatherWindDistance = distance;
   }

   public static boolean wavingFoliage() {
      return values.wavingFoliage;
   }

   public static void setWavingFoliage(boolean enabled) {
      values.wavingFoliage = enabled;
   }

   public static boolean wavingLeaves() {
      return values.wavingLeaves;
   }

   public static void setWavingLeaves(boolean enabled) {
      values.wavingLeaves = enabled;
   }

   public static float wavingIntensity() {
      return values.wavingIntensity;
   }

   public static void setWavingIntensity(float intensity) {
      values.wavingIntensity = clamp(intensity, 0.5F, 2.0F);
   }

   public static boolean isDefaultWavingIntensity() {
      return Math.abs(values.wavingIntensity - 1.0F) < 0.001F;
   }

   public static float snapInteractionRadius(float radius) {
      float steps = Math.round((radius - 8.0F) / 4.0F);
      return clamp(8.0F + steps * 4.0F, 8.0F, 32.0F);
   }

   public static void applyDefaultRadiusOnce() {
      if (!values.defaultRadiusApplied) {
         values.defaultRadiusApplied = true;
         if (Math.abs(SwayConfig.INSTANCE.maxDistance - 8.0F) < 0.001F) {
            SwayConfig.INSTANCE.maxDistance = 16.0F;
            SwayConfig.save();
         }

         save();
      }
   }

   private static float clamp(float value, float min, float max) {
      return Math.max(min, Math.min(max, value));
   }

   public static void save() {
      try {
         Files.createDirectories(PATH.getParent());

         try (Writer writer = Files.newBufferedWriter(PATH)) {
            GSON.toJson(values, writer);
         }
      } catch (IOException e) {
         ModTemplate.LOGGER.error("Failed to save {}", PATH, e);
      }
   }

   private static FoliageSettings.Values load() {
      if (Files.exists(PATH)) {
         try (Reader reader = Files.newBufferedReader(PATH)) {
            FoliageSettings.Values loaded = (FoliageSettings.Values)GSON.fromJson(reader, FoliageSettings.Values.class);
            if (loaded != null) {
               loaded.wavingIntensity = clamp(loaded.wavingIntensity, 0.5F, 2.0F);
               if (loaded.gpuDistance == null) {
                  loaded.gpuDistance = FoliageSettings.GpuDistance.ADAPTIVE;
               }

               if (loaded.weatherWindDistance == null || loaded.weatherWindDistance == FoliageSettings.GpuDistance.ADAPTIVE) {
                  loaded.weatherWindDistance = FoliageSettings.GpuDistance.HALF;
               }

               if (loaded.windWalls == null) {
                  loaded.windWalls = new ArrayList<>();
               }

               return loaded;
            }
         } catch (IOException | RuntimeException e) {
            ModTemplate.LOGGER.error("Failed to load {}, using defaults", PATH, e);
         }
      }

      return new FoliageSettings.Values();
   }

   public enum GpuDistance {
      @SerializedName("performance")
      PERFORMANCE("performance"),
      @SerializedName("adaptive")
      ADAPTIVE("adaptive"),
      @SerializedName("half")
      HALF("half"),
      @SerializedName("full")
      FULL("full");

      private final String name;

      GpuDistance(String name) {
         this.name = name;
      }

      public String translationKey() {
         return "config.mc2_interactivefoliage.gpu." + this.name;
      }
   }

   public enum Preset {
      CLASSIC("classic", true, false, null, false, null, false),
      LOW("low", true, true, FoliageSettings.GpuDistance.PERFORMANCE, false, null, true),
      MEDIUM("medium", true, true, FoliageSettings.GpuDistance.ADAPTIVE, true, FoliageSettings.GpuDistance.PERFORMANCE, true),
      DEFAULT("default", true, true, FoliageSettings.GpuDistance.ADAPTIVE, true, FoliageSettings.GpuDistance.HALF, true),
      HIGH("high", true, true, FoliageSettings.GpuDistance.HALF, true, FoliageSettings.GpuDistance.HALF, true),
      ULTRA("ultra", true, true, FoliageSettings.GpuDistance.FULL, true, FoliageSettings.GpuDistance.FULL, true),
      VISUALS("visuals", false, true, FoliageSettings.GpuDistance.FULL, true, FoliageSettings.GpuDistance.FULL, true);

      private final String name;
      private final boolean interaction;
      private final boolean gpuRenderer;
      private final FoliageSettings.GpuDistance gpuDistance;
      private final boolean weatherWind;
      private final FoliageSettings.GpuDistance weatherWindDistance;
      private final boolean wavingFoliage;

      Preset(
         String name,
         boolean interaction,
         boolean gpuRenderer,
         FoliageSettings.GpuDistance gpuDistance,
         boolean weatherWind,
         FoliageSettings.GpuDistance weatherWindDistance,
         boolean wavingFoliage
      ) {
         this.name = name;
         this.interaction = interaction;
         this.gpuRenderer = gpuRenderer;
         this.gpuDistance = gpuDistance;
         this.weatherWind = weatherWind;
         this.weatherWindDistance = weatherWindDistance;
         this.wavingFoliage = wavingFoliage;
      }

      public String translationKey() {
         return "config.mc2_interactivefoliage.preset." + this.name;
      }

      public boolean available() {
         return this.gpuRenderer || FoliageSettings.cpuRendererAvailable();
      }

      public FoliageSettings.GpuDistance gpuDistance() {
         return this.gpuDistance;
      }

      public void applyAllButGpuDistance() {
         SwayConfig.INSTANCE.enabled = this.interaction;
         FoliageSettings.setGpuRenderer(this.gpuRenderer);
         FoliageSettings.setWeatherWind(this.weatherWind);
         if (this.weatherWindDistance != null) {
            FoliageSettings.setWeatherWindDistance(this.weatherWindDistance);
         }

         FoliageSettings.setWavingFoliage(this.wavingFoliage);
      }

      public boolean matches(FoliageSettings.GpuDistance currentGpuDistance) {
         return SwayConfig.INSTANCE.enabled == this.interaction
            && FoliageSettings.gpuRenderer() == this.gpuRenderer
            && (this.gpuDistance == null || currentGpuDistance == this.gpuDistance)
            && FoliageSettings.weatherWind() == this.weatherWind
            && (this.weatherWindDistance == null || FoliageSettings.weatherWindDistance() == this.weatherWindDistance)
            && FoliageSettings.wavingFoliage() == this.wavingFoliage;
      }

      public static FoliageSettings.Preset current(FoliageSettings.GpuDistance currentGpuDistance) {
         for (FoliageSettings.Preset preset : values()) {
            if (preset.available() && preset.matches(currentGpuDistance)) {
               return preset;
            }
         }

         return null;
      }
   }

   private static final class Values {
      boolean gpuRenderer = true;
      FoliageSettings.GpuDistance gpuDistance = FoliageSettings.GpuDistance.ADAPTIVE;
      boolean wavingFoliage = true;
      boolean wavingLeaves = true;
      boolean weatherWind = true;
      FoliageSettings.GpuDistance weatherWindDistance = FoliageSettings.GpuDistance.HALF;
      float wavingIntensity = 1.0F;
      boolean defaultRadiusApplied;
      List<String> windWalls = new ArrayList<>();
   }
}
