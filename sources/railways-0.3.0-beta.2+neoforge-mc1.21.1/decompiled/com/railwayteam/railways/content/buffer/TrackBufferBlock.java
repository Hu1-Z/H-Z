package com.railwayteam.railways.content.buffer;

import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.util.AdventureUtils;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class TrackBufferBlock<BE extends TrackBufferBlockEntity>
   extends HorizontalDirectionalBlock
   implements IBE<BE>,
   IWrenchable,
   ProperWaterloggedBlock {
   public static final BooleanProperty DIAGONAL = BooleanProperty.create("diagonal");

   protected TrackBufferBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(WATERLOGGED, false))
            .setValue(DIAGONAL, false)
      );
   }

   public abstract Class<BE> getBlockEntityClass();

   public abstract BlockEntityType<? extends BE> getBlockEntityType();

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{FACING, WATERLOGGED, DIAGONAL}));
   }

   public void onRemove(@NotNull BlockState state, @NotNull Level worldIn, @NotNull BlockPos pos, @NotNull BlockState newState, boolean isMoving) {
      IBE.onRemove(state, worldIn, pos, newState);
   }

   protected abstract BlockState getCycledStyle(BlockState var1, Direction var2);

   public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
      return targetedFace.getAxis() == ((Direction)originalState.getValue(FACING)).getAxis()
         ? this.getCycledStyle(originalState, targetedFace)
         : (BlockState)originalState.setValue(FACING, ((Direction)originalState.getValue(FACING)).getOpposite());
   }

   public FluidState getFluidState(BlockState state) {
      return this.fluidState(state);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      if (state != null && context instanceof BufferBlockPlaceContext bufferBlockPlaceContext) {
         state = (BlockState)((BlockState)state.setValue(FACING, bufferBlockPlaceContext.facing)).setValue(DIAGONAL, bufferBlockPlaceContext.diagonal);
      }

      return this.withWater(state, context);
   }

   public BlockState updateShape(
      BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
   ) {
      this.updateWater(level, state, currentPos);
      return state;
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return CRBlocks.TRACK_BUFFER.asStack();
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return Shapes.empty();
   }

   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      if (AdventureUtils.isAdventure(pPlayer)) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      InteractionResult r = this.onBlockEntityUse(pLevel, pPos, be -> be.applyDyeIfValid(stack));
      return r.consumesAction() ? ItemInteractionResult.sidedSuccess(pLevel.isClientSide) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public static int getBaseModelYRotationOf(BlockState state) {
      return getBaseModelYRotationOf(state, 0);
   }

   public static int getBaseModelYRotationOf(Direction facing) {
      return getBaseModelYRotationOf(facing, 0);
   }

   public static int getBaseModelYRotationOf(BlockState state, int offset) {
      return getBaseModelYRotationOf((Direction)state.getValue(NarrowTrackBufferBlock.FACING), offset);
   }

   public static int getBaseModelYRotationOf(Direction facing, int offset) {
      return (int)(facing.toYRot() + 180.0F + offset) % 360;
   }
}
