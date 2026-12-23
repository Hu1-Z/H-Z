package com.moulberry.axiom.render.renderable;

import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.utils.RenderHelper;
import java.util.Objects;
import net.minecraft.class_243;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;

public class RenderableLine implements AutoCloseable {
   private AxiomVertexData vertexData = new AxiomVertexData();
   private class_243 lastDelta = null;
   private float lastLineWidth = 0.0F;

   @Override
   public void close() {
      if (this.vertexData != null) {
         this.vertexData.close();
         this.vertexData = null;
      }
   }

   public void render(AxiomWorldRenderContext rc, class_243 from, class_243 to, int colour) {
      class_243 delta = to.method_1020(from);
      if (!Objects.equals(this.lastDelta, delta) || this.lastLineWidth != RenderHelper.baseLineWidth) {
         this.lastDelta = delta;
         this.lastLineWidth = RenderHelper.baseLineWidth;
         this.vertexData
            .update(
               class_5596.field_27377,
               class_290.field_29337,
               builder -> {
                  double dx = delta.field_1352;
                  double dy = delta.field_1351;
                  double dz = delta.field_1350;
                  double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                  float nx = (float)(dx / dist);
                  float ny = (float)(dy / dist);
                  float nz = (float)(dz / dist);
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912(0.0F, 0.0F, 0.0F).method_39415(-7829249).method_22914(nx, ny, nz), RenderHelper.baseLineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912((float)delta.field_1352, (float)delta.field_1351, (float)delta.field_1350)
                        .method_39415(-7829249)
                        .method_22914(nx, ny, nz),
                     RenderHelper.baseLineWidth
                  );
               }
            );
      }

      float alpha = (colour >> 24 & 0xFF) / 255.0F;
      float red = (colour >> 16 & 0xFF) / 255.0F;
      float green = (colour >> 8 & 0xFF) / 255.0F;
      float blue = (colour & 0xFF) / 255.0F;
      class_4587 poseStack = rc.poseStack();
      poseStack.method_22903();
      poseStack.method_22904(from.field_1352 - rc.x(), from.field_1351 - rc.y(), from.field_1350 - rc.z());
      RenderHelper.pushModelViewMatrix(poseStack.method_23760().method_23761());
      AxiomRenderer.setLineWidthLegacy(RenderHelper.baseLineWidth);
      AxiomRenderer.setShaderColour(red, green, blue, alpha);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, this.vertexData.upload());
      AxiomRenderer.setShaderColour(red, green, blue, alpha * 0.3F);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, this.vertexData.upload());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.popModelViewStack();
      poseStack.method_22909();
   }
}
