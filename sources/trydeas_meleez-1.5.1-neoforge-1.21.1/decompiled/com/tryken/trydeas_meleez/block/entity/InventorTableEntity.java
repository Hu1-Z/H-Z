package com.tryken.trydeas_meleez.block.entity;

import com.tryken.trydeas_meleez.container.InventorTableContainer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class InventorTableEntity extends BlockEntity implements MenuProvider {
   public InventorTableEntity(BlockPos pPos, BlockState pBlockState) {
      super((BlockEntityType)ModBlockEntities.INVENTOR_TABLE_ENTITY.get(), pPos, pBlockState);
   }

   public Component getDisplayName() {
      return Component.translatable("container.trydeas_meleez.inventor_table");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
      return new InventorTableContainer(pContainerId, pPlayerInventory);
   }
}
