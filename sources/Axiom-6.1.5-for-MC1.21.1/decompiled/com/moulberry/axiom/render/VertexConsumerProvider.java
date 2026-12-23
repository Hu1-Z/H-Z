package com.moulberry.axiom.render;

import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_293;
import net.minecraft.class_9799;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.Nullable;

public interface VertexConsumerProvider {
   class_287 begin(class_5596 var1, class_293 var2);

   @Nullable
   class_9801 build();

   void close();

   void clear();

   static VertexConsumerProvider owned(int capacity) {
      return new VertexConsumerProvider.OwnedVertexConsumerProvider(capacity);
   }

   static VertexConsumerProvider shared() {
      return new VertexConsumerProvider.SharedVertexConsumerProvider();
   }

   class OwnedVertexConsumerProvider implements VertexConsumerProvider {
      private final class_9799 byteBufferBuilder;
      private class_287 bufferBuilder;

      public OwnedVertexConsumerProvider(int capacity) {
         this.byteBufferBuilder = new class_9799(capacity);
      }

      @Override
      public class_287 begin(class_5596 mode, class_293 vertexFormat) {
         this.bufferBuilder = new class_287(this.byteBufferBuilder, mode, vertexFormat);
         return this.bufferBuilder;
      }

      @Override
      public class_9801 build() {
         return this.bufferBuilder.method_60794();
      }

      @Override
      public void close() {
         this.byteBufferBuilder.close();
         this.bufferBuilder = null;
      }

      @Override
      public void clear() {
         this.byteBufferBuilder.method_60811();
         this.bufferBuilder = null;
      }
   }

   class SharedVertexConsumerProvider implements VertexConsumerProvider {
      private class_287 bufferBuilder;

      @Override
      public class_287 begin(class_5596 mode, class_293 vertexFormat) {
         this.bufferBuilder = class_289.method_1348().method_60827(mode, vertexFormat);
         return this.bufferBuilder;
      }

      @Override
      public class_9801 build() {
         return this.bufferBuilder.method_60794();
      }

      @Override
      public void close() {
         this.clear();
         this.bufferBuilder = null;
      }

      @Override
      public void clear() {
         class_289.method_1348().method_60828();
      }
   }
}
