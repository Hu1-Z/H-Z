package com.copycatsplus.copycats.content.copycat.sliding_door;

import com.copycatsplus.copycats.CCBlockEntityTypes;
import com.copycatsplus.copycats.content.copycat.door.CopycatDoorBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.utility.BlockEntityUtils;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlock;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatSlidingDoorBlock extends SlidingDoorBlock implements ICopycatBlock {
   public static BooleanProperty CT = CopycatDoorBlock.CT;

   public CopycatSlidingDoorBlock(Properties properties, BlockSetType type, boolean folds) {
      super(properties, type, folds);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(CT, true));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder.add(new Property[]{CT}));
   }

   public static CopycatSlidingDoorBlock metal(Properties properties, boolean folds) {
      return new CopycatSlidingDoorBlock(properties, (BlockSetType)TRAIN_SET_TYPE.get(), folds);
   }

   @Override
   public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
      return InteractionUtils.sequential(() -> ICopycatBlock.super.onSneakWrenched(state, context), () -> super.onSneakWrenched(state, context));
   }

   @Override
   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      return InteractionUtils.sequential(() -> ICopycatBlock.super.onWrenched(state, context), () -> super.onWrenched(state, context));
   }

   @Override
   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      return InteractionUtils.sequential(
         () -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hitResult), () -> super.useWithoutItem(state, level, pos, player, hitResult)
      );
   }

   @Override
   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return InteractionUtils.sequentialItem(
         () -> ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hitResult),
         () -> super.useItemOn(stack, state, level, pos, player, hand, hitResult)
      );
   }

   @Override
   public InteractionResult toggleCT(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (player.isShiftKeyDown()) {
         if (!this.canToggleCT(state, level, pos)) {
            return InteractionResult.PASS;
         } else {
            level.setBlock(pos, (BlockState)state.cycle(CT), 3);
            if (level.getBlockEntity(pos) instanceof var fbe) {
               BlockEntityUtils.redraw((BlockEntity)fbe);
               return InteractionResult.SUCCESS;
            } else {
               return InteractionResult.PASS;
            }
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   @Nullable
   @Override
   public BlockState getAcceptedBlockState(Level pLevel, BlockPos pPos, ItemStack item, Direction face) {
      return ICopycatBlock.super.getAcceptedBlockState(pLevel, pPos, item, face);
   }

   @Override
   public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(worldIn, pos, state, placer, stack);
      ICopycatBlock.super.setPlacedBy(worldIn, pos, state, placer, stack);
   }

   public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
      ICopycatBlock.super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving, (x$0, x$1, x$2, x$3, x$4) -> super.onRemove(x$0, x$1, x$2, x$3, x$4));
   }

   @Override
   public BlockState playerWillDestroy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Player player) {
      super.playerWillDestroy(level, pos, state, player);
      ICopycatBlock.super.playerWillDestroy(level, pos, state, player);
      return state;
   }

   @Override
   public boolean isIgnoredConnectivitySide(
      BlockAndTintGetter reader, BlockState state, Direction face, BlockPos fromPos, @Nullable BlockPos toPos, @Nullable BlockState toState
   ) {
      return true;
   }

   @Override
   public boolean canConnectTexturesToward(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos, BlockState state) {
      return false;
   }

   @NotNull
   @Override
   public BlockState mirror(@NotNull BlockState pState, @NotNull Mirror pMirror) {
      return super.mirror(pState, pMirror);
   }

   @NotNull
   @Override
   public BlockState rotate(@NotNull BlockState pState, Rotation pRot) {
      return super.rotate(pState, pRot);
   }

   public boolean supportsExternalFaceHiding(BlockState state) {
      return true;
   }

   public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
      BlockPos toPos = pos.relative(dir);
      BlockState toState = level.getBlockState(toPos);
      BlockState material = state.getBlock() instanceof ICopycatBlock ? ICopycatBlock.getMaterial(level, pos) : state;
      BlockState neighborMaterial = neighborState.getBlock() instanceof ICopycatBlock ? ICopycatBlock.getMaterial(level, toPos) : neighborState;
      if (AllBlocks.COPYCAT_BASE.has(neighborMaterial) && AllBlocks.COPYCAT_BASE.has(material)) {
         if (dir == Direction.UP && toState.is(this) && toState.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return true;
         }

         if (dir == Direction.DOWN && toState.is(this) && toState.getValue(HALF) == DoubleBlockHalf.LOWER) {
            return true;
         }
      }

      return ICopycatBlock.hidesNeighborFace(level, pos, state, neighborState, dir);
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return this.getBlockEntityType().create(pos, state);
   }

   public BlockEntityType<? extends CopycatSlidingDoorBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends CopycatSlidingDoorBlockEntity>)CCBlockEntityTypes.COPYCAT_SLIDING_DOOR.get();
   }
}
