package com.railwayteam.railways.content.buffer.headstock;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class CopycatHeadstockBarsBlock extends HorizontalDirectionalBlock {
   public static final MapCodec<CopycatHeadstockBarsBlock> CODEC = simpleCodec(CopycatHeadstockBarsBlock::new);
   public static final BooleanProperty UPSIDE_DOWN = CopycatHeadstockBlock.UPSIDE_DOWN;

   public CopycatHeadstockBarsBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(UPSIDE_DOWN, false));
   }

   protected MapCodec<? extends CopycatHeadstockBarsBlock> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{FACING, UPSIDE_DOWN}));
   }
}
