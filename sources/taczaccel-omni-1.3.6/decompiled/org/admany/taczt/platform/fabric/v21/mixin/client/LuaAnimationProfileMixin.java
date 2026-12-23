package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.tacz.guns.api.client.animation.statemachine.LuaAnimationState;
import org.admany.taczt.platform.fabric.v21.client.ClientWorkProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LuaAnimationState.class, remap = false)
public abstract class LuaAnimationProfileMixin {
   @Inject(method = "update", at = @At("HEAD"))
   private void taczt$beginUpdate(CallbackInfo ci) {
      ClientWorkProfiler.enter(ClientWorkProfiler.Stage.LUA_UPDATE);
   }

   @Inject(method = "update", at = @At("RETURN"))
   private void taczt$endUpdate(CallbackInfo ci) {
      ClientWorkProfiler.leave(ClientWorkProfiler.Stage.LUA_UPDATE);
   }

   @Inject(method = "transition", at = @At("HEAD"))
   private void taczt$beginTransition(CallbackInfoReturnable<?> ci) {
      ClientWorkProfiler.enter(ClientWorkProfiler.Stage.LUA_TRANSITION);
   }

   @Inject(method = "transition", at = @At("RETURN"))
   private void taczt$endTransition(CallbackInfoReturnable<?> ci) {
      ClientWorkProfiler.leave(ClientWorkProfiler.Stage.LUA_TRANSITION);
   }
}
