package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.block.tiles.KeyLockableTile;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class NetheriteDoorBlock extends DoorBlock implements EntityBlock {
   public NetheriteDoorBlock(Properties builder) {
      super(BlockSetType.IRON, builder);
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
      BlockPos p = this.hasTileEntity(state) ? pos : pos.below();
      if (level.getBlockEntity(p) instanceof KeyLockableTile keyLockableTile) {
         if (keyLockableTile.handleAction(player, hand, stack, "door")) {
            GoldDoorBlock.tryOpenDoubleDoorKey(level, state, pos, player, hand, stack);
            state = (BlockState)state.cycle(OPEN);
            level.setBlock(pos, state, 10);
            boolean open = (Boolean)state.getValue(OPEN);
            this.playSound(player, level, pos, (Boolean)state.getValue(OPEN));
            level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
         }

         return ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return state == null ? null : (BlockState)((BlockState)state.setValue(OPEN, false)).setValue(POWERED, false);
   }

   public boolean hasTileEntity(BlockState state) {
      return state.getValue(HALF) == DoubleBlockHalf.LOWER;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return this.hasTileEntity(pState) ? new KeyLockableTile(pPos, pState) : null;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      if (MiscUtils.showsHints(tooltipFlag)) {
         tooltipComponents.add(KeyLockableTile.KEY_LOCKABLE_TOOLTIP);
      }
   }
}
