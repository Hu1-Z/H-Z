package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.inventory.PostBoxMenu;
import com.mrcrayfish.furniture.refurbished.mail.DeliveryService;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class PostBoxBlockEntity extends BasicLootBlockEntity {
   public static final int CONTAINER_SIZE = 6;

   public PostBoxBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)ModBlockEntities.POST_BOX.get(), pos, state, 6);
   }

   @Override
   public boolean isMatchingContainerMenu(AbstractContainerMenu menu) {
      return menu instanceof PostBoxMenu postBox && postBox.getContainer() == this;
   }

   protected Component getDefaultName() {
      return Utils.translation("container", "post_box");
   }

   protected AbstractContainerMenu createMenu(int windowId, Inventory playerInventory) {
      return new PostBoxMenu(windowId, playerInventory, this);
   }

   @Override
   public boolean canPlaceItem(int slotIndex, ItemStack stack) {
      return !DeliveryService.isBannedItem(stack);
   }
}
