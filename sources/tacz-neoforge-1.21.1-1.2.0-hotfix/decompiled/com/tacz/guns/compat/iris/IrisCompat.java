package com.tacz.guns.compat.iris;

import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.fml.ModList;

public final class IrisCompat {
   public static void initCompat() {
   }

   public static MultiBufferSource getHandBufferSource() {
      return ModList.get().isLoaded("iris") ? IrisCompatInner.getHandBufferSource() : null;
   }

   public static boolean isPackInUseQuick() {
      return ModList.get().isLoaded("iris") ? IrisCompatInner.isPackInUseQuick() : false;
   }

   public static boolean isRenderShadow() {
      return ModList.get().isLoaded("iris") ? IrisCompatInner.isRenderShadow() : false;
   }

   public static boolean isUsingRenderPack() {
      return ModList.get().isLoaded("iris") ? IrisApi.getInstance().isShaderPackInUse() : false;
   }

   public static boolean endBatch(MultiBufferSource bufferSource) {
      if (ModList.get().isLoaded("iris")) {
         if (bufferSource instanceof IUnflushableWrapper wrapper) {
            bufferSource = wrapper.tacz$getWrapped();
         }

         return IrisCompatInner.endBatch(bufferSource);
      } else {
         return false;
      }
   }
}
