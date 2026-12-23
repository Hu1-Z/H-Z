package com.duffopuffo.weatherglass;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public final class WeatherGlassConfig {
   public static final int OFF = 0;
   public static final int LIGHT = 1;
   public static final int NORMAL = 2;
   public static final int HEAVY = 3;
   public static final int STYLE_DROPS = 0;
   public static final int STYLE_STREAKS = 1;
   private static final Path FILE = Path.of("config", "weatherglass.properties");
   private static volatile WeatherGlassConfig instance;
   public volatile int rainAmount = 2;
   public volatile int rainStyle = 0;
   public volatile int rainPixels = 16;
   public volatile int snowAmount = 2;
   public volatile int snowPixels = 16;
   public volatile boolean inside = true;
   public volatile boolean insideFrost = true;
   public volatile int fogBlur = 1;
   public volatile boolean breath = true;
   public volatile boolean wipeFirstPerson = true;
   public volatile boolean wipeThirdPerson = true;
   public volatile int dustAmount = 2;
   public volatile int dustPixels = 16;
   public volatile boolean wind = false;
   public volatile List<String> announcedWind = List.of();
   public volatile List<String> glassOn = List.of();
   public volatile List<String> glassOff = List.of();
   public volatile List<String> glassSeen = List.of();
   public volatile boolean glassMods = true;
   public volatile List<String> glassModsAuto = List.of();
   public volatile List<String> glassModsChosen = List.of();
   public volatile List<String> glassModsOff = List.of();
   public volatile int breathOpacity = 150;
   public volatile int fogOpacity = 100;
   public volatile int breathWhite = 100;
   public volatile int fogWhite = 0;
   public volatile int rimStyle = 1;
   public static final int RIM_CRYSTALS = 0;
   public static final int RIM_FROSTED = 1;
   public static final int RIM_OFF = 2;
   public static final int OPACITY_MIN = 50;
   public static final int OPACITY_MAX = 250;

   private WeatherGlassConfig() {
   }

   static WeatherGlassConfig defaults() {
      return new WeatherGlassConfig();
   }

   public void resetToDefaults() {
      WeatherGlassConfig d = new WeatherGlassConfig();
      this.rainAmount = d.rainAmount;
      this.rainStyle = d.rainStyle;
      this.rainPixels = d.rainPixels;
      this.snowAmount = d.snowAmount;
      this.snowPixels = d.snowPixels;
      this.inside = d.inside;
      this.insideFrost = d.insideFrost;
      this.breath = d.breath;
      this.wipeFirstPerson = d.wipeFirstPerson;
      this.wipeThirdPerson = d.wipeThirdPerson;
      this.fogBlur = d.fogBlur;
      this.dustAmount = d.dustAmount;
      this.dustPixels = d.dustPixels;
      this.wind = d.wind;
      this.breathOpacity = d.breathOpacity;
      this.fogOpacity = d.fogOpacity;
      this.breathWhite = d.breathWhite;
      this.fogWhite = d.fogWhite;
      this.rimStyle = d.rimStyle;
   }

   public static WeatherGlassConfig get() {
      WeatherGlassConfig config = instance;
      if (config == null) {
         synchronized (WeatherGlassConfig.class) {
            config = instance;
            if (config == null) {
               config = load();
               instance = config;
            }
         }
      }

      return config;
   }

   public boolean rainOn() {
      return this.rainAmount != 0;
   }

   public boolean condensationOn() {
      return this.inside && this.insideFrost;
   }

   public boolean snowOn() {
      return this.snowAmount != 0;
   }

   public boolean dustOn() {
      return this.dustAmount != 0;
   }

   public boolean enabled() {
      return this.rainOn() || this.snowOn() || this.dustOn();
   }

   public float rainFactor() {
      return factor(this.rainAmount);
   }

   public float snowFactor() {
      return factor(this.snowAmount);
   }

   public float dustFactor() {
      return switch (this.dustAmount) {
         case 0 -> 0.0F;
         case 1 -> 0.5F;
         default -> 1.0F;
         case 3 -> 1.4F;
      };
   }

   private static float factor(int amount) {
      return switch (amount) {
         case 0 -> 0.0F;
         case 1 -> 0.5F;
         default -> 1.0F;
         case 3 -> 1.7F;
      };
   }

   private static WeatherGlassConfig load() {
      WeatherGlassConfig config = new WeatherGlassConfig();
      if (Files.exists(FILE)) {
         Properties props = new Properties();

         try (Reader reader = Files.newBufferedReader(FILE)) {
            props.load(reader);
         } catch (IOException e) {
            WeatherGlass.LOG.warn("Could not read {}, using defaults", FILE, e);
         }

         config.rainAmount = parseInt(props, "rain_amount", parseInt(props, "amount", config.rainAmount));
         config.rainStyle = parseInt(props, "rain_style", parseInt(props, "style", config.rainStyle));
         config.rainPixels = parseInt(props, "rain_pixels", config.rainPixels);
         boolean oldSnow = Boolean.parseBoolean(props.getProperty("snow", "true").trim());
         config.snowAmount = parseInt(props, "snow_amount", oldSnow ? config.snowAmount : 0);
         config.snowPixels = parseInt(props, "snow_pixels", config.snowPixels);
         config.inside = Boolean.parseBoolean(props.getProperty("inside", "true").trim());
         config.insideFrost = Boolean.parseBoolean(props.getProperty("inside_frost", "true").trim());
         config.breath = Boolean.parseBoolean(props.getProperty("breath", "true").trim());
         config.wipeFirstPerson = Boolean.parseBoolean(props.getProperty("wipe_first_person", "true").trim());
         config.wipeThirdPerson = Boolean.parseBoolean(props.getProperty("wipe_third_person", "true").trim());
         config.fogBlur = parseInt(props, "fog_blur", config.fogBlur);
         config.dustAmount = parseInt(props, "dust_amount", config.dustAmount);
         config.dustPixels = parseInt(props, "dust_pixels", config.dustPixels);
         config.wind = Boolean.parseBoolean(props.getProperty("wind", "true").trim());
         config.announcedWind = list(props, "announced_wind");
         config.glassOn = list(props, "glass_on");
         config.glassOff = list(props, "glass_off");
         config.glassSeen = list(props, "glass_seen");
         config.glassMods = Boolean.parseBoolean(props.getProperty("glass_mods", "true").trim());
         config.glassModsAuto = list(props, "glass_mods_auto");
         config.glassModsChosen = list(props, "glass_mods_chosen");
         config.glassModsOff = list(props, "glass_mods_off");
         config.breathOpacity = parseInt(props, "breath_opacity", config.breathOpacity);
         config.fogOpacity = parseInt(props, "fog_opacity", config.fogOpacity);
         config.breathWhite = parseInt(props, "breath_white", config.breathWhite);
         config.fogWhite = parseInt(props, "fog_white", config.fogWhite);
         if (props.containsKey("rim")) {
            config.rimStyle = parseInt(props, "rim", config.rimStyle);
         } else if (props.containsKey("rim_style")) {
            int old = parseInt(props, "rim_style", 3);
            config.rimStyle = old == 0 ? 0 : (old == 4 ? 2 : 1);
         }

         config.clampAll();
         if (!props.containsKey("rain_amount") || !props.containsKey("dust_amount")) {
            config.save();
         }
      } else {
         config.save();
      }

      return config;
   }

   private static List<String> list(Properties props, String key) {
      return Arrays.stream(props.getProperty(key, "").split(",")).map(String::trim).filter(name -> !name.isEmpty()).toList();
   }

   private static int parseInt(Properties props, String key, int fallback) {
      try {
         return Integer.parseInt(props.getProperty(key, Integer.toString(fallback)).trim());
      } catch (NumberFormatException e) {
         return fallback;
      }
   }

   public void clampAll() {
      this.rainAmount = Math.max(0, Math.min(3, this.rainAmount));
      this.rainStyle = Math.max(0, Math.min(1, this.rainStyle));
      this.rainPixels = pixels(this.rainPixels);
      this.snowAmount = Math.max(0, Math.min(3, this.snowAmount));
      this.snowPixels = pixels(this.snowPixels);
      this.dustAmount = Math.max(0, Math.min(3, this.dustAmount));
      this.dustPixels = pixels(this.dustPixels);
      this.fogBlur = Math.max(0, Math.min(3, this.fogBlur));
      this.breathOpacity = Math.max(50, Math.min(250, this.breathOpacity));
      this.fogOpacity = Math.max(50, Math.min(250, this.fogOpacity));
      this.breathWhite = Math.max(0, Math.min(100, this.breathWhite));
      this.fogWhite = Math.max(0, Math.min(100, this.fogWhite));
      this.rimStyle = Math.max(0, Math.min(2, this.rimStyle));
   }

   private static int pixels(int value) {
      return value >= 64 ? 64 : (value >= 32 ? 32 : 16);
   }

   public void save() {
      Properties props = new Properties();
      props.setProperty("rain_amount", Integer.toString(this.rainAmount));
      props.setProperty("rain_style", Integer.toString(this.rainStyle));
      props.setProperty("rain_pixels", Integer.toString(this.rainPixels));
      props.setProperty("snow_amount", Integer.toString(this.snowAmount));
      props.setProperty("snow_pixels", Integer.toString(this.snowPixels));
      props.setProperty("inside", Boolean.toString(this.inside));
      props.setProperty("inside_frost", Boolean.toString(this.insideFrost));
      props.setProperty("breath", Boolean.toString(this.breath));
      props.setProperty("wipe_first_person", Boolean.toString(this.wipeFirstPerson));
      props.setProperty("wipe_third_person", Boolean.toString(this.wipeThirdPerson));
      props.setProperty("fog_blur", Integer.toString(this.fogBlur));
      props.setProperty("dust_amount", Integer.toString(this.dustAmount));
      props.setProperty("dust_pixels", Integer.toString(this.dustPixels));
      props.setProperty("wind", Boolean.toString(this.wind));
      props.setProperty("announced_wind", String.join(",", this.announcedWind));
      props.setProperty("glass_on", String.join(",", this.glassOn));
      props.setProperty("glass_off", String.join(",", this.glassOff));
      props.setProperty("glass_seen", String.join(",", this.glassSeen));
      props.setProperty("glass_mods", Boolean.toString(this.glassMods));
      props.setProperty("glass_mods_auto", String.join(",", this.glassModsAuto));
      props.setProperty("glass_mods_chosen", String.join(",", this.glassModsChosen));
      props.setProperty("glass_mods_off", String.join(",", this.glassModsOff));
      props.setProperty("breath_opacity", Integer.toString(this.breathOpacity));
      props.setProperty("fog_opacity", Integer.toString(this.fogOpacity));
      props.setProperty("breath_white", Integer.toString(this.breathWhite));
      props.setProperty("fog_white", Integer.toString(this.fogWhite));
      props.setProperty("rim", Integer.toString(this.rimStyle));

      try {
         Files.createDirectories(FILE.getParent());

         try (Writer writer = Files.newBufferedWriter(FILE)) {
            props.store(
               writer,
               "Weather Glass. rain_amount / snow_amount: 0 off, 1 light, 2 normal, 3 heavy; rain_style: 0 drops, 1 streaks; rain_pixels / snow_pixels: 16, 32 or 64 per block; inside: everything on the room's side of cold windows (condensation, rim, breath, wiping, blur), off keeps the rest as it is; inside_frost: frost on the inside of windows too; breath: breathing on cold glass fogs it a little; dust_amount: 0 off .. 3 heavy, dust storms in hot biomes; dust_pixels: 16, 32 or 64; wind: follow the wind of Particle Rain or WindLink; announced_wind: the mods already named in the chat; glass_on / glass_off: blocks of other mods set to be glass or not (ids, comma separated); glass_seen: glass of other mods found in a world, made ready at the start; glass_mods: other mods' glass at all; glass_mods_auto / _chosen / _off: mods whose glass is found by itself, only the blocks set to glass, or none; breath_opacity / fog_opacity: 50..250 percent; breath_white / fog_white: 0..100 percent; rim: 0 crystals, 1 frosted band, 2 none; wipe_first_person / wipe_third_person: the arm moves while wiping fogged glass"
            );
         }
      } catch (IOException e) {
         WeatherGlass.LOG.warn("Could not write {}", FILE, e);
      }
   }
}
