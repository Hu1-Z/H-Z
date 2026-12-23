package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;

public final class FaceLight extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
   private static final int FULL_BRIGHT = 15728880;
   private static final float CELL = 0.5F;
   private static final int COLS = 16;
   private static final int ROWS = 12;
   private static final float TOP = 2.0F;
   private static final float STRENGTH = 0.92F;
   private static final float EYE_ROW = 4.5F;
   private static final float EYE_SPREAD = 2.0F;
   private static final float RADIUS = 3.6F;

   public FaceLight(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
      super(parent);
   }

   public void render(
      PoseStack stack,
      MultiBufferSource buffers,
      int light,
      AbstractClientPlayer player,
      float limbSwing,
      float limbSwingAmount,
      float partialTick,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (!player.isInvisible() && !player.isSpectator() && VisionClient.isGlowing(player.getId())) {
         Minecraft minecraft = Minecraft.getInstance();
         if (player != minecraft.player || !minecraft.options.getCameraType().isFirstPerson()) {
            if (((PlayerModel)this.getParentModel()).head.visible) {
               ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
               if (!helmet.isEmpty() && GoggleMount.hasGoggles(helmet) && !Visor.isOpen(helmet)) {
                  GoggleDefinition goggles = GoggleMount.gogglesDefinition(helmet);
                  int rgb = GearRenderHook.glowColor(goggles == null ? null : goggles.tubeGlow(), goggles);
                  float r = (rgb >> 16 & 0xFF) / 255.0F;
                  float g = (rgb >> 8 & 0xFF) / 255.0F;
                  float b = (rgb & 0xFF) / 255.0F;
                  VertexConsumer buffer = buffers.getBuffer(BacklightType.of(player.getSkin().texture()));
                  stack.pushPose();
                  ((PlayerModel)this.getParentModel()).head.translateAndRotate(stack);
                  face(stack, buffer, 0, 1.0F, r, g, b);
                  if (player.isModelPartShown(PlayerModelPart.HAT) && ((PlayerModel)this.getParentModel()).hat.visible) {
                     face(stack, buffer, 32, 1.125F, r, g, b);
                  }

                  stack.popPose();
               }
            }
         }
      }
   }

   private static void face(PoseStack stack, VertexConsumer buffer, int u0, float scale, float r, float g, float b) {
      Pose last = stack.last();

      for (int row = 0; row < 12; row++) {
         for (int col = 0; col < 16; col++) {
            float x0 = col * 0.5F;
            float y0 = 2.0F + row * 0.5F;
            float x1 = x0 + 0.5F;
            float y1 = y0 + 0.5F;
            vertex(buffer, last, x0, y1, u0, scale, r, g, b);
            vertex(buffer, last, x1, y1, u0, scale, r, g, b);
            vertex(buffer, last, x1, y0, u0, scale, r, g, b);
            vertex(buffer, last, x0, y0, u0, scale, r, g, b);
         }
      }
   }

   private static void vertex(VertexConsumer buffer, Pose last, float px, float py, int u0, float scale, float r, float g, float b) {
      float k = light(px, py) * 0.92F;
      float x = (px - 4.0F) * scale / 16.0F;
      float y = ((py - 4.0F) * scale - 4.0F) / 16.0F;
      float z = -(4.0F * scale + 0.012F) / 16.0F;
      float u = (u0 + 8.0F + px) / 64.0F;
      float v = (8.0F + py) / 64.0F;
      buffer.addVertex(last.pose(), x, y, z)
         .setColor(r * k, g * k, b * k, 1.0F)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(last, 0.0F, 0.0F, -1.0F);
   }

   private static float light(float px, float py) {
      float spill = Math.min(1.0F, spot(px - 2.0F, py - 4.5F) + spot(px - 6.0F, py - 4.5F));
      float sides = clamp((4.0F - Math.abs(px - 4.0F)) / 0.7F);
      float chin = clamp((8.0F - py) / 0.8F);
      return spill * sides * chin;
   }

   private static float spot(float dx, float dy) {
      float d = (float)Math.sqrt(dx * dx + dy * dy * 1.3F) / 3.6F;
      if (d >= 1.0F) {
         return 0.0F;
      }

      float t = 1.0F - d;
      return t * t * (3.0F - 2.0F * t);
   }

   private static float clamp(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }
}
