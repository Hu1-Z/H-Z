package com.github.razorplay01.sway.platform.neoforge.render;

import com.github.razorplay01.sway.client.render.VertexMutator;

public final class NeoForgePartVertexMutator implements VertexMutator {
   private final int[] vertexData;
   private final int stride;
   private boolean modified;

   public NeoForgePartVertexMutator(int[] vertexData, int stride) {
      this.vertexData = (int[])vertexData.clone();
      this.stride = stride;
      this.modified = false;
   }

   public int[] getTransformedVertexData() {
      return this.vertexData;
   }

   public boolean isModified() {
      return this.modified;
   }

   @Override
   public int vertexCount() {
      return 4;
   }

   @Override
   public float x(int idx) {
      return Float.intBitsToFloat(this.vertexData[idx * this.stride]);
   }

   @Override
   public float y(int idx) {
      return Float.intBitsToFloat(this.vertexData[idx * this.stride + 1]);
   }

   @Override
   public float z(int idx) {
      return Float.intBitsToFloat(this.vertexData[idx * this.stride + 2]);
   }

   private void markModified() {
      this.modified = true;
   }

   @Override
   public void setX(int idx, float value) {
      this.markModified();
      this.vertexData[idx * this.stride] = Float.floatToRawIntBits(value);
   }

   @Override
   public void setY(int idx, float value) {
      this.markModified();
      this.vertexData[idx * this.stride + 1] = Float.floatToRawIntBits(value);
   }

   @Override
   public void setZ(int idx, float value) {
      this.markModified();
      this.vertexData[idx * this.stride + 2] = Float.floatToRawIntBits(value);
   }
}
