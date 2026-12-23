package org.admany.taczt.platform.fabric.v21.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.admany.taczt.platform.fabric.v21.client.gpu.GpuGunRenderer;

public final class RenderReloadLifecycle {
   private static final AtomicBoolean RELOADING = new AtomicBoolean();
   private static final AtomicInteger DEPTH = new AtomicInteger();

   private RenderReloadLifecycle() {
   }

   public static void begin() {
      if (DEPTH.getAndIncrement() == 0) {
         RELOADING.set(true);
         clearRenderState();
      }
   }

   public static void end() {
      int depth = DEPTH.decrementAndGet();
      if (depth <= 0) {
         DEPTH.set(0);
         clearRenderState();
         if (RenderSystem.isOnRenderThread()) {
            RELOADING.set(false);
         } else {
            RenderSystem.recordRenderCall(() -> {
               if (DEPTH.get() == 0) {
                  RELOADING.set(false);
               }
            });
         }
      }
   }

   public static boolean isReloading() {
      return RELOADING.get();
   }

   public static void clearRenderState() {
      GpuGunRenderer.invalidate();
      if (!RenderSystem.isOnRenderThread()) {
         RenderSystem.recordRenderCall(RenderReloadLifecycle::clearOnRenderThread);
      } else {
         clearOnRenderThread();
      }
   }

   private static void clearOnRenderThread() {
      BulletModelCache.clear();
      BulletRenderLookupCache.clear();
      BulletRenderTypeCache.clear();
      AcceleratedMeshLookupCache.clear();
      AcceleratedRenderDecision.clear();
      AcceleratedRenderDecision.invalidate();
      BedrockCubeCompiler.clear();
      BedrockPoseStackPool.clear();
      BedrockRotationPool.clear();
      AttachmentPoseStackPool.clear();
      FunctionalMatrixPool.clear();
   }
}
