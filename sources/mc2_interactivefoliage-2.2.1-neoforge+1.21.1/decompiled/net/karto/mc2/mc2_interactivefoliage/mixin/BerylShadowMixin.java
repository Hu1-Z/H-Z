package net.karto.mc2.mc2_interactivefoliage.mixin;

import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.beryl.render.ShadowMap", remap = false)
public abstract class BerylShadowMixin {
   @Inject(
      method = "renderShadowMap",
      at = @At(value = "INVOKE", target = "Lnet/vulkanmod/vulkan/VRenderSystem;applyProjectionMatrix(Lorg/joml/Matrix4f;)V"),
      require = 0,
      remap = false
   )
   private void mc2$foliageIntoShadowMap(CallbackInfo ci) {
      GpuFoliageRenderer.drawBerylShadow();
   }
}
