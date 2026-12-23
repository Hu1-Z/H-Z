package org.admany.taczt.platform.forge.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.admany.taczt.platform.forge.client.RenderPassProfiler;
import org.admany.taczt.platform.forge.client.gpu.GpuGunRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockAttachmentModel.class, remap = false)
public abstract class ScopeGeometryModernMixin {
   @Unique
   private final IdentityHashMap<BedrockPart, List<BedrockPart>> taczt$scopeRoots = new IdentityHashMap<>();
   @Unique
   private final ArrayDeque<Boolean> taczt$scopeCaptures = new ArrayDeque<>();
   @Unique
   private final ArrayDeque<Integer> taczt$profileQueries = new ArrayDeque<>();
   private static final String TACZT$RENDER_TEMP = "renderTempPart(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IILjava/util/List;FLnet/minecraft/client/renderer/MultiBufferSource;)V";

   @Inject(
      method = "renderTempPart(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IILjava/util/List;FLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At("HEAD")
   )
   private void taczt$beginScopePart(
      PoseStack pose,
      ItemDisplayContext context,
      RenderType type,
      int light,
      int overlay,
      List<BedrockPart> path,
      float alpha,
      MultiBufferSource buffers,
      CallbackInfo ci
   ) {
      if (RenderSystem.isOnRenderThread()) {
         if (RenderPassProfiler.ENABLED) {
            this.taczt$profileQueries.push(RenderPassProfiler.begin("model/scope"));
         }

         boolean capture = GpuGunRenderer.scopeGeometryEnabled();
         this.taczt$scopeCaptures.push(capture);
         if (capture) {
            BedrockPart part = path.get(path.size() - 1);
            GpuGunRenderer.beginScope(part, this.taczt$scopeRoots.computeIfAbsent(part, List::of), context, type);
         }
      }
   }

   @Inject(
      method = "renderTempPart(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IILjava/util/List;FLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V", remap = true)
   )
   private void taczt$drawScopePart(CallbackInfo ci) {
      if (RenderSystem.isOnRenderThread() && Boolean.TRUE.equals(this.taczt$scopeCaptures.peek())) {
         GpuGunRenderer.finishAfterFlush(false);
      }
   }

   @Inject(
      method = "renderTempPart(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IILjava/util/List;FLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At("RETURN")
   )
   private void taczt$endScopePart(
      PoseStack pose,
      ItemDisplayContext context,
      RenderType type,
      int light,
      int overlay,
      List<BedrockPart> path,
      float alpha,
      MultiBufferSource buffers,
      CallbackInfo ci
   ) {
      if (RenderSystem.isOnRenderThread() && this.taczt$scopeCaptures.pop()) {
         GpuGunRenderer.end();
      }

      if (RenderSystem.isOnRenderThread() && RenderPassProfiler.ENABLED) {
         RenderPassProfiler.end(this.taczt$profileQueries.pop());
      }
   }
}
