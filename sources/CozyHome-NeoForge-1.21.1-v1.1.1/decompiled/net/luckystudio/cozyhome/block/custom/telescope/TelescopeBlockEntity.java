package net.luckystudio.cozyhome.block.custom.telescope;

import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TelescopeBlockEntity extends BlockEntity {
   public float yaw;
   public float pitch;
   float maxPitchAngle = 60.0F;

   public TelescopeBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntityTypes.TELESCOPE_BLOCK_ENTITY, pos, state);
      this.yaw = 0.0F;
      this.pitch = 45.0F;
   }

   public float getYaw() {
      return this.yaw;
   }

   public void setYaw(float yaw) {
      this.yaw = yaw;
      this.updateListeners();
   }

   public float getPitch() {
      return this.pitch;
   }

   public void setPitch(float pitch) {
      this.pitch = Math.clamp(pitch, -this.maxPitchAngle, this.maxPitchAngle);
      this.updateListeners();
   }

   protected void saveAdditional(CompoundTag nbt, Provider registryLookup) {
      super.saveAdditional(nbt, registryLookup);
      nbt.putFloat("yaw", this.yaw);
      nbt.putFloat("pitch", this.pitch);
   }

   protected void loadAdditional(CompoundTag nbt, Provider registryLookup) {
      super.loadAdditional(nbt, registryLookup);
      this.yaw = nbt.getFloat("yaw");
      this.pitch = nbt.getFloat("pitch");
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
      nbt.remove("yaw");
      nbt.remove("pitch");
   }

   private void updateListeners() {
      this.setChanged();
      this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
   }
}
