package org.admany.taczt.platform.forge.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.IFunctionalRenderer;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.model.functional.AttachmentRender;
import com.tacz.guns.client.model.functional.LeftHandRender;
import com.tacz.guns.client.model.functional.MuzzleFlashRender;
import com.tacz.guns.client.model.functional.RightHandRender;
import com.tacz.guns.client.model.functional.ShellRender;
import com.tacz.guns.client.model.functional.TextShowRender;
import com.tacz.guns.compat.oculus.OculusCompat;
import com.tacz.guns.util.RenderHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.fml.ModList;
import org.admany.taczt.platform.forge.client.GunRenderProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = BedrockModel.class, remap = false)
public abstract class BedrockModelModernMixin {
   @Unique
   private static final boolean TACZT$OCULUS_LOADED = ModList.get().isLoaded("oculus");
   private static final String TACZT$RENDER = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V";

   @Redirect(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At(
         value = "INVOKE",
         target = "Lcom/tacz/guns/client/model/bedrock/BedrockPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V"
      ),
      require = 1
   )
   private void taczt$profileGeometry(
      BedrockPart part,
      PoseStack poseStack,
      ItemDisplayContext context,
      VertexConsumer consumer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha,
      MultiBufferSource buffers
   ) {
      long started = GunRenderProfiler.begin();
      part.render(poseStack, context, consumer, light, overlay, red, green, blue, alpha, buffers);
      GunRenderProfiler.endModelGeometry(started);
   }

   @Redirect(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At(value = "INVOKE", target = "Lcom/tacz/guns/compat/oculus/OculusCompat;endBatch(Lnet/minecraft/client/renderer/MultiBufferSource;)Z"),
      require = 1
   )
   private boolean taczt$profileOculusFlush(MultiBufferSource source) {
      if (!TACZT$OCULUS_LOADED) {
         return false;
      }

      long started = GunRenderProfiler.begin();
      boolean handled = OculusCompat.endBatch(source);
      if (handled) {
         GunRenderProfiler.endModelFlush(started);
      }

      return handled;
   }

   @Redirect(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At(
         value = "INVOKE",
         target = "Lcom/tacz/guns/util/RenderHelper;endBatch(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;)V"
      ),
      require = 1
   )
   private void taczt$profileTypedFlush(MultiBufferSource source, RenderType type) {
      long started = GunRenderProfiler.begin();
      RenderHelper.endBatch(source, type);
      GunRenderProfiler.endModelFlush(started);
   }

   @Redirect(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At(value = "INVOKE", target = "Lcom/tacz/guns/util/RenderHelper;endBatch(Lnet/minecraft/client/renderer/MultiBufferSource;)V"),
      require = 1
   )
   private void taczt$profileFlush(MultiBufferSource source) {
      long started = GunRenderProfiler.begin();
      RenderHelper.endBatch(source);
      GunRenderProfiler.endModelFlush(started);
   }

   @Redirect(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
      at = @At(
         value = "INVOKE",
         target = "Lcom/tacz/guns/client/model/IFunctionalRenderer;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/item/ItemDisplayContext;IILnet/minecraft/client/renderer/MultiBufferSource;)V"
      ),
      require = 1
   )
   private void taczt$profileDelegates(
      IFunctionalRenderer renderer, PoseStack poseStack, VertexConsumer consumer, ItemDisplayContext context, int light, int overlay, MultiBufferSource buffers
   ) {
      long started = GunRenderProfiler.begin();
      renderer.render(poseStack, consumer, context, light, overlay, buffers);
      GunRenderProfiler.endModelDelegates(started);
      if (renderer instanceof AttachmentRender) {
         GunRenderProfiler.endFunctionalAttachment(started);
      } else if (renderer instanceof LeftHandRender || renderer instanceof RightHandRender) {
         GunRenderProfiler.endFunctionalHand(started);
      } else if (renderer instanceof TextShowRender) {
         GunRenderProfiler.endFunctionalText(started);
      } else if (!(renderer instanceof MuzzleFlashRender) && !(renderer instanceof ShellRender)) {
         GunRenderProfiler.endFunctionalOther(started, renderer.getClass().getName());
      } else {
         GunRenderProfiler.endFunctionalEffect(started);
      }
   }
}
