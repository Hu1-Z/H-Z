package com.moulberry.axiom.render;

import com.moulberry.axiom.core_rendering.AxiomRenderPipeline;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import net.minecraft.class_276;
import org.jetbrains.annotations.Nullable;

public class EffectRenderer {
   public static long time = 0L;

   public static void render(EffectRenderer.EffectCallback effectCallback, int effects) {
      if (Effects.any(effects)) {
         if ((effects & 8) != 0) {
            float factor = (float)Math.sin(time / 5.0E8) * 0.5F + 0.5F;
            factor = factor < 0.5 ? 2.0F * (float)Math.pow(factor, 2.0) : 1.0F - (float)Math.pow(-2.0F * factor + 2.0F, 2.0) / 2.0F;
            if (factor > 0.0F) {
               AxiomRenderer.setShaderColour(1.0F, 0.5F, 0.5F, 0.2F + factor * 0.2F);
               effectCallback.render(AxiomRenderPipelines.EFFECT_RENDERER_NORMAL_PIPELINE, null);
            }
         } else if (Effects.blueOrRed(effects)) {
            float factor;
            if ((effects & 3) == 1) {
               factor = 1.0F;
            } else if ((effects & 3) == 2) {
               factor = 0.0F;
            } else {
               factor = (float)Math.sin(time / 5.0E8) * 0.5F + 0.5F;
               factor = factor < 0.5 ? 2.0F * (float)Math.pow(factor, 2.0) : 1.0F - (float)Math.pow(-2.0F * factor + 2.0F, 2.0) / 2.0F;
            }

            if (factor < 1.0F) {
               AxiomRenderer.setShaderColour(1.0F, 0.5F, 0.5F, 0.3F - factor * 0.3F);
               effectCallback.render(AxiomRenderPipelines.EFFECT_RENDERER_RED_INVERSE_DEPTH, null);
            }

            if (factor > 0.0F) {
               AxiomRenderer.setShaderColour(1.0F - factor * 0.3F, 1.0F - factor * 0.3F, 1.0F, factor * 0.5F);
               effectCallback.render(AxiomRenderPipelines.EFFECT_RENDERER_BLUE_BACK, null);
               effectCallback.render(AxiomRenderPipelines.EFFECT_RENDERER_NORMAL_PIPELINE, null);
            }
         }

         if ((effects & 4) != 0) {
            AxiomRenderer.setShaderColour(1.0F, 0.9F, 0.12F, 1.0F);
            effectCallback.render(AxiomRenderPipelines.EFFECT_RENDERER_OUTLINE, ShaderManager.getSelectionOutlineTarget(false));
         }

         AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   @FunctionalInterface
   public interface EffectCallback {
      void render(AxiomRenderPipeline var1, @Nullable class_276 var2);
   }
}
