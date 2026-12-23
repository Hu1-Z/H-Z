package net.luckystudio.cozyhome.block.custom.seatable;

import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.ticks.ContainerSingleItem.BlockContainerSingleItem;
import org.jetbrains.annotations.Nullable;

public class SeatWithCushionBlockEntity extends BlockEntity implements RandomizableContainer, BlockContainerSingleItem {
   protected ResourceKey<LootTable> lootTableId;
   protected long lootTableSeed;
   private ItemStack stack = ItemStack.EMPTY;
   public float currentOffset = 0.0F;

   public SeatWithCushionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   protected void saveAdditional(CompoundTag nbt, Provider registryLookup) {
      super.saveAdditional(nbt, registryLookup);
      if (!this.trySaveLootTable(nbt) && !this.stack.isEmpty()) {
         nbt.put("item", this.stack.save(registryLookup));
      }
   }

   protected void loadAdditional(CompoundTag nbt, Provider registryLookup) {
      super.loadAdditional(nbt, registryLookup);
      if (!this.tryLoadLootTable(nbt)) {
         if (nbt.contains("item", 10)) {
            this.stack = ItemStack.parse(registryLookup, nbt.getCompound("item")).orElse(ItemStack.EMPTY);
         } else {
            this.stack = ItemStack.EMPTY;
         }
      }
   }

   @Nullable
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registryLookup) {
      return this.saveWithoutMetadata(registryLookup);
   }

   public void removeComponentsFromTag(CompoundTag nbt) {
      super.removeComponentsFromTag(nbt);
      nbt.remove("item");
   }

   @Nullable
   public ResourceKey<LootTable> getLootTable() {
      return this.lootTableId;
   }

   public void setLootTable(@Nullable ResourceKey<LootTable> lootTable) {
      this.lootTableId = lootTable;
   }

   public long getLootTableSeed() {
      return this.lootTableSeed;
   }

   public void setLootTableSeed(long lootTableSeed) {
      this.lootTableSeed = lootTableSeed;
   }

   public ItemStack getTheItem() {
      this.unpackLootTable(null);
      return this.stack;
   }

   public void setTheItem(ItemStack stack) {
      this.unpackLootTable(null);
      this.stack = stack;
      this.updateListeners();
   }

   public boolean canPlaceItem(int slot, ItemStack stack) {
      return stack.getItem() instanceof CushionItem && stack.isEmpty();
   }

   private void updateListeners() {
      this.setChanged();
      this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
   }

   public BlockEntity getContainerBlockEntity() {
      return this;
   }

   public int getMaxStackSize() {
      return 1;
   }
}
