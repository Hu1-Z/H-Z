package com.mrcrayfish.furniture.refurbished.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;

public class BasicContainerCounter extends ContainerOpenersCounter {
   private final BasicLootBlockEntity basicLootBlock;

   public BasicContainerCounter(BasicLootBlockEntity basicLootBlock) {
      this.basicLootBlock = basicLootBlock;
   }

   protected void onOpen(Level level, BlockPos pos, BlockState state) {
      this.basicLootBlock.onOpen(level, pos, state);
   }

   protected void onClose(Level level, BlockPos pos, BlockState state) {
      this.basicLootBlock.onClose(level, pos, state);
   }

   protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int oldCount, int count) {
      level.blockEvent(pos, state.getBlock(), 1, count);
   }

   protected boolean isOwnContainer(Player player) {
      return this.basicLootBlock.isMatchingContainerMenu(player.containerMenu);
   }
}
