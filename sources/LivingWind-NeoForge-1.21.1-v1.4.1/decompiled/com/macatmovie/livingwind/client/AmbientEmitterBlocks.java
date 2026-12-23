package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public final class AmbientEmitterBlocks {
   private static final Map<String, AmbientEmitterBlocks.Kind> BASE_DEFAULTS = Map.ofEntries(
      Map.entry("aether:angelic_stone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether:carved_stone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether:hellfire_stone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether:light_angelic_stone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:aether_dirt", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:aether_dirt_path", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:aether_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:aether_long_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:aether_medium_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:aether_short_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:amberoot_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:amberoot_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:ambrelinn_moss_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:ambrelinn_moss_vines", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:arctic_snow", AmbientEmitterBlocks.Kind.SNOW),
      Map.entry("aether_ii:arctic_snow_block", AmbientEmitterBlocks.Kind.SNOW),
      Map.entry("aether_ii:blue_aercloud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:bryalinn_moss_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:bryalinn_moss_flowers", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:bryalinn_moss_vines", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:coarse_aether_dirt", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:cold_aercloud", AmbientEmitterBlocks.Kind.SNOW),
      Map.entry("aether_ii:enchanted_aether_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:ferrosite_mud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:ferrosite_sand", AmbientEmitterBlocks.Kind.SAND),
      Map.entry("aether_ii:golden_aercloud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:greatboa_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:greatboa_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:greatoak_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:greatoak_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:greatroot_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:greatroot_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:green_aercloud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:holystone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:holystone_rock", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:icestone", AmbientEmitterBlocks.Kind.SNOW),
      Map.entry("aether_ii:irradiated_greatboa_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_greatboa_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_greatoak_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_greatoak_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_greatroot_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_greatroot_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_holystone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:irradiated_skybirch_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_skybirch_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_skypine_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_skypine_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_skyplane_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_skyplane_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_skyroot_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_skyroot_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_wisproot_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_wisproot_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_wisptop_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:irradiated_wisptop_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:mossy_holystone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:purple_aercloud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:quicksoil", AmbientEmitterBlocks.Kind.SAND),
      Map.entry("aether_ii:shayelinn_moss_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:shayelinn_moss_vines", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether_ii:skybirch_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:skybirch_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:skypine_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:skypine_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:skyplane_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:skyplane_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:skyroot_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:skyroot_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:storm_aercloud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:unstable_holystone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether_ii:wisproot_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:wisproot_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:wisptop_leaf_pile", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether_ii:wisptop_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:beanstalk_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:canopy_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:dark_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:giant_cobblestone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("twilightforest:mangrove_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:mazestone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("twilightforest:mining_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:rainbow_oak_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:root", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("twilightforest:sorting_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:thorn_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:time_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:transformation_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:twilight_oak_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether:aether_dirt", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether:aether_dirt_path", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether:aether_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether:blue_aercloud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether:cold_aercloud", AmbientEmitterBlocks.Kind.SNOW),
      Map.entry("aether:crystal_fruit_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether:crystal_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether:decorated_holiday_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether:enchanted_aether_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("aether:golden_aercloud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether:golden_oak_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether:holiday_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("aether:holystone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether:icestone", AmbientEmitterBlocks.Kind.SNOW),
      Map.entry("aether:mossy_holystone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("aether:quicksoil", AmbientEmitterBlocks.Kind.SAND),
      Map.entry("aether:skyroot_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("regions_unexplored:alpha_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:argillite", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:argillite_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:ash", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:ash_vent", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:ashen_dirt", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:ashen_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:barley", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:bladed_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:bladed_tall_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:brimsprout_nylium", AmbientEmitterBlocks.Kind.NETHER_DUST),
      Map.entry("regions_unexplored:chalk", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:chalk_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:cobalt_nylium", AmbientEmitterBlocks.Kind.NETHER_DUST),
      Map.entry("regions_unexplored:cobalt_obsidian", AmbientEmitterBlocks.Kind.NETHER_DUST),
      Map.entry("regions_unexplored:deepslate_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:deepslate_prismoss", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:deepslate_viridescent_nylium", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:frozen_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:glistering_fern", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:glistering_nylium", AmbientEmitterBlocks.Kind.NETHER_DUST),
      Map.entry("regions_unexplored:glistering_wart", AmbientEmitterBlocks.Kind.NETHER_DUST),
      Map.entry("regions_unexplored:grass_sprouts", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:medium_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:mossy_stone", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:mycotoxic_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:mycotoxic_moss", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:peat_coarse_dirt", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:peat_dirt", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:peat_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:peat_mud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:peat_podzol", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:prismoss", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:prismoss_sprout", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:sandy_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:sandy_tall_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:silt_coarse_dirt", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:silt_dirt", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:silt_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:silt_mud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:silt_podzol", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:steppe_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:steppe_shrub", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:steppe_tall_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:stone_grass_block", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:viridescent_nylium", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("regions_unexplored:volcanic_ash", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("regions_unexplored:windswept_grass", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("twilightforest:clover_patch", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("twilightforest:cracked_deadrock", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("twilightforest:deadrock", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("twilightforest:fallen_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:fiddlehead", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("twilightforest:fluffy_cloud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("twilightforest:giant_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:hardened_dark_leaves", AmbientEmitterBlocks.Kind.LEAF),
      Map.entry("twilightforest:mayapple", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("twilightforest:moss_patch", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("twilightforest:rainy_cloud", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("twilightforest:snowy_cloud", AmbientEmitterBlocks.Kind.SNOW),
      Map.entry("twilightforest:trollsteinn", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("twilightforest:uberous_soil", AmbientEmitterBlocks.Kind.GRASS),
      Map.entry("twilightforest:weathered_deadrock", AmbientEmitterBlocks.Kind.DUST),
      Map.entry("twilightforest:wispy_cloud", AmbientEmitterBlocks.Kind.DUST)
   );
   private static final Map<String, AmbientEmitterBlocks.Kind> DEFAULTS = buildDefaults();
   private static volatile List<? extends String> lastEntries;
   private static volatile Map<ResourceLocation, AmbientEmitterBlocks.Kind> lastOverrides = Map.of();

   private static Map<String, AmbientEmitterBlocks.Kind> buildDefaults() {
      Map<String, AmbientEmitterBlocks.Kind> out = new HashMap<>(BASE_DEFAULTS);
      out.putAll(BiomeModAmbientDefaults.entries());
      out.put("minecraft:end_stone", AmbientEmitterBlocks.Kind.DUST);
      out.put("minecraft:end_stone_bricks", AmbientEmitterBlocks.Kind.DUST);
      out.put("minecraft:obsidian", AmbientEmitterBlocks.Kind.DUST);
      out.put("minecraft:purpur_block", AmbientEmitterBlocks.Kind.DUST);
      out.put("minecraft:purpur_pillar", AmbientEmitterBlocks.Kind.DUST);
      out.put("minecraft:chorus_plant", AmbientEmitterBlocks.Kind.GRASS);
      out.put("minecraft:chorus_flower", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:golden_grass_block", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:golden_grass", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:golden_short_grass", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:glaciated_grass_block", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:short_glaciated_grass", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:tall_glaciated_grass", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:arid_grass_block", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:arid_grass", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:lavic_skymetal_grass", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:short_lavic_grass", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:cherry_grass_block", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:cherry_grass", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:cherry_short_grass", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:swamp_grass_block", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:swamp_grass", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:swamp_mossy_skyrock", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:grimstone_mycelium", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:golden_mossy_skyrock", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:golden_mossy_tiled_skyrock", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:glaciated_mossy_skyrock", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:glaciated_mossy_skyrock_bricks", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:cherry_mossy_skyrock", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:cherry_mossy_tiled_skyrock", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:swamp_mossy_skyrock_bricks", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:mossy_sky_sandstone", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:mossy_sky_sandstone_bricks", AmbientEmitterBlocks.Kind.GRASS);
      out.put("skylands:skyrock", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:cobbled_skyrock", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:tiled_skyrock", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:polished_skyrock", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:glaciated_skyrock", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:cobbled_glaciated_skyrock", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:glaciated_skyrock_bricks", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:polished_glaciated_skyrock", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:chiseled_skyrock", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:chiseled_glaciated_skyrock", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:grimstone", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:polished_grimstone", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:grimstone_bricks", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:lavic_skymetal", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:polished_lavic_skymetal", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:lavic_skymetal_bricks", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:lavic_skymetal_tiles", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:sky_sandstone", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:polished_sky_sandstone", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:sky_sandstone_bricks", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:chiseled_sky_sandstone", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:sky_sandstone_pillar_base", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:shrine_floor", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:shrine_tiles", AmbientEmitterBlocks.Kind.DUST);
      out.put("skylands:sky_sand", AmbientEmitterBlocks.Kind.SAND);
      out.put("skylands:sulfur_sand", AmbientEmitterBlocks.Kind.SAND);
      out.put("skylands:shrine_sand", AmbientEmitterBlocks.Kind.SAND);
      out.put("skylands:cristalizedice", AmbientEmitterBlocks.Kind.SNOW);
      out.put("skylands:golden_leaves", AmbientEmitterBlocks.Kind.LEAF);
      out.put("skylands:glaciated_leaves", AmbientEmitterBlocks.Kind.LEAF);
      out.put("skylands:celestial_tree_leaves", AmbientEmitterBlocks.Kind.LEAF);
      out.put("skylands:lavic_burnt_leaves", AmbientEmitterBlocks.Kind.LEAF);
      return Map.copyOf(out);
   }

   private AmbientEmitterBlocks() {
   }

   public static boolean validEntry(Object candidate) {
      if (candidate instanceof String s) {
         int split = s.lastIndexOf(61);
         if (split <= 0 || split == s.length() - 1) {
            return false;
         }

         if (ResourceLocation.tryParse(s.substring(0, split).trim()) == null) {
            return false;
         }

         try {
            AmbientEmitterBlocks.Kind.valueOf(s.substring(split + 1).trim().toUpperCase(Locale.ROOT));
            return true;
         } catch (IllegalArgumentException ex) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static Map<ResourceLocation, AmbientEmitterBlocks.Kind> overrides() {
      List<? extends String> entries = (List<? extends String>)ClientWindConfig.AMBIENT_BLOCK_EMITTER_OVERRIDES.get();
      if (entries == lastEntries) {
         return lastOverrides;
      }

      synchronized (AmbientEmitterBlocks.class) {
         if (entries != lastEntries) {
            Map<ResourceLocation, AmbientEmitterBlocks.Kind> parsed = new HashMap<>();

            for (String entry : entries) {
               if (validEntry(entry)) {
                  int separator = entry.lastIndexOf(61);
                  ResourceLocation id = ResourceLocation.tryParse(entry.substring(0, separator).trim());
                  parsed.put(id, AmbientEmitterBlocks.Kind.valueOf(entry.substring(separator + 1).trim().toUpperCase(Locale.ROOT)));
               }
            }

            lastOverrides = Map.copyOf(parsed);
            lastEntries = entries;
         }
      }

      return lastOverrides;
   }

   public static AmbientEmitterBlocks.Kind resolve(BlockState state) {
      ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
      AmbientEmitterBlocks.Kind override = overrides().get(id);
      return override != null ? override : DEFAULTS.get(id.toString());
   }

   public static boolean isDefault(String id) {
      return DEFAULTS.containsKey(id);
   }

   public static AmbientEmitterBlocks.Kind defaultKind(String id) {
      return DEFAULTS.getOrDefault(id, AmbientEmitterBlocks.Kind.DUST);
   }

   public static List<String> allDefaults() {
      List<String> result = new ArrayList<>(DEFAULTS.keySet());
      result.sort(String::compareTo);
      return result;
   }

   public static List<String> installedDefaults() {
      List<String> out = new ArrayList<>();

      for (String id : DEFAULTS.keySet()) {
         ResourceLocation key = ResourceLocation.tryParse(id);
         if (key != null && BuiltInRegistries.BLOCK.containsKey(key)) {
            out.add(id);
         }
      }

      out.sort(String::compareTo);
      return out;
   }

   public enum Kind {
      GRASS,
      DUST,
      SAND,
      SNOW,
      LEAF,
      NETHER_DUST,
      NONE;
   }
}
