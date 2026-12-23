package net.mcreator.createstuffadditions.world.inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.mcreator.createstuffadditions.init.CreateSaModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class BrassDroneGUIMenu extends AbstractContainerMenu implements Supplier<Map<Integer, Slot>> {
   public static final HashMap<String, Object> guistate = new HashMap<>();
   public final Level world;
   public final Player entity;
   public int entityId;
   private IItemHandler internal;
   private final Map<Integer, Slot> customSlots = new HashMap<>();
   private Entity boundEntity = null;
   private boolean bound = false;

   public BrassDroneGUIMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
      super((MenuType)CreateSaModMenus.BRASS_DRONE_GUI.get(), id);
      this.entity = inv.player;
      this.world = inv.player.level();
      this.internal = new ItemStackHandler(3);
      if (extraData != null) {
         this.entityId = extraData.readVarInt();
         this.boundEntity = this.world.getEntity(this.entityId);
         if (this.boundEntity != null) {
            IItemHandler cap = (IItemHandler)this.boundEntity.getCapability(ItemHandler.ENTITY);
            if (cap != null) {
               this.internal = cap;
               this.bound = true;
            }
         }
      }

      this.customSlots.put(0, this.addSlot(new SlotItemHandler(this.internal, 0, 62, 18)));
      this.customSlots.put(1, this.addSlot(new SlotItemHandler(this.internal, 1, 80, 18)));
      this.customSlots.put(2, this.addSlot(new SlotItemHandler(this.internal, 2, 98, 18)));

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inv, column + (row + 1) * 9, 8 + column * 18, 50 + row * 18));
         }
      }

      for (int slot = 0; slot < 9; slot++) {
         this.addSlot(new Slot(inv, slot, 8 + slot * 18, 108));
      }
   }

   public boolean stillValid(Player player) {
      return this.bound && this.boundEntity != null ? this.boundEntity.isAlive() : true;
   }

   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack slotStack = slot.getItem();
         itemstack = slotStack.copy();
         if (index < 3) {
            if (!this.moveItemStackTo(slotStack, 3, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }

            slot.onQuickCraft(slotStack, itemstack);
         } else if (!this.moveItemStackTo(slotStack, 0, 3, false)) {
            return ItemStack.EMPTY;
         }

         if (slotStack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (slotStack.getCount() == itemstack.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(player, slotStack);
      }

      return itemstack;
   }

   public void removed(Player player) {
      super.removed(player);
      if (!this.bound && player instanceof ServerPlayer serverPlayer) {
         if (serverPlayer.isAlive() && !serverPlayer.hasDisconnected()) {
            for (int i = 0; i < this.internal.getSlots(); i++) {
               player.getInventory().placeItemBackInInventory(this.internal.getStackInSlot(i));
               if (this.internal instanceof IItemHandlerModifiable modifiable) {
                  modifiable.setStackInSlot(i, ItemStack.EMPTY);
               }
            }
         } else {
            for (int i = 0; i < this.internal.getSlots(); i++) {
               player.drop(this.internal.getStackInSlot(i), false);
               if (this.internal instanceof IItemHandlerModifiable modifiable) {
                  modifiable.setStackInSlot(i, ItemStack.EMPTY);
               }
            }
         }
      }
   }

   public Map<Integer, Slot> get() {
      return this.customSlots;
   }
}
