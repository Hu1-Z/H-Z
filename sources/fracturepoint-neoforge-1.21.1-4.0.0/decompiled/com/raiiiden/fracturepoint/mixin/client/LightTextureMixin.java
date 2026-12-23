package com.raiiiden.fracturepoint.mixin.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.raiiiden.fracturepoint.client.vision.VisionClient;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LightTexture.class, priority = 1500)
public abstract class LightTextureMixin {
   @Shadow
   @Final
   private NativeImage lightPixels;

   @Inject(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;upload()V"))
   private void fracturepoint$liftForGoggles(float partialTick, CallbackInfo ci) {
      float floor = VisionClient.lightFloor();
      if (!(floor <= 0.0F)) {
         int lift = (int)(floor * 255.0F);
         if (lift > 0) {
            float scale = (255.0F - lift) / 255.0F;

            for (int y = 0; y < 16; y++) {
               for (int x = 0; x < 16; x++) {
                  int pixel = this.lightPixels.getPixelRGBA(x, y);
                  int red = lift + (int)((pixel & 0xFF) * scale);
                  int green = lift + (int)((pixel >> 8 & 0xFF) * scale);
                  int blue = lift + (int)((pixel >> 16 & 0xFF) * scale);
                  this.lightPixels.setPixelRGBA(x, y, pixel & 0xFF000000 | blue << 16 | green << 8 | red);
               }
            }
         }
      }
   }
}
