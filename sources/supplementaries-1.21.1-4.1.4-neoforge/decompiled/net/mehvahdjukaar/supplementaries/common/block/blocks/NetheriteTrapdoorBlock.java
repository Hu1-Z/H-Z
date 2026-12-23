package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.List;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.block.ILavaAndWaterLoggable;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.KeyLockableTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class NetheriteTrapdoorBlock extends TrapDoorBlock implements ILavaAndWaterLoggable, EntityBlock {
   public static final BooleanProperty LAVALOGGED = ModBlockProperties.LAVALOGGED;

   public NetheriteTrapdoorBlock(Properties properties) {
      super(BlockSetType.IRON, properties.lightLevel(state -> state.getValue(LAVALOGGED) ? 15 : 0));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH))
                        .setValue(OPEN, false))
                     .setValue(HALF, Half.BOTTOM))
                  .setValue(POWERED, false))
               .setValue(WATERLOGGED, false))
            .setValue(LAVALOGGED, false)
      );
   }

   public SoundType getSoundType(BlockState state) {
      return SoundType.NETHERITE_BLOCK;
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      return level.getBlockEntity(pos) instanceof KeyLockableTile tile
            && PlatHelper.getPlatform().isFabric()
            && CommonConfigs.Building.NETHERITE_DOOR_UNBREAKABLE.get()
            && !tile.getKeyInInventoryStatus(player).isCorrect()
         ? state
         : super.playerWillDestroy(level, pos, state, player);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (level.getBlockEntity(pos) instanceof KeyLockableTile tile) {
         if (tile.handleAction(player, hand, stack, "trapdoor")) {
            state = (BlockState)state.cycle(OPEN);
            level.setBlock(pos, state, 2);
            if ((Boolean)state.getValue(WATERLOGGED)) {
               level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            }

            boolean open = (Boolean)state.getValue(OPEN);
            this.playSound(player, level, pos, open);
            level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
         }

         return ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         worldIn.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
      } else if ((Boolean)state.getValue(LAVALOGGED)) {
         worldIn.scheduleTick(pos, Fluids.LAVA, Fluids.LAVA.getTickDelay(worldIn));
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      if (state == null) {
         return null;
      }

      FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
      state = (BlockState)state.setValue(LAVALOGGED, fluidstate.getType() == Fluids.LAVA);
      return (BlockState)((BlockState)state.setValue(OPEN, false)).setValue(POWERED, false);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new KeyLockableTile(pPos, pState);
   }

   public BlockState updateShape(
      BlockState pState, Direction direction, BlockState pFacingState, LevelAccessor pLevel, BlockPos pCurrentPos, BlockPos pFacingPos
   ) {
      if ((Boolean)pState.getValue(LAVALOGGED)) {
         pLevel.scheduleTick(pCurrentPos, Fluids.LAVA, Fluids.LAVA.getTickDelay(pLevel));
      }

      return super.updateShape(pState, direction, pFacingState, pLevel, pCurrentPos, pFacingPos);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LAVALOGGED});
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(LAVALOGGED) ? Fluids.LAVA.getSource(false) : super.getFluidState(state);
   }

   @Override
   public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
      return ILavaAndWaterLoggable.super.canPlaceLiquid(player, level, pos, state, fluid);
   }

   @Override
   public boolean placeLiquid(LevelAccessor p_204509_1_, BlockPos p_204509_2_, BlockState p_204509_3_, FluidState p_204509_4_) {
      return ILavaAndWaterLoggable.super.placeLiquid(p_204509_1_, p_204509_2_, p_204509_3_, p_204509_4_);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      if (MiscUtils.showsHints(tooltipFlag)) {
         tooltipComponents.add(KeyLockableTile.KEY_LOCKABLE_TOOLTIP);
      }
   }

   @Override
   public ItemStack pickupBlock(@Nullable Player player, LevelAccessor pLevel, BlockPos pPos, BlockState pState) {
      return ILavaAndWaterLoggable.super.pickupBlock(player, pLevel, pPos, pState);
   }

   @Override
   public Optional<SoundEvent> getPickupSound() {
      return super.getPickupSound();
   }
}
