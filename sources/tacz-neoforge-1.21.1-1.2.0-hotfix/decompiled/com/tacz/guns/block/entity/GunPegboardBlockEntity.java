package com.tacz.guns.block.entity;

import com.tacz.guns.block.GunPegboardBlock;
import com.tacz.guns.block.GunPegboardSlotHelper;
import com.tacz.guns.block.PegboardShape;
import com.tacz.guns.init.ModBlocks;
import java.util.Map;
import java.util.Map.Entry;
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

public class GunPegboardBlockEntity extends BlockEntity implements GunDisplayBlockEntity, Clearable {
   public static final int GRID_SIZE = 4;
   public static final int SLOTS_PER_FACE = 16;
   public static final int SLOT_COUNT = 32;
   public static final BlockEntityType<GunPegboardBlockEntity> TYPE = Builder.of(
         GunPegboardBlockEntity::new, new Block[]{(Block)ModBlocks.GUN_PEGBOARD.get(), (Block)ModBlocks.GLOW_GUN_PEGBOARD.get()}
      )
      .build(null);
   private static final String ITEMS_TAG = "Items";
   private static final String SLOT_TAG = "Slot";
   private static final String ITEM_TAG = "Item";
   private static final String ROTATIONS_TAG = "Rotations";
   private static final String SLOT_SHAPE_TAG = "SlotShape";
   private static final String COLOR_TAG = "Color";
   private static final String INHERITED_COLOR_TAG = "InheritedColor";
   private final ItemStack[] items = new ItemStack[32];
   private final byte[] rotations = new byte[32];
   private int color = -1;
   private boolean inheritedColor;
   private final DisplayGunSlot[] displaySlots = new DisplayGunSlot[32];

   public GunPegboardBlockEntity(BlockPos pos, BlockState state) {
      super(TYPE, pos, state);

      for (int i = 0; i < this.items.length; i++) {
         this.items[i] = ItemStack.EMPTY;
      }
   }

   @Override
   public ItemStack getItem(int slot) {
      return GunPegboardSlotHelper.isSlotActive(this.getBlockState(), slot) ? this.items[slot] : ItemStack.EMPTY;
   }

   public int getColor() {
      return this.color;
   }

   public boolean hasInheritedColor() {
      return this.inheritedColor;
   }

   public void setColor(int color, boolean inherited) {
      int normalized = color < 0 ? -1 : color & 16777215;
      boolean inheritedColor = normalized >= 0 && inherited;
      if (this.color != normalized || this.inheritedColor != inheritedColor) {
         this.color = normalized;
         this.inheritedColor = inheritedColor;
         if (this.level != null && !this.level.isClientSide()) {
            this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(GunPegboardBlock.DYED, this.color >= 0), 3);
         }

         this.update();
      }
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
      return GunPegboardSlotHelper.getSlotFacing(this.getBlockState(), slot);
   }

   @Override
   public boolean isDisplayGlowing() {
      return this.getBlockState().getBlock() instanceof GunPegboardBlock pegboard && pegboard.isGlowing();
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
      if (GunPegboardSlotHelper.isSlotActive(this.getBlockState(), slot) && this.items[slot].isEmpty()) {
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

   public boolean setItems(Map<Integer, ItemStack> stacks) {
      if (!stacks.isEmpty() && stacks.size() <= 32) {
         for (Entry<Integer, ItemStack> entry : stacks.entrySet()) {
            int slot = entry.getKey();
            if (!GunPegboardSlotHelper.isSlotActive(this.getBlockState(), slot) || entry.getValue().isEmpty() || !this.items[slot].isEmpty()) {
               return false;
            }
         }

         for (Entry<Integer, ItemStack> entry : stacks.entrySet()) {
            int slot = entry.getKey();
            ItemStack stored = entry.getValue().copy();
            stored.setCount(1);
            this.items[slot] = stored;
            this.rotations[slot] = 0;
            this.displaySlotChanged(slot);
         }

         this.update();
         return true;
      } else {
         return false;
      }
   }

   public boolean rotateItem(int slot) {
      if (GunPegboardSlotHelper.isSlotActive(this.getBlockState(), slot) && !this.items[slot].isEmpty()) {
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
         Direction facing = GunPegboardSlotHelper.getSlotFacing(this.getBlockState(), slot);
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
         for (int i = 0; i < 32; i++) {
            if (!this.items[i].isEmpty()) {
               Block.popResource(this.level, this.worldPosition.relative(GunPegboardSlotHelper.getSlotFacing(this.getBlockState(), i)), this.items[i]);
               this.clearSlot(i);
            }
         }

         this.update();
      }
   }

   public void clearContent() {
      for (int slot = 0; slot < 32; slot++) {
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
      return slot >= 0 && slot < 32;
   }

   public void setBlockState(BlockState state) {
      BlockState previous = this.getBlockState();
      super.setBlockState(state);
      if (previous.getValue(GunPegboardBlock.FACING) != state.getValue(GunPegboardBlock.FACING)
         || previous.getValue(GunPegboardBlock.SHAPE) != state.getValue(GunPegboardBlock.SHAPE)) {
         boolean changed = false;

         for (int slot = 0; slot < 32; slot++) {
            if (this.displaySlots[slot] != null) {
               this.displaySlots[slot].transformed();
            }

            boolean removedFace = slot >= 16 && previous.getValue(GunPegboardBlock.SHAPE) != state.getValue(GunPegboardBlock.SHAPE);
            if (this.level != null
               && !this.level.isClientSide()
               && !this.items[slot].isEmpty()
               && (!GunPegboardSlotHelper.isSlotActive(state, slot) || removedFace)) {
               Block.popResource(this.level, this.worldPosition.relative(GunPegboardSlotHelper.getSlotFacing(previous, slot)), this.items[slot]);
               this.clearSlot(slot);
               changed = true;
            }
         }

         if (changed) {
            this.update();
         }
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.color = tag.contains("Color", 3) ? tag.getInt("Color") & 16777215 : -1;
      this.inheritedColor = this.color >= 0 && tag.getBoolean("InheritedColor");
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

      PegboardShape shape = (PegboardShape)this.getBlockState().getValue(GunPegboardBlock.SHAPE);
      String savedShape = tag.getString("SlotShape");
      boolean mirrored = shape == PegboardShape.CORNER_LEFT && savedShape.equals(PegboardShape.CORNER_RIGHT.getSerializedName())
         || shape == PegboardShape.CORNER_RIGHT && savedShape.equals(PegboardShape.CORNER_LEFT.getSerializedName());
      if (mirrored) {
         ItemStack[] savedItems = (ItemStack[])this.items.clone();
         byte[] savedRotations = (byte[])this.rotations.clone();

         for (int slot = 0; slot < 32; slot++) {
            int mirroredSlot = slot - slot % 4 + 4 - 1 - slot % 4;
            this.items[mirroredSlot] = savedItems[slot];
            this.rotations[mirroredSlot] = (byte)(-savedRotations[slot] & 7);
         }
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
      tag.putString("SlotShape", ((PegboardShape)this.getBlockState().getValue(GunPegboardBlock.SHAPE)).getSerializedName());
      if (this.color >= 0) {
         tag.putInt("Color", this.color);
      }

      if (this.inheritedColor) {
         tag.putBoolean("InheritedColor", true);
      }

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
      tag.remove("SlotShape");
      return tag;
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public AABB getDisplayRenderBoundingBox() {
      return new AABB(Vec3.atLowerCornerOf(this.worldPosition.offset(-2, -2, -2)), Vec3.atLowerCornerOf(this.worldPosition.offset(3, 3, 3)));
   }
}
