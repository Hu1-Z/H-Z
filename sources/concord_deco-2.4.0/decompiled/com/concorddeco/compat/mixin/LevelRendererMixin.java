package com.concorddeco.compat.mixin;

import com.concorddeco.client.dugout.DugoutClient;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
   @Inject(method = "setSectionDirty(IIIZ)V", at = @At("HEAD"))
   private void concordDeco$dugoutSectionDirty(int sectionX, int sectionY, int sectionZ, boolean reRenderOnMainThread, CallbackInfo callback) {
      DugoutClient.sectionDirty(sectionX, sectionZ);
   }
}
