package net.karto.mc2.mc2_interactivefoliage.mixin;

import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelExtractorMixin {
   @Inject(method = "setSectionDirty(III)V", at = @At("TAIL"))
   private void mc2$foliageLightChanged(int sectionX, int sectionY, int sectionZ, CallbackInfo ci) {
      GpuFoliageRenderer.onLightChanged(sectionX, sectionY, sectionZ);
   }

   @Inject(method = "setSectionDirty(IIIZ)V", at = @At("HEAD"), require = 0)
   private void mc2$foliageSectionAsked(int sectionX, int sectionY, int sectionZ, boolean onMainThread, CallbackInfo ci) {
      GpuFoliageRenderer.onSectionAsked(sectionX, sectionY, sectionZ);
   }

   @Inject(method = "allChanged", at = @At("TAIL"))
   private void mc2$foliageAllChanged(CallbackInfo ci) {
      GpuFoliageRenderer.discardAll();
   }
}
