package com.railwayteam.railways.content.custom_bogeys.renderer.unified.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ScrollHandle;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.render.SpriteShiftEntry;
import org.joml.AxisAngle4f;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;

class RenderedElement implements Affine<RenderedElement> {
   final Matrix4f pose = new Matrix4f();

   public RenderedElement translate(float x, float y, float z) {
      this.pose.translate(x, y, z);
      return this;
   }

   public RenderedElement rotate(Quaternionfc quaternion) {
      this.pose.rotate(quaternion);
      return this;
   }

   public RenderedElement scale(float factorX, float factorY, float factorZ) {
      this.pose.scale(factorX, factorY, factorZ);
      return this;
   }

   public RenderedElement setTransform(Matrix4f matrix) {
      this.pose.set(matrix);
      return this;
   }

   public RenderedElement setTransform(Pose pose) {
      this.pose.set(pose.pose());
      return this;
   }

   public RenderedElement setTransform(PoseStack stack) {
      return this.setTransform(stack.last());
   }

   public RenderedElement rotateAround(Quaternionfc quaternion, float x, float y, float z) {
      this.pose.rotateAround(quaternion, x, y, z);
      return this;
   }

   public RenderedElement rotateCentered(float radians, float axisX, float axisY, float axisZ) {
      this.pose.translate(0.5F, 0.5F, 0.5F).rotate(radians, axisX, axisY, axisZ).translate(-0.5F, -0.5F, -0.5F);
      return this;
   }

   public RenderedElement rotateXCentered(float radians) {
      this.pose.translate(0.5F, 0.5F, 0.5F).rotateX(radians).translate(-0.5F, -0.5F, -0.5F);
      return this;
   }

   public RenderedElement rotateYCentered(float radians) {
      this.pose.translate(0.5F, 0.5F, 0.5F).rotateY(radians).translate(-0.5F, -0.5F, -0.5F);
      return this;
   }

   public RenderedElement rotateZCentered(float radians) {
      this.pose.translate(0.5F, 0.5F, 0.5F).rotateZ(radians).translate(-0.5F, -0.5F, -0.5F);
      return this;
   }

   public RenderedElement rotate(float radians, float axisX, float axisY, float axisZ) {
      this.pose.rotate(radians, axisX, axisY, axisZ);
      return this;
   }

   public RenderedElement rotate(AxisAngle4f axisAngle) {
      this.pose.rotate(axisAngle);
      return this;
   }

   public RenderedElement rotateX(float radians) {
      this.pose.rotateX(radians);
      return this;
   }

   public RenderedElement rotateY(float radians) {
      this.pose.rotateY(radians);
      return this;
   }

   public RenderedElement rotateZ(float radians) {
      this.pose.rotateZ(radians);
      return this;
   }

   record Multiple(RenderedElement[] elements, PartialModel model) {
   }

   static class Scrolling implements ScrollHandle {
      final RenderedElement element;
      final PartialModel model;
      final SpriteShiftEntry entry;
      float shiftV;

      Scrolling(RenderedElement element, PartialModel model, SpriteShiftEntry entry) {
         this.element = element;
         this.model = model;
         this.entry = entry;
      }

      @Override
      public void scroll(float shiftV) {
         this.shiftV = shiftV;
      }
   }

   record Single(RenderedElement element, PartialModel model) {
   }
}
