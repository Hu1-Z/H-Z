package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.tacz.guns.api.TimelessAPI;
import org.admany.taczt.platform.fabric.v21.client.ClientWorkProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TimelessAPI.class, remap = false)
public abstract class AttachmentLookupProfileMixin {
   @Inject(method = "getClientAttachmentIndex", at = @At("HEAD"))
   private static void taczt$begin(CallbackInfoReturnable<?> ci) {
      ClientWorkProfiler.enter(ClientWorkProfiler.Stage.ATTACHMENT_RESOLUTION);
   }

   @Inject(method = "getClientAttachmentIndex", at = @At("RETURN"))
   private static void taczt$end(CallbackInfoReturnable<?> ci) {
      ClientWorkProfiler.leave(ClientWorkProfiler.Stage.ATTACHMENT_RESOLUTION);
   }
}
