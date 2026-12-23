package com.moulberry.axiom.render.annotations;

import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.annotations.data.AnnotationData;
import com.moulberry.axiom.annotations.data.LineAnnotationData;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.tools.annotation.AnnotationByteOffset;
import com.moulberry.axiom.utils.RenderHelper;
import it.unimi.dsi.fastutil.bytes.ByteImmutableList;
import it.unimi.dsi.fastutil.bytes.ByteList;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_4076;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class LineAnnotation implements Annotation {
   private static final int SMOOTH_COUNT = 9;
   private final LineAnnotationData data;
   private float lastLineWidth = 0.0F;
   @Nullable
   private AxiomVertexData vertexData = null;
   private final class_4076 minSectionPos;
   private final class_4076 maxSectionPos;

   public LineAnnotation(LineAnnotationData data) {
      this.data = data;
      int quantizedX = data.startQuantized().method_10263();
      int quantizedY = data.startQuantized().method_10264();
      int quantizedZ = data.startQuantized().method_10260();
      int minSectionX = quantizedX >> 8;
      int minSectionY = quantizedY >> 8;
      int minSectionZ = quantizedZ >> 8;
      int maxSectionX = quantizedX >> 8;
      int maxSectionY = quantizedY >> 8;
      int maxSectionZ = quantizedZ >> 8;

      for (int i = 0; i < data.offsets().length; i++) {
         byte offsetId = data.offsets()[i];
         AnnotationByteOffset offset = AnnotationByteOffset.idToOffset(offsetId);
         quantizedX += offset.dx();
         quantizedY += offset.dy();
         quantizedZ += offset.dz();
         minSectionX = Math.min(minSectionX, quantizedX >> 8);
         minSectionY = Math.min(minSectionY, quantizedY >> 8);
         minSectionZ = Math.min(minSectionZ, quantizedZ >> 8);
         maxSectionX = Math.max(maxSectionX, quantizedX >> 8);
         maxSectionY = Math.max(maxSectionY, quantizedY >> 8);
         maxSectionZ = Math.max(maxSectionZ, quantizedZ >> 8);
      }

      this.minSectionPos = class_4076.method_18676(minSectionX, minSectionY, minSectionZ);
      this.maxSectionPos = class_4076.method_18676(maxSectionX, maxSectionY, maxSectionZ);
   }

   @Override
   public AnnotationData getData() {
      return this.data;
   }

   @Override
   public class_4076 getMinSectionY() {
      return this.minSectionPos;
   }

   @Override
   public class_4076 getMaxSection() {
      return this.maxSectionPos;
   }

   @Nullable
   @Override
   public Gizmo getGizmo() {
      return null;
   }

   @Override
   public void render(AxiomWorldRenderContext rc, UUID uuid, class_276 renderTarget) {
      this.drawPoints(rc, renderTarget);
   }

   private void drawPoints(AxiomWorldRenderContext rc, class_276 renderTarget) {
      if (this.data.startQuantized() != null && this.data.offsets().length != 0) {
         class_243 start = class_243.method_24954(this.data.startQuantized()).method_1021(0.0625);
         float lineWidth = RenderHelper.baseLineWidth * this.data.lineWidth() / 2.0F;
         if (this.vertexData == null || this.lastLineWidth != lineWidth) {
            this.lastLineWidth = lineWidth;
            if (this.vertexData == null) {
               this.vertexData = new AxiomVertexData();
            }

            this.vertexData
               .update(
                  class_5596.field_27377,
                  class_290.field_29337,
                  builder -> build(rc.position().method_1020(start), builder, new ByteImmutableList(this.data.offsets()), this.data.colour(), lineWidth)
               );
         }

         if (!this.vertexData.isEmpty()) {
            class_4587 matrices = rc.poseStack();
            matrices.method_22903();
            matrices.method_22904(start.field_1352 - rc.x(), start.field_1351 - rc.y(), start.field_1350 - rc.z());
            AxiomRenderer.setLineWidthLegacy(lineWidth);
            RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
            AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINE_ANNOTATION_PIPELINE, renderTarget, this.vertexData.upload());
            RenderHelper.popModelViewStack();
            matrices.method_22909();
         }
      }
   }

   public static void drawStatic(AxiomWorldRenderContext rc, class_2382 startQuantized, ByteList offsets, float lineWidth, int colour) {
      if (startQuantized != null && !offsets.isEmpty()) {
         float actualLineWidth = RenderHelper.baseLineWidth * lineWidth / 2.0F;
         class_243 start = class_243.method_24954(startQuantized).method_1021(0.0625);
         class_4587 matrices = rc.poseStack();
         matrices.method_22903();
         matrices.method_22904(start.field_1352 - rc.x(), start.field_1351 - rc.y(), start.field_1350 - rc.z());

         try (AxiomVertexData vertexData = new AxiomVertexData()) {
            vertexData.update(
               class_5596.field_27377, class_290.field_29337, builder -> build(rc.position().method_1020(start), builder, offsets, colour, actualLineWidth)
            );
            AxiomRenderer.setLineWidthLegacy(actualLineWidth);
            RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
            AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINE_ANNOTATION_PIPELINE, null, vertexData.upload());
            RenderHelper.popModelViewStack();
         } finally {
            matrices.method_22909();
         }
      }
   }

   private static void build(class_243 cameraPosition, class_4588 bufferBuilder, ByteList offsets, int colour, float lineWidth) {
      List<class_243> rawPositions = new ArrayList<>(9);
      class_2339 quantizedPosition = new class_2339();
      Vector3f lastPosition = null;
      class_2351 axis = null;
      int sumOffsetX = 0;
      int sumOffsetY = 0;
      int sumOffsetZ = 0;
      int sumOffsetLength = 0;
      float levelOfDetail = 1.0F;

      for (int i = 0; i < offsets.size(); i++) {
         byte offsetId = offsets.getByte(i);
         AnnotationByteOffset offset = AnnotationByteOffset.idToOffset(offsetId);
         int offsetX = offset.dx();
         int offsetY = offset.dy();
         int offsetZ = offset.dz();
         int length = Math.abs(offsetX) + Math.abs(offsetY) + Math.abs(offsetZ);
         sumOffsetX += offsetX;
         sumOffsetY += offsetY;
         sumOffsetZ += offsetZ;
         sumOffsetLength += length;
         if (!(sumOffsetLength < levelOfDetail) || i >= offsets.size() - 1) {
            offsetX = sumOffsetX;
            offsetY = sumOffsetY;
            offsetZ = sumOffsetZ;
            length = (int)Math.max(1.0, sumOffsetLength / Math.ceil(levelOfDetail));
            sumOffsetX = 0;
            sumOffsetY = 0;
            sumOffsetZ = 0;
            sumOffsetLength = 0;
            if (axis == null || axis != offset.axis()) {
               while (!rawPositions.isEmpty()) {
                  rawPositions.remove(0);
                  if (!rawPositions.isEmpty()) {
                     lastPosition = drawSegment(rawPositions, lastPosition, bufferBuilder, colour, lineWidth, levelOfDetail);
                  }
               }
            }

            axis = offset.axis();

            for (int j = 1; j <= length; j++) {
               float amount = (float)j / length;
               class_243 partialOffset = new class_243(
                  quantizedPosition.method_10263() + offsetX * amount,
                  quantizedPosition.method_10264() + offsetY * amount,
                  quantizedPosition.method_10260() + offsetZ * amount
               );
               if (rawPositions.size() < 9) {
                  rawPositions.add(partialOffset);
               } else {
                  rawPositions.remove(0);
                  rawPositions.add(partialOffset);
               }

               lastPosition = drawSegment(rawPositions, lastPosition, bufferBuilder, colour, lineWidth, levelOfDetail);
            }

            int x = quantizedPosition.method_10263() + offsetX;
            int y = quantizedPosition.method_10264() + offsetY;
            int z = quantizedPosition.method_10260() + offsetZ;
            quantizedPosition.method_10103(x, y, z);
            if (lastPosition != null && cameraPosition != null) {
               double distanceSq = cameraPosition.method_1028(lastPosition.x, lastPosition.y, lastPosition.z);
               double distance = Math.sqrt(distanceSq);
               levelOfDetail = (float)Math.max(1.0, distance) / 32.0F;
            }
         }
      }

      while (!rawPositions.isEmpty()) {
         rawPositions.remove(0);
         if (!rawPositions.isEmpty()) {
            lastPosition = drawSegment(rawPositions, lastPosition, bufferBuilder, colour, lineWidth, levelOfDetail);
         }
      }
   }

   private static Vector3f drawSegment(
      List<class_243> quantizedPositions, Vector3f lastPosition, class_4588 bufferBuilder, int colour, float lineWidth, float levelOfDetail
   ) {
      if (quantizedPositions.isEmpty()) {
         return lastPosition;
      }

      double sumX = 0.0;
      double sumY = 0.0;
      double sumZ = 0.0;
      int sumCount = 0;

      for (int j = 0; j < quantizedPositions.size(); j++) {
         class_243 pos = quantizedPositions.get(j);
         sumX += pos.field_1352;
         sumY += pos.field_1351;
         sumZ += pos.field_1350;
         sumCount++;
      }

      float smoothedX = (float)(sumX / (sumCount * 16.0F));
      float smoothedY = (float)(sumY / (sumCount * 16.0F));
      float smoothedZ = (float)(sumZ / (sumCount * 16.0F));
      if (lastPosition == null) {
         return new Vector3f(smoothedX, smoothedY, smoothedZ);
      }

      float dx = smoothedX - lastPosition.x();
      float dy = smoothedY - lastPosition.y();
      float dz = smoothedZ - lastPosition.z();
      float distanceInv = 1.0F / (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
      dx *= distanceInv;
      dy *= distanceInv;
      dz *= distanceInv;
      if (levelOfDetail > 0.5F) {
         VersionUtilsClient.legacySetLineWidthIgnored(
            bufferBuilder.method_22912(
                  lastPosition.x() - levelOfDetail * dx / 16.0F, lastPosition.y() - levelOfDetail * dy / 16.0F, lastPosition.z() - levelOfDetail * dz / 16.0F
               )
               .method_39415(colour)
               .method_22914(dx, dy, dz),
            lineWidth
         );
         VersionUtilsClient.legacySetLineWidthIgnored(
            bufferBuilder.method_22912(smoothedX + levelOfDetail * dx / 16.0F, smoothedY + levelOfDetail * dy / 16.0F, smoothedZ + levelOfDetail * dz / 16.0F)
               .method_39415(colour)
               .method_22914(dx, dy, dz),
            lineWidth
         );
      } else {
         VersionUtilsClient.legacySetLineWidthIgnored(
            bufferBuilder.method_22912(lastPosition.x(), lastPosition.y(), lastPosition.z()).method_39415(colour).method_22914(dx, dy, dz), lineWidth
         );
         VersionUtilsClient.legacySetLineWidthIgnored(
            bufferBuilder.method_22912(smoothedX, smoothedY, smoothedZ).method_39415(colour).method_22914(dx, dy, dz), lineWidth
         );
      }

      lastPosition.x = smoothedX;
      lastPosition.y = smoothedY;
      lastPosition.z = smoothedZ;
      return lastPosition;
   }

   @Override
   public void sectionChanged() {
      this.close();
   }

   @Override
   public void close() {
      if (this.vertexData != null) {
         this.vertexData.close();
         this.vertexData = null;
      }
   }
}
