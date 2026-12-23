package org.teacon.xkdeco.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.teacon.xkdeco.block.ItemDisplayBlock;
import org.teacon.xkdeco.init.XKDecoEntityTypes;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public class ItemDisplayBlockEntity extends SingleSlotContainerBlockEntity {
   public static final String SPIN_KEY = "FixedSpin";
   private float fixedSpin;

   public ItemDisplayBlockEntity(BlockPos blockPos, BlockState blockState, boolean projector) {
      super(projector ? (BlockEntityType)XKDecoEntityTypes.ITEM_PROJECTOR.get() : (BlockEntityType)XKDecoEntityTypes.ITEM_DISPLAY.get(), blockPos, blockState);
   }

   public boolean isProjector() {
      return XKDecoEntityTypes.ITEM_PROJECTOR.get() == this.getType();
   }

   public float getSpin() {
      if (this.hasFixedSpin()) {
         return this.fixedSpin;
      } else {
         return this.level == null ? 0.0F : (float)this.level.getGameTime();
      }
   }

   public boolean hasFixedSpin() {
      return (Boolean)this.getBlockState().getValue(ItemDisplayBlock.POWERED);
   }

   public void setFixedSpin(float fixedSpin) {
      this.fixedSpin = fixedSpin;
   }

   @Override
   protected void readPacketData(CompoundTag pTag, Provider registries) {
      super.readPacketData(pTag, registries);
      this.fixedSpin = pTag.getFloat("FixedSpin");
   }

   @NotNull
   @Override
   protected CompoundTag writePacketData(CompoundTag pTag, Provider registries) {
      pTag.putFloat("FixedSpin", this.fixedSpin);
      return super.writePacketData(pTag, registries);
   }
}
