package com.raiiiden.doomsday_decoration.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;

public class PartsVehicleBlock extends VehicleDecoBlock implements PartsBlock {
   public PartsVehicleBlock(Properties props, ShapeProvider shape, boolean transparent, int light, boolean fluidOverlay) {
      super(props, shape, transparent, light, fluidOverlay);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{PARTS});
   }

   @Override
   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      super.tick(state, level, pos, random);
      PartsBlock.settle(state, level, pos);
   }
}
