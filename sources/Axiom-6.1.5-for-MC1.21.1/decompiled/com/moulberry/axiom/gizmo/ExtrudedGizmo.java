package com.moulberry.axiom.gizmo;

import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.render.renderable.RenderableLine;
import com.moulberry.axiom.utils.RenderHelper;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.Nullable;
import org.joml.Intersectionf;
import org.joml.Vector3f;

public class ExtrudedGizmo implements AutoCloseable {
   private final Vector3f normal;
   private final class_2338 from;
   public final Gizmo extrudeGizmoFrom;
   private RenderableLine renderableLine = new RenderableLine();
   private AxiomVertexData boxVertexData = new AxiomVertexData();
   private float lastBoxSize = 0.0F;

   public ExtrudedGizmo(class_746 player, Gizmo extrudeGizmoFrom) {
      this.normal = player.method_5720().method_46409().mul(-1.0F);
      this.from = extrudeGizmoFrom.getTargetPosition();
      this.extrudeGizmoFrom = extrudeGizmoFrom;
   }

   @Override
   public void close() {
      this.renderableLine.close();
      this.boxVertexData.close();
      this.renderableLine = null;
      this.boxVertexData = null;
   }

   public void render(AxiomWorldRenderContext rc, class_243 lookDirection) {
      class_2338 target = this.getBlockPos(lookDirection);
      if (target != null) {
         class_243 offset = class_243.method_24953(target);
         float distanceMultiplier = (float)rc.position().method_1022(offset) / 20.0F;
         if (distanceMultiplier < 0.5F) {
            distanceMultiplier = 0.5F;
         }

         float boxSize = 0.3F * distanceMultiplier;
         this.renderableLine.render(rc, offset, class_243.method_24953(this.from), -16777216);
         if (this.lastBoxSize != boxSize) {
            this.lastBoxSize = boxSize;
            this.boxVertexData
               .update(
                  class_5596.field_27380, class_290.field_1576, builder -> Shapes.shadedBox(builder, -boxSize, -boxSize, -boxSize, boxSize, boxSize, boxSize)
               );
         }

         class_4587 matrices = rc.poseStack();
         matrices.method_22903();
         matrices.method_22904(offset.field_1352 - rc.x(), offset.field_1351 - rc.y(), offset.field_1350 - rc.z());
         RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.POSITION_COLOR_IGNORE_DEPTH, null, this.boxVertexData.upload());
         RenderHelper.popModelViewStack();
         matrices.method_22909();
      }
   }

   @Nullable
   public class_2338 getBlockPos(class_243 lookDirection) {
      class_746 player = class_310.method_1551().field_1724;
      Vector3f origin = player.method_33571().method_46409();
      Vector3f ray = lookDirection.method_46409();
      Vector3f pointOnPlane = class_243.method_24953(this.from).method_46409();
      float t = Intersectionf.intersectRayPlane(origin, ray, pointOnPlane, this.normal, 1.0E-5F);
      if (t < 0.0F) {
         return null;
      }

      Vector3f intersection = origin.add(ray.mul(t));
      int x = (int)Math.floor(intersection.x);
      int y = (int)Math.floor(intersection.y);
      int z = (int)Math.floor(intersection.z);
      return new class_2338(x, y, z);
   }
}
