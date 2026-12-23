package org.teacon.xkdeco.blockentity;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public class SingleSlotContainerBlockEntity extends BaseContainerBlockEntity {
   public static final String ITEM_STACK_KEY = "Display";
   protected ItemStack item = ItemStack.EMPTY;

   protected SingleSlotContainerBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
      super(pType, pPos, pBlockState);
   }

   protected Component getDefaultName() {
      return Component.translatable(Util.makeDescriptionId("container", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(this.getType())));
   }

   protected AbstractContainerMenu createMenu(int i, Inventory inventory) {
      return null;
   }

   public int getContainerSize() {
      return 1;
   }

   protected NonNullList<ItemStack> getItems() {
      return NonNullList.of(this.item, new ItemStack[0]);
   }

   protected void setItems(NonNullList<ItemStack> items) {
      this.item = (ItemStack)items.getFirst();
   }

   public boolean isEmpty() {
      return this.getFirstItem().isEmpty();
   }

   public ItemStack getFirstItem() {
      return this.getItem(0);
   }

   public ItemStack getItem(int pSlot) {
      return this.item;
   }

   public ItemStack removeItem(int pSlot, int pAmount) {
      if (!this.item.isEmpty() && pAmount > 0) {
         ItemStack itemstack = this.item.copyWithCount(pAmount);
         this.setItem(0, this.item.copyWithCount(this.item.getCount() - pAmount));
         return itemstack;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public ItemStack removeItemNoUpdate(int pSlot) {
      ItemStack itemstack = this.item;
      this.item = ItemStack.EMPTY;
      return itemstack;
   }

   public void setItem(int pSlot, ItemStack pStack) {
      boolean empty = this.isEmpty();
      this.item = pStack;
      if (pStack.getCount() > this.getMaxStackSize()) {
         pStack.setCount(this.getMaxStackSize());
      }

      this.refresh();
      if (this.level != null && !this.level.isClientSide) {
         if (empty && !this.isEmpty()) {
            this.level.playSound(null, this.worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
         } else if (!empty && this.isEmpty()) {
            this.level.playSound(null, this.worldPosition, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
         }
      }
   }

   public boolean stillValid(Player pPlayer) {
      return Container.stillValidBlockEntity(this, pPlayer);
   }

   public void clearContent() {
      this.setItem(0, ItemStack.EMPTY);
   }

   public void loadAdditional(CompoundTag pTag, Provider registries) {
      super.loadAdditional(pTag, registries);
      this.readPacketData(pTag, registries);
   }

   protected void saveAdditional(CompoundTag pTag, Provider registries) {
      super.saveAdditional(pTag, registries);
      this.writePacketData(pTag, registries);
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, Provider registries) {
      CompoundTag compoundtag = pkt.getTag();
      if (compoundtag != null) {
         this.readPacketData(compoundtag, registries);
      }
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.writePacketData(new CompoundTag(), registries);
   }

   protected void readPacketData(CompoundTag pTag, Provider registries) {
      this.item = ItemStack.EMPTY;
      if (pTag.contains("Display")) {
         this.item = ItemStack.parseOptional(registries, pTag.getCompound("Display"));
      }
   }

   protected CompoundTag writePacketData(CompoundTag pTag, Provider registries) {
      if (!this.item.isEmpty()) {
         pTag.put("Display", this.item.save(registries, new CompoundTag()));
      }

      return pTag;
   }

   public void refresh() {
      if (this.hasLevel() && !this.level.isClientSide) {
         BlockState state = this.getBlockState();
         this.level.sendBlockUpdated(this.worldPosition, state, state, 11);
         this.setChanged();
      }
   }
}
