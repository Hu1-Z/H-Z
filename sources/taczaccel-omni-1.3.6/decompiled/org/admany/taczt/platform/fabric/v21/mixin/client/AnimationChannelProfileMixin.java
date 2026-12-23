package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.tacz.guns.api.client.animation.ObjectAnimationChannel;
import org.admany.taczt.platform.fabric.v21.client.ClientWorkProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ObjectAnimationChannel.class, remap = false)
public abstract class AnimationChannelProfileMixin {
   @Inject(method = "getResult", at = @At("HEAD"))
   private void taczt$begin(CallbackInfoReturnable<float[]> ci) {
      ClientWorkProfiler.enter(ClientWorkProfiler.Stage.ANIMATION_CHANNEL);
   }

   @Inject(method = "getResult", at = @At("RETURN"))
   private void taczt$end(CallbackInfoReturnable<float[]> ci) {
      ClientWorkProfiler.leave(ClientWorkProfiler.Stage.ANIMATION_CHANNEL);
   }
}
