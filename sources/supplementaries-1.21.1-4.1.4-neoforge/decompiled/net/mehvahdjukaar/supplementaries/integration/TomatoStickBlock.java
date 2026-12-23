package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.StickBlock;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TomatoStickBlock extends TomatoLoggedBlock {
   public static final BooleanProperty AXIS_X = ModBlockProperties.AXIS_X;
   public static final BooleanProperty AXIS_Z = ModBlockProperties.AXIS_Z;

   public TomatoStickBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(ROPELOGGED, false)).setValue(AXIS_X, false)).setValue(AXIS_Z, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{AXIS_X, AXIS_Z});
      super.createBlockStateDefinition(builder);
   }

   @Override
   public BlockState getInnerState(BlockState state, LevelAccessor level, BlockPos pos) {
      return ModRegistry.STICK_BLOCK.get().withPropertiesOf(state);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return StickBlock.getStickShape((Boolean)state.getValue(AXIS_X), true, (Boolean)state.getValue(AXIS_Z));
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      if (!context.isSecondaryUseActive() && context.getItemInHand().is(Items.STICK)) {
         return switch (context.getClickedFace().getAxis()) {
            case Z -> !state.getValue(AXIS_Z);
            case X -> !state.getValue(AXIS_X);
            default -> false;
         };
      } else {
         return super.canBeReplaced(state, context);
      }
   }
}
