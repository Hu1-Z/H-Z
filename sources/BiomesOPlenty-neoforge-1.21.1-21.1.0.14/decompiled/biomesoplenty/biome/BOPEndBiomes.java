package biomesoplenty.biome;

import biomesoplenty.init.ModParticles;
import biomesoplenty.worldgen.placement.BOPEndPlacements;
import biomesoplenty.worldgen.placement.BOPVegetationPlacements;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.placement.EndPlacements;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.BiomeBuilder;
import net.minecraft.world.level.biome.MobSpawnSettings.Builder;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class BOPEndBiomes {
   public static Biome endWilds(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder mobSpawnBuilder = new Builder();
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addFeature(Decoration.SURFACE_STRUCTURES, EndPlacements.END_GATEWAY_RETURN);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.TREES_END_WILDS);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.FLOWER_END_WILDS);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.PATCH_ENDERPHYTES);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.LUMALOOP);
      return new BiomeBuilder()
         .hasPrecipitation(false)
         .temperature(0.5F)
         .downfall(0.5F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .grassColorOverride(15381341)
               .foliageColorOverride(15381341)
               .waterColor(4159204)
               .waterFogColor(329011)
               .fogColor(10518688)
               .skyColor(0)
               .ambientParticle(new AmbientParticleSettings(ModParticles.END_SPORE, 0.005F))
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .build()
         )
         .mobSpawnSettings(mobSpawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome endReef(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder mobSpawnBuilder = new Builder();
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addFeature(Decoration.SURFACE_STRUCTURES, EndPlacements.END_GATEWAY_RETURN);
      biomeBuilder.addFeature(Decoration.UNDERGROUND_DECORATION, BOPEndPlacements.JAGGED_SANDSTONE);
      biomeBuilder.addFeature(Decoration.UNDERGROUND_DECORATION, BOPEndPlacements.TIDEPOOL);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.DEAD_CORAL);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.DEAD_CORAL_PATCH);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.BARNACLES);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.WISPJELLY);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DEAD_GRASS);
      return new BiomeBuilder()
         .hasPrecipitation(false)
         .temperature(0.5F)
         .downfall(0.5F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .grassColorOverride(15073276)
               .foliageColorOverride(15073276)
               .waterColor(15073276)
               .waterFogColor(4409673)
               .fogColor(10518688)
               .skyColor(0)
               .ambientParticle(new AmbientParticleSettings(ModParticles.WISP_BUBBLE, 0.001F))
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .build()
         )
         .mobSpawnSettings(mobSpawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome endCorruption(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder mobSpawnBuilder = new Builder();
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addFeature(Decoration.SURFACE_STRUCTURES, EndPlacements.END_GATEWAY_RETURN);
      biomeBuilder.addFeature(Decoration.LOCAL_MODIFICATIONS, BOPEndPlacements.ANOMALY);
      biomeBuilder.addFeature(Decoration.LAKES, BOPEndPlacements.LIQUID_NULL_LAKE);
      biomeBuilder.addFeature(Decoration.FLUID_SPRINGS, BOPEndPlacements.LIQUID_NULL_SPRING);
      biomeBuilder.addFeature(Decoration.UNDERGROUND_DECORATION, BOPEndPlacements.MONOLITH);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.TREES_END_CORRUPTION);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.PATCH_NULL_PLANTS);
      return new BiomeBuilder()
         .hasPrecipitation(false)
         .temperature(0.5F)
         .downfall(0.5F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .grassColorOverride(8174955)
               .foliageColorOverride(4764952)
               .waterColor(4159204)
               .waterFogColor(329011)
               .fogColor(10518688)
               .skyColor(0)
               .ambientParticle(new AmbientParticleSettings(ModParticles.BINARY, 3.75E-4F))
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .build()
         )
         .mobSpawnSettings(mobSpawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }
}
