package net.luckystudio.cozyhome.block.custom;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlockEntity;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractSeatBlock extends BaseEntityBlock implements SeatBlock {
   private static final VoxelShape BASE_SHAPE = Shapes.box(2.0, 0.0, 2.0, 14.0, 10.0, 14.0);
   public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final int MAX_ROTATION_INDEX = RotationSegment.getMaxSegmentIndex();
   protected static final int MAX_ROTATIONS = MAX_ROTATION_INDEX + 1;

   public AbstractSeatBlock(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(TRIGGERED, false)).setValue(WATERLOGGED, false));
   }

   protected abstract MapCodec<? extends BaseEntityBlock> codec();

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new ChairBlockEntity(pos, state);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{TRIGGERED, WATERLOGGED});
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return BASE_SHAPE;
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
      boolean water = fluidState.getType() == Fluids.WATER;
      return (BlockState)((BlockState)super.getStateForPlacement(ctx).setValue(WATERLOGGED, water)).setValue(TRIGGERED, false);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      return SeatBlock.sitDown(state, world, pos, player);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   @Override
   public float getSeatHeight(BlockState state) {
      return 0.5F;
   }
}
