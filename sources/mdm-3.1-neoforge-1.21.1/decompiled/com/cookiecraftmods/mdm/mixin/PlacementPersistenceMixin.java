package com.cookiecraftmods.mdm.mixin;

import com.cookiecraftmods.mdm.placement.PlacementOffsetAccess;
import com.cookiecraftmods.mdm.placement.PrecisePlacement;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntity.class)
public abstract class PlacementPersistenceMixin {
   @Inject(method = "loadAdditional", at = @At("RETURN"))
   private void mdm$read(CompoundTag tag, Provider lookup, CallbackInfo callback) {
      PlacementOffsetAccess data = (PlacementOffsetAccess)this;
      data.mdm$setPlacementOffset(
         tag.getBoolean("mdm_precise") ? new Vec3(tag.getDouble("mdm_offset_x"), tag.getDouble("mdm_offset_y"), tag.getDouble("mdm_offset_z")) : null
      );
      if (data.mdm$getPlacementOffset() != null) {
         PrecisePlacement.refresh((BlockEntity)this);
      }
   }

   @Inject(method = "saveAdditional", at = @At("RETURN"))
   private void mdm$write(CompoundTag tag, Provider lookup, CallbackInfo callback) {
      Vec3 offset = ((PlacementOffsetAccess)this).mdm$getPlacementOffset();
      if (offset != null) {
         tag.putBoolean("mdm_precise", true);
         tag.putDouble("mdm_offset_x", offset.x);
         tag.putDouble("mdm_offset_y", offset.y);
         tag.putDouble("mdm_offset_z", offset.z);
      }
   }

   @Inject(method = "getUpdateTag", at = @At("HEAD"), cancellable = true)
   private void mdm$syncTag(Provider lookup, CallbackInfoReturnable<CompoundTag> callback) {
      if (((PlacementOffsetAccess)this).mdm$getPlacementOffset() != null) {
         callback.setReturnValue(((BlockEntity)this).saveWithoutMetadata(lookup));
      }
   }

   @Inject(method = "getUpdatePacket", at = @At("HEAD"), cancellable = true)
   private void mdm$syncPacket(CallbackInfoReturnable<ClientboundBlockEntityDataPacket> callback) {
      if (((PlacementOffsetAccess)this).mdm$getPlacementOffset() != null) {
         callback.setReturnValue(ClientboundBlockEntityDataPacket.create((BlockEntity)this));
      }
   }
}
