package com.moulberry.axiom.render.renderable;

import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.EffectRenderer;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.utils.RenderHelper;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;

public class RenderableUnitBox {
   private static final AxiomVertexData directionalLineBox = new AxiomVertexData();
   private static final AxiomVertexData lineBox = new AxiomVertexData();
   private static final AxiomVertexData shadedBox = new AxiomVertexData();
   private static float lastLineWidth = 0.0F;

   public static void render(AxiomWorldRenderContext rc, BoundingBoxStyle style, double x, double y, double z) {
      if (RenderHelper.baseLineWidth != lastLineWidth) {
         lastLineWidth = RenderHelper.baseLineWidth;
         directionalLineBox.clear();
         lineBox.clear();
         shadedBox.clear();
      }

      if (directionalLineBox.isEmpty()) {
         directionalLineBox.update(
            class_5596.field_27377,
            class_290.field_29337,
            builder -> Shapes.directionalLineBox(builder, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, RenderHelper.baseLineWidth)
         );
      }

      if (lineBox.isEmpty()) {
         lineBox.update(
            class_5596.field_27377, class_290.field_29337, builder -> Shapes.lineBox(builder, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, RenderHelper.baseLineWidth)
         );
      }

      if (shadedBox.isEmpty()) {
         shadedBox.update(class_5596.field_27380, class_290.field_1576, builder -> Shapes.shadedBox(builder, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F));
      }

      class_4587 poseStack = rc.poseStack();
      poseStack.method_22903();
      poseStack.method_22904(x - rc.x(), y - rc.y(), z - rc.z());
      RenderHelper.pushModelViewMatrix(poseStack.method_23760().method_23761());
      AxiomVertexData lineVertices;
      if (style == BoundingBoxStyle.DIRECTIONAL_OUTLINE) {
         lineVertices = directionalLineBox;
      } else {
         lineVertices = lineBox;
      }

      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 0.5F);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, lineVertices.upload());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 0.15F);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, lineVertices.upload());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      if (style == BoundingBoxStyle.SOLID) {
         EffectRenderer.render((pipeline, target) -> AxiomRenderer.renderPipeline(pipeline, target, shadedBox.upload()), 3);
      }

      RenderHelper.popModelViewStack();
      poseStack.method_22909();
   }
}
