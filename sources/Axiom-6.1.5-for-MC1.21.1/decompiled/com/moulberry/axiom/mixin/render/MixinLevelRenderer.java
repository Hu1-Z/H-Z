package com.moulberry.axiom.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.capabilities.NoClip;
import com.moulberry.axiom.capabilities.ReplaceMode;
import com.moulberry.axiom.capabilities.Tinker;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.hooks.LevelRendererExt;
import com.moulberry.axiom.hooks.WorldRenderHook;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.axiom.utils.RenderHelper;
import javax.annotation.Nullable;
import net.minecraft.class_1297;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_276;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4599;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_761;
import net.minecraft.class_9779;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = class_761.class, priority = 1007)
public class MixinLevelRenderer implements LevelRendererExt {
   @Shadow
   @Nullable
   private class_638 field_4085;
   @Shadow
   @Final
   private class_4599 field_20951;
   @Unique
   private class_276 overrideTranslucentRenderTarget = null;
   @Unique
   private static AxiomWorldRenderContext renderContext = null;

   @Override
   public void axiom$pushTranslucentRenderTarget(class_276 renderTarget) {
      this.overrideTranslucentRenderTarget = renderTarget;
   }

   @Override
   public void axiom$popTranslucentRenderTarget() {
      this.overrideTranslucentRenderTarget = null;
   }

   @Inject(method = "method_29360", at = @At("HEAD"), cancellable = true)
   public void getTranslucentTarget(CallbackInfoReturnable<class_276> cir) {
      if (this.overrideTranslucentRenderTarget != null) {
         cir.setReturnValue(this.overrideTranslucentRenderTarget);
      }
   }

   @Inject(method = "method_3269", at = @At("HEAD"))
   public void compileSections(class_4184 camera, CallbackInfo ci) {
      class_243 position = camera.method_19326();
      ChunkRenderOverrider.uploadDirty(position.field_1352, position.field_1351, position.field_1350);
   }

   @Inject(method = "method_3251", at = @At("RETURN"))
   public void renderSectionLayerPost(class_1921 renderType, double d, double e, double f, Matrix4f transform, Matrix4f projection, CallbackInfo ci) {
      ChunkRenderOverrider.AxiomChunkOverrideLayer axiomLayer = ChunkRenderOverrider.AxiomChunkOverrideLayer.fromVanilla(renderType);
      class_276 target = RenderHelper.getMainRenderTarget();
      ChunkRenderOverrider.render(axiomLayer, target, transform, d, e, f);
   }

   @Inject(method = "method_22710", at = @At("HEAD"))
   public void renderLevelHead(
      CallbackInfo ci,
      @Local(argsOnly = true) class_9779 deltaTracker,
      @Local(argsOnly = true) class_4184 camera,
      @Local(argsOnly = true, ordinal = 0) Matrix4f modelView,
      @Local(argsOnly = true, ordinal = 1) Matrix4f projection
   ) {
      EditorUI.lastProjectionMatrix = new Matrix4f(projection);
      class_4587 poseStack = new class_4587();
      poseStack.method_34425(VersionUtilsClient.matrix4fcToMatrix4f(modelView));
      renderContext = new AxiomWorldRenderContext(camera, deltaTracker.method_60637(false), poseStack, projection);
   }

   @Inject(method = "method_22710", at = @At("RETURN"))
   public void renderLevelLast(CallbackInfo ci) {
      ChunkRenderOverrider.afterRenderLevel();
      if (AxiomClient.isAxiomActive()) {
         RenderHelper.legacyEndRenderBufferBatch();
         RenderHelper.pushModelViewStackWithIdentity();
         WorldRenderHook.renderPre(renderContext);
         WorldRenderHook.renderPost(renderContext);
         RenderHelper.legacyEndRenderBufferBatch();
         RenderHelper.popModelViewStack();
      }
   }

   @Inject(method = "method_22712", at = @At("HEAD"), cancellable = true)
   public void renderHitOutline(
      class_4587 poseStack,
      class_4588 vertexConsumer,
      class_1297 entity,
      double d,
      double e,
      double f,
      class_2338 blockPos,
      class_2680 blockState,
      CallbackInfo ci
   ) {
      ReplaceMode.ReplaceModeRenderState replaceModeRenderState = ReplaceMode.extractRenderState(this.field_4085, entity, blockState, blockPos);
      if (replaceModeRenderState != null) {
         ReplaceMode.renderHitOutline(poseStack, d, e, f, replaceModeRenderState);
         ci.cancel();
      } else if (Tinker.legacyRenderHitOutline(poseStack, vertexConsumer, entity, d, e, f, blockPos, blockState)) {
         ci.cancel();
      }
   }

   @WrapOperation(method = "method_22710", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_746;method_7325()Z"))
   public boolean tick_isSpectator(class_746 instance, Operation<Boolean> original) {
      return NoClip.canNoClip(instance) ? true : (Boolean)original.call(new Object[]{instance});
   }
}
