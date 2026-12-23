package com.github.talrey.createdeco.blocks;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import com.simibubi.create.foundation.placement.PoleHelper;
import java.util.function.Predicate;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SupportBlock extends DirectionalBlock implements ProperWaterloggedBlock {
   private static final VoxelShape NORTH = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0);
   private static final VoxelShape SOUTH = Block.box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0);
   private static final VoxelShape EAST = Block.box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0);
   private static final VoxelShape WEST = Block.box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape UP = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape DOWN = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
   private static final VoxelShape X = Shapes.join(EAST, WEST, BooleanOp.OR);
   private static final VoxelShape Y = Shapes.join(UP, DOWN, BooleanOp.OR);
   private static final VoxelShape Z = Shapes.join(NORTH, SOUTH, BooleanOp.OR);
   private static final int placementHelperId = PlacementHelpers.register(new SupportBlock.PlacementHelper());

   public SupportBlock(Properties props) {
      super(props);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false));
   }

   protected MapCodec<? extends DirectionalBlock> codec() {
      return null;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{BlockStateProperties.WATERLOGGED, FACING});
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult ray
   ) {
      ItemStack heldItem = player.getItemInHand(hand);
      IPlacementHelper placementHelper = PlacementHelpers.get(placementHelperId);
      return !placementHelper.matchesItem(heldItem)
         ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
         : placementHelper.getOffset(player, world, state, pos, ray).placeInWorld(world, (BlockItem)heldItem.getItem(), player, hand, ray);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      FluidState fluid = ctx.getLevel().getFluidState(ctx.getClickedPos());
      return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, ctx.getClickedFace()))
         .setValue(BlockStateProperties.WATERLOGGED, fluid.is(Fluids.WATER));
   }

   public boolean canPlaceLiquid(@Nullable Player playerEntity, BlockGetter world, BlockPos pos, BlockState state, Fluid fluid) {
      return !(Boolean)state.getValue(BlockStateProperties.WATERLOGGED) && fluid == Fluids.WATER;
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext ctx) {
      return Shapes.empty();
   }

   public VoxelShape getShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext ctx) {
      return switch (((Direction)state.getValue(FACING)).getAxis()) {
         case X -> Shapes.join(Y, Z, BooleanOp.OR);
         case Z -> Shapes.join(X, Y, BooleanOp.OR);
         default -> Shapes.join(X, Z, BooleanOp.OR);
      };
   }

   public static boolean isSupportBlock(ItemStack test) {
      return test.getItem() instanceof BlockItem && isSupportBlock(((BlockItem)test.getItem()).getBlock());
   }

   public static boolean isSupportBlock(Block test) {
      return test instanceof SupportBlock;
   }

   @MethodsReturnNonnullByDefault
   private static class PlacementHelper extends PoleHelper<Direction> {
      public PlacementHelper() {
         super(state -> SupportBlock.isSupportBlock(state.getBlock()), state -> ((Direction)state.getValue(SupportBlock.FACING)).getAxis(), SupportBlock.FACING);
      }

      public Predicate<ItemStack> getItemPredicate() {
         return SupportBlock::isSupportBlock;
      }

      public Predicate<BlockState> getStatePredicate() {
         return state -> SupportBlock.isSupportBlock(state.getBlock());
      }

      public PlacementOffset getOffset(Player player, Level world, BlockState state, BlockPos pos, BlockHitResult ray) {
         PlacementOffset offset = super.getOffset(player, world, state, pos, ray);
         offset.withTransform(offset.getTransform());
         return offset;
      }
   }
}
