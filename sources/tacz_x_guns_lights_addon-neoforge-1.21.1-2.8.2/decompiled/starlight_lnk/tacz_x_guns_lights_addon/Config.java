package starlight_lnk.tacz_x_guns_lights_addon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public final class Config {
   public static final ModConfigSpec SPEC;
   public static final BooleanValue MUZZLE_FLASH_ENABLED;
   public static final IntValue MUZZLE_LIGHT_LEVEL;
   public static final IntValue MUZZLE_DEVICE_LIGHT_PERCENT;
   public static final IntValue MUZZLE_FLASH_DURATION_TICKS;
   public static final ConfigValue<List<? extends String>> MUZZLE_FLASH_BLACKLIST;
   public static final BooleanValue MUZZLE_FLASH_AUTO_DETECT;
   public static final ConfigValue<List<? extends String>> MUZZLE_FLASH_AUTO_DETECT_KEYWORDS;
   public static final BooleanValue BULLET_LIGHTING_ENABLED;
   public static final DoubleValue BULLET_TRACER_STEP_BLOCKS;
   public static final IntValue BULLET_TRACER_TTL_TICKS;
   public static final IntValue BULLET_TRACER_LIGHT_LEVEL;
   public static final DoubleValue GLOBAL_BRIGHTNESS_SCALE;
   public static final BooleanValue DEBUG_LOG_STATS;
   private static volatile List<? extends String> cachedBlacklistRaw = null;
   private static volatile Set<String> cachedBlacklistSet = Collections.emptySet();
   private static volatile List<? extends String> cachedKeywordsRaw = null;
   private static volatile List<String> cachedKeywordsList = Collections.emptyList();
   private static volatile Config.Snapshot customSnapshot = null;

   private Config() {
   }

   public static void register(ModContainer container) {
      container.registerConfig(Type.CLIENT, SPEC, "tacz_x_guns_lights_addon-client.toml");
   }

   public static int applyBrightnessScale(int rawLevel) {
      double scale = (Double)GLOBAL_BRIGHTNESS_SCALE.get();
      if (scale >= 1.0) {
         return rawLevel;
      }

      if (scale <= 0.0) {
         return 0;
      }

      int scaled = (int)Math.round(rawLevel * scale);
      return Math.max(0, Math.min(15, scaled));
   }

   public static int applyMuzzleDevicePercent(int rawLevel) {
      int percent = (Integer)MUZZLE_DEVICE_LIGHT_PERCENT.get();
      if (percent >= 100) {
         return rawLevel;
      }

      if (percent <= 0) {
         return 0;
      }

      int scaled = Math.round(rawLevel * percent / 100.0F);
      return Math.max(1, Math.min(15, scaled));
   }

   public static boolean isMuzzleFlashBlacklisted(ResourceLocation gunId) {
      if (gunId == null) {
         return false;
      }

      String id = gunId.toString();
      List<? extends String> rawBlacklist = (List<? extends String>)MUZZLE_FLASH_BLACKLIST.get();
      if (rawBlacklist != cachedBlacklistRaw) {
         Set<String> rebuilt = new HashSet<>(rawBlacklist.size());

         for (String s : rawBlacklist) {
            if (s != null && !s.isBlank()) {
               rebuilt.add(s.trim().toLowerCase(Locale.ROOT));
            }
         }

         cachedBlacklistSet = rebuilt;
         cachedBlacklistRaw = rawBlacklist;
      }

      if (cachedBlacklistSet.contains(id)) {
         return true;
      }

      if (!(Boolean)MUZZLE_FLASH_AUTO_DETECT.get()) {
         return false;
      }

      List<? extends String> rawKeywords = (List<? extends String>)MUZZLE_FLASH_AUTO_DETECT_KEYWORDS.get();
      if (rawKeywords != cachedKeywordsRaw) {
         List<String> rebuilt = new ArrayList<>(rawKeywords.size());

         for (String s : rawKeywords) {
            if (s != null && !s.isBlank()) {
               rebuilt.add(s.trim().toLowerCase(Locale.ROOT));
            }
         }

         cachedKeywordsList = rebuilt;
         cachedKeywordsRaw = rawKeywords;
      }

      for (String keyword : cachedKeywordsList) {
         if (id.contains(keyword)) {
            return true;
         }
      }

      return false;
   }

   public static void saveCustomSnapshot() {
      customSnapshot = currentSnapshot();
   }

   private static Config.Snapshot currentSnapshot() {
      return new Config.Snapshot(
         (Boolean)MUZZLE_FLASH_ENABLED.get(),
         (Integer)MUZZLE_LIGHT_LEVEL.get(),
         (Integer)MUZZLE_DEVICE_LIGHT_PERCENT.get(),
         (Integer)MUZZLE_FLASH_DURATION_TICKS.get(),
         (Boolean)BULLET_LIGHTING_ENABLED.get(),
         (Integer)BULLET_TRACER_LIGHT_LEVEL.get(),
         (Integer)BULLET_TRACER_TTL_TICKS.get(),
         (Double)BULLET_TRACER_STEP_BLOCKS.get(),
         (Double)GLOBAL_BRIGHTNESS_SCALE.get()
      );
   }

   private static void applySnapshot(Config.Snapshot s) {
      MUZZLE_FLASH_ENABLED.set(s.muzzleEnabled);
      MUZZLE_LIGHT_LEVEL.set(s.muzzleLevel);
      MUZZLE_DEVICE_LIGHT_PERCENT.set(s.muzzleDevicePercent);
      MUZZLE_FLASH_DURATION_TICKS.set(s.flashDuration);
      BULLET_LIGHTING_ENABLED.set(s.bulletEnabled);
      BULLET_TRACER_LIGHT_LEVEL.set(s.bulletLevel);
      BULLET_TRACER_TTL_TICKS.set(s.bulletTtl);
      BULLET_TRACER_STEP_BLOCKS.set(s.bulletStep);
      GLOBAL_BRIGHTNESS_SCALE.set(s.brightnessScale);
   }

   public static void applyPreset(Config.Preset p) {
      switch (p) {
         case LOW:
            applySnapshot(new Config.Snapshot(true, 8, 100, 2, true, 6, 2, 4.0, 0.6));
            break;
         case MEDIUM:
            applySnapshot(new Config.Snapshot(true, 12, 100, 2, true, 9, 3, 3.0, 1.0));
            break;
         case HIGH:
            applySnapshot(new Config.Snapshot(true, 14, 100, 3, true, 12, 4, 2.0, 1.0));
            break;
         case CINEMATIC:
            applySnapshot(new Config.Snapshot(true, 15, 100, 4, true, 14, 5, 1.5, 1.0));
            break;
         case CUSTOM:
            if (customSnapshot != null) {
               applySnapshot(customSnapshot);
            }
      }
   }

   public static Config.Preset detectCurrentPreset() {
      Config.Snapshot cur = currentSnapshot();

      for (Config.Preset p : new Config.Preset[]{Config.Preset.LOW, Config.Preset.MEDIUM, Config.Preset.HIGH, Config.Preset.CINEMATIC}) {
         if (snapshotFor(p).equals(cur)) {
            return p;
         }
      }

      return Config.Preset.CUSTOM;
   }

   private static Config.Snapshot snapshotFor(Config.Preset p) {
      return switch (p) {
         case LOW -> new Config.Snapshot(true, 8, 100, 2, true, 6, 2, 4.0, 0.6);
         case MEDIUM -> new Config.Snapshot(true, 12, 100, 2, true, 9, 3, 3.0, 1.0);
         case HIGH -> new Config.Snapshot(true, 14, 100, 3, true, 12, 4, 2.0, 1.0);
         case CINEMATIC -> new Config.Snapshot(true, 15, 100, 4, true, 14, 5, 1.5, 1.0);
         case CUSTOM -> currentSnapshot();
      };
   }

   public static void resetToDefaults() {
      applyPreset(Config.Preset.MEDIUM);
      customSnapshot = null;
   }

   static {
      Builder b = new Builder();
      b.push("muzzle_flash");
      MUZZLE_FLASH_ENABLED = b.comment("Enable muzzle-flash dynamic lighting when firing TaCZ guns.").define("enabled", true);
      MUZZLE_LIGHT_LEVEL = b.comment("Light level of an unsuppressed muzzle flash (1..15).").defineInRange("lightLevel", 14, 1, 15);
      MUZZLE_DEVICE_LIGHT_PERCENT = b.comment(
            new String[]{
               "Muzzle flash brightness (as % of lightLevel) when a silencer or a",
               "muzzle brake/compensator is attached (TaCZ keeps both in the same slot).",
               "100 = unaffected, 50 = half brightness, 0 = flash fully disabled (Off)."
            }
         )
         .defineInRange("muzzleDeviceLightPercent", 100, 0, 100);
      MUZZLE_FLASH_DURATION_TICKS = b.comment("How many client ticks a muzzle flash stays lit (1 tick = 1/20 sec).").defineInRange("durationTicks", 2, 1, 20);
      MUZZLE_FLASH_BLACKLIST = b.comment(
            new String[]{
               "Gun IDs that should never spawn a muzzle-flash light (e.g. crossbows,",
               "grenade launchers — anything that doesn't realistically flash).",
               "One entry per line, format \"namespace:path\", e.g. \"tacz:crossbow\".",
               "Find the exact ID from the gun's data-pack file name (without .json)."
            }
         )
         .defineList("muzzleFlashBlacklist", List.of(), o -> o instanceof String);
      MUZZLE_FLASH_AUTO_DETECT = b.comment(
            new String[]{
               "TaCZ has no real \"is this a bow/crossbow\" flag — every weapon (including",
               "crossbows made from TaCZ) is the exact same gun type under the hood, just a",
               "different resource-pack skin. So this is a heuristic, not a hard detector:",
               "if enabled, a gun is auto-skipped when its ID (namespace:path) contains any",
               "of the keywords below, case-insensitive. Good enough to catch most crossbow/",
               "bow-style weapons out of the box without listing every one by hand. Use the",
               "exact muzzleFlashBlacklist above for anything this heuristic misses."
            }
         )
         .define("autoDetectBowLikeWeapons", true);
      MUZZLE_FLASH_AUTO_DETECT_KEYWORDS = b.comment("Keywords checked against each gun's ID when autoDetectBowLikeWeapons is on.")
         .defineList("muzzleFlashAutoDetectKeywords", List.of("bow", "crossbow", "arrow"), o -> o instanceof String);
      b.pop();
      b.push("bullet_trail");
      BULLET_LIGHTING_ENABLED = b.comment("Enable dynamic trail-light following TaCZ bullets in flight.").define("enabled", true);
      b.pop();
      b.push("bullet_tracer");
      BULLET_TRACER_STEP_BLOCKS = b.comment("Distance in blocks between consecutive trail sparks.").defineInRange("stepBlocks", 3.0, 0.5, 16.0);
      BULLET_TRACER_TTL_TICKS = b.comment("How many ticks each spark stays lit (1 tick = 1/20 sec).").defineInRange("ttlTicks", 3, 1, 20);
      BULLET_TRACER_LIGHT_LEVEL = b.comment("Light level emitted by each spark (1..15).").defineInRange("lightLevel", 10, 1, 15);
      b.pop();
      b.push("render");
      GLOBAL_BRIGHTNESS_SCALE = b.comment(
            new String[]{
               "Global brightness multiplier applied to all new light sources.",
               "1.0 = use configured levels as-is.",
               "0.0 = effectively disable lighting without unloading the mixin."
            }
         )
         .defineInRange("globalBrightnessScale", 1.0, 0.0, 1.0);
      b.pop();
      b.push("internals");
      DEBUG_LOG_STATS = b.comment("If true, print active light-source counts to INFO log every 10 seconds.").define("debugLogStats", false);
      b.pop();
      SPEC = b.build();
   }

   public enum Preset {
      LOW,
      MEDIUM,
      HIGH,
      CINEMATIC,
      CUSTOM;

      public Config.Preset next() {
         return switch (this) {
            case LOW -> MEDIUM;
            case MEDIUM -> HIGH;
            case HIGH -> CINEMATIC;
            case CINEMATIC -> LOW;
            case CUSTOM -> MEDIUM;
         };
      }
   }

   private record Snapshot(
      boolean muzzleEnabled,
      int muzzleLevel,
      int muzzleDevicePercent,
      int flashDuration,
      boolean bulletEnabled,
      int bulletLevel,
      int bulletTtl,
      double bulletStep,
      double brightnessScale
   ) {
   }
}
