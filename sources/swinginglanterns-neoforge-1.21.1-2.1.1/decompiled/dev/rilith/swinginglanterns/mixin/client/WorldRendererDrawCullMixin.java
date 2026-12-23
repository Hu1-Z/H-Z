package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.util.LanternDrawCull;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelRenderer.class, priority = 1100)
public class WorldRendererDrawCullMixin {
   @Inject(method = "setupFrustum", at = @At("RETURN"), require = 0)
   private void swinginglanterns$offerDrawCullFrustum(CallbackInfo ci) {
      LanternDrawCull.markFresh(((WorldRendererAccessor)this).swinginglanterns$getFrustum());
   }

   @Inject(method = "render", at = @At("HEAD"), require = 0)
   private void swinginglanterns$takeDrawCullFrustum(CallbackInfo ci) {
      LanternDrawCull.beginFreshPass(((WorldRendererAccessor)this).swinginglanterns$getCapturedFrustum() != null);
   }

   @Inject(method = "setupTerrain", at = @At("HEAD"), require = 0)
   private void swinginglanterns$confirmDrawCullFrustum(Camera camera, Frustum frustum, boolean hasForcedFrustum, boolean spectator, CallbackInfo ci) {
      LanternDrawCull.confirmTerrainFrustum(frustum);
   }

   @Inject(method = "render", at = @At("RETURN"), require = 0)
   private void swinginglanterns$releaseDrawCullFrustum(CallbackInfo ci) {
      LanternDrawCull.endPass();
   }
}
