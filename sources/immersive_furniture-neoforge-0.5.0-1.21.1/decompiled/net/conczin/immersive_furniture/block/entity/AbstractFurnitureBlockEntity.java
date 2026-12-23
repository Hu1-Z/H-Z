package net.conczin.immersive_furniture.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class AbstractFurnitureBlockEntity extends BlockEntity implements FurnitureOffsetHolder {
   private int subOffsetX = 8;
   private int subOffsetY = 8;
   private int subOffsetZ = 8;

   protected AbstractFurnitureBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Override
   public int getSubOffsetX() {
      return this.subOffsetX;
   }

   @Override
   public int getSubOffsetY() {
      return this.subOffsetY;
   }

   @Override
   public int getSubOffsetZ() {
      return this.subOffsetZ;
   }

   @Override
   public void setSubOffset(int subOffsetX, int subOffsetY, int subOffsetZ, boolean sync) {
      int clampedX = clamp(subOffsetX);
      int clampedY = clamp(subOffsetY);
      int clampedZ = clamp(subOffsetZ);
      if (clampedX != this.subOffsetX || clampedY != this.subOffsetY || clampedZ != this.subOffsetZ) {
         this.subOffsetX = clampedX;
         this.subOffsetY = clampedY;
         this.subOffsetZ = clampedZ;
         if (sync) {
            this.setChanged();
            if (this.level != null) {
               BlockState state = this.getBlockState();
               this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
            }
         }
      }
   }

   private static int clamp(int value) {
      return Mth.clamp(value, 0, 16);
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("SubOffsetX", this.subOffsetX);
      tag.putInt("SubOffsetY", this.subOffsetY);
      tag.putInt("SubOffsetZ", this.subOffsetZ);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      int oldX = this.subOffsetX;
      int oldY = this.subOffsetY;
      int oldZ = this.subOffsetZ;
      this.subOffsetX = loadOffset(tag, "SubOffsetX");
      this.subOffsetY = loadOffset(tag, "SubOffsetY");
      this.subOffsetZ = loadOffset(tag, "SubOffsetZ");
      if (this.level != null && this.level.isClientSide && (oldX != this.subOffsetX || oldY != this.subOffsetY || oldZ != this.subOffsetZ)) {
         BlockState state = this.getBlockState();
         this.level.sendBlockUpdated(this.worldPosition, state, state, 2);
      }
   }

   private static int loadOffset(CompoundTag tag, String key) {
      return tag.contains(key) ? clamp(tag.getInt(key)) : 8;
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
