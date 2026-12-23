package com.macatmovie.livingwind.client.vane;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.block.RedstoneWindVaneBlock;
import com.macatmovie.livingwind.block.entity.WindVaneBlockEntity;
import com.macatmovie.livingwind.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.joml.Matrix4f;

public final class WindVaneRenderer implements BlockEntityRenderer<WindVaneBlockEntity> {
   private static final ResourceLocation BIRD_TEXTURE = LivingWind.id("textures/block/bird_wind_vane_arrow.png");
   private static final ResourceLocation[] REDSTONE_INDICATORS = new ResourceLocation[]{
      LivingWind.id("textures/block/redstone_vane_indicator_s.png"),
      LivingWind.id("textures/block/redstone_vane_indicator_sw.png"),
      LivingWind.id("textures/block/redstone_vane_indicator_w.png"),
      LivingWind.id("textures/block/redstone_vane_indicator_nw.png"),
      LivingWind.id("textures/block/redstone_vane_indicator_n.png"),
      LivingWind.id("textures/block/redstone_vane_indicator_ne.png"),
      LivingWind.id("textures/block/redstone_vane_indicator_e.png"),
      LivingWind.id("textures/block/redstone_vane_indicator_se.png")
   };
   private static final float EPS = 5.0E-4F;

   public WindVaneRenderer(Context context) {
   }

   public void render(WindVaneBlockEntity vane, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
      if (vane.getLevel() != null) {
         Block block = vane.getBlockState().getBlock();
         boolean redstone = block == ModBlocks.REDSTONE_WIND_VANE.get();
         if (redstone) {
            renderRedstoneIndicator(vane, poseStack, buffers, overlay);
         }

         double tick = (double)vane.getLevel().getGameTime() + partialTick;
         float degrees = WindVaneMotion.angle(vane, tick);
         poseStack.pushPose();
         poseStack.translate(0.5, 0.0, 0.5);
         poseStack.mulPose(Axis.YP.rotationDegrees(-degrees));
         renderBird(poseStack, buffers, light, overlay);
         poseStack.popPose();
      }
   }

   private static void renderRedstoneIndicator(WindVaneBlockEntity vane, PoseStack poseStack, MultiBufferSource buffers, int overlay) {
      int idx = (Integer)vane.getBlockState().getValue(RedstoneWindVaneBlock.DIRECTION);
      VertexConsumer c = buffers.getBuffer(RenderType.entityCutout(REDSTONE_INDICATORS[idx]));
      poseStack.pushPose();
      Matrix4f matrix = poseStack.last().pose();
      float y = 0.12625F;
      vertex(c, matrix, 0.0F, y, 1.0F, 0.0F, 1.0F, 15728880, overlay, 0.0F, 1.0F, 0.0F);
      vertex(c, matrix, 1.0F, y, 1.0F, 1.0F, 1.0F, 15728880, overlay, 0.0F, 1.0F, 0.0F);
      vertex(c, matrix, 1.0F, y, 0.0F, 1.0F, 0.0F, 15728880, overlay, 0.0F, 1.0F, 0.0F);
      vertex(c, matrix, 0.0F, y, 0.0F, 0.0F, 0.0F, 15728880, overlay, 0.0F, 1.0F, 0.0F);
      poseStack.popPose();
   }

   private static void renderBird(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
      VertexConsumer c = buffers.getBuffer(RenderType.entityCutout(BIRD_TEXTURE));
      Matrix4f m = poseStack.last().pose();
      float z0 = -0.6875F;
      float z1 = 0.6875F;
      float y0 = 0.8125F;
      float y1 = 1.75F;
      float u0 = 0.0F;
      float u1 = 0.6875F;
      float v0 = 0.0625F;
      float v1 = 1.0F;
      vertex(c, m, 5.0E-4F, y0, z0, u0, v1, light, overlay, 1.0F, 0.0F, 0.0F);
      vertex(c, m, 5.0E-4F, y1, z0, u0, v0, light, overlay, 1.0F, 0.0F, 0.0F);
      vertex(c, m, 5.0E-4F, y1, z1, u1, v0, light, overlay, 1.0F, 0.0F, 0.0F);
      vertex(c, m, 5.0E-4F, y0, z1, u1, v1, light, overlay, 1.0F, 0.0F, 0.0F);
      vertex(c, m, -5.0E-4F, y0, z1, u1, v1, light, overlay, -1.0F, 0.0F, 0.0F);
      vertex(c, m, -5.0E-4F, y1, z1, u1, v0, light, overlay, -1.0F, 0.0F, 0.0F);
      vertex(c, m, -5.0E-4F, y1, z0, u0, v0, light, overlay, -1.0F, 0.0F, 0.0F);
      vertex(c, m, -5.0E-4F, y0, z0, u0, v1, light, overlay, -1.0F, 0.0F, 0.0F);
   }

   private static void vertex(
      VertexConsumer consumer, Matrix4f pose, float x, float y, float z, float u, float v, int light, int overlay, float nx, float ny, float nz
   ) {
      consumer.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
   }
}
