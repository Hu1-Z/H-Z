package com.concorddeco.client.binoculars;

import com.concorddeco.item.BinocularsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class BinocularsLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
   public BinocularsLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
      super(parent);
   }

   public void render(
      PoseStack poseStack,
      MultiBufferSource buffer,
      int packedLight,
      AbstractClientPlayer player,
      float limbSwing,
      float limbSwingAmount,
      float partialTick,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (BinocularsItem.isLookingThrough(player)) {
         ItemStack stack = player.getUseItem();
         ItemRenderer renderer = Minecraft.getInstance().getItemRenderer();
         poseStack.pushPose();
         ((PlayerModel)this.getParentModel()).getHead().translateAndRotate(poseStack);
         CustomHeadLayer.translateToHead(poseStack, false);
         renderer.render(
            stack, ItemDisplayContext.HEAD, false, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, renderer.getItemModelShaper().getItemModel(stack)
         );
         poseStack.popPose();
      }
   }
}
