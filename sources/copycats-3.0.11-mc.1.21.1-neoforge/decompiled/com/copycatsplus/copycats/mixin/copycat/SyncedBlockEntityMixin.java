package com.copycatsplus.copycats.mixin.copycat;

import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SyncedBlockEntity.class)
public class SyncedBlockEntityMixin {
   @Inject(method = "notifyUpdate()V", at = @At("HEAD"), cancellable = true)
   private void doNotSyncVirtual(CallbackInfo ci) {
      SyncedBlockEntity self = (SyncedBlockEntity)this;
      if (self.getLevel() != null && self.getLevel() instanceof VirtualRenderWorld) {
         ci.cancel();
      }
   }
}
