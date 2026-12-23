package org.teacon.xkdeco.blockentity;

import java.util.Collection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;
import org.teacon.xkdeco.XKDeco;
import org.teacon.xkdeco.init.XKDecoEntityTypes;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public final class BlockDisplayBlockEntity extends SingleSlotContainerBlockEntity {
   private static final String BLOCK_STATE_KEY = "BlockState";
   private static final String SELECTED_PROPERTY_KEY = "SelectedProperty";
   private static final BlockState EMPTY = Blocks.AIR.defaultBlockState();
   private BlockState blockState = EMPTY;
   @Nullable
   private Property<?> selectedProperty = null;

   public BlockDisplayBlockEntity(BlockPos pWorldPosition, BlockState pBlockState) {
      super((BlockEntityType<?>)XKDecoEntityTypes.BLOCK_DISPLAY.get(), pWorldPosition, pBlockState);
   }

   public int getMaxStackSize() {
      return 1;
   }

   public boolean canPlaceItem(int pIndex, ItemStack pStack) {
      return pStack.getItem() instanceof BlockItem;
   }

   @Override
   public void setItem(int pSlot, ItemStack pStack) {
      if (pStack.getItem() instanceof BlockItem blockItem) {
         this.setStoredBlockState(blockItem.getBlock().defaultBlockState());
      } else {
         this.setStoredBlockState(EMPTY);
      }

      super.setItem(pSlot, pStack);
   }

   public BlockState getStoredBlockState() {
      return this.blockState;
   }

   public void setStoredBlockState(BlockState blockState) {
      this.blockState = blockState;
      this.getSelectedProperty();
      this.refresh();
   }

   @Nullable
   public Property<?> getSelectedProperty() {
      if (this.blockState != EMPTY && this.selectedProperty == null) {
         Collection<Property<?>> properties = this.blockState.getProperties();
         this.selectedProperty = properties.isEmpty() ? null : properties.iterator().next();
      }

      return this.selectedProperty;
   }

   public void setSelectedProperty(@Nullable Property<?> selectedProperty) {
      this.selectedProperty = selectedProperty;
      this.setChanged();
   }

   @Override
   public void loadAdditional(CompoundTag pTag, Provider registries) {
      super.loadAdditional(pTag, registries);
      super.readPacketData(pTag, registries);
      this.readPacketData(pTag, registries);
      if (pTag.contains("SelectedProperty")) {
         try {
            this.selectedProperty = this.blockState.getBlock().getStateDefinition().getProperty("SelectedProperty");
         } catch (Exception e) {
            XKDeco.LOGGER.error("", e);
         }
      }
   }

   @Override
   protected void saveAdditional(CompoundTag pTag, Provider registries) {
      super.saveAdditional(pTag, registries);
      super.writePacketData(pTag, registries);
      this.writePacketData(pTag, registries);
      if (this.selectedProperty != null) {
         pTag.putString("SelectedProperty", this.selectedProperty.getName());
      }
   }

   @Override
   protected void readPacketData(CompoundTag pTag, Provider registries) {
      this.blockState = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), pTag.getCompound("BlockState"));
   }

   @Override
   protected CompoundTag writePacketData(CompoundTag pTag, Provider registries) {
      pTag.put("BlockState", NbtUtils.writeBlockState(this.blockState));
      return pTag;
   }
}
