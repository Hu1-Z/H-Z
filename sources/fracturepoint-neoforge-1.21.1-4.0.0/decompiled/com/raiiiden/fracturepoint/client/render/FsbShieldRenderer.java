package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.raiiiden.fracturepoint.item.FsbShieldItem;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.client.geo.GeoMeshRenderer;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.geo.GeoModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class FsbShieldRenderer extends BlockEntityWithoutLevelRenderer {
   private static final float MIDDLE = 19.5F;
   private static final float SCALE = 0.72F;
   private static final DentedBuffer DENTED = new DentedBuffer();
   private static final Matrix4f BODY_POSE = new Matrix4f();
   private static final Matrix3f BODY_NORMAL = new Matrix3f();

   public FsbShieldRenderer() {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
   }

   public void renderByItem(
      @NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int light, int overlay
   ) {
      if (!inHand(context) || !carried(stack)) {
         poseStack.pushPose();
         poseStack.translate(0.0F, 0.0F, 0.125F);
         poseStack.scale(0.72F, 0.72F, 0.72F);
         poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
         poseStack.translate(0.0F, -1.21875F, 0.0F);
         draw(stack, poseStack, buffers, light, overlay);
         poseStack.popPose();
      }
   }

   private static boolean inHand(ItemDisplayContext context) {
      return context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
   }

   private static boolean carried(ItemStack stack) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level == null) {
         return false;
      }

      for (Player player : level.players()) {
         if (player.getOffhandItem() == stack) {
            return true;
         }
      }

      return false;
   }

   public static void draw(ItemStack stack, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
      GeoModel geo = GeoAssets.model(FsbShieldItem.MODEL);
      if (geo != null) {
         HoleMarks.Marks marks = HoleMarks.held(FsbShieldItem.MODEL, FsbShieldItem.TEXTURE, stack);
         ResourceLocation texture = marks != null && marks.painted() != null ? marks.painted() : FsbShieldItem.TEXTURE;
         VertexConsumer buffer = buffers.getBuffer(RenderType.itemEntityTranslucentCull(texture));
         boolean denting = marks != null && marks.dented();
         VertexConsumer into = denting ? DENTED.wrap(buffer, marks.dents()) : buffer;
         GeoMeshRenderer.render(geo, (BonePose)null, poseStack, into, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F, (model, index, pose) -> {
            if (denting) {
               DENTED.bone(model, index, pose);
            }

            if (index == 0) {
               BODY_POSE.set(pose.last().pose());
               BODY_NORMAL.set(pose.last().normal());
            }

            return model.bone(index).neverRender ? 1 : 0;
         });
         if (marks != null) {
            HoleMarks.drawHeld(marks, BODY_POSE, BODY_NORMAL, buffers, light);
         }

         if (FsbShieldItem.lightOn(stack)) {
            GeoMeshRenderer.render(
               geo,
               (BonePose)null,
               poseStack,
               buffers.getBuffer(RenderType.eyes(FsbShieldItem.GLOW)),
               15728880,
               OverlayTexture.NO_OVERLAY,
               1.0F,
               1.0F,
               1.0F,
               1.0F,
               (model, index, pose) -> model.bone(index).neverRender ? 1 : 0
            );
         }
      }
   }
}
