package com.moulberry.axiom.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.GlobalCleaner;
import com.moulberry.axiom.core_rendering.AxiomBufferUsage;
import com.moulberry.axiom.core_rendering.AxiomDrawBuffer;
import com.moulberry.axiom.editor.EditorUI;
import java.lang.ref.Cleaner.Cleanable;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import net.minecraft.class_287;
import net.minecraft.class_293;
import net.minecraft.class_4588;
import net.minecraft.class_9799;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.Nullable;

public class AxiomVertexData implements AutoCloseable {
   private static final ThreadLocal<AxiomVertexData.VertexConsumerProvider> LOCAL_PROVIDER = ThreadLocal.withInitial(
      AxiomVertexData.VertexConsumerProvider::new
   );
   private final AxiomVertexData.AxiomVertexDataInner inner = new AxiomVertexData.AxiomVertexDataInner();
   private boolean needsUpload = false;
   private final Cleanable cleanable;
   private final Lock lock = new ReentrantLock();

   public AxiomVertexData() {
      this.cleanable = GlobalCleaner.INSTANCE.register(this, this.inner);
   }

   public boolean isEmpty() {
      return this.needsUpload ? this.inner.pendingMeshData == null : this.inner.drawBuffer == null;
   }

   public void update(class_5596 mode, class_293 vertexFormat, Consumer<class_4588> consumer) {
      AxiomVertexData.VertexConsumerProvider provider = LOCAL_PROVIDER.get();
      provider.lock.lock();

      AxiomVertexData.PendingMeshData pendingMeshData;
      try {
         class_287 builder = provider.begin(mode, vertexFormat);
         consumer.accept(builder);
         class_9801 built = builder.method_60794();
         if (built != null) {
            AxiomDrawBuffer drawBuffer = new AxiomDrawBuffer(AxiomBufferUsage.STATIC_WRITE);
            drawBuffer.upload(built);
            pendingMeshData = new AxiomVertexData.PendingMeshData(drawBuffer);
         } else {
            pendingMeshData = null;
         }
      } finally {
         provider.lock.unlock();
      }

      this.lock.lock();

      try {
         this.inner.closePendingMeshDataWithLock();
         this.inner.pendingMeshData = pendingMeshData;
         this.needsUpload = true;
      } finally {
         this.lock.unlock();
      }
   }

   @Nullable
   public AxiomDrawBuffer upload() {
      this.lock.lock();

      try {
         if (this.needsUpload) {
            this.needsUpload = false;
            RenderSystem.assertOnRenderThread();
            AxiomVertexData.PendingMeshData meshData = this.inner.pendingMeshData;
            this.inner.pendingMeshData = null;
            if (this.inner.drawBuffer != null) {
               EditorUI.deferredClose(this.inner.drawBuffer);
               this.inner.drawBuffer = null;
            }

            if (meshData != null) {
               meshData.lock.lock();

               try {
                  this.inner.drawBuffer = meshData.drawBuffer;
               } finally {
                  meshData.lock.unlock();
               }
            }
         }

         return this.inner.drawBuffer;
      } finally {
         this.lock.unlock();
      }
   }

   public void clear() {
      this.lock.lock();

      try {
         this.inner.run();
      } finally {
         this.lock.unlock();
      }
   }

   @Override
   public void close() {
      this.cleanable.clean();
   }

   private static class AxiomVertexDataInner implements Runnable {
      private AxiomVertexData.PendingMeshData pendingMeshData = null;
      private AxiomDrawBuffer drawBuffer = null;

      private void closePendingMeshDataWithLock() {
         AxiomVertexData.PendingMeshData pendingMeshData = this.pendingMeshData;
         this.pendingMeshData = null;
         if (pendingMeshData != null) {
            pendingMeshData.lock.lock();

            try {
               pendingMeshData.close();
            } finally {
               pendingMeshData.lock.unlock();
            }
         }
      }

      @Override
      public void run() {
         this.closePendingMeshDataWithLock();
         if (this.drawBuffer != null) {
            EditorUI.deferredClose(this.drawBuffer);
            this.drawBuffer = null;
         }
      }
   }

   private static class PendingMeshData {
      private AxiomDrawBuffer drawBuffer;
      private final Lock lock = new ReentrantLock();

      public PendingMeshData(AxiomDrawBuffer drawBuffer) {
         this.drawBuffer = drawBuffer;
      }

      public void close() {
         if (this.drawBuffer != null) {
            this.drawBuffer.close();
            this.drawBuffer = null;
         }
      }
   }

   private static class VertexConsumerProvider implements AutoCloseable {
      private final AxiomVertexData.VertexConsumerProvider.VertexConsumerProviderInner inner = new AxiomVertexData.VertexConsumerProvider.VertexConsumerProviderInner();
      private final Lock lock = new ReentrantLock();
      private final Cleanable cleanable = GlobalCleaner.INSTANCE.register(this, this.inner);

      public class_287 begin(class_5596 mode, class_293 vertexFormat) {
         return new class_287(this.inner.byteBufferBuilder, mode, vertexFormat);
      }

      @Override
      public void close() {
         this.cleanable.clean();
      }

      private static class VertexConsumerProviderInner implements Runnable {
         private final class_9799 byteBufferBuilder = new class_9799(256);

         @Override
         public void run() {
            this.byteBufferBuilder.close();
         }
      }
   }
}
