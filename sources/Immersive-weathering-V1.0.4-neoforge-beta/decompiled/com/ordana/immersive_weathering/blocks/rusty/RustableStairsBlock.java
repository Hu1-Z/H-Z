package com.ordana.immersive_weathering.blocks.rusty;

import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.block.ModStairBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class RustableStairsBlock extends ModStairBlock implements Rustable {
   private final Rustable.RustLevel rustLevel;

   public RustableStairsBlock(Rustable.RustLevel rustLevel, Supplier<Block> baseBlockState, Properties settings) {
      super(baseBlockState, Rustable.setRandomTicking(settings, rustLevel));
      this.rustLevel = rustLevel;
   }

   public Rustable.RustLevel getAge() {
      return this.rustLevel;
   }

   public void randomTick(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource random) {
      this.tryWeather(state, serverLevel, pos, random);
   }
}
