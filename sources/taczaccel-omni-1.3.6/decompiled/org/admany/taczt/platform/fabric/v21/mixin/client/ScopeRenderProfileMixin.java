package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.tacz.guns.client.model.BedrockAttachmentModel;
import org.admany.taczt.platform.fabric.v21.client.ClientWorkProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockAttachmentModel.class, remap = false)
public abstract class ScopeRenderProfileMixin {
   @Inject(method = {"renderScope", "renderSight", "renderBoth"}, at = @At("HEAD"))
   private void taczt$beginScope(CallbackInfo ci) {
      ClientWorkProfiler.enter(ClientWorkProfiler.Stage.SCOPE);
   }

   @Inject(method = {"renderScope", "renderSight", "renderBoth"}, at = @At("RETURN"))
   private void taczt$endScope(CallbackInfo ci) {
      ClientWorkProfiler.leave(ClientWorkProfiler.Stage.SCOPE);
   }

   @Inject(method = "renderOcularStencil", at = @At("HEAD"))
   private void taczt$beginStencil(CallbackInfo ci) {
      ClientWorkProfiler.enter(ClientWorkProfiler.Stage.SCOPE_STENCIL);
   }

   @Inject(method = "renderOcularStencil", at = @At("RETURN"))
   private void taczt$endStencil(CallbackInfo ci) {
      ClientWorkProfiler.leave(ClientWorkProfiler.Stage.SCOPE_STENCIL);
   }
}
