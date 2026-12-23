package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.KeypadDoorBlockEntity;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class KeypadDoorBlock extends SpecialDoorBlock {
   public KeypadDoorBlock(Properties properties, BlockSetType blockSetType) {
      super(properties, blockSetType);
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide) {
         KeypadDoorBlockEntity be = (KeypadDoorBlockEntity)level.getBlockEntity(pos);
         if (be.isDisabled()) {
            player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
         } else if (be.verifyPasscodeSet(level, pos, be, player)) {
            if (be.isDenied(player)) {
               if (be.sendsDenylistMessage()) {
                  PlayerUtils.sendMessageToPlayer(
                     player, Utils.localize(this.getDescriptionId()), Utils.localize("messages.securitycraft:module.onDenylist"), ChatFormatting.RED
                  );
               }
            } else if (be.isAllowed(player)) {
               if (be.sendsAllowlistMessage()) {
                  PlayerUtils.sendMessageToPlayer(
                     player, Utils.localize(this.getDescriptionId()), Utils.localize("messages.securitycraft:module.onAllowlist"), ChatFormatting.GREEN
                  );
               }

               this.activate(state, level, pos, player, be.getSignalLength());
            } else {
               be.openPasscodeGUI(level, pos, player);
            }
         }
      }

      return InteractionResult.SUCCESS;
   }

   public void activate(BlockState state, Level level, BlockPos pos, Player player, int signalLength) {
      boolean open = !(Boolean)state.getValue(OPEN);
      this.playSound(null, level, pos, open);
      level.setBlockAndUpdate(pos, (BlockState)state.setValue(OPEN, open));
      level.updateNeighborsAt(pos, (Block)SCContent.KEYPAD_DOOR.get());
      level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
      if (open && signalLength > 0) {
         level.scheduleTick(pos, (Block)SCContent.KEYPAD_DOOR.get(), signalLength);
      }
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new KeypadDoorBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return BaseEntityBlock.createTickerHelper(type, (BlockEntityType)SCContent.KEYPAD_DOOR_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker);
   }

   @Override
   public Item getDoorItem() {
      return (Item)SCContent.KEYPAD_DOOR_ITEM.get();
   }
}
