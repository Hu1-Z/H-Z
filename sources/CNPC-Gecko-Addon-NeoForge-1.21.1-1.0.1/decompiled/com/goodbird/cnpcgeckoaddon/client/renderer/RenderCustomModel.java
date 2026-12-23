package com.goodbird.cnpcgeckoaddon.client.renderer;

import com.goodbird.cnpcgeckoaddon.client.model.ModelCustom;
import com.goodbird.cnpcgeckoaddon.entity.EntityCustomModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.RenderUtil;

public class RenderCustomModel extends GeoEntityRenderer<EntityCustomModel> {
   public RenderCustomModel(Context renderManager) {
      super(renderManager, new ModelCustom());
   }

   public RenderType getRenderType(EntityCustomModel animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }

   protected void applyRotations(
      EntityCustomModel entityLiving, PoseStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks, float nativeScale
   ) {
      Pose pose = entityLiving.getPose();
      if (pose != Pose.SLEEPING) {
         matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F - rotationYaw));
      }

      if (this.isShaking((EntityCustomModel)this.animatable)) {
         rotationYaw += (float)(Math.cos(((EntityCustomModel)this.animatable).tickCount * 3.25) * Math.PI * 0.4);
      }

      if (entityLiving.deathTime > 0) {
         float f = (entityLiving.deathTime + partialTicks - 1.0F) / 20.0F * 1.6F;
         f = Mth.sqrt(f);
         if (f > 1.0F) {
            f = 1.0F;
         }

         matrixStackIn.mulPose(Axis.ZP.rotationDegrees(f * this.getDeathMaxRotation(entityLiving)));
      } else if (entityLiving.isAutoSpinAttack()) {
         matrixStackIn.mulPose(Axis.XP.rotationDegrees(-90.0F - entityLiving.getXRot()));
         matrixStackIn.mulPose(Axis.YP.rotationDegrees((entityLiving.tickCount + partialTicks) * -75.0F));
      } else if (pose == Pose.SLEEPING) {
         Direction direction = entityLiving.getBedOrientation();
         float f1 = direction != null ? RenderUtil.getDirectionAngle(direction) : rotationYaw;
         matrixStackIn.mulPose(Axis.YP.rotationDegrees(f1));
         matrixStackIn.mulPose(Axis.ZP.rotationDegrees(this.getDeathMaxRotation(entityLiving)));
         matrixStackIn.mulPose(Axis.YP.rotationDegrees(270.0F));
      } else if (entityLiving.hasCustomName()) {
         String s = ChatFormatting.stripFormatting(entityLiving.getName().getString());
         if ("Dinnerbone".equals(s) || "Grumm".equals(s)) {
            matrixStackIn.translate(0.0, entityLiving.getBbHeight() + 0.1F, 0.0);
            matrixStackIn.mulPose(Axis.ZP.rotationDegrees(180.0F));
         }
      }
   }

   public void defaultRender(
      PoseStack poseStack,
      EntityCustomModel animatable,
      MultiBufferSource bufferSource,
      @Nullable RenderType renderType,
      @Nullable VertexConsumer buffer,
      float yaw,
      float partialTick,
      int packedLight
   ) {
      this.withScale(animatable.size / 5.0F);
      BakedGeoModel bakedModel = this.getGeoModel().getBakedModel(this.getGeoModel().getModelResource(animatable));
      if (bakedModel.getBone("held_item").isPresent()) {
         GeoBone bone = (GeoBone)bakedModel.getBone("held_item").get();
         bone.setHidden(true);
         if (!animatable.getMainHandItem().isEmpty()) {
            this.renderItem(bone, animatable, animatable.getMainHandItem(), poseStack, bufferSource, packedLight);
         }
      }

      if (bakedModel.getBone("left_held_item").isPresent()) {
         GeoBone bone = (GeoBone)bakedModel.getBone("left_held_item").get();
         bone.setHidden(true);
         if (animatable.leftHeldItem != null && !animatable.leftHeldItem.isEmpty()) {
            this.renderItem(bone, animatable, animatable.leftHeldItem, poseStack, bufferSource, packedLight);
         }
      }

      super.defaultRender(poseStack, animatable, bufferSource, renderType, buffer, yaw, partialTick, packedLight);
   }

   public GeoBone[] getPathFromRoot(GeoBone bone) {
      ArrayList<GeoBone> bones = new ArrayList<>();

      while (bone != null) {
         bones.add(0, bone);
         bone = bone.getParent();
      }

      return bones.toArray(new GeoBone[0]);
   }

   public void renderItem(GeoBone locator, EntityCustomModel entity, ItemStack stack, PoseStack poseStack, MultiBufferSource buf, int light) {
      poseStack.pushPose();
      float scale = 0.7F;
      poseStack.scale(scale, scale, scale);
      poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.yBodyRot));
      GeoBone[] bonePath = this.getPathFromRoot(locator);

      for (GeoBone b : bonePath) {
         poseStack.translate(b.getPosX() / (16.0F * scale), b.getPosY() / (16.0F * scale), b.getPosZ() / (16.0F * scale));
         poseStack.translate(b.getPivotX() / (16.0F * scale), b.getPivotY() / (16.0F * scale), b.getPivotZ() / (16.0F * scale));
         poseStack.mulPose(Axis.ZP.rotationDegrees((float)(b.getRotZ() / Math.PI * 180.0)));
         poseStack.mulPose(Axis.YP.rotationDegrees((float)(b.getRotY() / Math.PI * 180.0)));
         poseStack.mulPose(Axis.XP.rotationDegrees((float)(b.getRotX() / Math.PI * 180.0)));
         poseStack.scale(b.getScaleX(), b.getScaleY(), b.getScaleZ());
         poseStack.translate(-b.getPivotX() / (16.0F * scale), -b.getPivotY() / (16.0F * scale), -b.getPivotZ() / (16.0F * scale));
      }

      poseStack.translate(0.0, 0.0, -0.4);
      poseStack.translate(locator.getPivotX() / 10.0F * 5.0F / 6.0F, locator.getPivotY() / 10.0F * 12.0F / 14.0F, 0.0F);
      poseStack.mulPose(Axis.XP.rotationDegrees(215.0F));
      poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
      Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, poseStack, buf, null, 0);
      poseStack.popPose();
   }
}
