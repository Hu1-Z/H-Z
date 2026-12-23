package com.moulberry.axiom.core_rendering;

import com.moulberry.axiom.utils.RenderHelper;
import net.minecraft.class_276;

public class AxiomRenderPipeline {
   String name;
   AxiomShader shader;
   boolean blend = true;
   AxiomBlending blendFunction = AxiomBlending.DEFAULT;
   boolean depthTest = true;
   boolean depthWrite = true;
   boolean writeAlpha = true;
   boolean cull = true;
   float polygonOffset = 0.0F;
   float alphaCutout = 0.0F;
   boolean cullFrontFace = false;
   int depthFunc = 515;
   boolean useLightLayer = false;
   boolean mipmapTexture = true;
   boolean fog = false;

   public AxiomRenderPipeline(String name, AxiomShader shader) {
      this.name = name;
      this.shader = shader;
   }

   public void render(AxiomDrawBuffer drawBuffer) {
      this.render(RenderHelper.getMainRenderTarget(), drawBuffer);
   }

   public void render(class_276 target, AxiomDrawBuffer drawBuffer) {
      if (target == null) {
         target = RenderHelper.getMainRenderTarget();
      }

      AxiomRenderer.renderPipeline(this, target, drawBuffer);
   }
}
