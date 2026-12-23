package org.admany.taczt.platform.fabric.v21.client.gpu;

final class GpuRenderPolicy {
   private GpuRenderPolicy() {
   }

   static boolean nativeShaderFrame(GpuGunRenderer.Mode mode, boolean shaderPackActive, boolean autoShaderGpu) {
      return mode != GpuGunRenderer.Mode.OFF && shaderPackActive && !autoShaderGpu;
   }

   static boolean shaderGpuEnabled(String irisOverride, String shaderOverride, boolean autoOptIn, String packName) {
      return shaderOverride != null
         ? Boolean.parseBoolean(shaderOverride)
         : shaderDirectEnabled(irisOverride) || autoOptIn || IrisDirectSource.supportedPack(packName);
   }

   static boolean shaderDirectEnabled(String irisOverride) {
      return Boolean.parseBoolean(irisOverride);
   }

   static boolean nativeDisplayContext(GpuGunRenderer.Mode mode, boolean gui, boolean itemFrame) {
      return mode == GpuGunRenderer.Mode.AUTO && gui;
   }
}
