package com.macatmovie.livingwind.client.windmill;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.block.WindmillBlock;
import com.macatmovie.livingwind.block.entity.WindmillBlockEntity;
import com.macatmovie.livingwind.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public final class WindmillRenderer implements BlockEntityRenderer<WindmillBlockEntity> {
   private static final ResourceLocation TAIL = LivingWind.id("textures/block/windmill_tail.png");
   private static final ResourceLocation WHEEL = LivingWind.id("textures/block/windmill_wheel.png");
   private static final ResourceLocation[] GLOW_STAGES = new ResourceLocation[]{
      null,
      LivingWind.id("textures/block/windmill_redstone_glow_1.png"),
      LivingWind.id("textures/block/windmill_redstone_glow_2.png"),
      LivingWind.id("textures/block/windmill_redstone_glow_3.png"),
      LivingWind.id("textures/block/windmill_redstone_glow_4.png")
   };
   private static final ResourceLocation WOOD = ResourceLocation.parse("minecraft:textures/block/oak_planks.png");

   public WindmillRenderer(Context ignored) {
   }

   public void render(WindmillBlockEntity mill, float partialTick, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
      if (mill.getLevel() != null) {
         if (mill.getBlockState().getBlock() == ModBlocks.REDSTONE_WINDMILL.get()) {
            renderRedstoneGlow(mill, stack, buffers, overlay);
         }

         WindmillMotion.update(mill, (double)mill.getLevel().getGameTime() + partialTick);
         renderHead(stack, buffers, light, overlay, mill.getYaw(), mill.getRotorAngle());
      }
   }

   public static void renderHead(PoseStack stack, MultiBufferSource buffers, int light, int overlay, float yaw, float rotorAngle) {
      stack.pushPose();
      stack.translate(0.5, 0.0, 0.5);
      stack.mulPose(Axis.YP.rotationDegrees(yaw));
      stack.translate(-0.5, 0.0, -0.5);
      draw(stack, buffers.getBuffer(RenderType.entityCutout(TAIL)), WindmillMesh.HEAD, light, overlay);
      stack.pushPose();
      stack.translate(0.25F, 1.21875F, 0.5F);
      stack.mulPose(Axis.XP.rotationDegrees(rotorAngle));
      stack.translate(-0.25F, -1.21875F, -0.5F);
      draw(stack, buffers.getBuffer(RenderType.entityCutout(TAIL)), WindmillMesh.ROTOR_HUB, light, overlay);
      draw(stack, buffers.getBuffer(RenderType.entityCutout(WHEEL)), WindmillMesh.ROTOR_WHEEL, light, overlay);
      draw(stack, buffers.getBuffer(RenderType.entityCutout(WOOD)), WindmillMesh.ROTOR_BLADES, light, overlay);
      stack.popPose();
      stack.popPose();
   }

   private static void renderRedstoneGlow(WindmillBlockEntity mill, PoseStack stack, MultiBufferSource buffers, int overlay) {
      int stage = (Integer)mill.getBlockState().getValue(WindmillBlock.STAGE);
      if (stage != 0) {
         VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutout(GLOW_STAGES[stage]));
         Matrix4f pose = stack.last().pose();
         float y = 0.12625F;
         put(consumer, pose, 0.0F, y, 1.0F, 0.0F, 1.0F, 15728880, overlay, 0.0F, 1.0F, 0.0F);
         put(consumer, pose, 1.0F, y, 1.0F, 1.0F, 1.0F, 15728880, overlay, 0.0F, 1.0F, 0.0F);
         put(consumer, pose, 1.0F, y, 0.0F, 1.0F, 0.0F, 15728880, overlay, 0.0F, 1.0F, 0.0F);
         put(consumer, pose, 0.0F, y, 0.0F, 0.0F, 0.0F, 15728880, overlay, 0.0F, 1.0F, 0.0F);
      }
   }

   public boolean shouldRenderOffScreen(WindmillBlockEntity ignored) {
      return true;
   }

   private static void draw(PoseStack stack, VertexConsumer consumer, float[][] quads, int light, int overlay) {
      Matrix4f pose = stack.last().pose();

      for (float[] quad : quads) {
         for (int i = 0; i < 32; i += 8) {
            put(
               consumer,
               pose,
               quad[i] / 16.0F,
               quad[i + 1] / 16.0F,
               quad[i + 2] / 16.0F,
               quad[i + 3],
               quad[i + 4],
               light,
               overlay,
               quad[i + 5],
               quad[i + 6],
               quad[i + 7]
            );
         }
      }
   }

   private static void put(
      VertexConsumer consumer, Matrix4f pose, float x, float y, float z, float u, float v, int light, int overlay, float nx, float ny, float nz
   ) {
      consumer.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
   }
}
