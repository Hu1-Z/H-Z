package com.raiiiden.packengine.client.armor;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

final class IconBounds implements VertexConsumer, MultiBufferSource {
   float minX = Float.MAX_VALUE;
   float minY = Float.MAX_VALUE;
   float maxX = -Float.MAX_VALUE;
   float maxY = -Float.MAX_VALUE;

   boolean isEmpty() {
      return this.minX > this.maxX || this.minY > this.maxY;
   }

   public VertexConsumer getBuffer(RenderType renderType) {
      return this;
   }

   public VertexConsumer addVertex(float x, float y, float z) {
      if (x < this.minX) {
         this.minX = x;
      }

      if (x > this.maxX) {
         this.maxX = x;
      }

      if (y < this.minY) {
         this.minY = y;
      }

      if (y > this.maxY) {
         this.maxY = y;
      }

      return this;
   }

   public VertexConsumer setColor(int red, int green, int blue, int alpha) {
      return this;
   }

   public VertexConsumer setUv(float u, float v) {
      return this;
   }

   public VertexConsumer setUv1(int u, int v) {
      return this;
   }

   public VertexConsumer setUv2(int u, int v) {
      return this;
   }

   public VertexConsumer setNormal(float x, float y, float z) {
      return this;
   }
}
