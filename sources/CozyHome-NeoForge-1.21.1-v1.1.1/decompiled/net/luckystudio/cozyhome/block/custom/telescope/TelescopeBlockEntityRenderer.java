package net.luckystudio.cozyhome.block.custom.telescope;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.client.ModEntityModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class TelescopeBlockEntityRenderer implements BlockEntityRenderer<TelescopeBlockEntity> {
   private final TelescopeModel model;

   public TelescopeBlockEntityRenderer(Context ctx) {
      this.model = new TelescopeModel(ctx.bakeLayer(ModEntityModelLayers.TELESCOPE));
   }

   public void render(TelescopeBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      matrices.pushPose();
      matrices.translate(0.5, 2.5, 0.5);
      matrices.mulPose(Axis.XP.rotationDegrees(180.0F));
      matrices.mulPose(Axis.YP.rotationDegrees(this.getRotationAngle(entity)));
      VertexConsumer vertexConsumer = vertexConsumers.getBuffer(
         RenderType.entityCutout(ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/entity/telescope_head.png"))
      );
      this.model.setRotations(entity.getYaw(), entity.getPitch());
      this.model.renderToBuffer(matrices, vertexConsumer, light, overlay);
      matrices.popPose();
   }

   private float getRotationAngle(TelescopeBlockEntity entity) {
      Direction facing = (Direction)entity.getBlockState().getValue(TelescopeBlock.FACING);

      return switch (facing) {
         case NORTH -> 0.0F;
         case SOUTH -> 180.0F;
         case WEST -> -90.0F;
         case EAST -> 90.0F;
         default -> 0.0F;
      };
   }
}
