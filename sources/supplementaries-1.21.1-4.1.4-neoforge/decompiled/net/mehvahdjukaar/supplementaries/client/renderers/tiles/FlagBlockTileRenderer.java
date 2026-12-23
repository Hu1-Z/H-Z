package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.function.Function;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.VertexUtil;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FlagBlockTile;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatternLayers.Layer;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;

public class FlagBlockTileRenderer implements BlockEntityRenderer<FlagBlockTile> {
   private final Minecraft minecraft = Minecraft.getInstance();
   private final ModelPart bannerModel;

   public FlagBlockTileRenderer(Context context) {
      ModelPart modelpart = context.bakeLayer(ModelLayers.BANNER);
      this.bannerModel = modelpart.getChild("flag");
   }

   public static void renderBanner(
      ModelPart bannerModel,
      float ang,
      PoseStack matrixStack,
      MultiBufferSource bufferSource,
      int light,
      int pPackedOverlay,
      BannerPatternLayers patterns,
      DyeColor baseColor
   ) {
      matrixStack.pushPose();
      matrixStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
      matrixStack.mulPose(Axis.YP.rotationDegrees(0.05F * ang));
      bannerModel.xRot = (float) (Math.PI / 2);
      bannerModel.yRot = (float) Math.PI;
      bannerModel.zRot = (float) (Math.PI / 2);
      bannerModel.y = -12.0F;
      bannerModel.x = 1.5F;
      BannerRenderer.renderPatterns(matrixStack, bufferSource, light, pPackedOverlay, bannerModel, ModelBakery.BANNER_BASE, true, baseColor, patterns);
      matrixStack.popPose();
   }

   public static void renderPatterns(PoseStack matrixStackIn, MultiBufferSource bufferIn, BannerPatternLayers patterns, int combinedLightIn, DyeColor baseColor) {
      int lu = VertexUtil.lightU(combinedLightIn);
      int lv = VertexUtil.lightV(combinedLightIn);
      renderPatterns(bufferIn, matrixStackIn, patterns, lu, lv, 0, 24, 16, 24, 0.0F, 0.0F, baseColor, ClientConfigs.Blocks.FLAG_2D.get());
   }

   private static void renderPatterns(
      MultiBufferSource bufferIn,
      PoseStack poseStack,
      BannerPatternLayers list,
      int lu,
      int lv,
      int dX,
      int w,
      int h,
      int segmentLen,
      float ang,
      float oldAng,
      DyeColor baseColor,
      boolean flat
   ) {
      renderLayer(bufferIn, poseStack, lu, lv, dX, w, h, segmentLen, ang, oldAng, ModMaterials.FLAG_BASE_MATERIAL, true, baseColor, flat);

      for (Layer layer : list.layers()) {
         Material material = ModMaterials.FLAG_MATERIALS.apply((BannerPattern)layer.pattern().value());
         DyeColor dyeColor = layer.color();
         renderLayer(bufferIn, poseStack, lu, lv, dX, w, h, segmentLen, ang, oldAng, material, false, dyeColor, flat);
      }
   }

   private static void renderLayer(
      MultiBufferSource bufferIn,
      PoseStack matrixStackIn,
      int lu,
      int lv,
      int dX,
      int w,
      int h,
      int segmentlen,
      float ang,
      float oldAng,
      Material material,
      boolean solid,
      DyeColor dyeColor,
      boolean flat
   ) {
      if (material != null) {
         Function<ResourceLocation, RenderType> renderType;
         if (!solid) {
            renderType = RenderType::entityNoOutline;
         } else if (flat) {
            renderType = RenderType::entityCutoutNoCull;
         } else {
            renderType = RenderType::entitySolid;
         }

         VertexConsumer builder = material.buffer(bufferIn, renderType);
         matrixStackIn.pushPose();
         int color = dyeColor.getTextureDiffuseColor();
         float b = ARGB32.blue(color) / 255.0F;
         float g = ARGB32.green(color) / 255.0F;
         float r = ARGB32.red(color) / 255.0F;
         renderCurvedSegment(builder, matrixStackIn, ang, oldAng, dX, segmentlen, h, lu, lv, dX + segmentlen >= w, flat, solid, r, g, b);
         matrixStackIn.popPose();
      }
   }

   private static void renderCurvedSegment(
      VertexConsumer builder,
      PoseStack matrixStack,
      float angle,
      float oldAng,
      int dX,
      int length,
      int height,
      int lu,
      int lv,
      boolean end,
      boolean flat,
      boolean solid,
      float r,
      float g,
      float b
   ) {
      float textW = 32.0F;
      float textH = 16.0F;
      float u = dX / textW;
      float v = 0.0F;
      float maxV = v + height / textH;
      float maxU = u + length / textW;
      float w = flat ? 0.0F : 0.0625F;
      float hw = w / 2.0F;
      float l = length / 16.0F;
      float h = height / 16.0F;
      float pU = maxU - 1.0F / textW;
      float pV = maxV - w;
      float pV2 = w;
      Quaternionf rot = Axis.YP.rotationDegrees(angle);
      Quaternionf oldRot = Axis.YP.rotationDegrees(oldAng);
      Quaternionf rotInc = Axis.YP.rotationDegrees(angle - oldAng);
      Quaternionf rotInv = Axis.YP.rotationDegrees(-angle);
      int nx = 1;
      int nz = 0;
      int ny = 0;
      matrixStack.pushPose();
      matrixStack.translate(hw, 0.0F, 0.0F);
      matrixStack.mulPose(oldRot);
      VertexUtil.vert(builder, matrixStack, 0.0F, 0.0F, 0.0F, u, maxV, r, g, b, 1.0F, lu, lv, nx, ny, nz);
      VertexUtil.vert(builder, matrixStack, 0.0F, h, 0.0F, u, v, r, g, b, 1.0F, lu, lv, nx, ny, nz);
      matrixStack.mulPose(rotInc);
      matrixStack.translate(0.0F, 0.0F, l);
      VertexUtil.vert(builder, matrixStack, 0.0F, h, 0.0F, maxU, v, r, g, b, 1.0F, lu, lv, nx, ny, nz);
      VertexUtil.vert(builder, matrixStack, 0.0F, 0.0F, 0.0F, maxU, maxV, r, g, b, 1.0F, lu, lv, nx, ny, nz);
      matrixStack.popPose();
      if (!flat) {
         matrixStack.pushPose();
         matrixStack.translate(-hw, 0.0F, 0.0F);
         matrixStack.mulPose(oldRot);
         VertexUtil.vert(builder, matrixStack, 0.0F, h, 0.0F, u, v, r, g, b, 1.0F, lu, lv, -nx, ny, nz);
         VertexUtil.vert(builder, matrixStack, 0.0F, 0.0F, 0.0F, u, maxV, r, g, b, 1.0F, lu, lv, -nx, ny, nz);
         matrixStack.mulPose(rotInc);
         matrixStack.translate(0.0F, 0.0F, l);
         VertexUtil.vert(builder, matrixStack, 0.0F, 0.0F, 0.0F, maxU, maxV, r, g, b, 1.0F, lu, lv, -nx, ny, nz);
         VertexUtil.vert(builder, matrixStack, 0.0F, h, 0.0F, maxU, v, r, g, b, 1.0F, lu, lv, -nx, ny, nz);
         matrixStack.popPose();
         matrixStack.pushPose();
         matrixStack.translate(hw, 0.0F, 0.0F);
         VertexUtil.vert(builder, matrixStack, 0.0F, h, 0.0F, u, v, r, g, b, 1.0F, lu, lv, 0.0F, 1.0F, 0.0F);
         matrixStack.translate(-w, 0.0F, 0.0F);
         VertexUtil.vert(builder, matrixStack, 0.0F, h, 0.0F, u, pV2, r, g, b, 1.0F, lu, lv, 0.0F, 1.0F, 0.0F);
         matrixStack.mulPose(rot);
         matrixStack.translate(0.0F, 0.0F, l);
         VertexUtil.vert(builder, matrixStack, 0.0F, h, 0.0F, maxU, pV2, r, g, b, 1.0F, lu, lv, 0.0F, 1.0F, 0.0F);
         matrixStack.mulPose(rotInv);
         matrixStack.translate(w, 0.0F, 0.0F);
         VertexUtil.vert(builder, matrixStack, 0.0F, h, 0.0F, maxU, v, r, g, b, 1.0F, lu, lv, 0.0F, 1.0F, 0.0F);
         matrixStack.popPose();
         matrixStack.pushPose();
         matrixStack.translate(-hw, 0.0F, 0.0F);
         VertexUtil.vert(builder, matrixStack, 0.0F, 0.0F, 0.0F, u, pV, r, g, b, 1.0F, lu, lv, 0.0F, -1.0F, 0.0F);
         matrixStack.translate(w, 0.0F, 0.0F);
         VertexUtil.vert(builder, matrixStack, 0.0F, 0.0F, 0.0F, u, maxV, r, g, b, 1.0F, lu, lv, 0.0F, -1.0F, 0.0F);
         matrixStack.mulPose(rot);
         matrixStack.translate(0.0F, 0.0F, l);
         VertexUtil.vert(builder, matrixStack, 0.0F, 0.0F, 0.0F, maxU, maxV, r, g, b, 1.0F, lu, lv, 0.0F, -1.0F, 0.0F);
         matrixStack.mulPose(rotInv);
         matrixStack.translate(-w, 0.0F, 0.0F);
         VertexUtil.vert(builder, matrixStack, 0.0F, 0.0F, 0.0F, maxU, pV, r, g, b, 1.0F, lu, lv, 0.0F, -1.0F, 0.0F);
         matrixStack.popPose();
         if (end) {
            matrixStack.pushPose();
            matrixStack.mulPose(rot);
            matrixStack.translate(0.0F, 0.0F, l);
            matrixStack.mulPose(rotInv);
            matrixStack.translate(-hw, 0.0F, 0.0F);
            VertexUtil.vert(builder, matrixStack, 0.0F, h, 0.0F, pU, v, r, g, b, 1.0F, lu, lv, 0.0F, 0.0F, 1.0F);
            VertexUtil.vert(builder, matrixStack, 0.0F, 0.0F, 0.0F, pU, maxV, r, g, b, 1.0F, lu, lv, 0.0F, 0.0F, 1.0F);
            matrixStack.translate(w, 0.0F, 0.0F);
            VertexUtil.vert(builder, matrixStack, 0.0F, 0.0F, 0.0F, maxU, maxV, r, g, b, 1.0F, lu, lv, 0.0F, 0.0F, 1.0F);
            VertexUtil.vert(builder, matrixStack, 0.0F, h, 0.0F, maxU, v, r, g, b, 1.0F, lu, lv, 0.0F, 0.0F, 1.0F);
            matrixStack.popPose();
         }
      }
   }

   public AABB getRenderBoundingBox(FlagBlockTile tile) {
      Direction dir = tile.getDirection();
      return new AABB(0.25, 0.0, 0.25, 0.75, 1.0, 0.75).expandTowards(dir.getStepX() * 1.35F, 0.0, dir.getStepZ() * 1.35F).move(tile.getBlockPos());
   }

   public int getViewDistance() {
      return 128;
   }

   public void render(FlagBlockTile tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
      BannerPatternLayers patterns = tile.getPatterns();
      int lu = VertexUtil.lightU(combinedLightIn);
      int lv = VertexUtil.lightV(combinedLightIn);
      int w = 24;
      int h = 16;
      poseStack.pushPose();
      poseStack.translate(0.5, 0.0, 0.5);
      poseStack.mulPose(RotHlpr.rot(tile.getDirection().getOpposite()));
      poseStack.translate(0.0F, 0.0F, 0.0625F);
      long time = tile.getLevel().getGameTime();
      double l = ClientConfigs.Blocks.FLAG_WAVELENGTH.get();
      long period = ClientConfigs.Blocks.FLAG_PERIOD.get().intValue();
      double wavyness = ClientConfigs.Blocks.FLAG_AMPLITUDE.get();
      double invdamping = ClientConfigs.Blocks.FLAG_AMPLITUDE_INCREMENT.get();
      BlockPos bp = tile.getBlockPos();
      float t = ((float)Math.floorMod(bp.getX() * 7L + bp.getZ() * 13L + time, period) + partialTicks) / (float)period;
      DyeColor color = tile.getColor();
      if (ClientConfigs.Blocks.FLAG_BANNER.get()) {
         float ang = (float)((wavyness + invdamping * w) * Mth.sin((float)(w / l - t * 2.0F * (float) Math.PI)));
         renderBanner(this.bannerModel, ang, poseStack, bufferIn, combinedLightIn, combinedOverlayIn, patterns, color);
      } else {
         int segmentLen = ((GraphicsStatus)this.minecraft.options.graphicsMode().get()).getId() >= ClientConfigs.Blocks.FLAG_FANCINESS.get().ordinal() ? 1 : w;
         boolean flat = ClientConfigs.Blocks.FLAG_2D.get();
         float oldAng = 0.0F;

         for (int dX = 0; dX < w; dX += segmentLen) {
            float ang = (float)((wavyness + invdamping * dX) * Mth.sin((float)(dX / l - t * 2.0F * (float) Math.PI)));
            renderPatterns(bufferIn, poseStack, patterns, lu, lv, dX, w, h, segmentLen, ang, oldAng, color, flat);
            poseStack.mulPose(Axis.YP.rotationDegrees(ang));
            poseStack.translate(0.0F, 0.0F, segmentLen / 16.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-ang));
            oldAng = ang;
         }
      }

      poseStack.popPose();
   }
}
