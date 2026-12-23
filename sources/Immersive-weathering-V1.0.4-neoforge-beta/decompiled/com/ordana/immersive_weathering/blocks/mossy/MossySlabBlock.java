package com.ordana.immersive_weathering.blocks.mossy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class MossySlabBlock extends SlabBlock implements Mossable, BonemealableBlock {
   private final Mossable.MossLevel mossLevel;

   public MossySlabBlock(Mossable.MossLevel mossLevel, Properties settings) {
      super(settings);
      this.mossLevel = mossLevel;
   }

   @Override
   public MossSpreader getMossSpreader() {
      return MossSpreader.INSTANCE;
   }

   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      return this.mossLevel == Mossable.MossLevel.MOSSY;
   }

   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
      return true;
   }

   public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
      MossSpreader.growNeighbors(level, random, pos);
   }

   public boolean isRandomlyTicking(BlockState state) {
      return this.isWeathering(state);
   }

   @Override
   public boolean isWeathering(BlockState state) {
      return false;
   }

   @Override
   public Mossable.MossLevel getMossLevel() {
      return this.mossLevel;
   }
}
