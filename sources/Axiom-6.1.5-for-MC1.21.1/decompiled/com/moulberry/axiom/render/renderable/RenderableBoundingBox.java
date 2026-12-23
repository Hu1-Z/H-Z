package com.moulberry.axiom.render.renderable;

import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.EffectRenderer;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.utils.RenderHelper;
import java.util.Objects;
import net.minecraft.class_243;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;

public class RenderableBoundingBox {
   private AxiomVertexData lineVertexData = new AxiomVertexData();
   private AxiomVertexData faceVertexData = new AxiomVertexData();
   private RenderableBoundingBox.RenderedBoundingBoxArgs lastArgs = null;

   public void clear() {
      this.lineVertexData.clear();
      this.faceVertexData.clear();
      this.lastArgs = null;
   }

   public void close() {
      this.lineVertexData.close();
      this.faceVertexData.close();
      this.lineVertexData = null;
      this.faceVertexData = null;
   }

   public void render(AxiomWorldRenderContext rc, BoundingBoxStyle style, class_243 min, class_243 max) {
      double minX = Math.min(min.method_10216(), max.method_10216());
      double minY = Math.min(min.method_10214(), max.method_10214());
      double minZ = Math.min(min.method_10215(), max.method_10215());
      double maxX = Math.max(min.method_10216(), max.method_10216());
      double maxY = Math.max(min.method_10214(), max.method_10214());
      double maxZ = Math.max(min.method_10215(), max.method_10215());
      class_4587 poseStack = rc.poseStack();
      poseStack.method_22903();
      poseStack.method_22904(minX - rc.x(), minY - rc.y(), minZ - rc.z());
      this.render(poseStack.method_23760().method_23761(), style, 0.0F, 0.0F, 0.0F, (float)(maxX - minX), (float)(maxY - minY), (float)(maxZ - minZ));
      poseStack.method_22909();
   }

   public void render(AxiomWorldRenderContext rc, BoundingBoxStyle style, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
      if (minX > maxX) {
         int temp = minX;
         minX = maxX;
         maxX = temp;
      }

      if (minY > maxY) {
         int temp = minY;
         minY = maxY;
         maxY = temp;
      }

      if (minZ > maxZ) {
         int temp = minZ;
         minZ = maxZ;
         maxZ = temp;
      }

      class_4587 poseStack = rc.poseStack();
      poseStack.method_22903();
      poseStack.method_22904(minX - rc.x(), minY - rc.y(), minZ - rc.z());
      this.render(poseStack.method_23760().method_23761(), style, 0.0F, 0.0F, 0.0F, maxX - minX + 1, maxY - minY + 1, maxZ - minZ + 1);
      poseStack.method_22909();
   }

   public void render(class_4587 poseStack, BoundingBoxStyle style, float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
      this.render(poseStack.method_23760().method_23761(), style, minX, minY, minZ, maxX, maxY, maxZ);
   }

   public void render(Matrix4f pose, BoundingBoxStyle style, float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
      if (minX > maxX) {
         float temp = minX;
         minX = maxX;
         maxX = temp;
      }

      if (minY > maxY) {
         float temp = minY;
         minY = maxY;
         maxY = temp;
      }

      if (minZ > maxZ) {
         float temp = minZ;
         minZ = maxZ;
         maxZ = temp;
      }

      boolean needsOutline = style.needsOutline();
      boolean needsFace = style.needsFace();
      float lineWidth = RenderHelper.baseLineWidth * style.outlineWidth();
      RenderableBoundingBox.RenderedBoundingBoxArgs args = new RenderableBoundingBox.RenderedBoundingBoxArgs(
         style.needsOutline(), style.needsFace(), style.directionalOutline(), minX, minY, minZ, maxX, maxY, maxZ, lineWidth
      );
      if (!Objects.equals(this.lastArgs, args)) {
         this.lastArgs = args;
         if (needsOutline) {
            this.lineVertexData.update(class_5596.field_27377, class_290.field_29337, builder -> {
               if (args.directionalLines) {
                  Shapes.directionalLineBox(builder, args.minX, args.minY, args.minZ, args.maxX, args.maxY, args.maxZ, args.lineWidth);
               } else {
                  Shapes.lineBox(builder, args.minX, args.minY, args.minZ, args.maxX, args.maxY, args.maxZ, args.lineWidth);
               }
            });
         } else {
            this.lineVertexData.clear();
         }

         if (needsFace) {
            this.faceVertexData
               .update(
                  class_5596.field_27380,
                  class_290.field_1576,
                  builder -> Shapes.shadedBox(builder, args.minX, args.minY, args.minZ, args.maxX, args.maxY, args.maxZ)
               );
         } else {
            this.faceVertexData.clear();
         }
      }

      RenderHelper.pushModelViewMatrix(pose);
      if (needsOutline) {
         float alpha = (style.outlineArgb() >> 24 & 0xFF) / 255.0F;
         float red = (style.outlineArgb() >> 16 & 0xFF) / 255.0F;
         float green = (style.outlineArgb() >> 8 & 0xFF) / 255.0F;
         float blue = (style.outlineArgb() & 0xFF) / 255.0F;
         AxiomRenderer.setLineWidthLegacy(lineWidth);
         AxiomRenderer.setShaderColour(red, green, blue, alpha * 0.5F);
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, this.lineVertexData.upload());
         AxiomRenderer.setShaderColour(red, green, blue, alpha * 0.15F);
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, this.lineVertexData.upload());
         AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      }

      if (needsFace) {
         if (style.faceEffects() != 0) {
            EffectRenderer.render((pipeline, target) -> AxiomRenderer.renderPipeline(pipeline, target, this.faceVertexData.upload()), style.faceEffects());
         }

         if ((style.faceArgb() & 0xFF000000) != 0) {
            float alpha = (style.faceArgb() >> 24 & 0xFF) / 255.0F;
            float red = (style.faceArgb() >> 16 & 0xFF) / 255.0F;
            float green = (style.faceArgb() >> 8 & 0xFF) / 255.0F;
            float blue = (style.faceArgb() & 0xFF) / 255.0F;
            AxiomRenderer.setShaderColour(red, green, blue, alpha);
            AxiomRenderer.renderPipeline(AxiomRenderPipelines.POSITION_COLOR_POLYGON_OFFSET, null, this.faceVertexData.upload());
         }
      }

      RenderHelper.popModelViewStack();
   }

   private record RenderedBoundingBoxArgs(
      boolean hasLines, boolean hasFace, boolean directionalLines, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float lineWidth
   ) {
   }
}
