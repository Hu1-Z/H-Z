package com.tacz.guns.client.model.functional;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.client.resource.pojo.display.LaserConfig;
import com.tacz.guns.compat.ar.ARCompat;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.util.LaserColorUtil;
import com.tacz.guns.util.RenderHelper;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderStateShard.TransparencyStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class BeamRenderer {
   public static final ResourceLocation LASER_BEAM_TEXTURE = ResourceLocation.fromNamespaceAndPath("tacz", "textures/entity/beam.png");
   private static final LaserConfig DEFAULT_LASER_CONFIG = new LaserConfig();

   public static void renderLaserBeam(
      ItemStack stack, PoseStack poseStack, ItemDisplayContext transformType, @Nonnull List<BedrockPart> path, MultiBufferSource bufferSource
   ) {
      if (stack != null && (transformType.firstPerson() || transformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)) {
         if (!ARCompat.shouldAccelerate() || !renderLaserBeamAccelerated(stack, poseStack, transformType, path, bufferSource)) {
            renderLaserBeamUnaccelerated(stack, poseStack, transformType, path, bufferSource);
         }
      }
   }

   public static void renderLaserBeamUnaccelerated(
      ItemStack stack, PoseStack poseStack, ItemDisplayContext transformType, @Nonnull List<BedrockPart> path, MultiBufferSource bufferSource
   ) {
      if (stack != null && (transformType.firstPerson() || transformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)) {
         poseStack.pushPose();

         for (int i = 0; i < path.size(); i++) {
            path.get(i).translateAndRotateAndScale(poseStack);
         }

         renderLaserBeamUnaccelerated(stack, poseStack, transformType, bufferSource);
         poseStack.popPose();
      }
   }

   public static void renderLaserBeamUnaccelerated(ItemStack stack, PoseStack poseStack, ItemDisplayContext transformType, MultiBufferSource bufferSource) {
      if (stack != null && (transformType.firstPerson() || transformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)) {
         VertexConsumer builder = bufferSource.getBuffer(BeamRenderer.LaserBeamRenderState.getLaserBeam());
         LaserConfig laserConfig = getLaserConfig(stack);
         int color = LaserColorUtil.getLaserColor(stack, laserConfig);
         int r = color >> 16 & 0xFF;
         int g = color >> 8 & 0xFF;
         int b = color & 0xFF;
         stringVertex(
            transformType.firstPerson() ? -laserConfig.getLength() : -laserConfig.getLengthThird(),
            transformType.firstPerson() ? laserConfig.getWidth() : laserConfig.getWidthThird(),
            builder,
            poseStack.last(),
            r,
            g,
            b,
            (Boolean)RenderConfig.ENABLE_LASER_FADE_OUT.get()
         );
      }
   }

   public static boolean renderLaserBeamAccelerated(ItemStack stack, PoseStack poseStack, ItemDisplayContext transformType, @Nonnull List<BedrockPart> path) {
      return renderLaserBeamAccelerated(stack, poseStack, transformType, path, RenderHelper.getBufferSource(transformType));
   }

   public static boolean renderLaserBeamAccelerated(
      ItemStack stack, PoseStack poseStack, ItemDisplayContext transformType, @Nonnull List<BedrockPart> path, MultiBufferSource bufferSource
   ) {
      VertexConsumer builder = bufferSource.getBuffer(BeamRenderer.LaserBeamRenderState.getLaserBeamEntity());
      if (!ARCompat.isAccelerated(builder)) {
         return false;
      }

      poseStack.pushPose();

      for (int i = 0; i < path.size(); i++) {
         path.get(i).translateAndRotateAndScale(poseStack);
      }

      LaserConfig laserConfig = getLaserConfig(stack);
      ARCompat.renderLaser(
         builder,
         transformType.firstPerson() ? -laserConfig.getLength() : -laserConfig.getLengthThird(),
         transformType.firstPerson() ? laserConfig.getWidth() : laserConfig.getWidthThird(),
         (Boolean)RenderConfig.ENABLE_LASER_FADE_OUT.get(),
         poseStack,
         0xFF000000 | LaserColorUtil.getLaserColor(stack, laserConfig) & 16777215
      );
      poseStack.popPose();
      return true;
   }

   private static LaserConfig getLaserConfig(ItemStack stack) {
      if (stack == null) {
         return DEFAULT_LASER_CONFIG;
      } else if (stack.getItem() instanceof IAttachment iAttachment) {
         return TimelessAPI.getClientAttachmentIndex(iAttachment.getAttachmentId(stack))
            .map(ClientAttachmentIndex::getLaserConfig)
            .orElse(DEFAULT_LASER_CONFIG);
      } else {
         return stack.getItem() instanceof IGun
            ? TimelessAPI.getGunDisplay(stack).map(GunDisplayInstance::getLaserConfig).orElse(DEFAULT_LASER_CONFIG)
            : DEFAULT_LASER_CONFIG;
      }
   }

   private static void stringVertex(float z, float width, VertexConsumer pConsumer, Pose pPose, int r, int g, int b, boolean fadeOut) {
      float halfWidth = width / 2.0F;
      int endAlpha = fadeOut ? 0 : 255;
      int light = LightTexture.pack(15, 15);
      pConsumer.addVertex(pPose.pose(), -halfWidth, -halfWidth, 0.0F).setColor(r, g, b, 255).setUv(0.0F, 0.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), -halfWidth, halfWidth, 0.0F).setColor(r, g, b, 255).setUv(0.0F, 1.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), -halfWidth, halfWidth, z).setColor(r, g, b, endAlpha).setUv(1.0F, 1.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), -halfWidth, -halfWidth, z).setColor(r, g, b, endAlpha).setUv(1.0F, 0.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), -halfWidth, halfWidth, 0.0F).setColor(r, g, b, 255).setUv(0.0F, 0.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), halfWidth, halfWidth, 0.0F).setColor(r, g, b, 255).setUv(0.0F, 1.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), halfWidth, halfWidth, z).setColor(r, g, b, endAlpha).setUv(1.0F, 1.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), -halfWidth, halfWidth, z).setColor(r, g, b, endAlpha).setUv(1.0F, 0.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), halfWidth, halfWidth, 0.0F).setColor(r, g, b, 255).setUv(0.0F, 0.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), halfWidth, -halfWidth, 0.0F).setColor(r, g, b, 255).setUv(0.0F, 1.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), halfWidth, -halfWidth, z).setColor(r, g, b, endAlpha).setUv(1.0F, 1.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), halfWidth, halfWidth, z).setColor(r, g, b, endAlpha).setUv(1.0F, 0.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), halfWidth, -halfWidth, 0.0F).setColor(r, g, b, 255).setUv(0.0F, 1.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), -halfWidth, -halfWidth, 0.0F).setColor(r, g, b, 255).setUv(0.0F, 1.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), -halfWidth, -halfWidth, z).setColor(r, g, b, endAlpha).setUv(1.0F, 1.0F).setLight(light);
      pConsumer.addVertex(pPose.pose(), halfWidth, -halfWidth, z).setColor(r, g, b, endAlpha).setUv(1.0F, 0.0F).setLight(light);
   }

   public static class LaserBeamRenderState extends RenderStateShard {
      public static final TransparencyStateShard LIGHTNING_ADDITIVE_TRANSPARENCY = new TransparencyStateShard("lightning_transparency", () -> {
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ONE, DestFactor.ZERO);
      }, () -> {
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      });
      protected static final RenderType LASER_BEAM = RenderType.create(
         "laser_beam",
         DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
         Mode.QUADS,
         256,
         true,
         true,
         CompositeState.builder()
            .setShaderState(RenderStateShard.POSITION_COLOR_TEX_LIGHTMAP_SHADER)
            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
            .setTransparencyState(LIGHTNING_ADDITIVE_TRANSPARENCY)
            .setOutputState(ITEM_ENTITY_TARGET)
            .setLightmapState(LIGHTMAP)
            .setWriteMaskState(COLOR_DEPTH_WRITE)
            .setCullState(NO_CULL)
            .setTextureState(new TextureStateShard(BeamRenderer.LASER_BEAM_TEXTURE, false, false))
            .createCompositeState(false)
      );
      protected static final RenderType LASER_BEAM_ENTITY = RenderType.create(
         "laser_beam_entity",
         DefaultVertexFormat.NEW_ENTITY,
         Mode.QUADS,
         256,
         true,
         true,
         CompositeState.builder()
            .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
            .setTransparencyState(LIGHTNING_ADDITIVE_TRANSPARENCY)
            .setOutputState(ITEM_ENTITY_TARGET)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .setWriteMaskState(COLOR_DEPTH_WRITE)
            .setCullState(NO_CULL)
            .setTextureState(new TextureStateShard(BeamRenderer.LASER_BEAM_TEXTURE, false, false))
            .createCompositeState(false)
      );

      public LaserBeamRenderState(String pName, Runnable pSetupState, Runnable pClearState) {
         super(pName, pSetupState, pClearState);
      }

      public static RenderType getLaserBeam() {
         return LASER_BEAM;
      }

      public static RenderType getLaserBeamEntity() {
         return LASER_BEAM_ENTITY;
      }
   }
}
