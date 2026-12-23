package com.ordana.immersive_weathering.blocks.rusty;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class RustableSlabBlock extends SlabBlock implements Rustable {
   private final Rustable.RustLevel rustLevel;

   public RustableSlabBlock(Rustable.RustLevel rustLevel, Properties settings) {
      super(Rustable.setRandomTicking(settings, rustLevel));
      this.rustLevel = rustLevel;
   }

   public Rustable.RustLevel getAge() {
      return this.rustLevel;
   }

   public void randomTick(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource random) {
      this.tryWeather(state, serverLevel, pos, random);
   }
}
