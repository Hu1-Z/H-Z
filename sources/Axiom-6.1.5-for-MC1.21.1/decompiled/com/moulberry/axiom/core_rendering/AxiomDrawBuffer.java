package com.moulberry.axiom.core_rendering;

import net.minecraft.class_291;
import net.minecraft.class_9801;
import net.minecraft.class_9799.class_9800;

public class AxiomDrawBuffer implements AutoCloseable {
   AxiomBufferUsage bufferUsage;
   class_291 vertexBuffer;

   public AxiomDrawBuffer(AxiomBufferUsage bufferUsage) {
      this.bufferUsage = bufferUsage;
      this.vertexBuffer = null;
   }

   @Override
   public void close() {
      if (this.vertexBuffer != null) {
         this.vertexBuffer.close();
         this.vertexBuffer = null;
      }
   }

   public void upload(class_9801 meshData) {
      if (this.vertexBuffer == null) {
         this.vertexBuffer = new class_291(this.bufferUsage.bufferUsage());
      }

      this.vertexBuffer.method_1353();
      this.vertexBuffer.method_1352(meshData);
      class_291.method_1354();
   }

   public void setIndexBuffer(class_9800 result) {
      if (this.vertexBuffer == null) {
         this.vertexBuffer = new class_291(this.bufferUsage.bufferUsage());
      }

      this.vertexBuffer.method_1353();
      this.vertexBuffer.method_60829(result);
      class_291.method_1354();
   }

   public class_291 getInnerVertexBuffer() {
      return this.vertexBuffer;
   }

   public void draw() {
      this.vertexBuffer.method_1353();
      this.vertexBuffer.method_35665();
      class_291.method_1354();
   }
}
