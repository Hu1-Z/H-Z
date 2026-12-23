package com.ordana.immersive_weathering.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class SootBlock extends MultifaceBlock {
   public static final MapCodec<SootBlock> CODEC = simpleCodec(SootBlock::new);
   private final MultifaceSpreader spreader = new MultifaceSpreader(this);

   protected MapCodec<? extends MultifaceBlock> codec() {
      return CODEC;
   }

   public SootBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(this.defaultBlockState());
   }

   public MultifaceSpreader getSpreader() {
      return this.spreader;
   }
}
