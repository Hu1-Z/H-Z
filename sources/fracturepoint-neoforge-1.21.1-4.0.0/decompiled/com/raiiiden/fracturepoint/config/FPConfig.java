package com.raiiiden.fracturepoint.config;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.EnumValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public final class FPConfig {
   public static final ModConfigSpec COMMON_SPEC;
   public static final ConfigValue<List<? extends String>> GOGGLE_HELMETS;
   public static final ConfigValue<List<? extends String>> CURE_CANCELED_EFFECTS;
   public static final BooleanValue PLATES_FROM_ALL_DAMAGE;
   public static final DoubleValue PLATE_SPEED_PER_KG;
   public static final IntValue FILTER_CAPACITY;
   public static final ModConfigSpec SERVER_SPEC;
   public static final BooleanValue CUSTOM_PATCHES;
   public static final ModConfigSpec CLIENT_SPEC;
   public static final BooleanValue LIGHT_FLOOR;
   public static final DoubleValue LIGHT_FLOOR_LEVEL;
   public static final BooleanValue GEAR_OVERLAYS;
   public static final BooleanValue PLATE_HUD;
   public static final BooleanValue VISION_FIRST_PERSON_ONLY;
   public static final BooleanValue VISOR_GLASS;
   public static final BooleanValue VISOR_AUTO_WIPE;
   private static List<? extends String> cachedSource;
   private static Set<ResourceLocation> cachedHelmets;

   private FPConfig() {
   }

   public static double plateSpeedPerKg() {
      return COMMON_SPEC.isLoaded() ? (Double)PLATE_SPEED_PER_KG.get() : 0.02;
   }

   public static int filterCapacity() {
      return COMMON_SPEC.isLoaded() ? (Integer)FILTER_CAPACITY.get() : 300;
   }

   public static boolean customPatches() {
      return !SERVER_SPEC.isLoaded() || (Boolean)CUSTOM_PATCHES.get();
   }

   public static boolean isConfiguredGoggleHelmet(ItemStack stack) {
      if (!COMMON_SPEC.isLoaded()) {
         return false;
      }

      List<? extends String> configured = (List<? extends String>)GOGGLE_HELMETS.get();
      if (configured.isEmpty()) {
         return false;
      }

      if (configured != cachedSource) {
         Set<ResourceLocation> ids = new HashSet<>();

         for (String entry : configured) {
            ResourceLocation id = ResourceLocation.tryParse(entry.trim());
            if (id != null) {
               ids.add(id);
            }
         }

         cachedSource = configured;
         cachedHelmets = ids;
      }

      return cachedHelmets.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
   }

   static {
      Builder common = new Builder();
      GOGGLE_HELMETS = common.comment(
            new String[]{
               "Helmets from any mod that can mount goggles and a battery, as modid:item.",
               "Pack helmets opt in with a goggles block and anything tagged fracturepoint:can_have_goggles",
               "also works; this list is added on top. Goggles are not drawn on these helmets."
            }
         )
         .defineListAllowEmpty("goggle_helmets", List.of(), value -> value instanceof String);
      CURE_CANCELED_EFFECTS = common.comment("Effects removed every tick while Cure is active.")
         .defineListAllowEmpty("cure_canceled_effects", List.of("minecraft:poison", "minecraft:wither"), value -> value instanceof String);
      PLATES_FROM_ALL_DAMAGE = common.comment(
            new String[]{
               "Plates also stop damage that has no attacker, such as falls and explosions without a source.",
               "Off keeps plates to hits from an entity or projectile, which is what they are rated against."
            }
         )
         .define("plates_from_all_damage", false);
      PLATE_SPEED_PER_KG = common.comment(
            new String[]{
               "How much slower each kg of intact plates makes the wearer, as a fraction of their speed.",
               "0.02 is 2% per kg: a 3.7 kg steel plate front and back costs about 15%.",
               "Materials that set speed_modifier use that instead."
            }
         )
         .defineInRange("plate_speed_per_kg", 0.02, 0.0, 0.25);
      FILTER_CAPACITY = common.comment(
            new String[]{
               "Seconds of protection a gas mask filter gives when it sets none itself. A filter only",
               "drains during the seconds it is actually stopping something."
            }
         )
         .defineInRange("filter_capacity", 300, 1, 100000);
      COMMON_SPEC = common.build();
      Builder server = new Builder();
      CUSTOM_PATCHES = server.comment(
            new String[]{
               "Let players paint their own patches in game. Painted patches name who drew them for moderation.",
               "Off stops the editor opening and the server taking new drawings, and draws already painted",
               "patches blank."
            }
         )
         .define("custom_patches", true);
      SERVER_SPEC = server.build();
      Builder client = new Builder();
      LIGHT_FLOOR = client.comment(
            new String[]{
               "Lift the light map to a minimum while a light amplifying vision is on, so goggles still",
               "have something to amplify under darkness mods that push light to pure black."
            }
         )
         .define("nvg_minimum_light", true);
      LIGHT_FLOOR_LEVEL = client.comment("How much light that floor is, 0 (off) to 1 (fully lit).").defineInRange("nvg_minimum_light_level", 0.08, 0.0, 1.0);
      GEAR_OVERLAYS = client.comment("Draw the first-person overlay of helmets and masks that define one (faceplates, visors).").define("gear_overlays", true);
      PLATE_HUD = client.comment("Show front and back plate integrity bars above the hotbar.").define("plate_hud", true);
      client.comment(
            new String[]{
               "The glass of masks and visors: the lens, what builds up on it and how it cracks. Each part",
               "can be switched off, and drawn REALISTIC or PIXEL (Minecraft style, on the overlay frames'",
               "pixel grid). The glass is a full-screen effect drawn every frame: on a weak graphics card or",
               "at a high resolution, switching parts off or the whole of it makes it cheaper."
            }
         )
         .translation("fracturepoint.configuration.visor_glass")
         .push("visor_glass");
      VISOR_GLASS = client.comment("Draw the glass effects at all. Off, the overlay frame is drawn plain and nothing builds up.")
         .translation("fracturepoint.configuration.visor_glass_enabled")
         .define("enabled", true);
      VISOR_AUTO_WIPE = client.comment("Wipe the glass by hand once it gets too dirty to see through. The wipe key works either way.")
         .translation("fracturepoint.configuration.visor_glass_auto_wipe")
         .define("auto_wipe", true);

      for (FPConfig.GlassPart part : FPConfig.GlassPart.values()) {
         part.enabled = client.comment(part.what).translation("fracturepoint.configuration.visor_glass_" + part.key).define(part.key, true);
         part.style = client.comment(new String[]{"How " + part.key + " is drawn: REALISTIC, or PIXEL, Minecraft style on the overlay frames'", "pixel grid."})
            .translation("fracturepoint.configuration.visor_glass_" + part.key + "_style")
            .defineEnum(part.key + "_style", FPConfig.GlassStyle.REALISTIC);
      }

      client.pop();
      VISION_FIRST_PERSON_ONLY = client.comment(
            new String[]{
               "Show the goggles' vision (night vision, thermal) only in first person. In third person the",
               "world looks plain, so you can see your own goggles' tubes lit on your head."
            }
         )
         .define("vision_first_person_only", false);
      CLIENT_SPEC = client.build();
      cachedHelmets = Set.of();
   }

   public enum GlassPart {
      LENS("lens", "The glass curving away toward the rim: the view pulled in, softened and split into colours there."),
      REFLECTIONS("reflections", "The coating's sheen and soft highlights of what is behind you, drifting as you turn."),
      SMUDGES("smudges", "Smudges, fingerprints and specks of dust on worn glass."),
      RAIN("rain", "Rain beading, running and streaming down the glass, and the wet film a wipe leaves."),
      SNOW("snow", "Snowflakes settling on the glass and melting into drops."),
      WATER("water", "Water washing over the glass when you go under or stand in a waterfall."),
      BREATH("breath", "Your breath fogging the inside of a gas mask, and a spent filter's fog."),
      BLOOD("blood", "Blood splattering the glass from hits up close."),
      DUST("dust", "Dust and grit building up in dry places."),
      SOOT("soot", "Soot from fires, smoke and blasts close by."),
      FROST("frost", "Frost creeping in from the rim in the cold."),
      CRACKS("cracks", "The glass cracking as the gear wears out. PIXEL is chunky cracks, REALISTIC fine hairline ones.");

      private final String key;
      private final String what;
      private BooleanValue enabled;
      private EnumValue<FPConfig.GlassStyle> style;

      GlassPart(String key, String what) {
         this.key = key;
         this.what = what;
      }

      public boolean on() {
         return (Boolean)FPConfig.VISOR_GLASS.get() && (Boolean)this.enabled.get();
      }

      public boolean pixel() {
         return this.style.get() == FPConfig.GlassStyle.PIXEL;
      }

      public int bit() {
         return 1 << this.ordinal();
      }

      public BooleanValue enabledValue() {
         return this.enabled;
      }

      public EnumValue<FPConfig.GlassStyle> styleValue() {
         return this.style;
      }

      public static int pixelBits() {
         int bits = 0;

         for (FPConfig.GlassPart part : values()) {
            if (part.pixel()) {
               bits |= part.bit();
            }
         }

         return bits;
      }
   }

   public enum GlassStyle {
      REALISTIC,
      PIXEL;
   }
}
