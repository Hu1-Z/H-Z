package org.admany.taczt.platform.forge.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.IFunctionalRenderer;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.admany.taczt.platform.forge.client.RenderPassProfiler;
import org.admany.taczt.platform.forge.client.gpu.GpuGunRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockModel.class, remap = false)
public abstract class GpuBedrockModelModernMixin {
   @Shadow
   @Final
   protected List<BedrockPart> shouldRender;
   @Shadow
   protected List<IFunctionalRenderer> delegateRenderers;
   @Unique
   private final ArrayDeque<Integer> taczt$profileQueries = new ArrayDeque<>();
   private static final String TACZT$RENDER = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V";

   @Inject(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At("HEAD")
   )
   private void taczt$begin(
      PoseStack pose,
      ItemDisplayContext context,
      RenderType type,
      int light,
      int overlay,
      float r,
      float g,
      float b,
      float a,
      MultiBufferSource buffers,
      CallbackInfo ci
   ) {
      if (RenderPassProfiler.ENABLED && RenderSystem.isOnRenderThread()) {
         this.taczt$profileQueries
            .push(RenderPassProfiler.begin("model/" + (context == ItemDisplayContext.GUI ? "gui" : (context.m_269069_() ? "held" : "world"))));
      }

      if (RenderSystem.isOnRenderThread()) {
         GpuGunRenderer.begin(this, this.shouldRender, context, type);
      }
   }

   @Inject(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At(value = "FIELD", target = "Lcom/tacz/guns/client/model/bedrock/BedrockModel;delegateRenderers:Ljava/util/List;", opcode = 180)
   )
   private void taczt$geometry(
      PoseStack pose,
      ItemDisplayContext context,
      RenderType type,
      int light,
      int overlay,
      float r,
      float g,
      float b,
      float a,
      MultiBufferSource buffers,
      CallbackInfo ci
   ) {
      if (RenderSystem.isOnRenderThread()) {
         GpuGunRenderer.finishAfterFlush(this.delegateRenderers.isEmpty());
      }
   }

   @Inject(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At("RETURN")
   )
   private void taczt$end(
      PoseStack pose,
      ItemDisplayContext context,
      RenderType type,
      int light,
      int overlay,
      float r,
      float g,
      float b,
      float a,
      MultiBufferSource buffers,
      CallbackInfo ci
   ) {
      if (RenderSystem.isOnRenderThread()) {
         GpuGunRenderer.end();
      }

      if (RenderPassProfiler.ENABLED && RenderSystem.isOnRenderThread()) {
         RenderPassProfiler.end(this.taczt$profileQueries.pop());
      }
   }
}
