package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.OwnableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ReinforcedIronBarsBlockEntity extends OwnableBlockEntity {
   private boolean canDrop = true;

   public ReinforcedIronBarsBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.REINFORCED_IRON_BARS_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      tag.putBoolean("canDrop", this.canDrop);
      super.saveAdditional(tag, lookupProvider);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.canDrop = tag.getBoolean("canDrop");
   }

   public boolean canDrop() {
      return this.canDrop;
   }

   public void setCanDrop(boolean canDrop) {
      this.canDrop = canDrop;
      this.setChanged();
   }
}
