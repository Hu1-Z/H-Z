package com.raiiiden.packengine.client.hands;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.PlayerModelPart;

public final class PlayerArms {
   private static final float SLEEVE = 0.25F;
   private static ModelPart wide;
   private static ModelPart slim;

   private PlayerArms() {
   }

   public static void draw(PoseStack pose, MultiBufferSource buffers, AbstractClientPlayer player, boolean left, int light) {
      draw(pose, buffers, player, left, 1.0F, light);
   }

   public static void draw(PoseStack pose, MultiBufferSource buffers, AbstractClientPlayer player, boolean left, float stretch, int light) {
      if (!player.isInvisible()) {
         ModelPart root = root(slim(player));
         ResourceLocation skin = texture(player);
         String side = left ? "left" : "right";
         pose.pushPose();
         if (stretch != 1.0F) {
            pose.scale(stretch, 1.0F, 1.0F);
         }

         root.getChild(side + "_arm").render(pose, buffers.getBuffer(RenderType.entitySolid(skin)), light, OverlayTexture.NO_OVERLAY);
         if (player.isModelPartShown(left ? PlayerModelPart.LEFT_SLEEVE : PlayerModelPart.RIGHT_SLEEVE)) {
            root.getChild(side + "_sleeve").render(pose, buffers.getBuffer(RenderType.entityTranslucent(skin)), light, OverlayTexture.NO_OVERLAY);
         }

         pose.popPose();
      }
   }

   public static ResourceLocation texture(AbstractClientPlayer player) {
      return player.getSkin().texture();
   }

   public static boolean slim(AbstractClientPlayer player) {
      return player.getSkin().model() == Model.SLIM;
   }

   private static ModelPart root(boolean slimArms) {
      if (slimArms) {
         if (slim == null) {
            slim = bake(true);
         }

         return slim;
      } else {
         if (wide == null) {
            wide = bake(false);
         }

         return wide;
      }
   }

   private static ModelPart bake(boolean slimArms) {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      float width = slimArms ? 3.0F : 4.0F;
      arm(root, "right", 40, 16, 40, 32, slimArms ? -2.0F : -3.0F, width, false);
      arm(root, "left", 32, 48, 48, 48, -1.0F, width, true);
      return LayerDefinition.create(mesh, 64, 64).bakeRoot();
   }

   private static void arm(PartDefinition root, String side, int armU, int armV, int sleeveU, int sleeveV, float x, float width, boolean left) {
      float center = left ? -1.0F + width / 2.0F : 1.0F - width / 2.0F;
      PartPose pose = PartPose.offsetAndRotation(-center, 10.0F, 0.0F, (float) Math.PI, 0.0F, 0.0F);
      root.addOrReplaceChild(side + "_arm", CubeListBuilder.create().texOffs(armU, armV).addBox(x, -2.0F, -2.0F, width, 12.0F, 4.0F), pose);
      root.addOrReplaceChild(
         side + "_sleeve", CubeListBuilder.create().texOffs(sleeveU, sleeveV).addBox(x, -2.0F, -2.0F, width, 12.0F, 4.0F, new CubeDeformation(0.25F)), pose
      );
   }
}
