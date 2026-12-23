package com.moulberry.axiom.utils;

import com.moulberry.axiom.GlobalCleaner;
import com.moulberry.axiom.core_rendering.AxiomGpuTexture;
import com.moulberry.axiom.editor.EditorUI;
import net.minecraft.class_1011;
import net.minecraft.class_1043;

public class AutoCleaningDynamicTexture extends class_1043 {
   private AutoCleaningDynamicTexture.CleanState cleanState = null;

   public AutoCleaningDynamicTexture(class_1011 nativeImage) {
      super(nativeImage);
      if (this.cleanState == null) {
         this.cleanState = new AutoCleaningDynamicTexture.CleanState();
      }

      this.cleanState.nativeImage = this.method_4525();
      GlobalCleaner.INSTANCE.register(this, this.cleanState);
   }

   public AutoCleaningDynamicTexture(int width, int height, boolean cleared) {
      super(width, height, cleared);
      if (this.cleanState == null) {
         this.cleanState = new AutoCleaningDynamicTexture.CleanState();
      }

      this.cleanState.nativeImage = this.method_4525();
      GlobalCleaner.INSTANCE.register(this, this.cleanState);
   }

   public void method_4526(class_1011 nativeImage) {
      super.method_4526(nativeImage);
      if (this.cleanState == null) {
         this.cleanState = new AutoCleaningDynamicTexture.CleanState();
      }

      this.cleanState.nativeImage = this.method_4525();
   }

   public int method_4624() {
      int textureId = super.method_4624();
      if (this.cleanState == null) {
         this.cleanState = new AutoCleaningDynamicTexture.CleanState();
      }

      if (this.cleanState.texture == null || this.cleanState.texture.glId() != textureId) {
         this.cleanState.texture = new AxiomGpuTexture(textureId);
      }

      return textureId;
   }

   public void method_4528() {
      super.method_4528();
      if (this.cleanState != null) {
         this.cleanState.texture = null;
      }
   }

   public void close() {
      super.close();
      if (this.cleanState != null) {
         this.cleanState.nativeImage = null;
         this.cleanState.texture = null;
         this.cleanState = null;
      }
   }

   private static class CleanState implements Runnable {
      private class_1011 nativeImage = null;
      private AxiomGpuTexture texture = null;

      @Override
      public void run() {
         if (this.nativeImage != null) {
            this.nativeImage.close();
            this.nativeImage = null;
         }

         if (this.texture != null) {
            EditorUI.deferredClose(this.texture);
            this.texture = null;
         }
      }
   }
}
