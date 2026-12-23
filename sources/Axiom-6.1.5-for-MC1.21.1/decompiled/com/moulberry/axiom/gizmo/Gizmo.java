package com.moulberry.axiom.gizmo;

import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.utils.PositionUtils;
import com.moulberry.axiom.utils.RenderHelper;
import java.util.Objects;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_746;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.Nullable;
import org.joml.Intersectiond;
import org.joml.Quaternionf;
import org.joml.Vector2d;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class Gizmo {
   private class_243 targetPositionVec;
   private class_243 interpFromPosition;
   private float interpAmount = 0.0F;
   private long lastTime = 0L;
   private float axisMarkerTime = 0.0F;
   private GizmoTarget clickedTarget = null;
   private GizmoTarget hoveredTarget = null;
   private class_243 offsetFromBlockPos;
   public boolean enableRotation = false;
   public boolean yAxisRotationOnly = false;
   public boolean enableScale = false;
   public float rotationSnapRadians = (float) (Math.PI / 2);
   public boolean enableAxes = true;
   public Quaternionf localRotation = null;
   public int translationSnapping = 1;
   public float minVisualScale = 10.0F;
   public int centerColour = 16777215;
   private float lockedDistanceMultiplier = -1.0F;
   private boolean plusX = true;
   private boolean plusY = true;
   private boolean plusZ = true;
   private boolean targetPlusX = true;
   private boolean targetPlusY = true;
   private boolean targetPlusZ = true;
   private Gizmo.GizmoRotation rotation = null;
   private Gizmo.GizmoScale scale = null;
   private static final AxiomVertexData AXIS_MARKER_VERTICES = new AxiomVertexData();
   private final GizmoAxesVertexDatas axesVertexDatas = new GizmoAxesVertexDatas(new AxiomVertexData(), new AxiomVertexData());
   private GizmoAxesRenderArguments lastAxesRenderArguments = null;
   private static final AxiomVertexData CENTER_BOX_VERTICES = new AxiomVertexData();
   private static final float SELECT_THRESHOLD = (float)Math.cos(Math.toRadians(1.5));
   private static final float TOO_CLOSE_THRESHOLD = (float)Math.cos(Math.toRadians(1.0));
   private static final float SUPER_TOO_CLOSE_THRESHOLD = (float)Math.cos(Math.toRadians(0.35F));

   public Gizmo(class_2338 target) {
      this(target, class_243.field_1353);
   }

   public Gizmo(class_2338 target, class_243 offsetFromBlockPos) {
      this.targetPositionVec = class_243.method_24953(target);
      this.interpFromPosition = class_243.method_24954(target);
      this.offsetFromBlockPos = offsetFromBlockPos;
   }

   public Gizmo(class_243 target) {
      this(target, class_243.field_1353);
   }

   public Gizmo(class_243 target, class_243 offsetFromBlockPos) {
      this.targetPositionVec = target;
      this.interpFromPosition = target.method_1023(0.5, 0.5, 0.5);
      this.offsetFromBlockPos = offsetFromBlockPos;
   }

   public class_2338 getTargetPosition() {
      return class_2338.method_49638(this.targetPositionVec);
   }

   public class_243 getTargetVec() {
      return this.targetPositionVec;
   }

   @Nullable
   public Quaternionf peekRotation() {
      return this.rotation == null ? null : this.rotation.toQuaternion();
   }

   @Nullable
   public Gizmo.GizmoRotation peekGizmoRotation() {
      return this.rotation;
   }

   public Gizmo.GizmoRotation popRotation() {
      if (!this.isGrabbed() && this.rotation != null) {
         Gizmo.GizmoRotation rotation = this.rotation;
         this.rotation = null;
         this.clickedTarget = null;
         return rotation;
      } else {
         return null;
      }
   }

   @Nullable
   public Gizmo.GizmoScale peekScale() {
      return this.scale;
   }

   public Gizmo.GizmoScale popScale() {
      if (!this.isGrabbed() && this.scale != null) {
         Gizmo.GizmoScale scale = this.scale;
         this.scale = null;
         this.clickedTarget = null;
         return scale;
      } else {
         return null;
      }
   }

   public boolean isGrabbed() {
      return this.clickedTarget != null;
   }

   public boolean isScaleGrabbed() {
      return this.clickedTarget instanceof GizmoTarget.Scale1D;
   }

   public boolean isHovered() {
      return this.hoveredTarget != null;
   }

   public boolean isCenterGrabbed() {
      return this.clickedTarget instanceof GizmoTarget.Move3D;
   }

   public boolean isCenterHovered() {
      return this.hoveredTarget instanceof GizmoTarget.Move3D;
   }

   public class_243 snapPosition(class_243 position, boolean increaseSnap, boolean snapX, boolean snapY, boolean snapZ) {
      if (Tool.isShiftDown()) {
         return position;
      }

      double x;
      if (snapX) {
         if (increaseSnap) {
            x = Math.floor(position.field_1352);
         } else {
            x = (double)Math.round((position.field_1352 - 0.5) * this.translationSnapping) / this.translationSnapping;
         }
      } else {
         x = position.field_1352 - 0.5;
      }

      double y;
      if (snapY) {
         if (increaseSnap) {
            y = Math.floor(position.field_1351);
         } else {
            y = (double)Math.round((position.field_1351 - 0.5) * this.translationSnapping) / this.translationSnapping;
         }
      } else {
         y = position.field_1351 - 0.5;
      }

      double z;
      if (snapZ) {
         if (increaseSnap) {
            z = Math.floor(position.field_1350);
         } else {
            z = (double)Math.round((position.field_1350 - 0.5) * this.translationSnapping) / this.translationSnapping;
         }
      } else {
         z = position.field_1350 - 0.5;
      }

      return new class_243(x + 0.5, y + 0.5, z + 0.5);
   }

   public class_243 getLowerCornerOfTargetPosition() {
      return new class_243(this.targetPositionVec.field_1352 - 0.5, this.targetPositionVec.field_1351 - 0.5, this.targetPositionVec.field_1350 - 0.5);
   }

   public class_243 getInterpPosition() {
      return this.interpFromPosition
         .method_35590(this.getLowerCornerOfTargetPosition(), this.interpAmount)
         .method_1031(0.5, 0.5, 0.5)
         .method_1019(this.offsetFromBlockPos);
   }

   public void handleScroll(int xScroll, int yScroll, boolean isCtrlDown, class_243 look) {
      if (look != null) {
         this.axisMarkerTime = 40.0F;
         if (this.clickedTarget == null) {
            class_2350[] directions = PositionUtils.orderedByNearest(look);
            class_2350 mainDirection = directions[0];
            class_2350 secondaryDirection = findSecondaryAxis(directions);
            int translationSnapping = isCtrlDown ? 1 : this.translationSnapping;
            class_243 newPosition = this.targetPositionVec
               .method_43206(mainDirection, (float)yScroll / translationSnapping)
               .method_43206(secondaryDirection, (float)xScroll / translationSnapping);
            this.moveToWithoutChangingAxisTarget(newPosition);
         } else if (this.clickedTarget instanceof GizmoTarget.Move3D move3D) {
            float translationSnapping = isCtrlDown ? 1.0F : this.translationSnapping;
            move3D.distance += yScroll / translationSnapping;
            if (move3D.distance < 1.0F) {
               move3D.distance = 1.0F;
            }
         }
      }
   }

   private void moveToWithoutChangingAxisTarget(class_243 newPos) {
      if (!newPos.equals(this.targetPositionVec)) {
         this.interpFromPosition = this.interpFromPosition.method_35590(this.getLowerCornerOfTargetPosition(), this.interpAmount);
         this.targetPositionVec = newPos;
         this.interpAmount = 0.0F;
      }
   }

   public void moveToVec(class_243 newPosVec) {
      this.moveToWithoutChangingAxisTarget(newPosVec);
      if (this.clickedTarget instanceof GizmoTarget.Move1D move1D) {
         move1D.vector = move1D.vector.method_1019(newPosVec.method_1020(this.targetPositionVec));
      } else if (this.clickedTarget instanceof GizmoTarget.Move2D move2D) {
         move2D.origin = move2D.origin.method_1019(newPosVec.method_1020(this.targetPositionVec));
      }
   }

   public void moveToVecInstantly(class_243 newPosVec) {
      this.moveToVec(newPosVec);
      this.interpAmount = 1.0F;
   }

   public void moveTo(class_2338 newPos) {
      this.moveToVec(class_243.method_24953(newPos));
   }

   public void moveToInstantly(class_2338 newPos) {
      this.moveTo(newPos);
      this.interpAmount = 1.0F;
   }

   public void setAxisDirections(boolean plusX, boolean plusY, boolean plusZ) {
      this.targetPlusX = plusX;
      this.targetPlusY = plusY;
      this.targetPlusZ = plusZ;
   }

   public void setOffset(class_243 offsetFromBlockPos) {
      this.interpFromPosition = this.interpFromPosition.method_35590(this.getLowerCornerOfTargetPosition(), this.interpAmount);
      this.interpAmount = 0.0F;
      class_243 delta = offsetFromBlockPos.method_1020(this.offsetFromBlockPos);
      this.interpFromPosition = this.interpFromPosition.method_1020(delta);
      this.offsetFromBlockPos = offsetFromBlockPos;
   }

   public void setOffsetInstantly(class_243 offsetFromBlockPos) {
      this.offsetFromBlockPos = offsetFromBlockPos;
      this.interpAmount = 1.0F;
   }

   public class_243 getOffset() {
      return this.offsetFromBlockPos;
   }

   private static class_2350 findSecondaryAxis(class_2350[] directions) {
      for (class_2350 direction : directions) {
         switch (direction) {
            case field_11043:
               return class_2350.field_11039;
            case field_11035:
               return class_2350.field_11034;
            case field_11039:
               return class_2350.field_11035;
            case field_11034:
               return class_2350.field_11043;
         }
      }

      return class_2350.field_11043;
   }

   public boolean leftClick() {
      if (this.hoveredTarget == null) {
         return false;
      }

      if (!this.enableAxes) {
         this.enableAxes = true;
      } else {
         this.clickedTarget = this.hoveredTarget;
      }

      return true;
   }

   public void update(long time, class_243 lookDirection, boolean holdingLmb, boolean pressingCtrl, boolean showHover) {
      class_746 player = Objects.requireNonNull(class_310.method_1551().field_1724);
      if (this.enableAxes && EditorUI.isActive() && EditorUI.canProcessKeybinds) {
         class_2350[] directions = class_2350.method_10159(player);
         class_2350 forwards = null;

         for (class_2350 direction : directions) {
            if (direction.method_10166() != class_2351.field_11052) {
               forwards = direction;
               break;
            }
         }

         if (forwards != null) {
            if (Keybinds.NUDGE_FORWARDS.isPressed(true)) {
               this.moveToVecInstantly(this.getTargetVec().method_43206(forwards, 1.0));
            }

            if (Keybinds.NUDGE_BACKWARDS.isPressed(true)) {
               this.moveToVecInstantly(this.getTargetVec().method_43206(forwards.method_10153(), 1.0));
            }

            if (Keybinds.NUDGE_RIGHT.isPressed(true)) {
               this.moveToVecInstantly(this.getTargetVec().method_43206(forwards.method_10170(), 1.0));
            }

            if (Keybinds.NUDGE_LEFT.isPressed(true)) {
               this.moveToVecInstantly(this.getTargetVec().method_43206(forwards.method_10160(), 1.0));
            }
         }

         if (Keybinds.NUDGE_PLUS_Y.isPressed(true)) {
            this.moveToVecInstantly(this.getTargetVec().method_43206(class_2350.field_11036, 1.0));
         }

         if (Keybinds.NUDGE_MINUS_Y.isPressed(true)) {
            this.moveToVecInstantly(this.getTargetVec().method_43206(class_2350.field_11033, 1.0));
         }
      }

      if (!holdingLmb) {
         this.clickedTarget = null;
      }

      if (this.clickedTarget == null) {
         this.lockedDistanceMultiplier = -1.0F;
      } else if (this.lockedDistanceMultiplier < 0.0F) {
         this.lockedDistanceMultiplier = this.getDistanceMultiplier(player.method_33571());
      }

      if (this.clickedTarget != null && lookDirection != null) {
         if (this.clickedTarget instanceof GizmoTarget.Move3D move3D) {
            if (this.axisMarkerTime < 20.0F) {
               this.axisMarkerTime = 20.0F;
            }

            class_243 offset = lookDirection.method_1021(move3D.distance);
            offset = player.method_33571().method_1020(this.offsetFromBlockPos).method_1019(offset);
            this.moveToWithoutChangingAxisTarget(this.snapPosition(offset, pressingCtrl, true, true, true));
         } else if (this.clickedTarget instanceof GizmoTarget.Move1D move1D && this.enableAxes) {
            if (this.axisMarkerTime < 20.0F) {
               this.axisMarkerTime = 20.0F;
            }

            class_243 l1 = player.method_33571().method_1020(this.offsetFromBlockPos);
            class_243 l2 = l1.method_1019(lookDirection.method_1021(2000.0));
            Vector3d intersection = new Vector3d();
            Intersectiond.findClosestPointsLineSegments(
               move1D.origin.field_1352 - move1D.vector.field_1352 * 500.0,
               move1D.origin.field_1351 - move1D.vector.field_1351 * 500.0,
               move1D.origin.field_1350 - move1D.vector.field_1350 * 500.0,
               move1D.origin.field_1352 + move1D.vector.field_1352 * 500.0,
               move1D.origin.field_1351 + move1D.vector.field_1351 * 500.0,
               move1D.origin.field_1350 + move1D.vector.field_1350 * 500.0,
               l1.field_1352,
               l1.field_1351,
               l1.field_1350,
               l2.field_1352,
               l2.field_1351,
               l2.field_1350,
               intersection,
               new Vector3d()
            );
            boolean snapX = move1D.clickedAxis == class_2351.field_11048;
            boolean snapY = move1D.clickedAxis == class_2351.field_11052;
            boolean snapZ = move1D.clickedAxis == class_2351.field_11051;
            this.moveToWithoutChangingAxisTarget(
               this.snapPosition(
                  new class_243(intersection.x - move1D.vector.field_1352, intersection.y - move1D.vector.field_1351, intersection.z - move1D.vector.field_1350),
                  pressingCtrl,
                  snapX,
                  snapY,
                  snapZ
               )
            );
         } else {
            label298:
            if (this.clickedTarget instanceof GizmoTarget.Move2D move2D && this.enableAxes) {
               if (this.axisMarkerTime < 20.0F) {
                  this.axisMarkerTime = 20.0F;
               }

               class_243 l1 = player.method_33571();
               class_243 l2 = l1.method_1019(lookDirection.method_1021(2000.0));
               class_243 targetPositionD = this.targetPositionVec.method_1019(this.offsetFromBlockPos);
               Vector3d intersection = new Vector3d();
               switch (move2D.axis) {
                  case field_11048:
                     Vector3d vector3d = new Vector3d(1.0, 0.0, 0.0);
                     if (this.localRotation != null) {
                        this.localRotation.transform(vector3d);
                     }

                     double planeConstant = vector3d.x * targetPositionD.field_1352
                        + vector3d.y * targetPositionD.field_1351
                        + vector3d.z * targetPositionD.field_1350;
                     if (!Intersectiond.intersectLineSegmentPlane(
                        l1.field_1352,
                        l1.field_1351,
                        l1.field_1350,
                        l2.field_1352,
                        l2.field_1351,
                        l2.field_1350,
                        vector3d.x,
                        vector3d.y,
                        vector3d.z,
                        -planeConstant,
                        intersection
                     )) {
                        break label298;
                     }
                     break;
                  case field_11052:
                     Vector3d vector3d = new Vector3d(0.0, 1.0, 0.0);
                     if (this.localRotation != null) {
                        this.localRotation.transform(vector3d);
                     }

                     double planeConstant = vector3d.x * targetPositionD.field_1352
                        + vector3d.y * targetPositionD.field_1351
                        + vector3d.z * targetPositionD.field_1350;
                     if (!Intersectiond.intersectLineSegmentPlane(
                        l1.field_1352,
                        l1.field_1351,
                        l1.field_1350,
                        l2.field_1352,
                        l2.field_1351,
                        l2.field_1350,
                        vector3d.x,
                        vector3d.y,
                        vector3d.z,
                        -planeConstant,
                        intersection
                     )) {
                        break label298;
                     }
                     break;
                  case field_11051:
                     Vector3d vector3d = new Vector3d(0.0, 0.0, 1.0);
                     if (this.localRotation != null) {
                        this.localRotation.transform(vector3d);
                     }

                     double planeConstant = vector3d.x * targetPositionD.field_1352
                        + vector3d.y * targetPositionD.field_1351
                        + vector3d.z * targetPositionD.field_1350;
                     if (!Intersectiond.intersectLineSegmentPlane(
                        l1.field_1352,
                        l1.field_1351,
                        l1.field_1350,
                        l2.field_1352,
                        l2.field_1351,
                        l2.field_1350,
                        vector3d.x,
                        vector3d.y,
                        vector3d.z,
                        -planeConstant,
                        intersection
                     )) {
                        break label298;
                     }
                     break;
                  default:
                     throw new IncompatibleClassChangeError();
               }

               boolean snapX = move2D.axis != class_2351.field_11048;
               boolean snapY = move2D.axis != class_2351.field_11052;
               boolean snapZ = move2D.axis != class_2351.field_11051;
               this.moveToWithoutChangingAxisTarget(
                  this.snapPosition(
                     new class_243(
                        intersection.x - move2D.origin.field_1352 - this.offsetFromBlockPos.field_1352,
                        intersection.y - move2D.origin.field_1351 - this.offsetFromBlockPos.field_1351,
                        intersection.z - move2D.origin.field_1350 - this.offsetFromBlockPos.field_1350
                     ),
                     pressingCtrl,
                     snapX,
                     snapY,
                     snapZ
                  )
               );
            } else if (this.clickedTarget instanceof GizmoTarget.Rotate rotate && this.enableAxes && this.enableRotation) {
               class_243 l1 = player.method_33571().method_1020(this.offsetFromBlockPos);
               class_243 l2 = l1.method_1019(lookDirection.method_1021(2000.0));
               class_243 targetPositionD = this.targetPositionVec.method_1019(this.offsetFromBlockPos);
               Vector3d intersection = new Vector3d();
               float tau = (float) (Math.PI * 2);
               float snap = pressingCtrl ? Math.max(this.rotationSnapRadians, (float) (Math.PI / 12)) : this.rotationSnapRadians;
               switch (rotate.axis) {
                  case field_11048:
                     Vector3d vector3d = new Vector3d(1.0, 0.0, 0.0);
                     if (this.localRotation != null) {
                        this.localRotation.transform(vector3d);
                     }

                     double planeConstant = vector3d.x * targetPositionD.field_1352
                        + vector3d.y * targetPositionD.field_1351
                        + vector3d.z * targetPositionD.field_1350;
                     if (Intersectiond.intersectLineSegmentPlane(
                        l1.field_1352,
                        l1.field_1351,
                        l1.field_1350,
                        l2.field_1352,
                        l2.field_1351,
                        l2.field_1350,
                        vector3d.x,
                        vector3d.y,
                        vector3d.z,
                        -planeConstant,
                        intersection
                     )) {
                        Vector3d diff = new Vector3d(
                           intersection.x - targetPositionD.field_1352,
                           intersection.y - targetPositionD.field_1351,
                           intersection.z - targetPositionD.field_1350
                        );
                        if (this.localRotation != null) {
                           this.localRotation.transformInverse(diff);
                        }

                        float angle = (float)Math.atan2(diff.z, diff.y);
                        if (rotate.firstTime) {
                           rotate.startAngle = angle;
                           rotate.firstTime = false;
                        } else {
                           float angleFromStart = angle - rotate.startAngle;
                           if (!Tool.isShiftDown()) {
                              angleFromStart = Math.round(angleFromStart / snap) * snap;
                           }

                           angleFromStart %= tau;
                           if (this.rotation != null && this.rotation.axis == class_2351.field_11048) {
                              if (this.rotation.radians <= -tau / 4.0F) {
                                 if (angleFromStart > 0.0F) {
                                    angleFromStart -= tau;
                                 }
                              } else if (this.rotation.radians >= tau / 4.0F) {
                                 if (angleFromStart < 0.0F) {
                                    angleFromStart += tau;
                                 }
                              } else {
                                 if (angleFromStart < -Math.PI) {
                                    angleFromStart += tau;
                                 }

                                 if (angleFromStart > Math.PI) {
                                    angleFromStart -= tau;
                                 }
                              }
                           }

                           this.rotation = new Gizmo.GizmoRotation(class_2351.field_11048, angleFromStart);
                        }
                     }
                     break;
                  case field_11052:
                     Vector3d vector3d = new Vector3d(0.0, 1.0, 0.0);
                     if (this.localRotation != null) {
                        this.localRotation.transform(vector3d);
                     }

                     double planeConstant = vector3d.x * targetPositionD.field_1352
                        + vector3d.y * targetPositionD.field_1351
                        + vector3d.z * targetPositionD.field_1350;
                     if (Intersectiond.intersectLineSegmentPlane(
                        l1.field_1352,
                        l1.field_1351,
                        l1.field_1350,
                        l2.field_1352,
                        l2.field_1351,
                        l2.field_1350,
                        vector3d.x,
                        vector3d.y,
                        vector3d.z,
                        -planeConstant,
                        intersection
                     )) {
                        Vector3d diff = new Vector3d(
                           intersection.x - targetPositionD.field_1352,
                           intersection.y - targetPositionD.field_1351,
                           intersection.z - targetPositionD.field_1350
                        );
                        if (this.localRotation != null) {
                           this.localRotation.transformInverse(diff);
                        }

                        float angle = (float)Math.atan2(diff.x, diff.z);
                        if (rotate.firstTime) {
                           rotate.startAngle = angle;
                           rotate.firstTime = false;
                        } else {
                           float angleFromStart = angle - rotate.startAngle;
                           if (!Tool.isShiftDown()) {
                              angleFromStart = Math.round(angleFromStart / snap) * snap;
                           }

                           angleFromStart %= tau;
                           if (this.rotation != null && this.rotation.axis == class_2351.field_11052) {
                              if (this.rotation.radians <= -tau / 4.0F) {
                                 if (angleFromStart > 0.0F) {
                                    angleFromStart -= tau;
                                 }
                              } else if (this.rotation.radians >= tau / 4.0F) {
                                 if (angleFromStart < 0.0F) {
                                    angleFromStart += tau;
                                 }
                              } else {
                                 if (angleFromStart < -Math.PI) {
                                    angleFromStart += tau;
                                 }

                                 if (angleFromStart > Math.PI) {
                                    angleFromStart -= tau;
                                 }
                              }
                           }

                           this.rotation = new Gizmo.GizmoRotation(class_2351.field_11052, angleFromStart);
                        }
                     }
                     break;
                  case field_11051:
                     Vector3d vector3d = new Vector3d(0.0, 0.0, 1.0);
                     if (this.localRotation != null) {
                        this.localRotation.transform(vector3d);
                     }

                     double planeConstant = vector3d.x * targetPositionD.field_1352
                        + vector3d.y * targetPositionD.field_1351
                        + vector3d.z * targetPositionD.field_1350;
                     if (Intersectiond.intersectLineSegmentPlane(
                        l1.field_1352,
                        l1.field_1351,
                        l1.field_1350,
                        l2.field_1352,
                        l2.field_1351,
                        l2.field_1350,
                        vector3d.x,
                        vector3d.y,
                        vector3d.z,
                        -planeConstant,
                        intersection
                     )) {
                        Vector3d diff = new Vector3d(
                           intersection.x - targetPositionD.field_1352,
                           intersection.y - targetPositionD.field_1351,
                           intersection.z - targetPositionD.field_1350
                        );
                        if (this.localRotation != null) {
                           this.localRotation.transformInverse(diff);
                        }

                        float angle = (float)Math.atan2(diff.y, diff.x);
                        if (rotate.firstTime) {
                           rotate.startAngle = angle;
                           rotate.firstTime = false;
                        } else {
                           float angleFromStart = angle - rotate.startAngle;
                           if (!Tool.isShiftDown()) {
                              angleFromStart = Math.round(angleFromStart / snap) * snap;
                           }

                           angleFromStart %= tau;
                           if (this.rotation != null && this.rotation.axis == class_2351.field_11051) {
                              if (this.rotation.radians < -tau / 4.0F) {
                                 if (angleFromStart > 0.0F) {
                                    angleFromStart -= tau;
                                 }
                              } else if (this.rotation.radians > tau / 4.0F) {
                                 if (angleFromStart < 0.0F) {
                                    angleFromStart += tau;
                                 }
                              } else {
                                 if (angleFromStart < -Math.PI) {
                                    angleFromStart += tau;
                                 }

                                 if (angleFromStart > Math.PI) {
                                    angleFromStart -= tau;
                                 }
                              }
                           }

                           this.rotation = new Gizmo.GizmoRotation(class_2351.field_11051, angleFromStart);
                        }
                     }
               }
            } else if (this.clickedTarget instanceof GizmoTarget.Scale1D scale1D && this.enableAxes && this.enableScale) {
               class_243 target = this.targetPositionVec;
               class_243 l1 = player.method_33571().method_1020(this.offsetFromBlockPos);
               class_243 l2 = l1.method_1019(lookDirection.method_1021(2000.0));
               Vector3d intersection = new Vector3d();
               Intersectiond.findClosestPointsLineSegments(
                  target.field_1352 - scale1D.vector.field_1352 * 500.0,
                  target.field_1351 - scale1D.vector.field_1351 * 500.0,
                  target.field_1350 - scale1D.vector.field_1350 * 500.0,
                  target.field_1352 + scale1D.vector.field_1352 * 500.0,
                  target.field_1351 + scale1D.vector.field_1351 * 500.0,
                  target.field_1350 + scale1D.vector.field_1350 * 500.0,
                  l1.field_1352,
                  l1.field_1351,
                  l1.field_1350,
                  l2.field_1352,
                  l2.field_1351,
                  l2.field_1350,
                  intersection,
                  new Vector3d()
               );
               double distanceToCenter = intersection.distance(target.field_1352, target.field_1351, target.field_1350);
               this.scale = new Gizmo.GizmoScale(scale1D.clickedAxis, pressingCtrl, (float)(distanceToCenter / scale1D.clickedLength));
            } else {
               this.hoveredTarget = this.clickedTarget = null;
            }
         }
      } else if (showHover && lookDirection != null) {
         this.hoveredTarget = this.calculateAxisTarget(lookDirection);
         this.plusX = this.targetPlusX;
         this.plusY = this.targetPlusY;
         this.plusZ = this.targetPlusZ;
      } else if (lookDirection != null) {
         this.hoveredTarget = null;
         this.plusX = this.targetPlusX;
         this.plusY = this.targetPlusY;
         this.plusZ = this.targetPlusZ;
      }

      if (this.lastTime < time) {
         float delta = (float)(time - this.lastTime) / 1000000.0F / 50.0F;
         this.axisMarkerTime -= delta;
         if (this.axisMarkerTime < 0.0F) {
            this.axisMarkerTime = 0.0F;
         }

         this.interpAmount += delta;
         if (this.interpAmount > 1.0F) {
            this.interpAmount = 1.0F;
         }
      }

      this.lastTime = time;
   }

   public void render(AxiomWorldRenderContext rc, boolean pressedCtrl) {
      class_243 renderPos = this.interpFromPosition.method_35590(this.getLowerCornerOfTargetPosition(), this.interpAmount);
      renderPos = renderPos.method_1019(this.offsetFromBlockPos);
      rc.poseStack().method_22903();
      rc.poseStack().method_22904(renderPos.method_10216() + 0.5 - rc.x(), renderPos.method_10214() + 0.5 - rc.y(), renderPos.method_10215() + 0.5 - rc.z());
      if (this.localRotation != null) {
         rc.poseStack().method_22907(this.localRotation);
      }

      if (this.axisMarkerTime > 0.0F) {
         this.renderAxisMarkers(rc.poseStack());
      }

      this.renderPlacementHandles(rc, pressedCtrl);
      rc.poseStack().method_22909();
   }

   private void renderAxisMarkers(class_4587 matrices) {
      if (AXIS_MARKER_VERTICES.isEmpty()) {
         synchronized (AXIS_MARKER_VERTICES) {
            if (AXIS_MARKER_VERTICES.isEmpty()) {
               AXIS_MARKER_VERTICES.update(class_5596.field_27377, class_290.field_29337, builder -> {
                  this.buildAxisMarker(builder, 1, 0, 0);
                  this.buildAxisMarker(builder, 0, 1, 0);
                  this.buildAxisMarker(builder, 0, 0, 1);
               });
            }
         }
      }

      float opacity = 1.0F;
      if (this.axisMarkerTime < 10.0F) {
         opacity = this.axisMarkerTime / 10.0F;
      }

      RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, opacity);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, AXIS_MARKER_VERTICES.upload());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.popModelViewStack();
   }

   private void buildAxisMarker(class_4588 builder, int r, int g, int b) {
      for (int i = -5; i <= 4; i++) {
         int p1 = i * 20;
         int p2 = (i + 1) * 20;
         float a1 = i == -5 ? 0.0F : 1.0F;
         float a2 = i == 4 ? 0.0F : 1.0F;
         VersionUtilsClient.legacySetLineWidthIgnored(
            builder.method_22912(p1 * r, p1 * g, p1 * b).method_22915(r, g, b, a1).method_22914(r, g, b), RenderHelper.baseLineWidth
         );
         VersionUtilsClient.legacySetLineWidthIgnored(
            builder.method_22912(p2 * r, p2 * g, p2 * b).method_22915(r, g, b, a2).method_22914(r, g, b), RenderHelper.baseLineWidth
         );
      }
   }

   private float getDistanceMultiplier(class_243 cameraPosition) {
      if (this.lockedDistanceMultiplier > 0.5F) {
         return this.lockedDistanceMultiplier;
      }

      float distanceMultiplier = (float)cameraPosition.method_1022(this.targetPositionVec);
      if (distanceMultiplier < this.minVisualScale) {
         distanceMultiplier = this.minVisualScale;
      }

      return distanceMultiplier / 20.0F;
   }

   private void renderPlacementHandles(AxiomWorldRenderContext rc, boolean pressedCtrl) {
      class_4587 matrices = rc.poseStack();
      float distanceMultiplier = this.getDistanceMultiplier(rc.position());
      matrices.method_22903();
      matrices.method_22905(distanceMultiplier, distanceMultiplier, distanceMultiplier);
      RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
      if (this.enableAxes) {
         boolean clickedAny = this.clickedTarget != null;
         boolean clickAnyAxis = this.clickedTarget instanceof GizmoTarget.Move1D || this.clickedTarget instanceof GizmoTarget.Move2D;
         boolean clickAny2D = this.clickedTarget instanceof GizmoTarget.Move2D;
         boolean clickAnyRot = this.clickedTarget instanceof GizmoTarget.Rotate;
         boolean clickAnyScale = this.clickedTarget instanceof GizmoTarget.Scale1D;
         boolean showMove = clickAnyAxis || !clickedAny;
         boolean showRotate = this.enableRotation && (clickAnyRot || !clickedAny);
         boolean showRotationFan = this.enableRotation && clickAnyRot && this.rotation != null;
         boolean showMove2D = clickAny2D || !clickedAny;
         boolean showScale = this.enableScale && (clickAnyScale || !clickedAny);
         GizmoAxesRenderArguments.RotationArgs rotationArgs = null;
         if (showRotate) {
            class_243 deltaToCamera = this.targetPositionVec.method_1020(rc.position()).method_1029();
            deltaToCamera = new class_243(
                  Math.round(deltaToCamera.field_1352 * 100.0) / 100.0,
                  Math.round(deltaToCamera.field_1351 * 100.0) / 100.0,
                  Math.round(deltaToCamera.field_1350 * 100.0) / 100.0
               )
               .method_1029();
            rotationArgs = new GizmoAxesRenderArguments.RotationArgs(
               deltaToCamera,
               this.yAxisRotationOnly,
               this.localRotation == null ? null : new Quaternionf(this.localRotation),
               this.rotation == null ? 0.0F : this.rotation.radians
            );
         }

         GizmoAxesRenderArguments.ScalingArgs scalingArgs = null;
         if (showScale && this.scale != null) {
            scalingArgs = new GizmoAxesRenderArguments.ScalingArgs(this.scale.scale, pressedCtrl);
         }

         GizmoAxesRenderArguments renderArguments = new GizmoAxesRenderArguments(
            showMove,
            rotationArgs,
            showRotationFan,
            showMove2D,
            showScale,
            scalingArgs,
            this.plusX,
            this.plusY,
            this.plusZ,
            this.clickedTarget == null ? null : this.clickedTarget.toVisual(),
            this.hoveredTarget == null ? null : this.hoveredTarget.toVisual(),
            RenderHelper.baseLineWidth * 1.5F
         );
         if (!Objects.equals(this.lastAxesRenderArguments, renderArguments)) {
            this.lastAxesRenderArguments = renderArguments;
            renderArguments.update(this.axesVertexDatas);
         }

         AxiomRenderer.setLineWidthLegacy(RenderHelper.baseLineWidth * 1.5F);
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.GIZMO_POSITION_COLOR, null, this.axesVertexDatas.positionColor().upload());
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.GIZMO_LINES, null, this.axesVertexDatas.lines().upload());
         AxiomRenderer.setLineWidthLegacy(RenderHelper.baseLineWidth);
      }

      if (CENTER_BOX_VERTICES.isEmpty()) {
         synchronized (CENTER_BOX_VERTICES) {
            if (CENTER_BOX_VERTICES.isEmpty()) {
               CENTER_BOX_VERTICES.update(
                  class_5596.field_27380, class_290.field_1576, builder -> Shapes.shadedBox(builder, -0.3F, -0.3F, -0.3F, 0.3F, 0.3F, 0.3F)
               );
            }
         }
      }

      float alpha = this.hoveredTarget instanceof GizmoTarget.Move3D ? 1.0F : 0.5F;
      float red = (this.centerColour >> 16 & 0xFF) / 255.0F;
      float green = (this.centerColour >> 8 & 0xFF) / 255.0F;
      float blue = (this.centerColour & 0xFF) / 255.0F;
      AxiomRenderer.setShaderColour(red, green, blue, alpha);
      AxiomRenderer.renderPipeline(AxiomRenderPipelines.GIZMO_POSITION_COLOR, null, CENTER_BOX_VERTICES.upload());
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.popModelViewStack();
      matrices.method_22909();
   }

   private GizmoTarget calculateAxisTarget(class_243 lookDirection) {
      class_746 player = class_310.method_1551().field_1724;
      if (player == null) {
         return null;
      }

      class_243 targetPositionD = this.targetPositionVec.method_1019(this.offsetFromBlockPos);
      float distanceMultiplier = this.getDistanceMultiplier(player.method_33571());
      float axisLen = 4.0F * distanceMultiplier;
      float boxSize = 0.3F * distanceMultiplier;
      class_243 b1 = targetPositionD.method_1031(-boxSize * 1.1F, -boxSize * 1.1F, -boxSize * 1.1F);
      class_243 b2 = targetPositionD.method_1031(boxSize * 1.1F, boxSize * 1.1F, boxSize * 1.1F);
      class_243 l1 = player.method_33571();
      class_243 l2 = l1.method_1019(lookDirection.method_1021(2000.0));
      Vector3d r1 = new Vector3d(
         l1.field_1352 - targetPositionD.field_1352, l1.field_1351 - targetPositionD.field_1351, l1.field_1350 - targetPositionD.field_1350
      );
      if (this.localRotation != null) {
         this.localRotation.transformInverse(r1);
      }

      r1.add(targetPositionD.field_1352, targetPositionD.field_1351, targetPositionD.field_1350);
      Vector3d r2 = new Vector3d(
         l2.field_1352 - targetPositionD.field_1352, l2.field_1351 - targetPositionD.field_1351, l2.field_1350 - targetPositionD.field_1350
      );
      if (this.localRotation != null) {
         this.localRotation.transformInverse(r2);
      }

      r2.add(targetPositionD.field_1352, targetPositionD.field_1351, targetPositionD.field_1350);
      int mX = this.plusX ? 1 : -1;
      int mY = this.plusY ? 1 : -1;
      int mZ = this.plusZ ? 1 : -1;
      if (Intersectiond.intersectLineSegmentAab(
            r1.x, r1.y, r1.z, r2.x, r2.y, r2.z, b1.field_1352, b1.field_1351, b1.field_1350, b2.field_1352, b2.field_1351, b2.field_1350, new Vector2d()
         )
         != -1) {
         float distance = (float)Math.sqrt(player.method_5707(targetPositionD.method_1031(0.0, -player.method_5751(), 0.0)));
         return new GizmoTarget.Move3D(distance);
      }

      if (this.enableAxes) {
         if (this.enableScale) {
            class_2351 axis = null;
            float offset = axisLen + 2.0F * axisLen / 5.0F;
            if (Intersectiond.intersectLineSegmentAab(
                  r1.x,
                  r1.y,
                  r1.z,
                  r2.x,
                  r2.y,
                  r2.z,
                  b1.field_1352 + mX * offset,
                  b1.field_1351,
                  b1.field_1350,
                  b2.field_1352 + mX * offset,
                  b2.field_1351,
                  b2.field_1350,
                  new Vector2d()
               )
               != -1) {
               axis = class_2351.field_11048;
            } else if (Intersectiond.intersectLineSegmentAab(
                  r1.x,
                  r1.y,
                  r1.z,
                  r2.x,
                  r2.y,
                  r2.z,
                  b1.field_1352,
                  b1.field_1351 + mY * offset,
                  b1.field_1350,
                  b2.field_1352,
                  b2.field_1351 + mY * offset,
                  b2.field_1350,
                  new Vector2d()
               )
               != -1) {
               axis = class_2351.field_11052;
            } else if (Intersectiond.intersectLineSegmentAab(
                  r1.x,
                  r1.y,
                  r1.z,
                  r2.x,
                  r2.y,
                  r2.z,
                  b1.field_1352,
                  b1.field_1351,
                  b1.field_1350 + mZ * offset,
                  b2.field_1352,
                  b2.field_1351,
                  b2.field_1350 + mZ * offset,
                  new Vector2d()
               )
               != -1) {
               axis = class_2351.field_11051;
            }

            if (axis != null) {
               Vector3f vector3f = new Vector3f(axis.method_10173(1, 0, 0), axis.method_10173(0, 1, 0), axis.method_10173(0, 0, 1));
               if (this.localRotation != null) {
                  this.localRotation.transform(vector3f);
               }

               Vector3d intersection = new Vector3d();
               Intersectiond.findClosestPointsLineSegments(
                  targetPositionD.field_1352 - vector3f.x * 500.0F,
                  targetPositionD.field_1351 - vector3f.y * 500.0F,
                  targetPositionD.field_1350 - vector3f.z * 500.0F,
                  targetPositionD.field_1352 + vector3f.x * 500.0F,
                  targetPositionD.field_1351 + vector3f.y * 500.0F,
                  targetPositionD.field_1350 + vector3f.z * 500.0F,
                  l1.field_1352,
                  l1.field_1351,
                  l1.field_1350,
                  l2.field_1352,
                  l2.field_1351,
                  l2.field_1350,
                  intersection,
                  new Vector3d()
               );
               double distanceToCenter = intersection.distance(targetPositionD.field_1352, targetPositionD.field_1351, targetPositionD.field_1350);
               return new GizmoTarget.Scale1D(new class_243(vector3f), (float)distanceToCenter, axis);
            }
         }

         float mX1 = this.plusX ? 5.5F : -8.5F;
         float mY1 = this.plusY ? 5.5F : -8.5F;
         float mZ1 = this.plusZ ? 5.5F : -8.5F;
         float mX2 = this.plusX ? 8.5F : -5.5F;
         float mY2 = this.plusY ? 8.5F : -5.5F;
         float mZ2 = this.plusZ ? 8.5F : -5.5F;
         b1 = targetPositionD.method_1031(0.0, mY1 * boxSize, mZ1 * boxSize);
         b2 = targetPositionD.method_1031(0.0, mY2 * boxSize, mZ2 * boxSize);
         Vector2d result = new Vector2d();
         if (Intersectiond.intersectLineSegmentAab(
               r1.x, r1.y, r1.z, r2.x, r2.y, r2.z, b1.field_1352, b1.field_1351, b1.field_1350, b2.field_1352, b2.field_1351, b2.field_1350, result
            )
            != -1) {
            class_243 origin = l1.method_1019(l2.method_1020(l1).method_18805(result.x, result.x, result.x)).method_1020(targetPositionD);
            return new GizmoTarget.Move2D(origin, class_2351.field_11048);
         }

         b1 = targetPositionD.method_1031(mX1 * boxSize, 0.0, mZ1 * boxSize);
         b2 = targetPositionD.method_1031(mX2 * boxSize, 0.0, mZ2 * boxSize);
         if (Intersectiond.intersectLineSegmentAab(
               r1.x, r1.y, r1.z, r2.x, r2.y, r2.z, b1.field_1352, b1.field_1351, b1.field_1350, b2.field_1352, b2.field_1351, b2.field_1350, result
            )
            != -1) {
            class_243 origin = l1.method_1019(l2.method_1020(l1).method_18805(result.x, result.x, result.x)).method_1020(targetPositionD);
            return new GizmoTarget.Move2D(origin, class_2351.field_11052);
         }

         b1 = targetPositionD.method_1031(mX1 * boxSize, mY1 * boxSize, 0.0);
         b2 = targetPositionD.method_1031(mX2 * boxSize, mY2 * boxSize, 0.0);
         if (Intersectiond.intersectLineSegmentAab(
               r1.x, r1.y, r1.z, r2.x, r2.y, r2.z, b1.field_1352, b1.field_1351, b1.field_1350, b2.field_1352, b2.field_1351, b2.field_1350, result
            )
            != -1) {
            class_243 origin = l1.method_1019(l2.method_1020(l1).method_18805(result.x, result.x, result.x)).method_1020(targetPositionD);
            return new GizmoTarget.Move2D(origin, class_2351.field_11051);
         }

         float closestDot = 0.0F;
         Vector3d closestIntersectionDir = null;
         Vector3d xIntersection = new Vector3d();
         Vector3d yIntersection = new Vector3d();
         Vector3d zIntersection = new Vector3d();
         int intersectionId = -1;
         Vector3d intersection = null;
         class_2351 clickedAxis = null;
         Vector3d vector = new Vector3d((this.plusX ? 1.3F : -1.3F) * axisLen, 0.0, 0.0);
         if (this.localRotation != null) {
            this.localRotation.transform(vector);
         }

         Intersectiond.findClosestPointsLineSegments(
            targetPositionD.field_1352,
            targetPositionD.field_1351,
            targetPositionD.field_1350,
            targetPositionD.field_1352 + vector.x,
            targetPositionD.field_1351 + vector.y,
            targetPositionD.field_1350 + vector.z,
            l1.field_1352,
            l1.field_1351,
            l1.field_1350,
            l2.field_1352,
            l2.field_1351,
            l2.field_1350,
            xIntersection,
            new Vector3d()
         );
         Vector3d xIntersectionDir = xIntersection.sub(l1.field_1352, l1.field_1351, l1.field_1350, new Vector3d()).normalize();
         float dotX = (float)xIntersectionDir.dot(lookDirection.field_1352, lookDirection.field_1351, lookDirection.field_1350);
         if (dotX >= SELECT_THRESHOLD) {
            intersection = new Vector3d(xIntersection);
            closestIntersectionDir = xIntersectionDir;
            closestDot = dotX;
            intersectionId = 0;
            clickedAxis = class_2351.field_11048;
         }

         vector.set(0.0, (this.plusY ? 1.3F : -1.3F) * axisLen, 0.0);
         if (this.localRotation != null) {
            this.localRotation.transform(vector);
         }

         Intersectiond.findClosestPointsLineSegments(
            targetPositionD.field_1352,
            targetPositionD.field_1351,
            targetPositionD.field_1350,
            targetPositionD.field_1352 + vector.x,
            targetPositionD.field_1351 + vector.y,
            targetPositionD.field_1350 + vector.z,
            l1.field_1352,
            l1.field_1351,
            l1.field_1350,
            l2.field_1352,
            l2.field_1351,
            l2.field_1350,
            yIntersection,
            new Vector3d()
         );
         Vector3d yIntersectionDir = yIntersection.sub(l1.field_1352, l1.field_1351, l1.field_1350, new Vector3d()).normalize();
         float dotY = (float)yIntersectionDir.dot(lookDirection.field_1352, lookDirection.field_1351, lookDirection.field_1350);
         if (this.shouldSelectHandle(closestIntersectionDir, intersection, closestDot, yIntersectionDir, yIntersection, dotY, l1)) {
            intersection = new Vector3d(yIntersection);
            closestIntersectionDir = yIntersectionDir;
            closestDot = dotY;
            intersectionId = 0;
            clickedAxis = class_2351.field_11052;
         }

         vector.set(0.0, 0.0, (this.plusZ ? 1.3F : -1.3F) * axisLen);
         if (this.localRotation != null) {
            this.localRotation.transform(vector);
         }

         Intersectiond.findClosestPointsLineSegments(
            targetPositionD.field_1352,
            targetPositionD.field_1351,
            targetPositionD.field_1350,
            targetPositionD.field_1352 + vector.x,
            targetPositionD.field_1351 + vector.y,
            targetPositionD.field_1350 + vector.z,
            l1.field_1352,
            l1.field_1351,
            l1.field_1350,
            l2.field_1352,
            l2.field_1351,
            l2.field_1350,
            zIntersection,
            new Vector3d()
         );
         Vector3d zIntersectionDir = zIntersection.sub(l1.field_1352, l1.field_1351, l1.field_1350, new Vector3d()).normalize();
         float dotZ = (float)zIntersectionDir.dot(lookDirection.field_1352, lookDirection.field_1351, lookDirection.field_1350);
         if (this.shouldSelectHandle(closestIntersectionDir, intersection, closestDot, zIntersectionDir, zIntersection, dotZ, l1)) {
            intersection = new Vector3d(zIntersection);
            closestIntersectionDir = zIntersectionDir;
            closestDot = dotZ;
            intersectionId = 0;
            clickedAxis = class_2351.field_11051;
         }

         if (this.enableRotation) {
            double xIntersectionMin = Double.MAX_VALUE;
            double yIntersectionMin = Double.MAX_VALUE;
            double zIntersectionMin = Double.MAX_VALUE;
            Vector3d xIntersectionNew = new Vector3d();
            Vector3d yIntersectionNew = new Vector3d();
            Vector3d zIntersectionNew = new Vector3d();
            Vector3d vector1 = new Vector3d();
            Vector3d vector2 = new Vector3d();
            class_243 cameraPosition = class_310.method_1551().field_1719.method_33571();
            class_243 target = this.targetPositionVec;
            class_243 deltaToCamera = target.method_1020(cameraPosition);
            class_243 offsetTarget = target.method_1019(deltaToCamera.method_1021(0.05));
            deltaToCamera = deltaToCamera.method_1029();
            double planarK = offsetTarget.field_1352 * deltaToCamera.field_1352
               + offsetTarget.field_1351 * deltaToCamera.field_1351
               + offsetTarget.field_1350 * deltaToCamera.field_1350;

            for (int t = 0; t < 32; t++) {
               float x1 = 5.0F * distanceMultiplier * class_3532.method_15374((float)(t * Math.PI * 2.0 / 32.0));
               float x2 = 5.0F * distanceMultiplier * class_3532.method_15374((float)((t + 1) * Math.PI * 2.0 / 32.0));
               float z1 = 5.0F * distanceMultiplier * class_3532.method_15362((float)(t * Math.PI * 2.0 / 32.0));
               float z2 = 5.0F * distanceMultiplier * class_3532.method_15362((float)((t + 1) * Math.PI * 2.0 / 32.0));
               if (!this.yAxisRotationOnly) {
                  vector1.set(0.0, x1, z1);
                  vector2.set(0.0, x2, z2);
                  if (this.localRotation != null) {
                     this.localRotation.transform(vector1);
                     this.localRotation.transform(vector2);
                  }

                  double xIntersectionDist = Intersectiond.findClosestPointsLineSegments(
                     targetPositionD.field_1352 + vector1.x,
                     targetPositionD.field_1351 + vector1.y,
                     targetPositionD.field_1350 + vector1.z,
                     targetPositionD.field_1352 + vector2.x,
                     targetPositionD.field_1351 + vector2.y,
                     targetPositionD.field_1350 + vector2.z,
                     l1.field_1352,
                     l1.field_1351,
                     l1.field_1350,
                     l2.field_1352,
                     l2.field_1351,
                     l2.field_1350,
                     xIntersectionNew,
                     new Vector3d()
                  );
                  if (xIntersectionNew.x * deltaToCamera.field_1352
                           + xIntersectionNew.y * deltaToCamera.field_1351
                           + xIntersectionNew.z * deltaToCamera.field_1350
                        < planarK
                     && xIntersectionDist < xIntersectionMin) {
                     xIntersectionMin = xIntersectionDist;
                     xIntersection = new Vector3d(xIntersectionNew);
                  }
               }

               vector1.set(x1, 0.0, z1);
               vector2.set(x2, 0.0, z2);
               if (this.localRotation != null) {
                  this.localRotation.transform(vector1);
                  this.localRotation.transform(vector2);
               }

               double yIntersectionDist = Intersectiond.findClosestPointsLineSegments(
                  targetPositionD.field_1352 + vector1.x,
                  targetPositionD.field_1351 + vector1.y,
                  targetPositionD.field_1350 + vector1.z,
                  targetPositionD.field_1352 + vector2.x,
                  targetPositionD.field_1351 + vector2.y,
                  targetPositionD.field_1350 + vector2.z,
                  l1.field_1352,
                  l1.field_1351,
                  l1.field_1350,
                  l2.field_1352,
                  l2.field_1351,
                  l2.field_1350,
                  yIntersectionNew,
                  new Vector3d()
               );
               if (yIntersectionNew.x * deltaToCamera.field_1352
                        + yIntersectionNew.y * deltaToCamera.field_1351
                        + yIntersectionNew.z * deltaToCamera.field_1350
                     < planarK
                  && yIntersectionDist < yIntersectionMin) {
                  yIntersectionMin = yIntersectionDist;
                  yIntersection = new Vector3d(yIntersectionNew);
               }

               if (!this.yAxisRotationOnly) {
                  vector1.set(x1, z1, 0.0);
                  vector2.set(x2, z2, 0.0);
                  if (this.localRotation != null) {
                     this.localRotation.transform(vector1);
                     this.localRotation.transform(vector2);
                  }

                  double zIntersectionDist = Intersectiond.findClosestPointsLineSegments(
                     targetPositionD.field_1352 + vector1.x,
                     targetPositionD.field_1351 + vector1.y,
                     targetPositionD.field_1350 + vector1.z,
                     targetPositionD.field_1352 + vector2.x,
                     targetPositionD.field_1351 + vector2.y,
                     targetPositionD.field_1350 + vector2.z,
                     l1.field_1352,
                     l1.field_1351,
                     l1.field_1350,
                     l2.field_1352,
                     l2.field_1351,
                     l2.field_1350,
                     zIntersectionNew,
                     new Vector3d()
                  );
                  if (zIntersectionNew.x * deltaToCamera.field_1352
                           + zIntersectionNew.y * deltaToCamera.field_1351
                           + zIntersectionNew.z * deltaToCamera.field_1350
                        < planarK
                     && zIntersectionDist < zIntersectionMin) {
                     zIntersectionMin = zIntersectionDist;
                     zIntersection = new Vector3d(zIntersectionNew);
                  }
               }
            }

            Vector3d toIntersection = xIntersection.sub(l1.field_1352, l1.field_1351, l1.field_1350, new Vector3d()).normalize();
            float dot = (float)toIntersection.dot(lookDirection.field_1352, lookDirection.field_1351, lookDirection.field_1350);
            if (this.shouldSelectHandle(closestIntersectionDir, intersection, closestDot, toIntersection, xIntersection, dot, l1)) {
               intersection = xIntersection;
               closestIntersectionDir = toIntersection;
               closestDot = dot;
               intersectionId = 1;
            }

            toIntersection = yIntersection.sub(l1.field_1352, l1.field_1351, l1.field_1350, new Vector3d()).normalize();
            dot = (float)toIntersection.dot(lookDirection.field_1352, lookDirection.field_1351, lookDirection.field_1350);
            if (this.shouldSelectHandle(closestIntersectionDir, intersection, closestDot, toIntersection, yIntersection, dot, l1)) {
               intersection = yIntersection;
               closestIntersectionDir = toIntersection;
               closestDot = dot;
               intersectionId = 2;
            }

            toIntersection = zIntersection.sub(l1.field_1352, l1.field_1351, l1.field_1350, new Vector3d()).normalize();
            dot = (float)toIntersection.dot(lookDirection.field_1352, lookDirection.field_1351, lookDirection.field_1350);
            if (this.shouldSelectHandle(closestIntersectionDir, intersection, closestDot, toIntersection, zIntersection, dot, l1)) {
               intersection = zIntersection;
               intersectionId = 3;
            }
         }

         if (intersection != null) {
            if (intersectionId == 0) {
               return new GizmoTarget.Move1D(
                  new class_243(intersection.x, intersection.y, intersection.z).method_1020(targetPositionD), this.targetPositionVec, clickedAxis
               );
            }

            Vector3d diff = new Vector3d(
               intersection.x - targetPositionD.field_1352, intersection.y - targetPositionD.field_1351, intersection.z - targetPositionD.field_1350
            );
            if (this.localRotation != null) {
               this.localRotation.transformInverse(diff);
            }

            if (intersectionId == 1 && !this.yAxisRotationOnly) {
               return new GizmoTarget.Rotate((float)Math.atan2(diff.z, diff.y), class_2351.field_11048);
            }

            if (intersectionId == 2) {
               return new GizmoTarget.Rotate((float)Math.atan2(diff.x, diff.z), class_2351.field_11052);
            }

            if (intersectionId == 3 && !this.yAxisRotationOnly) {
               return new GizmoTarget.Rotate((float)Math.atan2(diff.y, diff.x), class_2351.field_11051);
            }
         }
      }

      return null;
   }

   private boolean shouldSelectHandle(
      Vector3d closestIntersectionDir,
      Vector3d closestIntersection,
      float closestDot,
      Vector3d newIntersectionDir,
      Vector3d newIntersection,
      float newDot,
      class_243 origin
   ) {
      if (newDot < SELECT_THRESHOLD) {
         return false;
      }

      if (closestIntersectionDir != null) {
         double tooCloseDot = closestIntersectionDir.dot(newIntersectionDir);
         if (tooCloseDot > SUPER_TOO_CLOSE_THRESHOLD) {
            return newIntersection.distanceSquared(origin.field_1352, origin.field_1351, origin.field_1350)
               < closestIntersection.distanceSquared(origin.field_1352, origin.field_1351, origin.field_1350);
         }

         if (tooCloseDot > TOO_CLOSE_THRESHOLD) {
            double tooCloseFactor = (tooCloseDot - TOO_CLOSE_THRESHOLD) / (SUPER_TOO_CLOSE_THRESHOLD - TOO_CLOSE_THRESHOLD);
            if (newIntersection.distanceSquared(origin.field_1352, origin.field_1351, origin.field_1350)
               < closestIntersection.distanceSquared(origin.field_1352, origin.field_1351, origin.field_1350)) {
               newDot = 1.0F - (1.0F - newDot) * (1.0F - (float)tooCloseFactor);
            } else {
               closestDot = 1.0F - (1.0F - closestDot) * (1.0F - (float)tooCloseFactor);
            }
         }
      }

      return newDot > closestDot;
   }

   public record GizmoRotation(class_2351 axis, float radians) {
      public Quaternionf toQuaternion() {
         return switch (this.axis) {
            case field_11048 -> new Quaternionf().rotateX(this.radians);
            case field_11052 -> new Quaternionf().rotateY(this.radians);
            case field_11051 -> new Quaternionf().rotateZ(this.radians);
            default -> throw new IncompatibleClassChangeError();
         };
      }
   }

   public record GizmoScale(class_2351 axis, boolean scaleAll, float scale) {
      public float getScaleX() {
         return !this.scaleAll && this.axis != class_2351.field_11048 ? 1.0F : this.scale;
      }

      public float getScaleY() {
         return !this.scaleAll && this.axis != class_2351.field_11052 ? 1.0F : this.scale;
      }

      public float getScaleZ() {
         return !this.scaleAll && this.axis != class_2351.field_11051 ? 1.0F : this.scale;
      }

      public float getScaleXZ() {
         return !this.scaleAll && this.axis != class_2351.field_11048 && this.axis != class_2351.field_11051 ? 1.0F : this.scale;
      }

      public boolean isIdentity() {
         return Math.abs(this.scale - 1.0F) < 1.0E-5;
      }
   }
}
