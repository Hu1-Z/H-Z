package com.ordana.immersive_weathering.blocks;

import com.mojang.serialization.MapCodec;
import com.ordana.immersive_weathering.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class DuneGrassBlock extends BushBlock {
   public static final MapCodec<DuneGrassBlock> CODEC = simpleCodec(DuneGrassBlock::new);

   protected MapCodec<? extends BushBlock> codec() {
      return CODEC;
   }

   public DuneGrassBlock(Properties properties) {
      super(properties);
   }

   protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
      return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(ModTags.GRASSY_BLOCKS);
   }
}
