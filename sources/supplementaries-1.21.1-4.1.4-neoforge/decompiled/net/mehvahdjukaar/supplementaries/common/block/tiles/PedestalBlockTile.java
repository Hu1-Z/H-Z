package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PedestalBlock;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.block.state.BlockState;

public class PedestalBlockTile extends ItemDisplayTile {
   private PedestalBlockTile.DisplayType type = PedestalBlockTile.DisplayType.ITEM;

   public PedestalBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.PEDESTAL_TILE.get(), pos, state);
   }

   public PedestalBlockTile.DisplayType getDisplayType() {
      return this.type;
   }

   public void serverSideUpdateWhenChanged(Provider registries) {
      super.serverSideUpdateWhenChanged(registries);
      BlockState state = this.getBlockState();
      boolean hasItem = !this.isEmpty();
      BlockState newState = (BlockState)((BlockState)state.setValue(PedestalBlock.ITEM_STATUS, PedestalBlock.getStatus(this.level, this.worldPosition, hasItem)))
         .setValue(
            PedestalBlock.UP,
            PedestalBlock.canConnectTo(this.level.getBlockState(this.worldPosition.above()), this.worldPosition, this.level, Direction.UP, hasItem)
         );
      if (state != newState) {
         this.level.setBlock(this.worldPosition, newState, 3);
         if (!((ModBlockProperties.DisplayStatus)state.getValue(PedestalBlock.ITEM_STATUS)).hasTile()) {
            this.level.removeBlockEntity(this.worldPosition);
         }
      }

      ItemStack stack = this.getDisplayedItem();
      Item it = stack.getItem();
      if (MiscUtils.isSword(it) || stack.is(ModTags.PEDESTAL_DOWNRIGHT)) {
         this.type = PedestalBlockTile.DisplayType.SWORD;
      } else if (it instanceof TridentItem || stack.is(ModTags.PEDESTAL_UPRIGHT)) {
         this.type = PedestalBlockTile.DisplayType.TRIDENT;
      } else if (it instanceof EndCrystalItem) {
         this.type = PedestalBlockTile.DisplayType.CRYSTAL;
      } else if (it == ModRegistry.GLOBE_ITEM.get()) {
         this.type = PedestalBlockTile.DisplayType.GLOBE;
      } else if (it == ModRegistry.GLOBE_SEPIA_ITEM.get()) {
         this.type = PedestalBlockTile.DisplayType.SEPIA_GLOBE;
      } else if (it instanceof BlockItem) {
         this.type = PedestalBlockTile.DisplayType.BLOCK;
      } else {
         this.type = PedestalBlockTile.DisplayType.ITEM;
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.type = PedestalBlockTile.DisplayType.values()[tag.getInt("Type")];
   }

   public void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("Type", this.type.ordinal());
   }

   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
      return true;
   }

   public boolean canPlaceItemThroughFace(int index, ItemStack stack, Direction direction) {
      return true;
   }

   public enum DisplayType {
      ITEM,
      BLOCK,
      SWORD,
      TRIDENT,
      CRYSTAL,
      GLOBE,
      SEPIA_GLOBE;

      public boolean isGlobe() {
         return this == GLOBE || this == SEPIA_GLOBE;
      }
   }
}
