package biomesoplenty.biome;

import biomesoplenty.api.sound.BOPSounds;
import biomesoplenty.worldgen.carver.BOPConfiguredCarvers;
import biomesoplenty.worldgen.placement.BOPCavePlacements;
import biomesoplenty.worldgen.placement.BOPMiscOverworldPlacements;
import biomesoplenty.worldgen.placement.BOPVegetationPlacements;
import javax.annotation.Nullable;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.AquaticPlacements;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.BiomeBuilder;
import net.minecraft.world.level.biome.MobSpawnSettings.Builder;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Carving;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class BOPOverworldBiomes {
   @Nullable
   private static final Music NORMAL_MUSIC = null;
   private static final Music FOREST_MUSIC = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FOREST);
   private static final Music SWAMP_MUSIC = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_SWAMP);
   private static final Music JUNGLE_MUSIC = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_JUNGLE);
   private static final Music CAVE_MUSIC = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_DRIPSTONE_CAVES);
   private static final Music MOUNTAIN_MUSIC = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_JAGGED_PEAKS);
   private static final Music DESERT_MUSIC = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_DESERT);
   private static final Music MAGICAL_MUSIC = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_CHERRY_GROVE);

   protected static int calculateSkyColor(float color) {
      float $$1 = color / 3.0F;
      $$1 = Mth.clamp($$1, -1.0F, 1.0F);
      return Mth.hsvToRgb(0.62222224F - $$1 * 0.05F, 0.5F + $$1 * 0.1F, 1.0F);
   }

   private static Biome biome(
      boolean hasPrecipitation,
      float temperature,
      float downfall,
      Builder spawnBuilder,
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder,
      @Nullable Music music
   ) {
      return biome(hasPrecipitation, temperature, downfall, 4159204, 329011, spawnBuilder, biomeBuilder, music);
   }

   private static Biome biomeWithColorOverrides(
      boolean hasPrecipitation,
      float temperature,
      float downfall,
      int grassColor,
      int foliageColor,
      Builder spawnBuilder,
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder,
      @Nullable Music music
   ) {
      return biomeWithColorOverrides(hasPrecipitation, temperature, downfall, 4159204, 329011, grassColor, foliageColor, spawnBuilder, biomeBuilder, music);
   }

   private static Biome biome(
      boolean hasPrecipitation,
      float temperature,
      float downfall,
      int waterColor,
      int waterFogColor,
      Builder spawnBuilder,
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder,
      @Nullable Music music
   ) {
      return new BiomeBuilder()
         .hasPrecipitation(hasPrecipitation)
         .temperature(temperature)
         .downfall(downfall)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .waterColor(waterColor)
               .waterFogColor(waterFogColor)
               .fogColor(12638463)
               .skyColor(calculateSkyColor(temperature))
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .backgroundMusic(music)
               .build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   private static Biome biome(
      boolean hasPrecipitation,
      float temperature,
      float downfall,
      int waterColor,
      int waterFogColor,
      int fogColor,
      int skyColor,
      Builder spawnBuilder,
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder,
      @Nullable Music music
   ) {
      return new BiomeBuilder()
         .hasPrecipitation(hasPrecipitation)
         .temperature(temperature)
         .downfall(downfall)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .waterColor(waterColor)
               .waterFogColor(waterFogColor)
               .fogColor(fogColor)
               .skyColor(skyColor)
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .backgroundMusic(music)
               .build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   private static Biome biomeWithColorOverrides(
      boolean hasPrecipitation,
      float temperature,
      float downfall,
      int waterColor,
      int waterFogColor,
      int grassColor,
      int foliageColor,
      Builder spawnBuilder,
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder,
      @Nullable Music music
   ) {
      return new BiomeBuilder()
         .hasPrecipitation(hasPrecipitation)
         .temperature(temperature)
         .downfall(downfall)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .waterColor(waterColor)
               .waterFogColor(waterFogColor)
               .fogColor(12638463)
               .grassColorOverride(grassColor)
               .foliageColorOverride(foliageColor)
               .skyColor(calculateSkyColor(temperature))
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .backgroundMusic(music)
               .build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   private static Biome biomeWithColorOverrides(
      boolean hasPrecipitation,
      float temperature,
      float downfall,
      int waterColor,
      int waterFogColor,
      int fogColor,
      int grassColor,
      int foliageColor,
      int skyColor,
      Builder spawnBuilder,
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder,
      @Nullable Music music
   ) {
      return new BiomeBuilder()
         .hasPrecipitation(hasPrecipitation)
         .temperature(temperature)
         .downfall(downfall)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .waterColor(waterColor)
               .waterFogColor(waterFogColor)
               .fogColor(fogColor)
               .grassColorOverride(grassColor)
               .foliageColorOverride(foliageColor)
               .skyColor(skyColor)
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .backgroundMusic(music)
               .build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   private static Biome biomeWithColorOverridesAndParticles(
      boolean hasPrecipitation,
      float temperature,
      float downfall,
      int waterColor,
      int waterFogColor,
      int fogColor,
      int grassColor,
      int foliageColor,
      int skyColor,
      Builder spawnBuilder,
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder,
      ParticleOptions particleOptions,
      float particleProbability,
      @Nullable Music music
   ) {
      return new BiomeBuilder()
         .hasPrecipitation(hasPrecipitation)
         .temperature(temperature)
         .downfall(downfall)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .waterColor(waterColor)
               .waterFogColor(waterFogColor)
               .fogColor(fogColor)
               .grassColorOverride(grassColor)
               .foliageColorOverride(foliageColor)
               .skyColor(skyColor)
               .ambientParticle(new AmbientParticleSettings(particleOptions, particleProbability))
               .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
               .backgroundMusic(music)
               .build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   private static void addFeature(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder builder, Decoration step, ResourceKey<PlacedFeature> feature) {
      builder.addFeature(step, feature);
   }

   private static void globalOverworldGeneration(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder builder) {
      BiomeDefaultFeatures.addDefaultCarversAndLakes(builder);
      BiomeDefaultFeatures.addDefaultCrystalFormations(builder);
      BiomeDefaultFeatures.addDefaultMonsterRoom(builder);
      BiomeDefaultFeatures.addDefaultUndergroundVariety(builder);
      BiomeDefaultFeatures.addDefaultSprings(builder);
      BiomeDefaultFeatures.addSurfaceFreezing(builder);
   }

   private static void globalOverworldGenerationNoLavaLakes(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder builder) {
      builder.addCarver(Carving.AIR, Carvers.CAVE);
      builder.addCarver(Carving.AIR, Carvers.CAVE_EXTRA_UNDERGROUND);
      builder.addCarver(Carving.AIR, Carvers.CANYON);
      builder.addFeature(Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND);
      BiomeDefaultFeatures.addDefaultCrystalFormations(builder);
      BiomeDefaultFeatures.addDefaultMonsterRoom(builder);
      BiomeDefaultFeatures.addDefaultUndergroundVariety(builder);
      BiomeDefaultFeatures.addDefaultSprings(builder);
      BiomeDefaultFeatures.addSurfaceFreezing(builder);
   }

   public static Biome aspenGlade(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 5, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultFlowers(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_ASPEN_GLADE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FALLEN_BIRCH_LOG);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BARLEY_SPARSE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.YELLOW_MAPLE_LEAF_PILES_EXTRA);
      return biomeWithColorOverrides(true, 0.4F, 0.8F, 14527306, 13746762, spawnBuilder, biomeBuilder, FOREST_MUSIC);
   }

   public static Biome auroralGarden(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.caveSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.SHEEP, 12, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_AURORAL_GARDEN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_VIOLET);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_ICY_IRIS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return biomeWithColorOverrides(true, -0.25F, 0.5F, 3750089, 329011, 15793661, 14417148, 10876919, 12446972, spawnBuilder, biomeBuilder, MAGICAL_MUSIC);
   }

   public static Biome bayou(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.PIG, 10, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FROG, 10, 2, 5));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addSwampClayDisk(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_MUD);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_BAYOU);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_CATTAIL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_8);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILY_PAD_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return biomeWithColorOverrides(
         true, 0.95F, 0.9F, 6467460, 794908, 12638463, 7318096, 9165671, calculateSkyColor(0.95F), spawnBuilder, biomeBuilder, SWAMP_MUSIC
      );
   }

   public static Biome bog(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.PIG, 10, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_WATER);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addSwampClayDisk(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addCommonBerryBushes(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_BOG);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return biomeWithColorOverrides(true, 0.2F, 0.5F, 11048279, 13008731, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome coldDesert(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.POLAR_BEAR, 1, 1, 2));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 2, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LOCAL_MODIFICATIONS, BOPVegetationPlacements.COLD_DESERT_ROCKS);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.WASTELAND_GRASS_1);
      return biomeWithColorOverrides(false, 0.25F, 0.0F, 11375460, 11904876, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome coniferousForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean isSnowy) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      if (!isSnowy) {
         BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      }

      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 5, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.RABBIT, 4, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGenerationNoLavaLakes(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      BiomeDefaultFeatures.addRareBerryBushes(biomeBuilder);
      if (isSnowy) {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SNOWY_CONIFEROUS_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SNOWY);
      } else {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_CONIFEROUS_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_CONIFEROUS_FOREST);
      }

      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return biome(true, isSnowy ? -0.25F : 0.45F, 0.5F, spawnBuilder, biomeBuilder, FOREST_MUSIC);
   }

   public static Biome crag(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.GOAT, 10, 4, 6));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addExtraEmeralds(biomeBuilder);
      BiomeDefaultFeatures.addInfestedStone(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPMiscOverworldPlacements.CRAG_MOSS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPMiscOverworldPlacements.CRAG_SPLATTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_24);
      return biome(true, 0.6F, 0.6F, spawnBuilder, biomeBuilder, MOUNTAIN_MUSIC);
   }

   public static Biome deadForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH_2);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_DEAD_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_3);
      return biomeWithColorOverrides(true, 0.2F, 0.3F, 12234084, 12040035, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome dryland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.CHICKEN, 10, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.COW, 8, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 4, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_DRYLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DEAD_BUSH_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TINY_CACTUS);
      return biomeWithColorOverrides(false, 0.85F, 0.05F, 4159204, 329011, 12638463, 15065001, 14344371, 10395135, spawnBuilder, biomeBuilder, DESERT_MUSIC);
   }

   public static Biome duneBeach(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_SAND);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DUNE_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SEA_OATS);
      return biome(true, 0.7F, 0.4F, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome field(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean forest) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      BiomeDefaultFeatures.addRareBerryBushes(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROSE_BUSH_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SUNFLOWER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_FIELD);
      if (forest) {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_FIELD_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_15);
      } else {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_FIELD);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_WHITE_LAVENDER);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_10);
      }

      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_WILDFLOWER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return biomeWithColorOverrides(true, 0.4F, 0.7F, 6533741, 6533741, spawnBuilder, biomeBuilder, FOREST_MUSIC);
   }

   public static Biome firClearing(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean snowy) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 5, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.RABBIT, 4, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGenerationNoLavaLakes(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      BiomeDefaultFeatures.addRareBerryBushes(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_FIR_CLEARING);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FALLEN_FIR_LOG);
      if (!snowy) {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_CONIFEROUS_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_4);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      } else {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_1);
      }

      return biome(true, snowy ? -0.25F : 0.45F, 0.5F, spawnBuilder, biomeBuilder, FOREST_MUSIC);
   }

   public static Biome floodplain(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FROG, 10, 2, 5));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_WATER_EXTRA);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_RAINFOREST_FLOODPLAIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_RAINFOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILY_PAD_15);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HUGE_LILY_PAD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.WATERLILY_FLOWERS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_50);
      return biomeWithColorOverrides(true, 1.2F, 2.0F, 4172478, 268844, 8377405, 6016293, spawnBuilder, biomeBuilder, JUNGLE_MUSIC);
   }

   public static Biome fungalJungle(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FROG, 10, 2, 5));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_FUNGAL_JUNGLE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HUGE_TOADSTOOL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SMALL_TOADSTOOL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.DRIPSTONE_SPLATTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.MYCELIUM_SPLATTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_12);
      return biomeWithColorOverrides(true, 0.9F, 0.9F, 4185956, 274200, 14806371, 13428005, 14738722, 6479082, spawnBuilder, biomeBuilder, JUNGLE_MUSIC);
   }

   public static Biome glowingGrotto(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addPlainGrass(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addPlainVegetation(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.GLOWING_GROTTO_VEGETATION);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.GLOWING_GROTTO_MUD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.GLOWWORM_SILK_STRANDS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.GIANT_GLOWSHROOM_CAVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.HUGE_GLOWSHROOM_CAVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.MEDIUM_GLOWSHROOM_CAVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.SMALL_GLOWSHROOM_CAVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.EXTRA_GLOW_LICHEN);
      return biome(true, 0.5F, 0.5F, spawnBuilder, biomeBuilder, CAVE_MUSIC);
   }

   public static Biome grassland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE_DESERT);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_3);
      return biomeWithColorOverrides(true, 0.6F, 0.7F, 8963455, 6993519, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome gravelBeach(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_GRAVEL);
      return biome(true, 0.45F, 0.5F, 4020182, 329011, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome highland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.GOAT, 10, 4, 6));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LOCAL_MODIFICATIONS, BOPVegetationPlacements.HIGHLAND_ROCKS);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addExtraEmeralds(biomeBuilder);
      BiomeDefaultFeatures.addInfestedStone(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_64);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SCATTERED_ROCKS_HIGHLAND);
      return biome(true, 0.6F, 0.6F, spawnBuilder, biomeBuilder, MOUNTAIN_MUSIC);
   }

   public static Biome hotSprings(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_HOT_SPRING);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_GRAVEL);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_CALCITE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_BASALT);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_PACKED_MUD);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_THERMAL_CALCITE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_HOT_SPRINGS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.THIN_BAMBOO);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HOT_SPRING_VENTS);
      return biomeWithColorOverrides(true, 0.17F, 0.5F, 4445678, 270131, 8434839, 6332795, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome jacarandaGlade(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_128);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_JACARANDA_GLADE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_JACARANDA_GLADE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FALLEN_JACARANDA_LOG);
      return biomeWithColorOverrides(true, 0.7F, 0.8F, 8043631, 8634480, spawnBuilder, biomeBuilder, MAGICAL_MUSIC);
   }

   public static Biome jadeCliffs(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.PANDA, 1, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addExtraEmeralds(biomeBuilder);
      BiomeDefaultFeatures.addInfestedStone(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_JADE_CLIFFS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return biomeWithColorOverrides(true, 0.8F, 0.85F, 4159204, 329011, 12308949, 8168808, 9156462, 12045485, spawnBuilder, biomeBuilder, MOUNTAIN_MUSIC);
   }

   public static Biome lavenderField(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_64);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_LAVENDER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_LAVENDER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_LAVENDER_FIELD);
      return biomeWithColorOverrides(true, 0.8F, 0.7F, 10601325, 10601325, spawnBuilder, biomeBuilder, MAGICAL_MUSIC);
   }

   public static Biome lushDesert(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.RABBIT, 4, 2, 3));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.HUSK, 80, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.ARMADILLO, 6, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_HOT_SPRING);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.FLUID_SPRINGS, BOPMiscOverworldPlacements.SPRING_WATER_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_CACTUS_DECORATED);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_LUSH_DESERT);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_LUSH_DESERT);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DESERT_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SPARSE_DUNE_GRASS);
      return biomeWithColorOverrides(true, 0.9F, 0.5F, 4566514, 267827, 15720834, 13881686, spawnBuilder, biomeBuilder, DESERT_MUSIC);
   }

   public static Biome lushSavanna(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.RABBIT, 4, 2, 3));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.HUSK, 80, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.ARMADILLO, 6, 1, 2));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 8, 4, 8));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_POPPY);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROSE_BUSH_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_24);
      return biomeWithColorOverrides(true, 0.9F, 0.5F, 4566514, 267827, 15720834, 13881686, spawnBuilder, biomeBuilder, DESERT_MUSIC);
   }

   public static Biome mapleWoods(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean snowy) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 5, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.RABBIT, 4, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      BiomeDefaultFeatures.addRareBerryBushes(biomeBuilder);
      if (!snowy) {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_MAPLE_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SNOWY);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.RED_MAPLE_LEAF_PILES_EXTRA);
      } else {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SNOWY_MAPLE_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SNOWY);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_3);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.RED_MAPLE_LEAF_PILES);
      }

      return biome(true, snowy ? -0.25F : 0.25F, 0.5F, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome marsh(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.PIG, 10, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.CHICKEN, 10, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_WATER_MARSH);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_128);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_250);
      return biome(true, 0.65F, 0.7F, spawnBuilder, biomeBuilder, SWAMP_MUSIC);
   }

   public static Biome mediterraneanForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_CALCITE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_MEDITERRANEAN_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_DEFAULT_EXTENDED_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PEONY);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_3);
      return biome(true, 0.8F, 0.275F, 4566514, 267827, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome moor(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.GOAT, 10, 4, 6));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addExtraEmeralds(biomeBuilder);
      BiomeDefaultFeatures.addInfestedStone(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_RIVER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_MOOR);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_VIOLET);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SCRUB_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_12);
      return biomeWithColorOverrides(true, 0.6F, 0.6F, 7449200, 7914605, spawnBuilder, biomeBuilder, MOUNTAIN_MUSIC);
   }

   public static Biome muskeg(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FROG, 10, 2, 5));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_GRAVEL);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_MUD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_MUSKEG);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SMALL_BROWN_MUSHROOM);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPMiscOverworldPlacements.MUD_SPLATTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_1);
      return biomeWithColorOverrides(true, 0.0F, 0.6F, 9737838, 9280363, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome mysticGrove(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.caveSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.RABBIT, 4, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 4, 2, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.ALLAY, 8, 1, 1));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 4, 1, 1));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.ZOMBIE_VILLAGER, 5, 1, 1));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.SLIME, 100, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.WITCH, 20, 1, 1));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGenerationNoLavaLakes(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_WHITE_SAND);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_MYSTIC_GROVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_MYSTIC_GROVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BLUE_HYDRANGEA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HUGE_RED_MUSHROOM_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SMALL_RED_MUSHROOM);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.CLOVER_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILAC_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_15);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_10);
      return biomeWithColorOverrides(true, 0.7F, 0.8F, 10239972, 3015987, 16763354, 6934491, 7397557, 11202559, spawnBuilder, biomeBuilder, MAGICAL_MUSIC);
   }

   public static Biome oldGrowthDeadForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH_2);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_OLD_GROWTH_DEAD_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return biomeWithColorOverrides(true, 0.3F, 0.3F, 12234084, 12040035, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome ominousWoods(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.caveSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.ILLUSIONER, 50, 2, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.SPIDER, 100, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.SLIME, 100, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.ENDERMAN, 10, 1, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.WITCH, 5, 1, 1));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 2, 1, 1));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGenerationNoLavaLakes(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_OMINOUS_WOODS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_OMINOUS_WOODS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DEAD_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return biomeWithColorOverrides(true, 0.6F, 0.6F, 3220294, 656140, 7897509, 4999792, 7030908, 8692172, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome orchard(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_ORCHARD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_DEFAULT_EXTENDED_15);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.CLOVER_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROSE_BUSH_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return biomeWithColorOverrides(true, 0.8F, 0.4F, 11131753, 13236061, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome originValley(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean snowy) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.SPIDER, 100, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.ZOMBIE, 95, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.SKELETON, 100, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.CREEPER, 100, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.SLIME, 100, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addCarver(Carving.AIR, BOPConfiguredCarvers.ORIGIN_CAVE);
      BiomeDefaultFeatures.addDefaultMonsterRoom(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSprings(biomeBuilder);
      BiomeDefaultFeatures.addSurfaceFreezing(biomeBuilder);
      addFeature(biomeBuilder, Decoration.TOP_LAYER_MODIFICATION, BOPMiscOverworldPlacements.ORIGIN_GRAVEL_CLIFFS);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIRT);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GRAVEL);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_COAL_UPPER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_COAL_LOWER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_IRON_UPPER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_IRON_MIDDLE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_IRON_SMALL);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GOLD);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GOLD_LOWER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_REDSTONE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_REDSTONE_LOWER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND_MEDIUM);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND_LARGE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND_BURIED);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_ORIGIN_VALLEY);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_ORIGIN_VALLEY);
      return biomeWithColorOverrides(
         true,
         snowy ? -0.25F : 0.6F,
         0.6F,
         2110207,
         329011,
         12638463,
         10157919,
         3866368,
         8961023,
         spawnBuilder,
         biomeBuilder,
         Musics.createGameMusic(BOPSounds.MUSIC_BIOME_ORIGIN_VALLEY)
      );
   }

   public static Biome overgrownGreens(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_OVERGROWN_GREENS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_64);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HIGH_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.CLOVER_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HUGE_CLOVER);
      return biomeWithColorOverrides(true, 0.6F, 0.9F, 6209386, 5618801, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome pasture(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BARLEY);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_64);
      return biomeWithColorOverrides(true, 0.8F, 0.3F, 15002231, 13100658, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome prairie(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_PRAIRIE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_CONIFEROUS_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROOTED_STUMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.GOLDENROD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_24);
      return biomeWithColorOverrides(true, 0.8F, 0.3F, 15002231, 13100658, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome pumpkinPatch(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 5, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SEASONAL_PUMPKIN_PATCH);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.BIG_PUMPKIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PUMPKIN_PATCH);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ORANGE_MAPLE_LEAF_PILES);
      return biomeWithColorOverrides(true, 0.4F, 0.8F, 14532426, 13553994, spawnBuilder, biomeBuilder, FOREST_MUSIC);
   }

   public static Biome rainforest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.CHICKEN, 10, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.PIG, 10, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.PARROT, 40, 1, 2));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.OCELOT, 2, 1, 1));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_ORANGE_SAND);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      BiomeDefaultFeatures.addJungleMelons(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_RAINFOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_RAINFOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.BIG_DRIPLEAF);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_16);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILY_PAD_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SMALL_DRIPLEAF);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_10);
      return biomeWithColorOverrides(true, 1.2F, 2.0F, 4186009, 274214, 11002176, 8970560, spawnBuilder, biomeBuilder, JUNGLE_MUSIC);
   }

   public static Biome rockyRainforest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.CHICKEN, 10, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.PARROT, 40, 1, 2));
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.OCELOT, 2, 1, 1));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_ORANGE_SAND);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.FLUID_SPRINGS, BOPMiscOverworldPlacements.SPRING_WATER_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_RAINFOREST_CLIFFS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_RAINFOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_16);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.RAINFOREST_CLIFFS_VINES);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_10);
      return biomeWithColorOverrides(true, 1.2F, 2.0F, 4186009, 274214, 11002176, 8970560, spawnBuilder, biomeBuilder, JUNGLE_MUSIC);
   }

   public static Biome redwoodForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 5, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.RABBIT, 4, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGenerationNoLavaLakes(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_REDWOOD_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.MOSS_SPLATTER);
      return biomeWithColorOverrides(true, 0.8F, 0.6F, 11916636, 9355074, spawnBuilder, biomeBuilder, FOREST_MUSIC);
   }

   public static Biome rockyShrubland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.LLAMA, 5, 4, 6));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_ROCKY_SHRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SHRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return biome(true, 0.6F, 0.05F, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome scrubland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.ARMADILLO, 6, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPVegetationPlacements.TERMITE_MOUND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SCRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SCRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SCRUB_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DESERT_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return biome(false, 1.1F, 0.15F, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome shrubland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SHRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SHRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILAC_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return biome(true, 0.6F, 0.05F, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome seasonalForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 5, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultFlowers(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SEASONAL_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.RED_MAPLE_LEAF_PILES);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ORANGE_MAPLE_LEAF_PILES_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.YELLOW_MAPLE_LEAF_PILES);
      return biomeWithColorOverrides(true, 0.4F, 0.8F, 14522954, 13742666, spawnBuilder, biomeBuilder, FOREST_MUSIC);
   }

   public static Biome snowblossomGrove(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.SHEEP, 12, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.RABBIT, 4, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addMossyStoneBlock(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SNOWBLOSSOM_GROVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SNOWBLOSSOM_GROVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_3);
      return biomeWithColorOverrides(true, -0.25F, 0.8F, 9349259, 7705454, spawnBuilder, biomeBuilder, MAGICAL_MUSIC);
   }

   public static Biome spiderNest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.CAVE_SPIDER, 50, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addPlainGrass(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addPlainVegetation(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.HANGING_COBWEBS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.CORNER_COBWEBS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.WEBBING);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.SPIDER_EGGS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.STRINGY_COBWEB);
      return biome(true, 0.5F, 0.5F, spawnBuilder, biomeBuilder, CAVE_MUSIC);
   }

   public static Biome tropics(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.CHICKEN, 10, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.PIG, 10, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.PARROT, 40, 1, 2));
      spawnBuilder.addSpawn(MobCategory.WATER_AMBIENT, new SpawnerData(EntityType.PUFFERFISH, 15, 1, 3));
      spawnBuilder.addSpawn(MobCategory.WATER_AMBIENT, new SpawnerData(EntityType.TROPICAL_FISH, 25, 8, 8));
      spawnBuilder.addSpawn(MobCategory.WATER_CREATURE, new SpawnerData(EntityType.SQUID, 10, 4, 4));
      spawnBuilder.addSpawn(MobCategory.WATER_CREATURE, new SpawnerData(EntityType.DOLPHIN, 2, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_WHITE_SAND_EXTRA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_WHITE_SANDSTONE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      BiomeDefaultFeatures.addJungleMelons(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_TROPICS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_TROPICS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BLUE_HYDRANGEA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROSE_BUSH_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SHORT_BAMBOO);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return biome(true, 0.95F, 1.0F, 4445678, 270131, 11726335, 6733055, spawnBuilder, biomeBuilder, JUNGLE_MUSIC);
   }

   public static Biome tundra(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.WOLF, 5, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_GRAVEL_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_TUNDRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TUNDRA_SHRUBS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SCATTERED_ROCKS);
      return biomeWithColorOverrides(true, 0.2F, 0.5F, 12616537, 12949340, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome volcano(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_LAVA_SURFACE_EXTRA);
      addFeature(biomeBuilder, Decoration.FLUID_SPRINGS, BOPMiscOverworldPlacements.SPRING_LAVA_VOLCANO);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_VOLCANO_SMOOTH_BASALT);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_VOLCANO_BLACK_SANDSTONE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_VOLCANO_MAGMA);
      BiomeDefaultFeatures.addExtraEmeralds(biomeBuilder);
      BiomeDefaultFeatures.addInfestedStone(biomeBuilder);
      return biomeWithColorOverridesAndParticles(
         false,
         0.95F,
         0.3F,
         4566514,
         267827,
         8355711,
         4878395,
         5537090,
         calculateSkyColor(0.95F),
         spawnBuilder,
         biomeBuilder,
         ParticleTypes.WHITE_ASH,
         0.059046667F,
         MOUNTAIN_MUSIC
      );
   }

   public static Biome volcanicPlains(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.FLUID_SPRINGS, BOPMiscOverworldPlacements.SPRING_LAVA_VOLCANO);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_VOLCANIC_PLAINS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPMiscOverworldPlacements.MOSSY_BLACK_SAND_SPLATTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return biomeWithColorOverrides(false, 0.95F, 0.3F, 4566514, 267827, 4878395, 5537090, spawnBuilder, biomeBuilder, NORMAL_MUSIC);
   }

   public static Biome wasteland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.MONSTER, new SpawnerData(EntityType.HUSK, 80, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_WASTELAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_WASTELAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.WASTELAND_GRASS_2);
      return biomeWithColorOverridesAndParticles(
         false, 2.0F, 0.0F, 4405025, 789507, 14409153, 11375460, 11904876, 9020343, spawnBuilder, biomeBuilder, ParticleTypes.MYCELIUM, 0.00357F, DESERT_MUSIC
      );
   }

   public static Biome wastelandSteppe(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DEAD_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DESERT_GRASS_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.WASTELAND_GRASS_2);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return biomeWithColorOverrides(false, 2.0F, 0.0F, 4216450, 526363, 13490911, 13220230, 13091727, 8169686, spawnBuilder, biomeBuilder, DESERT_MUSIC);
   }

   public static Biome wetland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.PIG, 10, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FOX, 8, 2, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, new SpawnerData(EntityType.FROG, 10, 2, 5));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addSwampClayDisk(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_MUD);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_WETLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_WETLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_CATTAIL_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_8);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILY_PAD_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_10);
      return biomeWithColorOverrides(
         true, 0.6F, 0.7F, 2564473, 787227, 12638463, 5935967, 5215831, calculateSkyColor(0.6F), spawnBuilder, biomeBuilder, SWAMP_MUSIC
      );
   }

   public static Biome woodland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean dense) {
      Builder spawnBuilder = new Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_DEFAULT_EXTENDED_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROSE_BUSH_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FALLEN_LOG);
      if (dense) {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_DENSE_WOODLAND);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_12);
      } else {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_6);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_WOODLAND);
      }

      return biomeWithColorOverrides(true, 0.8F, 0.5F, 10273849, 8762376, spawnBuilder, biomeBuilder, FOREST_MUSIC);
   }
}
