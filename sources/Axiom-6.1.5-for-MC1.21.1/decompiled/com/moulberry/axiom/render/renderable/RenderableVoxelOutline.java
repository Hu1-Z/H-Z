package com.moulberry.axiom.render.renderable;

import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.utils.RenderHelper;
import java.util.Objects;
import net.minecraft.class_2338;
import net.minecraft.class_265;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;

public class RenderableVoxelOutline {
   private final AxiomVertexData vertexData = new AxiomVertexData();
   private class_265 lastShape = null;
   private int lastColour = 0;

   public void render(AxiomWorldRenderContext rc, class_2338 offset, class_265 voxelShape, int colour) {
      if (this.vertexData.isEmpty() || !Objects.equals(this.lastShape, voxelShape) || this.lastColour != colour) {
         this.lastShape = voxelShape;
         this.lastColour = colour;
         this.vertexData.update(class_5596.field_27377, class_290.field_29337, builder -> Shapes.blockOutline(builder, voxelShape, colour));
      }

      class_4587 poseStack = rc.poseStack();
      poseStack.method_22903();
      poseStack.method_22904(offset.method_10263() - rc.x(), offset.method_10264() - rc.y(), offset.method_10260() - rc.z());
      RenderHelper.pushModelViewMatrix(poseStack.method_23760().method_23761());
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, this.vertexData.upload());
      RenderHelper.popModelViewStack();
      poseStack.method_22909();
   }

   public void clear() {
      this.vertexData.clear();
   }
}
