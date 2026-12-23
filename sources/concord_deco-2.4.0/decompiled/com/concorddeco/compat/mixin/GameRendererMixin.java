package com.concorddeco.compat.mixin;

import com.concorddeco.client.wire.WireClient;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
   @Inject(method = "pick(F)V", at = @At("TAIL"))
   private void concordDeco$pickBarbedWire(float partialTick, CallbackInfo callback) {
      WireClient.pick(partialTick);
   }
}
