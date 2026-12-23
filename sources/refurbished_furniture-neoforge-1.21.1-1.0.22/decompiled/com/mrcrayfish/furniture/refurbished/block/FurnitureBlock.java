package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class FurnitureBlock extends Block implements BlockProperties {
   protected final Map<BlockState, VoxelShape> shapes = this.generateShapes(this.getStateDefinition().getPossibleStates());

   public FurnitureBlock(Properties properties) {
      super(properties);
   }

   protected abstract Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> var1);

   public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
      return this.shapes.get(state);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }
}
