package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.client.geo.GeoMeshRenderer;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.geo.GeoModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class StaticGeoItemRenderer extends BlockEntityWithoutLevelRenderer {
   private final ResourceLocation model;
   private final ResourceLocation texture;
   private final float[] centre;
   private final boolean autoCentre;
   private float[] measured;
   private GeoModel measuredFor;

   public StaticGeoItemRenderer(ResourceLocation model, ResourceLocation texture) {
      this(model, texture, null);
   }

   public StaticGeoItemRenderer(ResourceLocation model, ResourceLocation texture, float[] centre) {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
      this.model = model;
      this.texture = texture;
      this.centre = centre;
      this.autoCentre = false;
   }

   public static StaticGeoItemRenderer centred(ResourceLocation model, ResourceLocation texture) {
      return new StaticGeoItemRenderer(model, texture, true);
   }

   private StaticGeoItemRenderer(ResourceLocation model, ResourceLocation texture, boolean autoCentre) {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
      this.model = model;
      this.texture = texture;
      this.centre = null;
      this.autoCentre = autoCentre;
   }

   private float[] boundsCentre(GeoModel geo) {
      if (this.measuredFor != geo) {
         StaticGeoItemRenderer.Bounds bounds = new StaticGeoItemRenderer.Bounds();
         GeoMeshRenderer.render(geo, (BonePose)null, new PoseStack(), bounds, 0, 0, 1.0F, 1.0F, 1.0F, 1.0F, null);
         this.measured = bounds.min[0] > bounds.max[0]
            ? new float[3]
            : new float[]{(bounds.min[0] + bounds.max[0]) / 2.0F, (bounds.min[1] + bounds.max[1]) / 2.0F, (bounds.min[2] + bounds.max[2]) / 2.0F};
         this.measuredFor = geo;
      }

      return this.measured;
   }

   public void renderByItem(
      @NotNull ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int light, int overlay
   ) {
      GeoModel geo = this.model == null ? null : GeoAssets.model(this.model);
      if (geo != null && this.texture != null) {
         poseStack.pushPose();
         poseStack.translate(0.5F, 0.51F, 0.5F);
         if (this.centre != null) {
            poseStack.translate(this.centre[0] / 16.0F, -this.centre[1] / 16.0F, -this.centre[2] / 16.0F);
         }

         if (this.autoCentre) {
            float[] c = this.boundsCentre(geo);
            poseStack.translate(-c[0], -c[1], -c[2]);
         }

         GeoMeshRenderer.render(
            geo, (BonePose)null, poseStack, buffers.getBuffer(RenderType.itemEntityTranslucentCull(this.texture)), light, overlay, 1.0F, 1.0F, 1.0F, 1.0F, null
         );
         poseStack.popPose();
      }
   }

   private static final class Bounds implements VertexConsumer {
      final float[] min = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
      final float[] max = new float[]{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

      @NotNull
      public VertexConsumer addVertex(float x, float y, float z) {
         float[] p = new float[]{x, y, z};

         for (int i = 0; i < 3; i++) {
            this.min[i] = Math.min(this.min[i], p[i]);
            this.max[i] = Math.max(this.max[i], p[i]);
         }

         return this;
      }

      @NotNull
      public VertexConsumer setColor(int r, int g, int b, int a) {
         return this;
      }

      @NotNull
      public VertexConsumer setUv(float u, float v) {
         return this;
      }

      @NotNull
      public VertexConsumer setUv1(int u, int v) {
         return this;
      }

      @NotNull
      public VertexConsumer setUv2(int u, int v) {
         return this;
      }

      @NotNull
      public VertexConsumer setNormal(float x, float y, float z) {
         return this;
      }
   }
}
