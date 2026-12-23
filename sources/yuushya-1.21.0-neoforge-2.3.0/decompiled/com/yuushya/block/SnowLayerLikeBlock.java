package com.yuushya.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class SnowLayerLikeBlock extends SnowLayerBlock {
   public SnowLayerLikeBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(LAYERS, 1));
   }

   @NotNull
   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE_BY_LAYER[state.getValue(LAYERS)];
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return true;
   }

   protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
   }

   protected boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
      int i = (Integer)state.getValue(LAYERS);
      if (!useContext.getItemInHand().is(this.asItem()) || i >= 8) {
         return false;
      } else {
         return useContext.replacingClickedOnBlock() ? useContext.getClickedFace() == Direction.UP : false;
      }
   }
}
