package com.moulberry.axiom.gizmo;

import net.minecraft.class_2350.class_2351;

public sealed interface VisualGizmoTarget
   permits VisualGizmoTarget.Move1D,
   VisualGizmoTarget.Scale1D,
   VisualGizmoTarget.Move2D,
   VisualGizmoTarget.Move3D,
   VisualGizmoTarget.Rotate {
   record Move1D(class_2351 clickedAxis) implements VisualGizmoTarget {
   }

   record Move2D(class_2351 axis) implements VisualGizmoTarget {
   }

   record Move3D() implements VisualGizmoTarget {
   }

   record Rotate(class_2351 axis, float startAngle) implements VisualGizmoTarget {
   }

   record Scale1D(class_2351 clickedAxis) implements VisualGizmoTarget {
   }
}
