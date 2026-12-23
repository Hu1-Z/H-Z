package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.moonlight.api.block.OpenableContainerBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SafeBlock;
import net.mehvahdjukaar.supplementaries.common.inventories.VariableSizeContainerMenu;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModMenuTypes;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SackBlockTile extends OpenableContainerBlockTile {
   public SackBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.SACK_TILE.get(), pos, state, 27);
   }

   public static int getUnlockedSlots() {
      return CommonConfigs.Functional.SACK_SLOTS.get();
   }

   public int getContainerSize() {
      return getUnlockedSlots();
   }

   protected void playOpenSound(BlockState state) {
      double d0 = this.worldPosition.getX() + 0.5;
      double d1 = this.worldPosition.getY() + 1.0;
      double d2 = this.worldPosition.getZ() + 0.5;
      this.level.playSound(null, d0, d1, d2, ModSounds.SACK_OPEN.get(), SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.95F);
   }

   protected void playCloseSound(BlockState state) {
      double d0 = this.worldPosition.getX() + 0.5;
      double d1 = this.worldPosition.getY() + 1.0;
      double d2 = this.worldPosition.getZ() + 0.5;
      this.level.playSound(null, d0, d1, d2, ModSounds.SACK_OPEN.get(), SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.8F);
   }

   protected void updateBlockState(BlockState state, boolean open) {
      this.level.setBlock(this.getBlockPos(), (BlockState)state.setValue(SafeBlock.OPEN, open), 3);
   }

   public AbstractContainerMenu createMenu(int id, Inventory inv) {
      return inv.player.isSpectator() ? null : new VariableSizeContainerMenu(ModMenuTypes.SACK.get(), id, inv, this, this.getContainerSize());
   }

   public boolean isSlotUnlocked(int ind) {
      return ind < this.getContainerSize();
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      return this.isSlotUnlocked(index) && MiscUtils.isAllowedInShulker(stack, this.getLevel());
   }

   public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
      return this.canPlaceItem(index, stack);
   }

   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
      return this.isSlotUnlocked(index);
   }
}
