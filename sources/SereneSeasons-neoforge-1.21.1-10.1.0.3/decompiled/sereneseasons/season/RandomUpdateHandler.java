package sereneseasons.season;

import com.google.common.collect.Lists;
import glitchcore.event.TickEvent.Phase;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.storage.ServerLevelData;
import sereneseasons.api.season.Season;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.config.SeasonsConfig;
import sereneseasons.init.ModConfig;
import sereneseasons.init.ModTags;

public class RandomUpdateHandler {
   private static void adjustWeatherFrequency(Level world, Season.SubSeason subSeason) {
      if (ModConfig.seasons.changeWeatherFrequency) {
         ServerLevelData serverLevelData = (ServerLevelData)world.getLevelData();
         SeasonsConfig.SeasonProperties seasonProperties = ModConfig.seasons.getSeasonProperties(subSeason);
         if (seasonProperties.canRain()) {
            if (!world.getLevelData().isRaining() && serverLevelData.getRainTime() > seasonProperties.maxRainTime()) {
               serverLevelData.setRainTime(
                  world.random.nextInt(seasonProperties.maxRainTime() - seasonProperties.minRainTime()) + seasonProperties.minRainTime()
               );
            }
         } else if (serverLevelData.isRaining()) {
            serverLevelData.setRaining(false);
         }

         if (seasonProperties.canThunder()) {
            if (!world.getLevelData().isThundering() && serverLevelData.getThunderTime() > seasonProperties.maxThunderTime()) {
               serverLevelData.setThunderTime(
                  world.random.nextInt(seasonProperties.maxThunderTime() - seasonProperties.minThunderTime()) + seasonProperties.minThunderTime()
               );
            }
         } else if (serverLevelData.isThundering()) {
            serverLevelData.setThundering(false);
         }
      }
   }

   private static void meltInChunk(ChunkMap chunkMap, LevelChunk chunkIn, float meltChance) {
      ServerLevel world = chunkMap.level;
      ChunkPos chunkpos = chunkIn.getPos();
      int i = chunkpos.getMinBlockX();
      int j = chunkpos.getMinBlockZ();
      if (meltChance > 0.0F && world.random.nextFloat() < meltChance) {
         BlockPos topAirPos = world.getHeightmapPos(Types.MOTION_BLOCKING, world.getBlockRandomPos(i, 0, j, 15));
         BlockPos topGroundPos = topAirPos.below();
         BlockState aboveGroundState = world.getBlockState(topAirPos);
         BlockState groundState = world.getBlockState(topGroundPos);
         Holder<Biome> biome = world.getBiome(topAirPos);
         Holder<Biome> groundBiome = world.getBiome(topGroundPos);
         if (!biome.is(ModTags.Biomes.BLACKLISTED_BIOMES)
            && SeasonHooks.getBiomeTemperature(world, biome, topGroundPos) >= 0.15F
            && aboveGroundState.getBlock() == Blocks.SNOW) {
            world.setBlockAndUpdate(topAirPos, Blocks.AIR.defaultBlockState());
         }

         if (!groundBiome.is(ModTags.Biomes.BLACKLISTED_BIOMES)
            && SeasonHooks.getBiomeTemperature(world, groundBiome, topGroundPos) >= 0.15F
            && groundState.getBlock() == Blocks.ICE) {
            ((IceBlock)Blocks.ICE).melt(groundState, world, topGroundPos);
         }
      }
   }

   public static void onWorldTick(glitchcore.event.TickEvent.Level event) {
      if (event.getPhase() == Phase.END && !event.getLevel().isClientSide()) {
         ServerLevel level = (ServerLevel)event.getLevel();
         Season.SubSeason subSeason = SeasonHelper.getSeasonState(level).getSubSeason();
         Season season = subSeason.getSeason();
         SeasonsConfig.SeasonProperties seasonProperties = ModConfig.seasons.getSeasonProperties(subSeason);
         float meltRand = seasonProperties.meltChance() / 100.0F;
         int rolls = seasonProperties.meltRolls();
         adjustWeatherFrequency(level, subSeason);
         if (rolls > 0 && meltRand > 0.0F && ModConfig.seasons.generateSnowAndIce && ModConfig.seasons.isDimensionWhitelisted(level.dimension())) {
            ChunkMap chunkMap = level.getChunkSource().chunkMap;
            DistanceManager distanceManager = chunkMap.getDistanceManager();
            int l = distanceManager.getNaturalSpawnChunkCount();
            List<RandomUpdateHandler.ChunkAndHolder> list = Lists.newArrayListWithCapacity(l);

            for (ChunkHolder chunkholder : chunkMap.getChunks()) {
               LevelChunk levelchunk = chunkholder.getTickingChunk();
               if (levelchunk != null) {
                  list.add(new RandomUpdateHandler.ChunkAndHolder(levelchunk, chunkholder));
               }
            }

            Collections.shuffle(list);

            for (RandomUpdateHandler.ChunkAndHolder serverchunkcache$chunkandholder : list) {
               LevelChunk levelChunk = serverchunkcache$chunkandholder.chunk;
               ChunkPos chunkpos = levelChunk.getPos();
               if (chunkMap.anyPlayerCloseEnoughForSpawning(chunkpos) && level.shouldTickBlocksAt(chunkpos.toLong())) {
                  for (int i = 0; i < rolls; i++) {
                     meltInChunk(chunkMap, levelChunk, meltRand);
                  }
               }
            }
         }
      }
   }

   record ChunkAndHolder(LevelChunk chunk, ChunkHolder holder) {
   }
}
