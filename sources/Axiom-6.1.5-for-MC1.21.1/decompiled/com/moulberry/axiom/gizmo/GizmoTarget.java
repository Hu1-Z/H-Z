package com.moulberry.axiom.gizmo;

import net.minecraft.class_243;
import net.minecraft.class_2350.class_2351;

public sealed interface GizmoTarget permits GizmoTarget.Move1D, GizmoTarget.Scale1D, GizmoTarget.Move2D, GizmoTarget.Move3D, GizmoTarget.Rotate {
   VisualGizmoTarget toVisual();

   final class Move1D implements GizmoTarget {
      public class_243 vector;
      public class_243 origin;
      public class_2351 clickedAxis;

      public Move1D(class_243 vector, class_243 origin, class_2351 clickedAxis) {
         this.vector = vector;
         this.origin = origin;
         this.clickedAxis = clickedAxis;
      }

      @Override
      public VisualGizmoTarget toVisual() {
         return new VisualGizmoTarget.Move1D(this.clickedAxis);
      }
   }

   final class Move2D implements GizmoTarget {
      public class_243 origin;
      public class_2351 axis;

      public Move2D(class_243 origin, class_2351 axis) {
         this.origin = origin;
         this.axis = axis;
      }

      @Override
      public VisualGizmoTarget toVisual() {
         return new VisualGizmoTarget.Move2D(this.axis);
      }
   }

   final class Move3D implements GizmoTarget {
      float distance;

      public Move3D(float distance) {
         this.distance = distance;
      }

      @Override
      public VisualGizmoTarget toVisual() {
         return new VisualGizmoTarget.Move3D();
      }
   }

   final class Rotate implements GizmoTarget {
      public boolean firstTime = true;
      public float startAngle;
      public class_2351 axis;

      public Rotate(float startAngle, class_2351 axis) {
         this.startAngle = startAngle;
         this.axis = axis;
      }

      @Override
      public VisualGizmoTarget toVisual() {
         return new VisualGizmoTarget.Rotate(this.axis, this.startAngle);
      }
   }

   final class Scale1D implements GizmoTarget {
      public class_243 vector;
      public float clickedLength;
      public class_2351 clickedAxis;

      public Scale1D(class_243 vector, float clickedLength, class_2351 clickedAxis) {
         this.vector = vector;
         this.clickedLength = clickedLength;
         this.clickedAxis = clickedAxis;
      }

      @Override
      public VisualGizmoTarget toVisual() {
         return new VisualGizmoTarget.Scale1D(this.clickedAxis);
      }
   }
}
