package com.mrcrayfish.furniture.refurbished.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mrcrayfish.furniture.refurbished.block.CuttingBoardBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.TelevisionBlockEntity;
import com.mrcrayfish.furniture.refurbished.client.CustomSheets;
import com.mrcrayfish.furniture.refurbished.platform.ClientServices;
import com.mrcrayfish.furniture.refurbished.platform.Services;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

public class TelevisionBlockEntityRenderer implements BlockEntityRenderer<TelevisionBlockEntity> {
   public TelevisionBlockEntityRenderer(Context context) {
   }

   public void render(TelevisionBlockEntity television, float partialTick, PoseStack poseStack, MultiBufferSource source, int light, int overlay) {
      if (television.isNodePowered()) {
         poseStack.pushPose();
         Direction direction = (Direction)television.getBlockState().getValue(CuttingBoardBlock.DIRECTION);
         poseStack.translate(0.5, 0.0, 0.5);
         poseStack.mulPose(Axis.YN.rotation((float) (Math.PI / 2) * direction.get2DDataValue()));
         poseStack.translate(-0.5, 0.0, -0.345);
         Material channelMaterial = CustomSheets.getTelevisionChannelMaterial(television.getCurrentChannel().id());
         Matrix4f matrix = poseStack.last().pose();
         VertexConsumer consumer = channelMaterial.buffer(source, ClientServices.PLATFORM::getTelevisionScreenRenderType);
         float offset = 0.003125F;
         TextureAtlasSprite sprite = channelMaterial.sprite();
         boolean runningFabric = Services.PLATFORM.getPlatform().isFabric();
         float minU = runningFabric ? sprite.getU0() : 0.0F;
         float maxU = runningFabric ? sprite.getU1() : 1.0F;
         float minV = runningFabric ? sprite.getV0() : 0.0F;
         float maxV = runningFabric ? sprite.getV1() : 1.0F;
         consumer.addVertex(matrix, 0.75F + offset, 0.625F + offset, 0.0F)
            .setColor(255, 255, 255, 255)
            .setUv(minU, minV)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F);
         consumer.addVertex(matrix, 0.75F + offset, 0.1875F - offset, 0.0F)
            .setColor(255, 255, 255, 255)
            .setUv(minU, maxV)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F);
         consumer.addVertex(matrix, 0.25F - offset, 0.1875F - offset, 0.0F)
            .setColor(255, 255, 255, 255)
            .setUv(maxU, maxV)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F);
         consumer.addVertex(matrix, 0.25F - offset, 0.625F + offset, 0.0F)
            .setColor(255, 255, 255, 255)
            .setUv(maxU, minV)
            .setLight(15728880)
            .setNormal(0.0F, 1.0F, 0.0F);
         poseStack.popPose();
      }

      ElectricBlockEntityRenderer.drawNodeAndConnections(television);
   }
}
