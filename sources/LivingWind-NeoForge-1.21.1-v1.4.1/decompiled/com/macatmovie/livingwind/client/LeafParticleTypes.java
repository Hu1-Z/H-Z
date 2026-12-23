package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class LeafParticleTypes {
   private static final TagKey<Block> NEEDLE_TAG = TagKey.create(Registries.BLOCK, ResourceLocation.tryParse("minecraft:spawn_falling_needles"));
   private static final TagKey<Block> BROADLEAF_TAG = TagKey.create(Registries.BLOCK, ResourceLocation.tryParse("minecraft:spawn_falling_leaves"));
   private static final Set<String> NEEDLE_SPECIES = Set.of(
      "spruce",
      "pine",
      "fir",
      "cypress",
      "cedar",
      "redwood",
      "sequoia",
      "hemlock",
      "juniper",
      "larch",
      "yew",
      "douglas",
      "araucaria",
      "conifer",
      "podocarpus",
      "cryptomeria",
      "hinoki",
      "balsam",
      "norway_spruce"
   );
   private static List<? extends String> lastEntries = List.of();
   private static Map<ResourceLocation, LeafParticleTypes.Type> overrides = Map.of();

   private LeafParticleTypes() {
   }

   public static boolean validEntry(Object value) {
      if (!(value instanceof String raw)) {
         return false;
      } else {
         int eq = raw.lastIndexOf(61);
         if (eq >= 1 && eq < raw.length() - 1) {
            ResourceLocation id = ResourceLocation.tryParse(raw.substring(0, eq).trim());
            if (id == null) {
               return false;
            }

            String type = raw.substring(eq + 1).trim().toUpperCase(Locale.ROOT);
            return type.equals("CONIFER") || type.equals("BROADLEAF");
         } else {
            return false;
         }
      }
   }

   private static synchronized Map<ResourceLocation, LeafParticleTypes.Type> custom() {
      List<? extends String> current = (List<? extends String>)ClientWindConfig.LEAF_TYPE_OVERRIDES.get();
      if (!current.equals(lastEntries)) {
         Map<ResourceLocation, LeafParticleTypes.Type> next = new HashMap<>();

         for (String raw : current) {
            if (validEntry(raw)) {
               int eq = raw.lastIndexOf(61);
               ResourceLocation id = ResourceLocation.tryParse(raw.substring(0, eq).trim());
               next.put(id, LeafParticleTypes.Type.valueOf(raw.substring(eq + 1).trim().toUpperCase(Locale.ROOT)));
            }
         }

         overrides = Map.copyOf(next);
         lastEntries = List.copyOf(current);
      }

      return overrides;
   }

   public static boolean hasOverride(BlockState state) {
      return custom().containsKey(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
   }

   public static LeafParticleTypes.Type resolve(BlockState state) {
      ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
      LeafParticleTypes.Type forced = custom().get(id);
      return forced != null ? forced : resolveAutomatic(state);
   }

   public static LeafParticleTypes.Type resolveAutomatic(BlockState state) {
      if (state.is(NEEDLE_TAG)) {
         return LeafParticleTypes.Type.CONIFER;
      }

      if (state.is(BROADLEAF_TAG)) {
         return LeafParticleTypes.Type.BROADLEAF;
      }

      String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();

      for (String species : NEEDLE_SPECIES) {
         if (name.equals(species) || name.startsWith(species + "_") || name.endsWith("_" + species) || name.contains("_" + species + "_")) {
            return LeafParticleTypes.Type.CONIFER;
         }
      }

      return LeafParticleTypes.Type.BROADLEAF;
   }

   public enum Type {
      BROADLEAF,
      CONIFER;
   }
}
