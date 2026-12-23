package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.client.model.IFunctionalRenderer;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.class_1921;
import net.minecraft.class_4587;
import net.minecraft.class_811;
import org.admany.taczt.platform.fabric.v21.client.RenderPassProfiler;
import org.admany.taczt.platform.fabric.v21.client.gpu.GpuGunRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockModel.class, remap = false)
public abstract class GpuBedrockModelMixin {
   @Shadow
   @Final
   protected List<BedrockPart> shouldRender;
   @Shadow
   protected List<IFunctionalRenderer> delegateRenderers;
   @Unique
   private final ArrayDeque<Integer> taczt$profileQueries = new ArrayDeque<>();
   @Unique
   private static final String TACZT$RENDER = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFF)V";

   @Inject(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFF)V",
      at = @At("HEAD")
   )
   private void taczt$begin(class_4587 pose, class_811 context, class_1921 type, int light, int overlay, float r, float g, float b, float a, CallbackInfo ci) {
      if (RenderPassProfiler.ENABLED && RenderSystem.isOnRenderThread()) {
         this.taczt$profileQueries
            .push(RenderPassProfiler.begin("model/" + (context == class_811.field_4317 ? "gui" : (context.method_29998() ? "held" : "world"))));
      }

      if (RenderSystem.isOnRenderThread()) {
         GpuGunRenderer.begin(this, this.shouldRender, context, type);
      }
   }

   @Inject(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFF)V",
      at = @At(value = "FIELD", target = "Lcom/tacz/guns/client/model/bedrock/BedrockModel;delegateRenderers:Ljava/util/List;", opcode = 180)
   )
   private void taczt$geometry(class_4587 pose, class_811 context, class_1921 type, int light, int overlay, float r, float g, float b, float a, CallbackInfo ci) {
      if (RenderSystem.isOnRenderThread()) {
         GpuGunRenderer.finishAfterFlush(this.delegateRenderers.isEmpty());
      }
   }

   @Inject(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFF)V",
      at = @At("RETURN")
   )
   private void taczt$end(class_4587 pose, class_811 context, class_1921 type, int light, int overlay, float r, float g, float b, float a, CallbackInfo ci) {
      if (RenderSystem.isOnRenderThread()) {
         GpuGunRenderer.end();
      }

      if (RenderPassProfiler.ENABLED && RenderSystem.isOnRenderThread()) {
         RenderPassProfiler.end(this.taczt$profileQueries.pop());
      }
   }
}
