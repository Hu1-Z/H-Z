package com.copycatsplus.copycats.content.copycat.fluid_pipe;

import com.copycatsplus.copycats.CCBlockEntityTypes;
import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.content.decoration.bracket.BracketBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity;
import java.util.Map;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatGlassFluidPipeBlock extends GlassFluidPipeBlock implements ICopycatBlock {
   public CopycatGlassFluidPipeBlock(Properties properties) {
      super(properties);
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

   @Nullable
   @Override
   public BlockState getAcceptedBlockState(Level pLevel, BlockPos pPos, ItemStack item, Direction face) {
      return item.getItem() instanceof BlockItem bi && bi.getBlock() instanceof BracketBlock
         ? null
         : ICopycatBlock.super.getAcceptedBlockState(pLevel, pPos, item, face);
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

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return CCBlocks.COPYCAT_FLUID_PIPE.asStack();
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

   public BlockState toRegularPipe(LevelAccessor world, BlockPos pos, BlockState state) {
      Direction side = Direction.get(AxisDirection.POSITIVE, (Axis)state.getValue(AXIS));
      Map<Direction, BooleanProperty> facingToPropertyMap = FluidPipeBlock.PROPERTY_BY_DIRECTION;
      return ((CopycatFluidPipeBlock)CCBlocks.COPYCAT_FLUID_PIPE.get())
         .updateBlockState(
            (BlockState)((BlockState)CCBlocks.COPYCAT_FLUID_PIPE.getDefaultState().setValue((Property)facingToPropertyMap.get(side), true))
               .setValue((Property)facingToPropertyMap.get(side.getOpposite()), true),
            side,
            null,
            world,
            pos
         );
   }

   @NotNull
   public BlockEntityType<? extends StraightPipeBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends StraightPipeBlockEntity>)CCBlockEntityTypes.COPYCAT_GLASS_FLUID_PIPE.get();
   }
}
