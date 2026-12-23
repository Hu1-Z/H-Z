package com.copycatsplus.copycats.content.copycat.trapdoor;

import com.copycatsplus.copycats.CCBlockEntityTypes;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.IStateType;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.foundation.block.IBE;
import javax.annotation.Nullable;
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
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatTrapdoorBlock extends TrapDoorBlock implements ICopycatBlock, IBE<CCCopycatBlockEntity>, IStateType {
   public CopycatTrapdoorBlock(BlockSetType type, Properties properties) {
      super(type, properties);
   }

   @Nullable
   public <S extends BlockEntity> BlockEntityTicker<S> getTicker(Level level, BlockState state, BlockEntityType<S> type) {
      return null;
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
   public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity pPlacer, ItemStack pStack) {
      ICopycatBlock.super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
      super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
   }

   public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
      ICopycatBlock.super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving, (x$0, x$1, x$2, x$3, x$4) -> super.onRemove(x$0, x$1, x$2, x$3, x$4));
   }

   @Override
   public BlockState playerWillDestroy(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer) {
      ICopycatBlock.super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
      super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
      return pState;
   }

   @Override
   public boolean isAcceptedRegardless(BlockState material) {
      return material.getBlock() instanceof TrapDoorBlock;
   }

   public Class<CCCopycatBlockEntity> getBlockEntityClass() {
      return CCCopycatBlockEntity.class;
   }

   public BlockEntityType<? extends CCCopycatBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends CCCopycatBlockEntity>)CCBlockEntityTypes.COPYCAT.get();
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
      return ICopycatBlock.hidesNeighborFace(level, pos, state, neighborState, dir);
   }
}
