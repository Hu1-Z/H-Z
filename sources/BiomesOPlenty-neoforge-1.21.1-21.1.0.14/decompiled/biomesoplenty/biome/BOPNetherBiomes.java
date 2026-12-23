package biomesoplenty.biome;

import biomesoplenty.api.sound.BOPSounds;
import biomesoplenty.worldgen.placement.BOPNetherPlacements;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.NetherPlacements;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.AmbientAdditionsSettings;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.BiomeBuilder;
import net.minecraft.world.level.biome.BiomeGenerationSettings.Builder;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Carving;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class BOPNetherBiomes {
   private static void addFeature(Builder builder, Decoration step, ResourceKey<PlacedFeature> feature) {
      builder.addFeature(step, feature);
   }

   public static Biome crystallineChasm(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.STRIDER, 60, 1, 2));
      Builder biomeBuilder = new Builder(placedFeatureGetter, carverGetter);
      biomeBuilder.addCarver(Carving.AIR, Carvers.NETHER_CAVE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_OPEN);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE_EXTRA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NETHER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, VegetationPlacements.RED_MUSHROOM_NETHER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_MAGMA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_CLOSED);
      BiomeDefaultFeatures.addNetherDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LOCAL_MODIFICATIONS, BOPNetherPlacements.LARGE_ROSE_QUARTZ);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.SMALL_CRYSTAL);
      return new BiomeBuilder()
         .hasPrecipitation(false)
         .temperature(2.0F)
         .downfall(0.0F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .waterColor(4159204)
               .waterFogColor(329011)
               .fogColor(5832748)
               .skyColor(BOPOverworldBiomes.calculateSkyColor(2.0F))
               .ambientParticle(new AmbientParticleSettings(ParticleTypes.ELECTRIC_SPARK, 8.925E-4F))
               .ambientLoopSound(SoundEvents.AMBIENT_CRIMSON_FOREST_LOOP)
               .ambientMoodSound(new AmbientMoodSettings(SoundEvents.AMBIENT_BASALT_DELTAS_MOOD, 6000, 8, 2.0))
               .backgroundMusic(Musics.createGameMusic(BOPSounds.MUSIC_BIOME_CRYSTALLINE_CHASM))
               .build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome eruptingInferno(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.GHAST, 50, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.MAGMA_CUBE, 2, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.ZOMBIFIED_PIGLIN, 60, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.PIGLIN, 15, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.ENDERMAN, 1, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.STRIDER, 100, 1, 2));
      Builder biomeBuilder = new Builder(placedFeatureGetter, carverGetter);
      biomeBuilder.addCarver(Carving.AIR, Carvers.NETHER_CAVE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_OPEN);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.PATCH_FIRE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.PATCH_SOUL_FIRE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE_EXTRA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_MAGMA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_CLOSED);
      BiomeDefaultFeatures.addNetherDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.INFERNO_LAVA_LAKE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.INFERNO_LAVA_SPRING);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.INFERNO_SPLATTER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.LARGE_FUMAROLE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.SMALL_FUMAROLE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.BRIMSTONE_BUD);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.BRIMSTONE_CLUSTER);
      return new BiomeBuilder()
         .hasPrecipitation(false)
         .temperature(2.0F)
         .downfall(0.0F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .waterColor(4159204)
               .waterFogColor(329011)
               .fogColor(5188371)
               .skyColor(BOPOverworldBiomes.calculateSkyColor(2.0F))
               .ambientParticle(new AmbientParticleSettings(ParticleTypes.SMOKE, 2.3065104E-4F))
               .ambientLoopSound(SoundEvents.AMBIENT_BASALT_DELTAS_LOOP)
               .ambientMoodSound(new AmbientMoodSettings(SoundEvents.AMBIENT_BASALT_DELTAS_MOOD, 6000, 8, 2.0))
               .ambientAdditionsSound(new AmbientAdditionsSettings(SoundEvents.AMBIENT_BASALT_DELTAS_ADDITIONS, 0.0111))
               .backgroundMusic(Musics.createGameMusic(BOPSounds.MUSIC_BIOME_ERUPTING_INFERNO))
               .build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome undergrowth(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.GHAST, 50, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.MAGMA_CUBE, 2, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.HOGLIN, 9, 3, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.STRIDER, 60, 1, 2));
      Builder biomeBuilder = new Builder(placedFeatureGetter, carverGetter);
      biomeBuilder.addCarver(Carving.AIR, Carvers.NETHER_CAVE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_OPEN);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.PATCH_FIRE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.PATCH_SOUL_FIRE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE_EXTRA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NETHER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, VegetationPlacements.RED_MUSHROOM_NETHER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_MAGMA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_CLOSED);
      BiomeDefaultFeatures.addNetherDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.TREES_UNDERGROWTH);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.FLOWER_UNDERGROWTH);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.NETHER_BRAMBLE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.SPROUTS_UNDERGROWTH);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.DEAD_GRASS_45);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.NETHER_VINES);
      return new BiomeBuilder()
         .hasPrecipitation(false)
         .temperature(2.0F)
         .downfall(0.0F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .waterColor(4159204)
               .waterFogColor(329011)
               .fogColor(1843465)
               .skyColor(BOPOverworldBiomes.calculateSkyColor(2.0F))
               .ambientParticle(new AmbientParticleSettings(ParticleTypes.SPORE_BLOSSOM_AIR, 0.00357F))
               .ambientLoopSound(SoundEvents.AMBIENT_WARPED_FOREST_LOOP)
               .ambientMoodSound(new AmbientMoodSettings(SoundEvents.AMBIENT_CRIMSON_FOREST_MOOD, 6000, 8, 2.0))
               .ambientAdditionsSound(new AmbientAdditionsSettings(SoundEvents.AMBIENT_NETHER_WASTES_ADDITIONS, 0.0111))
               .backgroundMusic(Musics.createGameMusic(BOPSounds.MUSIC_BIOME_UNDERGROWTH))
               .build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome visceralHeap(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.GHAST, 50, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.ZOMBIFIED_PIGLIN, 100, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.STRIDER, 60, 1, 2));
      Builder biomeBuilder = new Builder(placedFeatureGetter, carverGetter);
      biomeBuilder.addCarver(Carving.AIR, Carvers.NETHER_CAVE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_OPEN);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_MAGMA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_CLOSED);
      BiomeDefaultFeatures.addNetherDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.BLOOD_LAKE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.BLOOD_SPRING);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.NETHER_BONE_SPINE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.FLESH_TENDON);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.HANGING_FLESH_TENDONS);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.POROUS_FLESH);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.PUS_BUBBLES);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.EYEBULB);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.HAIR);
      return new BiomeBuilder()
         .hasPrecipitation(false)
         .temperature(2.0F)
         .downfall(0.0F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .waterColor(4159204)
               .waterFogColor(329011)
               .fogColor(6299416)
               .skyColor(BOPOverworldBiomes.calculateSkyColor(2.0F))
               .ambientLoopSound(SoundEvents.AMBIENT_NETHER_WASTES_LOOP)
               .ambientMoodSound(new AmbientMoodSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD, 6000, 8, 2.0))
               .ambientAdditionsSound(new AmbientAdditionsSettings(SoundEvents.AMBIENT_CRIMSON_FOREST_ADDITIONS, 0.0111))
               .backgroundMusic(Musics.createGameMusic(BOPSounds.MUSIC_BIOME_VISCERAL_HEAP))
               .build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome witheredAbyss(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.ENDERMAN, 50, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.WITHER_SKELETON, 50, 1, 1));
      Builder biomeBuilder = new Builder(placedFeatureGetter, carverGetter);
      biomeBuilder.addCarver(Carving.AIR, Carvers.NETHER_CAVE);
      BiomeDefaultFeatures.addNetherDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.OBSIDIAN_SPLATTER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.BLACKSTONE_SPINES);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.BLACKSTONE_BULBS);
      return new BiomeBuilder()
         .hasPrecipitation(false)
         .temperature(2.0F)
         .downfall(0.0F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .waterColor(4159204)
               .waterFogColor(329011)
               .fogColor(657169)
               .skyColor(BOPOverworldBiomes.calculateSkyColor(2.0F))
               .grassColorOverride(3222582)
               .foliageColorOverride(3222582)
               .ambientLoopSound(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP)
               .ambientMoodSound(new AmbientMoodSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD, 6000, 8, 2.0))
               .backgroundMusic(Musics.createGameMusic(BOPSounds.MUSIC_BIOME_WITHERED_ABYSS))
               .build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }
}
