package com.moulberry.axiom.render;

import net.minecraft.class_156;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

public record AxiomWorldRenderContext(
   class_4184 rawCameraDontUse,
   class_4587 poseStack,
   float partialTick,
   long nanos,
   class_243 position,
   class_2338 blockPosition,
   float xRot,
   float yRot,
   Quaternionfc rotation,
   Matrix4fc projection
) {
   public AxiomWorldRenderContext(class_4184 camera, float tickDelta, class_4587 poseStack, Matrix4fc projection) {
      this(
         camera,
         poseStack,
         tickDelta,
         class_156.method_648(),
         camera.method_19326(),
         camera.method_19328(),
         camera.method_19329(),
         camera.method_19330(),
         camera.method_23767(),
         projection
      );
   }

   private static class_4587 createPoseStack(Matrix4fc matrix4fc) {
      class_4587 poseStack = new class_4587();
      if (matrix4fc instanceof Matrix4f matrix4f) {
         poseStack.method_34425(matrix4f);
      } else {
         poseStack.method_34425(new Matrix4f(matrix4fc));
      }

      return poseStack;
   }

   public double x() {
      return this.position.field_1352;
   }

   public double y() {
      return this.position.field_1351;
   }

   public double z() {
      return this.position.field_1350;
   }
}
