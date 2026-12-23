package com.ordana.immersive_weathering.blocks.mossy;

import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.block.ModStairBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class MossyStairsBlock extends ModStairBlock implements Mossable, BonemealableBlock {
   private final Mossable.MossLevel mossLevel;

   public MossyStairsBlock(Mossable.MossLevel mossLevel, Supplier<Block> state, Properties properties) {
      super(state, properties);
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
