package com.mrcrayfish.furniture.refurbished.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mrcrayfish.furniture.refurbished.block.DoorMatBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.DoorMatBlockEntity;
import com.mrcrayfish.furniture.refurbished.image.TextureCache;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

public class DoorMatBlockEntityRenderer implements BlockEntityRenderer<DoorMatBlockEntity> {
   public DoorMatBlockEntityRenderer(Context context) {
   }

   public void render(DoorMatBlockEntity doorMat, float partialTick, PoseStack poseStack, MultiBufferSource source, int light, int overlay) {
      BlockState state = doorMat.getBlockState();
      if (state.hasProperty(DoorMatBlock.DIRECTION)) {
         RenderType renderType = TextureCache.get().getRenderType(doorMat);
         if (renderType != null) {
            Direction direction = (Direction)state.getValue(DoorMatBlock.DIRECTION);
            poseStack.translate(0.5, 0.0, 0.5);
            poseStack.mulPose(Axis.YN.rotation((float) (Math.PI / 2) * direction.get2DDataValue()));
            poseStack.mulPose(Axis.YP.rotation((float) Math.PI));
            poseStack.translate(-0.5, 0.0, -0.5);
            VertexConsumer consumer = source.getBuffer(renderType);
            Matrix4f matrix = poseStack.last().pose();
            consumer.addVertex(matrix, 0.0625F, 0.063F, 0.1875F).setColor(255, 255, 255, 255).setUv(0.0F, 0.0F).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
            consumer.addVertex(matrix, 0.0625F, 0.063F, 0.8125F).setColor(255, 255, 255, 255).setUv(0.0F, 1.0F).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
            consumer.addVertex(matrix, 0.9375F, 0.063F, 0.8125F).setColor(255, 255, 255, 255).setUv(1.0F, 1.0F).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
            consumer.addVertex(matrix, 0.9375F, 0.063F, 0.1875F).setColor(255, 255, 255, 255).setUv(1.0F, 0.0F).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
         }
      }
   }

   public int getViewDistance() {
      return 24;
   }
}
