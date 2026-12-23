package com.raiiiden.packengine.client.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.packengine.engine.geo.GeoBone;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public record ArmorBonePose(GeoBone bone, Matrix4f pose, Matrix3f normal) {
   public static ArmorBonePose capture(PoseStack stack, GeoBone bone) {
      return new ArmorBonePose(bone, new Matrix4f(stack.last().pose()), new Matrix3f(stack.last().normal()));
   }

   public PoseStack atPivot() {
      PoseStack stack = new PoseStack();
      stack.last().pose().set(this.pose);
      stack.last().normal().set(this.normal);
      stack.translate(this.bone.pivotX / 16.0F, this.bone.pivotY / 16.0F, this.bone.pivotZ / 16.0F);
      return stack;
   }
}
