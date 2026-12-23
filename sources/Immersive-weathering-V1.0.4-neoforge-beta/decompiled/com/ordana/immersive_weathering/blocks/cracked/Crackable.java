package com.ordana.immersive_weathering.blocks.cracked;

import com.google.common.base.Suppliers;
import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.ImmutableBiMap.Builder;
import com.ordana.immersive_weathering.IWPlatformStuff;
import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.util.PatchSpreader;
import com.ordana.immersive_weathering.util.Weatherable;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public interface Crackable extends Weatherable {
   Supplier<BiMap<Block, Block>> CRACK_LEVEL_INCREASES = Suppliers.memoize(
      () -> {
         Builder<Block, Block> builder = ImmutableBiMap.builder()
            .put(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS)
            .put(Blocks.STONE_BRICK_STAIRS, ModBlocks.CRACKED_STONE_BRICK_STAIRS.get())
            .put(Blocks.STONE_BRICK_SLAB, ModBlocks.CRACKED_STONE_BRICK_SLAB.get())
            .put(Blocks.STONE_BRICK_WALL, ModBlocks.CRACKED_STONE_BRICK_WALL.get())
            .put(Blocks.BRICKS, ModBlocks.CRACKED_BRICKS.get())
            .put(Blocks.BRICK_STAIRS, ModBlocks.CRACKED_BRICK_STAIRS.get())
            .put(Blocks.BRICK_SLAB, ModBlocks.CRACKED_BRICK_SLAB.get())
            .put(Blocks.BRICK_WALL, ModBlocks.CRACKED_BRICK_WALL.get())
            .put(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS)
            .put(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, ModBlocks.CRACKED_POLISHED_BLACKSTONE_BRICK_STAIRS.get())
            .put(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, ModBlocks.CRACKED_POLISHED_BLACKSTONE_BRICK_SLAB.get())
            .put(Blocks.POLISHED_BLACKSTONE_BRICK_WALL, ModBlocks.CRACKED_POLISHED_BLACKSTONE_BRICK_WALL.get())
            .put(Blocks.NETHER_BRICKS, Blocks.CRACKED_NETHER_BRICKS)
            .put(Blocks.NETHER_BRICK_STAIRS, ModBlocks.CRACKED_NETHER_BRICK_STAIRS.get())
            .put(Blocks.NETHER_BRICK_SLAB, ModBlocks.CRACKED_NETHER_BRICK_SLAB.get())
            .put(Blocks.NETHER_BRICK_WALL, ModBlocks.CRACKED_NETHER_BRICK_WALL.get())
            .put(Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS)
            .put(Blocks.DEEPSLATE_BRICK_STAIRS, ModBlocks.CRACKED_DEEPSLATE_BRICK_STAIRS.get())
            .put(Blocks.DEEPSLATE_BRICK_SLAB, ModBlocks.CRACKED_DEEPSLATE_BRICK_SLAB.get())
            .put(Blocks.DEEPSLATE_BRICK_WALL, ModBlocks.CRACKED_DEEPSLATE_BRICK_WALL.get())
            .put(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES)
            .put(Blocks.DEEPSLATE_TILE_STAIRS, ModBlocks.CRACKED_DEEPSLATE_TILE_STAIRS.get())
            .put(Blocks.DEEPSLATE_TILE_SLAB, ModBlocks.CRACKED_DEEPSLATE_TILE_SLAB.get())
            .put(Blocks.DEEPSLATE_TILE_WALL, ModBlocks.CRACKED_DEEPSLATE_TILE_WALL.get())
            .put(Blocks.PRISMARINE_BRICKS, ModBlocks.CRACKED_PRISMARINE_BRICKS.get())
            .put(Blocks.PRISMARINE_BRICK_STAIRS, ModBlocks.CRACKED_PRISMARINE_BRICK_STAIRS.get())
            .put(Blocks.PRISMARINE_BRICK_SLAB, ModBlocks.CRACKED_PRISMARINE_BRICK_SLAB.get())
            .put(ModBlocks.PRISMARINE_BRICK_WALL.get(), ModBlocks.CRACKED_PRISMARINE_BRICK_WALL.get())
            .put(Blocks.END_STONE_BRICKS, ModBlocks.CRACKED_END_STONE_BRICKS.get())
            .put(Blocks.END_STONE_BRICK_STAIRS, ModBlocks.CRACKED_END_STONE_BRICK_STAIRS.get())
            .put(Blocks.END_STONE_BRICK_SLAB, ModBlocks.CRACKED_END_STONE_BRICK_SLAB.get())
            .put(Blocks.END_STONE_BRICK_WALL, ModBlocks.CRACKED_END_STONE_BRICK_WALL.get());
         IWPlatformStuff.addExtraCrackedBlocks(builder);
         return builder.build();
      }
   );
   Supplier<BiMap<Block, Block>> CRACK_LEVEL_DECREASES = Suppliers.memoize(() -> CRACK_LEVEL_INCREASES.get().inverse());

   static BlockState getUncrackedCrackBlock(BlockState state) {
      Block block2 = state.getBlock();

      for (Block block3 = (Block)CRACK_LEVEL_DECREASES.get().get(block2); block3 != null; block3 = (Block)CRACK_LEVEL_DECREASES.get().get(block2)) {
         block2 = block3;
      }

      return block2.withPropertiesOf(state);
   }

   static BlockState getCrackedBlock(BlockState state) {
      Block block2 = state.getBlock();

      for (Block block3 = (Block)CRACK_LEVEL_INCREASES.get().get(block2); block3 != null; block3 = (Block)CRACK_LEVEL_INCREASES.get().get(block2)) {
         block2 = block3;
      }

      return block2.withPropertiesOf(state);
   }

   static Optional<Block> getDecreasedCrackBlock(Block block) {
      return Optional.ofNullable((Block)CRACK_LEVEL_DECREASES.get().get(block));
   }

   static Optional<Block> getIncreasedCrackBlock(Block block) {
      return Optional.ofNullable((Block)CRACK_LEVEL_INCREASES.get().get(block));
   }

   default Optional<BlockState> getNextCracked(BlockState state) {
      return getIncreasedCrackBlock(state.getBlock()).map(block -> block.withPropertiesOf(state));
   }

   default Optional<BlockState> getPreviousCracked(BlockState state) {
      return getDecreasedCrackBlock(state.getBlock()).map(block -> block.withPropertiesOf(state));
   }

   CrackSpreader getCrackSpreader();

   @Override
   default <T extends Enum<?>> Optional<PatchSpreader<T>> getPatchSpreader(Class<T> weatheringClass) {
      return weatheringClass == Crackable.CrackLevel.class ? Optional.of(this.getCrackSpreader()) : Optional.empty();
   }

   Crackable.CrackLevel getCrackLevel();

   @Override
   default boolean shouldWeather(BlockState state, BlockPos pos, Level level) {
      return !CommonConfigs.CRACK_SPREADING_ENABLED.get() ? false : this.getCrackSpreader().getWantedWeatheringState(false, pos, level);
   }

   Item getRepairItem(BlockState var1);

   @Override
   default void tryWeather(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource random) {
      if (random.nextFloat() < this.getWeatherChanceSpeed()) {
         Optional<BlockState> opt = Optional.empty();
         if (this.getCrackSpreader().getWantedWeatheringState(true, pos, serverLevel)) {
            opt = this.getNextCracked(state);
         }

         BlockState newState = opt.orElse((BlockState)state.setValue(Weatherable.WEATHERABLE, Weatherable.WeatheringState.FALSE));
         if (newState != state) {
            serverLevel.setBlock(pos, newState, 2);
            if (!newState.hasProperty(Weatherable.WEATHERABLE)) {
               serverLevel.scheduleTick(pos, state.getBlock(), 1);
            }
         }
      }
   }

   enum CrackLevel {
      UNCRACKED,
      CRACKED;
   }
}
