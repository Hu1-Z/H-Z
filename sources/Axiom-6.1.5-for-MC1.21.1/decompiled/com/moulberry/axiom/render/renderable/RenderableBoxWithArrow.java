package com.moulberry.axiom.render.renderable;

import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.utils.RenderHelper;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;

public class RenderableBoxWithArrow {
   private final RenderableBoundingBox boundingBox = new RenderableBoundingBox();
   private final AxiomVertexData arrowConeVertexData = new AxiomVertexData();
   private final AxiomVertexData arrowLineVertexData = new AxiomVertexData();
   private class_2350 lastDirection;
   private float lastDistanceMultiplier = 0.0F;

   public void render(AxiomWorldRenderContext rc, class_2350 direction, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
      this.boundingBox.render(rc, BoundingBoxStyle.SOLID, minX, minY, minZ, maxX, maxY, maxZ);
      float mX = direction.method_10148();
      float mY = direction.method_10164();
      float mZ = direction.method_10165();
      double arrowX = (minX + maxX + 1) / 2.0 + (maxX + 1 - minX) / 2.0 * mX;
      double arrowY = (minY + maxY + 1) / 2.0 + (maxY + 1 - minY) / 2.0 * mY;
      double arrowZ = (minZ + maxZ + 1) / 2.0 + (maxZ + 1 - minZ) / 2.0 * mZ;
      float distanceMultiplier = (float)Math.sqrt(rc.position().method_1025(new class_243(arrowX, arrowY, arrowZ))) / 20.0F;
      if (distanceMultiplier < 0.5F) {
         distanceMultiplier = 0.5F;
      }

      if (this.lastDirection != direction || this.lastDistanceMultiplier != distanceMultiplier) {
         this.lastDirection = direction;
         this.lastDistanceMultiplier = distanceMultiplier;
         float axisLen = 4.0F * distanceMultiplier;
         float coneLen = axisLen / 5.0F;
         float coneRadius = coneLen / 3.0F;
         this.arrowConeVertexData
            .update(
               class_5596.field_27379,
               class_290.field_1576,
               builder -> Shapes.shadedCone(
                  builder,
                  new class_243(mX * axisLen, mY * axisLen, mZ * axisLen),
                  new class_243(mX * (axisLen + coneLen), mY * (axisLen + coneLen), mZ * (axisLen + coneLen)),
                  mX != 0.0F ? 0 : (mY != 0.0F ? 1 : 2),
                  coneRadius,
                  -1
               )
            );
         this.arrowLineVertexData
            .update(
               class_5596.field_27377,
               class_290.field_29337,
               builder -> {
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912(0.0F, 0.0F, 0.0F).method_39415(-1).method_22914(mX, mY, mZ), RenderHelper.baseLineWidth * 1.5F
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912(mX * axisLen, mY * axisLen, mZ * axisLen).method_39415(-1).method_22914(mX, mY, mZ),
                     RenderHelper.baseLineWidth * 1.5F
                  );
               }
            );
      }

      class_4587 matrices = rc.poseStack();
      matrices.method_22903();
      matrices.method_22904(arrowX - rc.x(), arrowY - rc.y(), arrowZ - rc.z());
      RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
      AxiomRenderer.setLineWidthLegacy(RenderHelper.baseLineWidth * 1.5F);
      AxiomRenderer.setShaderColour(Math.abs(mX) * 0.75F, Math.abs(mY) * 0.75F, Math.abs(mZ) * 0.75F, 0.25F);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.POSITION_COLOR_IGNORE_DEPTH, null, this.arrowConeVertexData.upload());
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, this.arrowLineVertexData.upload());
      AxiomRenderer.setShaderColour(Math.abs(mX) * 0.75F, Math.abs(mY) * 0.75F, Math.abs(mZ) * 0.75F, 0.67F);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.POSITION_COLOR_WITHOUT_WRITE_DEPTH, null, this.arrowConeVertexData.upload());
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, this.arrowLineVertexData.upload());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      AxiomRenderer.setLineWidthLegacy(RenderHelper.baseLineWidth);
      RenderHelper.popModelViewStack();
      matrices.method_22909();
   }

   public void clear() {
      this.boundingBox.clear();
      this.arrowConeVertexData.clear();
      this.arrowLineVertexData.clear();
      this.lastDirection = null;
      this.lastDistanceMultiplier = 0.0F;
   }
}
