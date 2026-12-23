package com.copycatsplus.copycats.foundation.copycat.multistate;

import com.copycatsplus.copycats.CCBlockEntityTypes;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.foundation.block.IBE;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class MultiStateCopycatBlock extends Block implements IMultiStateCopycatBlock, IBE<MultiStateCopycatBlockEntity> {
   public MultiStateCopycatBlock(Properties properties) {
      super(properties);
   }

   @Nullable
   public <S extends BlockEntity> BlockEntityTicker<S> getTicker(Level p_153212_, BlockState p_153213_, BlockEntityType<S> p_153214_) {
      return null;
   }

   @Override
   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      return InteractionUtils.sequential(
         () -> IMultiStateCopycatBlock.super.useWithoutItem(state, level, pos, player, hitResult),
         () -> super.useWithoutItem(state, level, pos, player, hitResult)
      );
   }

   @Override
   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return InteractionUtils.sequentialItem(
         () -> IMultiStateCopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hitResult),
         () -> super.useItemOn(stack, state, level, pos, player, hand, hitResult)
      );
   }

   @Override
   public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(worldIn, pos, state, placer, stack);
      IMultiStateCopycatBlock.super.setPlacedBy(worldIn, pos, state, placer, stack);
   }

   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
      IMultiStateCopycatBlock.super.onRemove(state, world, pos, newState, isMoving, (x$0, x$1, x$2, x$3, x$4) -> super.onRemove(x$0, x$1, x$2, x$3, x$4));
   }

   @Override
   public BlockState playerWillDestroy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Player player) {
      super.playerWillDestroy(level, pos, state, player);
      IMultiStateCopycatBlock.super.playerWillDestroy(level, pos, state, player);
      return state;
   }

   @NotNull
   @Override
   public BlockState rotate(@NotNull BlockState state, Rotation rot) {
      return IMultiStateCopycatBlock.super.rotate(state, rot);
   }

   @NotNull
   @Override
   public BlockState mirror(@NotNull BlockState state, Mirror mirror) {
      return IMultiStateCopycatBlock.super.mirror(state, mirror);
   }

   @Override
   public abstract BlockState transform(BlockState var1, StructureTransform var2);

   public Class<MultiStateCopycatBlockEntity> getBlockEntityClass() {
      return MultiStateCopycatBlockEntity.class;
   }

   public BlockEntityType<? extends MultiStateCopycatBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends MultiStateCopycatBlockEntity>)CCBlockEntityTypes.MULTI_STATE_COPYCAT.get();
   }
}
