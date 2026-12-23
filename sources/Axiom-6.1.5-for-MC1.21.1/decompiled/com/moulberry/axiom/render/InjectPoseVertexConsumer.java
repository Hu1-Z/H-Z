package com.moulberry.axiom.render;

import net.minecraft.class_4587;
import net.minecraft.class_4588;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class InjectPoseVertexConsumer implements class_4588 {
   private final Matrix4f pose;
   private final Matrix3f normal;
   private final class_4588 delegate;

   public InjectPoseVertexConsumer(class_4587 poseStack, class_4588 delegate) {
      this.pose = poseStack.method_23760().method_23761();
      this.normal = poseStack.method_23760().method_23762();
      this.delegate = delegate;
   }

   public class_4588 method_22912(float x, float y, float z) {
      Vector4f vector4f = this.pose.transform(new Vector4f(x, y, z, 1.0F));
      return this.delegate.method_22912(vector4f.x, vector4f.y, vector4f.z);
   }

   public class_4588 method_22918(Matrix4f matrix4f, float x, float y, float z) {
      Vector4f vector4f = this.pose.transform(new Vector4f(x, y, z, 1.0F));
      return this.delegate.method_22918(matrix4f, vector4f.x, vector4f.y, vector4f.z);
   }

   public class_4588 method_1336(int r, int g, int b, int a) {
      return this.delegate.method_1336(r, g, b, a);
   }

   public class_4588 method_22913(float u, float v) {
      return this.delegate.method_22913(u, v);
   }

   public class_4588 method_60796(int u, int v) {
      return this.delegate.method_60796(u, v);
   }

   public class_4588 method_22921(int u, int v) {
      return this.delegate.method_22921(u, v);
   }

   public class_4588 method_22914(float x, float y, float z) {
      Vector3f vector3f = this.normal.transform(new Vector3f(x, y, z));
      return this.delegate.method_22914(vector3f.x, vector3f.y, vector3f.z);
   }
}
