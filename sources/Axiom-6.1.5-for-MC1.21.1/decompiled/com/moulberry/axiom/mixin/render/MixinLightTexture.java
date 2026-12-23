package com.moulberry.axiom.mixin.render;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import net.minecraft.class_3532;
import net.minecraft.class_765;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_765.class)
public class MixinLightTexture {
   @Redirect(method = "method_3313", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_765;method_46557(Lorg/joml/Vector3f;)V"))
   public void updateLightTextureClamp(Vector3f vector3f) {
      float r = vector3f.x;
      float g = vector3f.y;
      float b = vector3f.z;
      if (AxiomClient.isAxiomActive()) {
         float minBrightness = Axiom.configuration.visuals.minBrightness / 100.0F;
         float sqr = minBrightness * minBrightness;
         float factor = 0.2F * minBrightness + 0.8F * sqr * sqr;
         r = r * (1.0F - factor) + factor;
         g = g * (1.0F - factor) + factor;
         b = b * (1.0F - factor) + factor;
      }

      vector3f.set(class_3532.method_15363(r, 0.0F, 1.0F), class_3532.method_15363(g, 0.0F, 1.0F), class_3532.method_15363(b, 0.0F, 1.0F));
   }
}
