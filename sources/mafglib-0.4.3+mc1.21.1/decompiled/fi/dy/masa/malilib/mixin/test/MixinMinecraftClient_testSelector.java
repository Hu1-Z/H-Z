package fi.dy.masa.malilib.mixin.test;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MixinMinecraftClient_testSelector {
   @Inject(method = "startAttack()Z", at = @At("HEAD"), cancellable = true)
   private void malilib_onLeftClickMouse(CallbackInfoReturnable<Boolean> cir) {
   }

   @Inject(method = "startUseItem()V", at = @At("HEAD"), cancellable = true)
   private void malilib_onRightClickMouse(CallbackInfo ci) {
   }
}
