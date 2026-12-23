package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.client.model.item.CustomGunModel;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.tools.RenderDistanceHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.util.Color;
import software.bernie.geckolib.util.RenderUtil;

public class CustomGunRenderer<T extends GunGeoItem & GeoAnimatable> extends GeoItemRenderer<T> {
   public static final float SCALE_RECIPROCAL = 0.0625F;
   protected T animatable;
   protected boolean renderArms = false;
   protected MultiBufferSource currentBuffer;
   protected RenderType renderType;

   public CustomGunRenderer(GeoModel<T> model) {
      super(model);
   }

   public void preRender(
      PoseStack poseStack,
      T animatable,
      BakedGeoModel model,
      @Nullable MultiBufferSource bufferSource,
      @Nullable VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int colour
   ) {
      if (this.model instanceof CustomGunModel<T> gunModel) {
         gunModel.gunItemStack = this.currentItemStack;
      }

      super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
   }

   public void actuallyRender(
      PoseStack matrixStackIn,
      T animatable,
      BakedGeoModel model,
      RenderType type,
      MultiBufferSource renderTypeBuffer,
      VertexConsumer vertexBuilder,
      boolean isRenderer,
      float partialTicks,
      int packedLightIn,
      int packedOverlayIn,
      int color
   ) {
      this.currentBuffer = renderTypeBuffer;
      this.renderType = type;
      this.animatable = animatable;
      super.actuallyRender(
         matrixStackIn, animatable, model, type, renderTypeBuffer, vertexBuilder, isRenderer, partialTicks, packedLightIn, packedOverlayIn, color
      );
      if (this.renderArms) {
         this.renderArms = false;
      }
   }

   public RenderType getRenderType(T animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return texture == null ? RenderType.TRANSLUCENT : RenderType.entityTranslucent(texture);
   }

   public ResourceLocation getTextureLocation(T animatable) {
      GeoModel<T> geoModel = this.getGeoModel();
      return this.renderPerspective != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
            && DisplayConfig.ENABLE_GUN_LOD.get()
            && geoModel instanceof CustomGunModel<T> gunModel
            && !RenderDistanceHelper.isInGui()
         ? gunModel.getLODTextureResource(animatable)
         : geoModel.getTextureResource(animatable, null);
   }

   public void defaultRender(
      PoseStack poseStack,
      T animatable,
      MultiBufferSource bufferSource,
      @Nullable RenderType renderType,
      @Nullable VertexConsumer buffer,
      float yaw,
      float partialTick,
      int packedLight
   ) {
      poseStack.pushPose();
      Color renderColor = this.getRenderColor(animatable, partialTick, packedLight);
      int packedOverlay = this.getPackedOverlay(animatable, 0.0F, partialTick);
      GeoModel<T> geoModel = this.getGeoModel();
      ResourceLocation modelLocation;
      if (this.renderPerspective != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
         && (Boolean)DisplayConfig.ENABLE_GUN_LOD.get()
         && geoModel instanceof CustomGunModel<T> gunModel
         && !RenderDistanceHelper.isInGui()) {
         modelLocation = gunModel.getLODModelResource(animatable);
      } else {
         modelLocation = geoModel.getModelResource(animatable, null);
      }

      if (modelLocation == null) {
         poseStack.popPose();
      } else {
         BakedGeoModel model = geoModel.getBakedModel(modelLocation);
         if (renderType == null) {
            renderType = this.getRenderType(animatable, this.getTextureLocation(animatable), bufferSource, partialTick);
         }

         if (renderType == null) {
            poseStack.popPose();
         } else {
            if (buffer == null) {
               buffer = bufferSource.getBuffer(renderType);
            }

            this.preRender(poseStack, animatable, model, bufferSource, buffer, false, partialTick, packedLight, packedOverlay, renderColor.argbInt());
            if (this.firePreRenderEvent(poseStack, model, bufferSource, partialTick, packedLight)) {
               this.preApplyRenderLayers(poseStack, animatable, model, renderType, bufferSource, buffer, packedLight, packedLight, packedOverlay);
               this.actuallyRender(
                  poseStack, animatable, model, renderType, bufferSource, buffer, false, partialTick, packedLight, packedOverlay, renderColor.argbInt()
               );
               this.renderIlluminatedBones(
                  model, poseStack, bufferSource, animatable, renderType, buffer, partialTick, packedLight, packedOverlay, renderColor.argbInt()
               );
               this.postRender(poseStack, animatable, model, bufferSource, buffer, false, partialTick, packedLight, packedOverlay, renderColor.argbInt());
               this.firePostRenderEvent(poseStack, model, bufferSource, partialTick, packedLight);
            }

            poseStack.popPose();
            this.renderFinal(poseStack, animatable, model, bufferSource, buffer, partialTick, packedLight, packedOverlay, renderColor.argbInt());
         }
      }
   }

   public void renderIlluminatedBones(
      BakedGeoModel model,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      T animatable,
      RenderType renderType,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int color
   ) {
      poseStack.pushPose();
      this.preRender(poseStack, animatable, model, bufferSource, buffer, true, partialTick, packedLight, packedOverlay, color);
      this.modelRenderTranslations = new Matrix4f(poseStack.last().pose());
      this.updateAnimatedTextureFrame(animatable);

      for (GeoBone bone : model.topLevelBones()) {
         this.illuminatedRender(poseStack, animatable, bone, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay, color);
      }

      this.postRender(poseStack, animatable, model, bufferSource, buffer, true, partialTick, packedLight, packedOverlay, color);
      poseStack.popPose();
   }

   public void illuminatedRender(
      PoseStack poseStack,
      T animatable,
      GeoBone bone,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int color
   ) {
      if (bone.isTrackingMatrices()) {
         Matrix4f poseState = new Matrix4f(poseStack.last().pose());
         bone.setModelSpaceMatrix(RenderUtil.invertAndMultiplyMatrices(poseState, this.modelRenderTranslations));
         bone.setLocalSpaceMatrix(RenderUtil.invertAndMultiplyMatrices(poseState, this.itemRenderTranslations));
      }

      poseStack.pushPose();
      RenderUtil.prepMatrixForBone(poseStack, bone);
      if (bone.getName().endsWith("_illuminated")) {
         this.renderCubesOfBone(
            poseStack,
            bone,
            bufferSource.getBuffer(ModRenderTypes.ILLUMINATED.apply(this.getTextureLocation(animatable))),
            packedLight,
            OverlayTexture.NO_OVERLAY,
            color
         );
      }

      this.illuminatedRenderChildBones(poseStack, animatable, bone, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay, color);
      poseStack.popPose();
   }

   public void illuminatedRenderChildBones(
      PoseStack poseStack,
      T animatable,
      GeoBone bone,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int color
   ) {
      if (!bone.isHidingChildren()) {
         for (GeoBone childBone : bone.getChildBones()) {
            this.illuminatedRender(poseStack, animatable, childBone, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay, color);
         }
      }
   }
}
