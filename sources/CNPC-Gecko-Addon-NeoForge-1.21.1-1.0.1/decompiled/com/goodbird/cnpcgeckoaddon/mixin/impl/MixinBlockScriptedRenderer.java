package com.goodbird.cnpcgeckoaddon.mixin.impl;

import com.goodbird.cnpcgeckoaddon.tile.TileEntityCustomModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import noppes.npcs.blocks.tiles.TileScripted;
import noppes.npcs.client.renderer.blocks.BlockScriptedRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockScriptedRenderer.class)
public abstract class MixinBlockScriptedRenderer {
   @Shadow(remap = false)
   protected abstract boolean overrideModel();

   @Inject(
      method = "render(Lnoppes/npcs/blocks/tiles/TileScripted;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   public void customGeckoModelRendering(
      TileScripted tileScripted, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int light, int overlay, CallbackInfo ci
   ) {
      if (!this.overrideModel()) {
         if (tileScripted.renderTile instanceof TileEntityCustomModel) {
            matrixStack.pushPose();
            matrixStack.translate(0.5, 0.5, 0.5);
            matrixStack.mulPose(Axis.YP.rotationDegrees(tileScripted.rotationY));
            matrixStack.mulPose(Axis.XP.rotationDegrees(tileScripted.rotationX));
            matrixStack.mulPose(Axis.ZP.rotationDegrees(tileScripted.rotationZ));
            matrixStack.scale(tileScripted.scaleX, tileScripted.scaleY, tileScripted.scaleZ);
            matrixStack.translate(-0.5, -0.5 / tileScripted.scaleY, -0.5);
            Minecraft.getInstance()
               .getBlockEntityRenderDispatcher()
               .getRenderer(tileScripted.renderTile)
               .render(tileScripted.renderTile, partialTicks, matrixStack, buffer, light, overlay);
            matrixStack.popPose();
            ci.cancel();
         }
      }
   }
}
