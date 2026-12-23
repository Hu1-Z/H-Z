package com.ordana.immersive_weathering.data.block_growths.growths.builtin;

import com.ordana.immersive_weathering.blocks.FulguriteBlock;
import com.ordana.immersive_weathering.blocks.cracked.Crackable;
import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.data.block_growths.TickSource;
import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.reg.ModTags;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedEntry.Wrapper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class LightningGrowth extends BuiltinBlockGrowth {
   public static final SimpleWeightedRandomList<Direction> list = SimpleWeightedRandomList.builder()
      .add(Direction.UP, 7)
      .add(Direction.DOWN, 1)
      .add(Direction.NORTH, 1)
      .add(Direction.EAST, 1)
      .add(Direction.WEST, 1)
      .add(Direction.SOUTH, 1)
      .build();

   public LightningGrowth(String name, @Nullable HolderSet<Block> owners, List<TickSource> sources, float chance) {
      super(name, owners, sources, chance);
   }

   @Nullable
   @Override
   public Iterable<Block> getOwners() {
      List<Block> blocks = new ArrayList<>();
      BuiltInRegistries.BLOCK.getTag(BlockTags.SAND).ifPresent(set -> set.stream().forEach(h -> blocks.add((Block)h.value())));
      BuiltInRegistries.BLOCK.getTag(ModTags.CRACKABLE).ifPresent(set -> set.stream().forEach(h -> blocks.add((Block)h.value())));
      return blocks;
   }

   @Override
   public void tryGrowing(BlockPos pos, BlockState state, ServerLevel level, Supplier<Holder<Biome>> biome) {
      this.onLightningHit(pos, level, 0);
   }

   public void onLightningHit(BlockPos centerPos, Level level, int rec) {
      if (this.growthChance == 1.0F || level.random.nextFloat() < this.growthChance) {
         if (rec != 0 || CommonConfigs.VITRIFIED_LIGHTNING.get()) {
            this.convert(level, centerPos);
            if (rec < 5) {
               rec++;
               float decrement = 0.7F;
               double p = Math.pow(decrement, rec);
               if (rec == 0 || level.random.nextFloat() < 1.0 * p) {
                  BlockPos downPos = centerPos.below();
                  if (this.isValidTarget(level, downPos)) {
                     this.onLightningHit(downPos, level, rec);
                  }
               }

               for (BlockPos target : BlockPos.withinManhattan(centerPos, 1, 0, 1)) {
                  if (level.random.nextFloat() < 0.3 * p && target != centerPos && this.isValidTarget(level, target)) {
                     this.onLightningHit(target, level, rec);
                  }
               }
            }
         }
      }
   }

   private boolean isValidTarget(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      return state.is(ModTags.CRACKABLE) || state.is(BlockTags.SAND);
   }

   private void convert(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (state instanceof Crackable) {
         level.setBlock(pos, Crackable.getCrackedBlock(state), 3);
      } else if (state.is(BlockTags.SAND)) {
         level.setBlock(pos, ModBlocks.VITRIFIED_SAND.get().defaultBlockState(), 3);
         if (level.random.nextFloat() < CommonConfigs.FULGURITE_CHANCE.get()) {
            Direction dir = (Direction)((Wrapper)list.getRandom(level.random).get()).data();
            BlockPos offset = pos.relative(dir);
            if (level.getBlockState(offset).isAir()) {
               level.setBlock(
                  offset,
                  (BlockState)((BlockState)ModBlocks.FULGURITE.get().defaultBlockState().setValue(FulguriteBlock.FACING, dir))
                     .setValue(FulguriteBlock.POWERED, true),
                  3
               );
            }
         }
      }
   }
}
