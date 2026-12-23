package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CannonBallBlock extends WaterBlock {
   public static final IntegerProperty BALLS = ModBlockProperties.BALLS;
   public static final VoxelShape SHAPE_1 = Block.box(4.0, 0.0, 4.0, 12.0, 7.0, 12.0);
   public static final VoxelShape SHAPE_2 = Block.box(2.0, 0.0, 2.0, 14.0, 7.0, 14.0);
   public static final VoxelShape SHAPE_3 = Block.box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0);
   public static final VoxelShape SHAPE_4 = Shapes.or(SHAPE_3, Block.box(4.0, 5.0, 4.0, 12.0, 14.0, 12.0));

   public CannonBallBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(BALLS, 1)).setValue(WATERLOGGED, false));
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return switch (state.getValue(BALLS)) {
         case 2 -> SHAPE_2;
         case 3 -> SHAPE_3;
         case 4 -> SHAPE_4;
         default -> SHAPE_1;
      };
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
      return 1.0F;
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return state.getFluidState().isEmpty();
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{BALLS});
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
      return !useContext.isSecondaryUseActive() && useContext.getItemInHand().is(this.asItem()) && (Integer)state.getValue(BALLS) < 4
         || super.canBeReplaced(state, useContext);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
      return blockState.is(this)
         ? (BlockState)blockState.setValue(BALLS, Math.min(4, (Integer)blockState.getValue(BALLS) + 1))
         : super.getStateForPlacement(context);
   }
}
