package net.karto.mc2.mc2_interactivefoliage.mixin.iris;

import net.irisshaders.iris.shadows.ShadowRenderer;
import net.irisshaders.iris.uniforms.CameraUniforms;
import net.karto.mc2.mc2_interactivefoliage.gpu.IrisFoliageShaders;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ShadowRenderer.class, remap = false)
public abstract class ShadowRendererMixin {
   @Inject(
      method = "renderShadows",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;viewport(IIII)V", ordinal = 0, remap = true)
   )
   private void mc2$drawFoliageShadow(CallbackInfo ci) {
      Vector3d camera = CameraUniforms.getUnshiftedCameraPosition();
      IrisFoliageShaders.drawShadow(ShadowRenderer.MODELVIEW, ShadowRenderer.PROJECTION, camera.x(), camera.y(), camera.z());
   }
}
