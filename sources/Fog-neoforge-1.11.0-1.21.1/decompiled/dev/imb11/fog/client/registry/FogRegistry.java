package dev.imb11.fog.client.registry;

import dev.imb11.fog.api.CustomFogDefinition;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.NotNull;

public class FogRegistry {
   private static final Map<TagKey<Structure>, CustomFogDefinition> STRUCTURE_TAG_FOG_REGISTRY = new ConcurrentHashMap<>();
   private static final Map<ResourceLocation, CustomFogDefinition> STRUCTURE_FOG_REGISTRY = new ConcurrentHashMap<>();
   private static final Map<TagKey<Biome>, CustomFogDefinition> BIOME_TAG_FOG_REGISTRY = new ConcurrentHashMap<>();
   private static final Map<ResourceLocation, CustomFogDefinition> BIOME_FOG_REGISTRY = new ConcurrentHashMap<>();
   private static final Map<ResourceLocation, ResourceLocation> TAGGED_BIOME_TO_FOG_CACHE = new ConcurrentHashMap<>();
   private static final Map<ResourceLocation, Set<ResourceLocation>> TAGGED_BIOME_SKIP_LIST = new ConcurrentHashMap<>();

   @NotNull
   public static Map<TagKey<Structure>, CustomFogDefinition> getStructureTagFogRegistry() {
      return STRUCTURE_TAG_FOG_REGISTRY;
   }

   @NotNull
   public static Map<ResourceLocation, CustomFogDefinition> getStructureFogRegistry() {
      return STRUCTURE_FOG_REGISTRY;
   }

   @NotNull
   public static Map<TagKey<Biome>, CustomFogDefinition> getBiomeTagFogRegistry() {
      return BIOME_TAG_FOG_REGISTRY;
   }

   @NotNull
   public static Map<ResourceLocation, CustomFogDefinition> getBiomeFogRegistry() {
      return BIOME_FOG_REGISTRY;
   }

   @NotNull
   public static CustomFogDefinition getFogDefinitionOrDefault(@NotNull ResourceLocation biomeId, @NotNull ClientLevel world) {
      CustomFogDefinition biomeFogDefinition = getBiomeFogRegistry().get(biomeId);
      if (biomeFogDefinition != null) {
         return biomeFogDefinition;
      }

      ResourceLocation cachedFogId = TAGGED_BIOME_TO_FOG_CACHE.get(biomeId);
      if (cachedFogId != null) {
         return getBiomeTagFogRegistry().get(TagKey.create(Registries.BIOME, cachedFogId));
      }

      Set<ResourceLocation> skippedTags = TAGGED_BIOME_SKIP_LIST.getOrDefault(biomeId, new HashSet<>());
      Registry<Biome> biomeRegistry = world.registryAccess().registryOrThrow(Registries.BIOME);

      for (Entry<TagKey<Biome>, CustomFogDefinition> biomeTagFogEntry : getBiomeTagFogRegistry().entrySet()) {
         TagKey<Biome> tagKey = biomeTagFogEntry.getKey();
         ResourceLocation tagId = tagKey.location();
         if (!skippedTags.contains(tagId)) {
            Optional<Named<Biome>> entryListOptional = biomeRegistry.getTag(tagKey);
            if (entryListOptional.isPresent()) {
               for (Holder<Biome> entry : entryListOptional.get()) {
                  if (((ResourceKey)entry.unwrapKey().get()).location().equals(biomeId)) {
                     TAGGED_BIOME_TO_FOG_CACHE.put(biomeId, tagId);
                     TAGGED_BIOME_SKIP_LIST.put(biomeId, skippedTags);
                     return biomeTagFogEntry.getValue();
                  }
               }

               skippedTags.add(tagId);
            }
         }
      }

      TAGGED_BIOME_SKIP_LIST.put(biomeId, skippedTags);
      return CustomFogDefinition.getDefault(world);
   }

   public static void resetCaches() {
      TAGGED_BIOME_TO_FOG_CACHE.clear();
      TAGGED_BIOME_SKIP_LIST.clear();
   }
}
