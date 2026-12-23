package com.raiiiden.fracturepoint.client.vision;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.fracturepoint.pack.VisionDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

public final class ThermalRender {
   public static final int FULLBRIGHT = 15728880;
   private static final float TEXTURE_MIX = 0.15F;
   private static int checkedAtTick = -1;
   private static boolean rendering;

   private ThermalRender() {
   }

   public static boolean isRendering() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) {
         return false;
      }

      int tick = minecraft.player.tickCount;
      if (tick != checkedAtTick) {
         checkedAtTick = tick;
         rendering = VisionClient.isShowing(VisionDefinition.EntityRendering.THERMAL);
      }

      return rendering;
   }

   public static int fullbrightWhenRendering(int packedLight) {
      return isRendering() ? 15728880 : packedLight;
   }

   public static MultiBufferSource heatBuffer(MultiBufferSource source, float signature) {
      return isRendering() && !(source instanceof ThermalRender.HeatBufferSource) ? new ThermalRender.HeatBufferSource(source, signature) : source;
   }

   private static final class HeatBufferSource implements MultiBufferSource {
      private final MultiBufferSource delegate;
      private final int heatOverlay;

      private HeatBufferSource(MultiBufferSource delegate, float signature) {
         this.delegate = delegate;
         this.heatOverlay = OverlayTexture.pack(OverlayTexture.u(signature), OverlayTexture.v(false));
      }

      public VertexConsumer getBuffer(RenderType renderType) {
         return new ThermalRender.HeatVertexConsumer(this.delegate.getBuffer(renderType), this.heatOverlay);
      }
   }

   private static final class HeatVertexConsumer implements VertexConsumer {
      private final VertexConsumer delegate;
      private final int overlayU;
      private final int overlayV;

      private HeatVertexConsumer(VertexConsumer delegate, int heatOverlay) {
         this.delegate = delegate;
         this.overlayU = heatOverlay & 65535;
         this.overlayV = heatOverlay >>> 16 & 65535;
      }

      public VertexConsumer addVertex(float x, float y, float z) {
         this.delegate.addVertex(x, y, z);
         return this;
      }

      public VertexConsumer setColor(int red, int green, int blue, int alpha) {
         this.delegate.setColor(scaleColor(red), scaleColor(green), scaleColor(blue), alpha);
         return this;
      }

      public VertexConsumer setUv(float u, float v) {
         this.delegate.setUv(u, v);
         return this;
      }

      public VertexConsumer setUv1(int u, int v) {
         this.delegate.setUv1(this.overlayU, this.overlayV);
         return this;
      }

      public VertexConsumer setUv2(int u, int v) {
         this.delegate.setUv2(240, 240);
         return this;
      }

      public VertexConsumer setNormal(float x, float y, float z) {
         this.delegate.setNormal(x, y, z);
         return this;
      }

      private static int scaleColor(int color) {
         return Math.round(color * 0.15F);
      }
   }
}
