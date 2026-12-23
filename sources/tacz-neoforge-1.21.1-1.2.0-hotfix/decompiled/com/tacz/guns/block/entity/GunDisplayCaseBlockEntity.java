package com.tacz.guns.block.entity;

import com.tacz.guns.block.GunDisplayCaseBlock;
import com.tacz.guns.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class GunDisplayCaseBlockEntity extends BlockEntity implements GunDisplayBlockEntity, Clearable {
   public static final int GRID_SIZE = 4;
   public static final int SLOT_COUNT = 16;
   public static final BlockEntityType<GunDisplayCaseBlockEntity> TYPE = Builder.of(
         GunDisplayCaseBlockEntity::new, new Block[]{(Block)ModBlocks.GUN_DISPLAY_CASE.get()}
      )
      .build(null);
   private static final String ITEMS_TAG = "Items";
   private static final String SLOT_TAG = "Slot";
   private static final String ITEM_TAG = "Item";
   private static final String ROTATIONS_TAG = "Rotations";
   private final ItemStack[] items = new ItemStack[16];
   private final byte[] rotations = new byte[16];
   private final DisplayGunSlot[] displaySlots = new DisplayGunSlot[16];

   public GunDisplayCaseBlockEntity(BlockPos pos, BlockState state) {
      super(TYPE, pos, state);

      for (int i = 0; i < this.items.length; i++) {
         this.items[i] = ItemStack.EMPTY;
      }
   }

   @Override
   public ItemStack getItem(int slot) {
      return isValidSlot(slot) ? this.items[slot] : ItemStack.EMPTY;
   }

   @Override
   public int getRotation(int slot) {
      return isValidSlot(slot) ? this.rotations[slot] & 7 : 0;
   }

   @Override
   public DisplayGunSlot getDisplaySlot(int slot) {
      if (!isValidSlot(slot)) {
         throw new IndexOutOfBoundsException(slot);
      }

      DisplayGunSlot handle = this.displaySlots[slot];
      if (handle == null) {
         this.displaySlots[slot] = handle = new DisplayGunSlot(this, slot);
      }

      return handle;
   }

   @Override
   public int getGridSize() {
      return 4;
   }

   @Override
   public Direction getSlotFacing(int slot) {
      return (Direction)this.getBlockState().getValue(GunDisplayCaseBlock.FACING);
   }

   @Override
   public boolean isDisplayGlowing() {
      return true;
   }

   @Override
   public BlockEntity getBlockEntity() {
      return this;
   }

   private void displaySlotChanged(int slot) {
      if (this.displaySlots[slot] != null) {
         this.displaySlots[slot].changed();
      }
   }

   public boolean setItem(int slot, ItemStack stack) {
      if (isValidSlot(slot) && this.items[slot].isEmpty()) {
         ItemStack stored = stack.copy();
         stored.setCount(1);
         this.items[slot] = stored;
         this.rotations[slot] = 0;
         this.displaySlotChanged(slot);
         this.update();
         return true;
      } else {
         return false;
      }
   }

   public boolean rotateItem(int slot) {
      if (isValidSlot(slot) && !this.items[slot].isEmpty()) {
         this.rotations[slot] = (byte)(this.rotations[slot] + 1 & 7);
         if (this.displaySlots[slot] != null) {
            this.displaySlots[slot].transformed();
         }

         this.update();
         return true;
      } else {
         return false;
      }
   }

   public boolean dropItem(int slot) {
      if (isValidSlot(slot) && !this.items[slot].isEmpty() && this.level != null) {
         Direction facing = (Direction)this.getBlockState().getValue(GunDisplayCaseBlock.FACING);
         Block.popResource(this.level, this.worldPosition.relative(facing), this.items[slot]);
         this.clearSlot(slot);
         this.update();
         return true;
      } else {
         return false;
      }
   }

   public boolean removeItem(int slot) {
      if (isValidSlot(slot) && !this.items[slot].isEmpty()) {
         this.clearSlot(slot);
         this.update();
         return true;
      } else {
         return false;
      }
   }

   public void dropAllItems() {
      if (this.level != null) {
         Direction facing = (Direction)this.getBlockState().getValue(GunDisplayCaseBlock.FACING);

         for (int i = 0; i < 16; i++) {
            if (!this.items[i].isEmpty()) {
               Block.popResource(this.level, this.worldPosition.relative(facing), this.items[i]);
               this.clearSlot(i);
            }
         }

         this.update();
      }
   }

   public void clearContent() {
      for (int slot = 0; slot < 16; slot++) {
         this.clearSlot(slot);
      }
   }

   private void clearSlot(int slot) {
      this.items[slot] = ItemStack.EMPTY;
      this.rotations[slot] = 0;
      this.displaySlotChanged(slot);
   }

   private void update() {
      this.setChanged();
      if (this.level != null) {
         BlockState state = this.getBlockState();
         this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
      }
   }

   private static boolean isValidSlot(int slot) {
      return slot >= 0 && slot < 16;
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      ItemStack[] previousItems = (ItemStack[])this.items.clone();
      byte[] previousRotations = (byte[])this.rotations.clone();

      for (int i = 0; i < this.items.length; i++) {
         this.items[i] = ItemStack.EMPTY;
         this.rotations[i] = 0;
      }

      if (tag.contains("Items", 9)) {
         ListTag list = tag.getList("Items", 10);

         for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.getByte("Slot") & 255;
            if (isValidSlot(slot) && entry.contains("Item", 10)) {
               this.items[slot] = ItemStack.parseOptional(registries, entry.getCompound("Item"));
            }
         }
      }

      if (tag.contains("Rotations", 7)) {
         byte[] saved = tag.getByteArray("Rotations");
         System.arraycopy(saved, 0, this.rotations, 0, Math.min(saved.length, this.rotations.length));
      }

      for (int i = 0; i < this.displaySlots.length; i++) {
         DisplayGunSlot handle = this.displaySlots[i];
         if (handle != null) {
            if (!ItemStack.matches(previousItems[i], this.items[i])) {
               handle.changed();
            } else if (previousRotations[i] != this.rotations[i]) {
               handle.transformed();
            }
         }
      }
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      ListTag list = new ListTag();

      for (int i = 0; i < this.items.length; i++) {
         if (!this.items[i].isEmpty()) {
            CompoundTag entry = new CompoundTag();
            entry.putByte("Slot", (byte)i);
            entry.put("Item", this.items[i].saveOptional(registries));
            list.add(entry);
         }
      }

      tag.put("Items", list);
      tag.putByteArray("Rotations", (byte[])this.rotations.clone());
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag tag = super.getUpdateTag(registries);
      this.saveAdditional(tag, registries);
      return tag;
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public AABB getDisplayRenderBoundingBox() {
      return new AABB(Vec3.atLowerCornerOf(this.worldPosition.offset(-2, -2, -2)), Vec3.atLowerCornerOf(this.worldPosition.offset(3, 3, 3)));
   }
}
