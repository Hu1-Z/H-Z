package fi.dy.masa.litematica.mixin.render;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import fi.dy.masa.litematica.mixin.client.IMixinProfilerSystem;
import fi.dy.masa.litematica.render.LitematicaRenderer;
import fi.dy.masa.litematica.util.SchematicWorldRefresher;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.profiling.ActiveProfiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class MixinWorldRenderer {
   @Shadow
   private ClientLevel level;
   @Shadow
   @Final
   private Minecraft minecraft;
   @Unique
   private ProfilerFiller profiler;

   @Unique
   private void litematica$prepareProfiler() {
      if (this.profiler == null) {
         this.profiler = this.minecraft.getProfiler();
      }

      if (this.profiler instanceof ActiveProfiler ps && !((IMixinProfilerSystem)ps).litematica_isStarted()) {
         this.profiler.startTick();
      }
   }

   @Inject(method = "allChanged()V", at = @At("RETURN"))
   private void litematica_onLoadRenderers(CallbackInfo ci) {
      if (this.level != null && this.level == this.minecraft.level) {
         this.litematica$prepareProfiler();
         LitematicaRenderer.getInstance().loadRenderers(this.profiler);
         SchematicWorldRefresher.INSTANCE.updateAll();
      }
   }

   @Inject(method = "setupRender(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/culling/Frustum;ZZ)V", at = @At("TAIL"))
   private void litematica_onPostSetupTerrain(Camera camera, Frustum frustum, boolean hasForcedFrustum, boolean spectator, CallbackInfo ci) {
      this.litematica$prepareProfiler();
      LitematicaRenderer.getInstance().piecewisePrepareAndUpdate(frustum, this.profiler);
   }

   @Inject(
      method = "renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/FogRenderer;setupFog(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/FogRenderer$FogMode;FZF)V",
         shift = Shift.AFTER,
         ordinal = 0
      )
   )
   private void litematica_onPreRenderMain(
      DeltaTracker tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      LightTexture lightmapTextureManager,
      Matrix4f matrix4f,
      Matrix4f matrix4f2,
      CallbackInfo ci,
      @Local ProfilerFiller profiler
   ) {
      this.profiler = profiler;
   }

   @Inject(method = "renderSectionLayer(Lnet/minecraft/client/renderer/RenderType;DDDLorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V", at = @At("TAIL"))
   private void litematica_onRenderLayer(RenderType renderLayer, double x, double y, double z, Matrix4f matrix4f, Matrix4f projMatrix, CallbackInfo ci) {
      this.litematica$prepareProfiler();
      if (renderLayer == RenderType.solid()) {
         LitematicaRenderer.getInstance().piecewiseRenderSolid(matrix4f, projMatrix, this.profiler);
      } else if (renderLayer == RenderType.cutoutMipped()) {
         LitematicaRenderer.getInstance().piecewiseRenderCutoutMipped(matrix4f, projMatrix, this.profiler);
      } else if (renderLayer == RenderType.cutout()) {
         LitematicaRenderer.getInstance().piecewiseRenderCutout(matrix4f, projMatrix, this.profiler);
      } else if (renderLayer == RenderType.translucent()) {
         LitematicaRenderer.getInstance().piecewiseRenderTranslucent(matrix4f, projMatrix, this.profiler);
         LitematicaRenderer.getInstance().piecewiseRenderOverlay(matrix4f, projMatrix, this.profiler);
      } else if (renderLayer == RenderType.tripwire()) {
         LitematicaRenderer.getInstance().piecewiseRenderTripwire(matrix4f, projMatrix, this.profiler);
      }
   }

   @Inject(
      method = "renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
      at = @At(value = "INVOKE_STRING", args = "ldc=blockentities", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V")
   )
   private void litematica_onPostRenderEntities(
      DeltaTracker tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      LightTexture lightmapTextureManager,
      Matrix4f matrix4f,
      Matrix4f matrix4f2,
      CallbackInfo ci,
      @Local PoseStack matrixStack,
      @Local BufferSource immediate,
      @Local ProfilerFiller profiler
   ) {
      this.profiler = profiler;
      LitematicaRenderer.getInstance().piecewiseRenderEntities(matrixStack, immediate, tickCounter.getGameTimeDeltaPartialTick(false), this.profiler);
   }

   @Inject(
      method = "renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;checkPoseStack(Lcom/mojang/blaze3d/vertex/PoseStack;)V",
         shift = Shift.AFTER,
         ordinal = 1
      )
   )
   private void litematica_onPostRenderBlockEntities(
      DeltaTracker tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      LightTexture lightmapTextureManager,
      Matrix4f matrix4f,
      Matrix4f matrix4f2,
      CallbackInfo ci,
      @Local PoseStack matrixStack,
      @Local BufferSource immediate,
      @Local ProfilerFiller profiler
   ) {
      this.profiler = profiler;
      LitematicaRenderer.getInstance()
         .piecewiseRenderBlockEntities(matrixStack, immediate, immediate, tickCounter.getGameTimeDeltaPartialTick(false), this.profiler);
   }
}
