package com.tacz.guns.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;

public interface IFunctionalRenderer {
   @Deprecated
   void render(PoseStack var1, VertexConsumer var2, ItemDisplayContext var3, int var4, int var5);

   default void render(
      PoseStack poseStack, VertexConsumer vertexBuffer, ItemDisplayContext transformType, int light, int overlay, MultiBufferSource bufferSource
   ) {
      this.render(poseStack, vertexBuffer, transformType, light, overlay);
   }
}
