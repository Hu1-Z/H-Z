package net.karto.mc2.mc2_interactivefoliage.mixin.polytone;

import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.mehvahdjukaar.polytone.content.shaders.ShadowMapRenderer", remap = false)
public abstract class ShadowMapRendererMixin {
   @Shadow
   @Final
   private Matrix4f shadowMatrix;

   @Inject(
      method = {"renderShadowMap", "render"},
      at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/polytone/content/shaders/ShadowMapSettings;renderEntities()Z", ordinal = 0)
   )
   private void mc2$drawFoliageShadow(CallbackInfo ci) {
      GpuFoliageRenderer.drawPolytoneShadow(this.shadowMatrix);
   }
}
