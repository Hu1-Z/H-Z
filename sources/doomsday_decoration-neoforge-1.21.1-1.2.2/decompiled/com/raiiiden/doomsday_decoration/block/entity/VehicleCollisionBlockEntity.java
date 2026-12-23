package com.raiiiden.doomsday_decoration.block.entity;

import com.raiiiden.doomsday_decoration.block.VehicleDecoBlock;
import com.raiiiden.doomsday_decoration.init.DoomsdayDecorationModBlockEntities;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VehicleCollisionBlockEntity extends BlockEntity {
   private static final String OWNERS_TAG = "Owners";
   private final Set<BlockPos> owners = new LinkedHashSet<>();
   private VoxelShape cachedCollisionShape;

   public VehicleCollisionBlockEntity(BlockPos pos, BlockState state) {
      super(DoomsdayDecorationModBlockEntities.VEHICLE_COLLISION.get(), pos, state);
   }

   public void addOwner(BlockPos owner) {
      if (this.owners.add(owner.immutable())) {
         this.cachedCollisionShape = null;
         this.markAndSync();
      }
   }

   public boolean removeOwner(BlockPos owner) {
      if (!this.owners.remove(owner)) {
         return false;
      }

      this.cachedCollisionShape = null;
      this.setChanged();
      if (!this.owners.isEmpty()) {
         this.sync();
      }

      return true;
   }

   public boolean hasOwners() {
      return !this.owners.isEmpty();
   }

   private void markAndSync() {
      this.setChanged();
      this.sync();
   }

   private void sync() {
      if (this.level != null && !this.level.isClientSide) {
         BlockState state = this.getBlockState();
         this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
      }
   }

   public VoxelShape getCollisionShape(BlockGetter world) {
      if (this.cachedCollisionShape != null) {
         return this.cachedCollisionShape;
      }

      VoxelShape result = Shapes.empty();
      boolean complete = true;

      for (BlockPos owner : this.owners) {
         BlockState ownerState = world.getBlockState(owner);
         if (ownerState.getBlock() instanceof VehicleDecoBlock vehicle) {
            int var12 = this.worldPosition.getX() - owner.getX();
            int dy = this.worldPosition.getY() - owner.getY();
            int dz = this.worldPosition.getZ() - owner.getZ();
            VoxelShape contribution = VehicleDecoBlock.clipToCell(vehicle.getVehicleShape(ownerState), var12, dy, dz);
            if (!contribution.isEmpty()) {
               result = Shapes.or(result, contribution);
            }
         } else {
            complete = false;
         }
      }

      if (complete) {
         this.cachedCollisionShape = result;
      }

      return result;
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putLongArray("Owners", this.owners.stream().mapToLong(BlockPos::asLong).toArray());
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.owners.clear();
      this.cachedCollisionShape = null;

      for (long packedPos : tag.getLongArray("Owners")) {
         this.owners.add(BlockPos.of(packedPos));
      }
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
