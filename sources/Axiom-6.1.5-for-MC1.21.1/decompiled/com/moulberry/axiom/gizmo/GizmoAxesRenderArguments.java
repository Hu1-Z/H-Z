package com.moulberry.axiom.gizmo;

import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.render.Shapes;
import java.util.Objects;
import net.minecraft.class_243;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_293.class_5596;
import org.jetbrains.annotations.Nullable;
import org.joml.Intersectiond;
import org.joml.Quaternionfc;
import org.joml.Vector3d;

public final class GizmoAxesRenderArguments {
   private static final int ROTATION_SEGMENTS = 64;
   private static final int UNSELECTED_RED = -1430323200;
   private static final int UNSELECTED_GREEN = -1442791680;
   private static final int UNSELECTED_BLUE = -1442840385;
   private static final int SELECTED_RED = -26215;
   private static final int SELECTED_GREEN = -4194369;
   private static final int SELECTED_BLUE = -8355585;
   private final boolean showMove;
   @Nullable
   private final GizmoAxesRenderArguments.RotationArgs rotationArgs;
   private final boolean showRotationFan;
   private final boolean showMove2D;
   private final boolean showScale;
   @Nullable
   private final GizmoAxesRenderArguments.ScalingArgs scalingArgs;
   private final boolean plusX;
   private final boolean plusY;
   private final boolean plusZ;
   private final VisualGizmoTarget clickedTarget;
   private final VisualGizmoTarget hoveredTarget;
   private final float lineWidth;

   GizmoAxesRenderArguments(
      boolean showMove,
      @Nullable GizmoAxesRenderArguments.RotationArgs rotationArgs,
      boolean showRotationFan,
      boolean showMove2D,
      boolean showScale,
      @Nullable GizmoAxesRenderArguments.ScalingArgs scalingArgs,
      boolean plusX,
      boolean plusY,
      boolean plusZ,
      VisualGizmoTarget clickedTarget,
      VisualGizmoTarget hoveredTarget,
      float lineWidth
   ) {
      this.showMove = showMove;
      this.rotationArgs = rotationArgs;
      this.showRotationFan = showRotationFan;
      this.showMove2D = showMove2D;
      this.showScale = showScale;
      this.scalingArgs = scalingArgs;
      this.plusX = plusX;
      this.plusY = plusY;
      this.plusZ = plusZ;
      this.clickedTarget = clickedTarget;
      this.hoveredTarget = hoveredTarget;
      this.lineWidth = lineWidth;
   }

   public void update(GizmoAxesVertexDatas vertexDatas) {
      float axisLen = 4.0F;
      float boxSize = 0.3F;
      float coneLen = axisLen / 5.0F;
      float coneRadius = coneLen / 3.0F;
      int mX = this.plusX ? 1 : -1;
      int mY = this.plusY ? 1 : -1;
      int mZ = this.plusZ ? 1 : -1;
      boolean clickedAny = this.clickedTarget != null;
      boolean click2DX = this.clickedTarget instanceof VisualGizmoTarget.Move2D move2D && move2D.axis() == class_2351.field_11048;
      boolean click2DY = this.clickedTarget instanceof VisualGizmoTarget.Move2D move2D && move2D.axis() == class_2351.field_11052;
      boolean click2DZ = this.clickedTarget instanceof VisualGizmoTarget.Move2D move2D && move2D.axis() == class_2351.field_11051;
      boolean hoverAxisX = this.hoveredTarget instanceof VisualGizmoTarget.Move1D move1D && move1D.clickedAxis() == class_2351.field_11048
         || click2DY
         || click2DZ;
      boolean hoverAxisY = this.hoveredTarget instanceof VisualGizmoTarget.Move1D move1D && move1D.clickedAxis() == class_2351.field_11052
         || click2DX
         || click2DZ;
      boolean hoverAxisZ = this.hoveredTarget instanceof VisualGizmoTarget.Move1D move1D && move1D.clickedAxis() == class_2351.field_11051
         || click2DX
         || click2DY;
      if (!(this.clickedTarget instanceof VisualGizmoTarget.Move1D) && !(this.clickedTarget instanceof VisualGizmoTarget.Move2D)) {
         boolean clickAnyAxis = false;
      } else {
         boolean clickAnyAxis = true;
      }

      boolean hover2DX = this.hoveredTarget instanceof VisualGizmoTarget.Move2D move2D && move2D.axis() == class_2351.field_11048;
      boolean hover2DY = this.hoveredTarget instanceof VisualGizmoTarget.Move2D move2D && move2D.axis() == class_2351.field_11052;
      boolean hover2DZ = this.hoveredTarget instanceof VisualGizmoTarget.Move2D move2D && move2D.axis() == class_2351.field_11051;
      boolean clickAny2D = this.clickedTarget instanceof VisualGizmoTarget.Move2D;
      boolean hoverRotX;
      boolean var68 = hoverRotX = this.hoveredTarget instanceof VisualGizmoTarget.Rotate rotate && rotate.axis() == class_2351.field_11048;
      boolean hoverRotY;
      var68 = hoverRotY = this.hoveredTarget instanceof VisualGizmoTarget.Rotate rotate && rotate.axis() == class_2351.field_11052;
      boolean hoverRotZ;
      var68 = hoverRotZ = this.hoveredTarget instanceof VisualGizmoTarget.Rotate rotate && rotate.axis() == class_2351.field_11051;
      boolean clickAnyRot = this.clickedTarget instanceof VisualGizmoTarget.Rotate;
      boolean clickAnyScale = this.clickedTarget instanceof VisualGizmoTarget.Scale1D;
      int colourAxisX = hoverAxisX ? -26215 : -1430323200;
      int colourAxisY = hoverAxisY ? -4194369 : -1442791680;
      int colourAxisZ = hoverAxisZ ? -8355585 : -1442840385;
      int colour2DX = hover2DX ? -26215 : -1430323200;
      int colour2DY = hover2DY ? -4194369 : -1442791680;
      int colour2DZ = hover2DZ ? -8355585 : -1442840385;
      int colourRotX = hoverRotX ? -26215 : -1430323200;
      int colourRotY = hoverRotY ? -4194369 : -1442791680;
      int colourRotZ = hoverRotZ ? -8355585 : -1442840385;
      vertexDatas.lines()
         .update(
            class_5596.field_27377,
            class_290.field_29337,
            builder -> {
               if (this.showMove) {
                  float lineWidth = this.lineWidth;
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912(mX * boxSize, 0.0F, 0.0F).method_39415(colourAxisX).method_22914(1.0F, 0.0F, 0.0F), lineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912(mX * axisLen, 0.0F, 0.0F).method_39415(colourAxisX).method_22914(1.0F, 0.0F, 0.0F), lineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912(0.0F, mY * boxSize, 0.0F).method_39415(colourAxisY).method_22914(0.0F, 1.0F, 0.0F), lineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912(0.0F, mY * axisLen, 0.0F).method_39415(colourAxisY).method_22914(0.0F, 1.0F, 0.0F), lineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912(0.0F, 0.0F, mZ * boxSize).method_39415(colourAxisZ).method_22914(0.0F, 0.0F, 1.0F), lineWidth
                  );
                  VersionUtilsClient.legacySetLineWidthIgnored(
                     builder.method_22912(0.0F, 0.0F, mZ * axisLen).method_39415(colourAxisZ).method_22914(0.0F, 0.0F, 1.0F), lineWidth
                  );
               }

               if (this.rotationArgs != null) {
                  class_243 deltaToCamera = this.rotationArgs.normalizedDeltaToCamera;
                  Vector3d intersection = new Vector3d();
                  Vector3d vector1 = new Vector3d();
                  Vector3d vector2 = new Vector3d();
                  class_243 cutoffPoint = deltaToCamera.method_1021(0.05);
                  double planarK = cutoffPoint.field_1352 * deltaToCamera.field_1352
                     + cutoffPoint.field_1351 * deltaToCamera.field_1351
                     + cutoffPoint.field_1350 * deltaToCamera.field_1350;

                  for (int t = 0; t < 64; t++) {
                     float x1 = 5.0F * class_3532.method_15374((float)(t * Math.PI * 2.0 / 64.0));
                     float x2 = 5.0F * class_3532.method_15374((float)((t + 1) * Math.PI * 2.0 / 64.0));
                     float z1 = 5.0F * class_3532.method_15362((float)(t * Math.PI * 2.0 / 64.0));
                     float z2 = 5.0F * class_3532.method_15362((float)((t + 1) * Math.PI * 2.0 / 64.0));
                     float length = (float)Math.sqrt((x2 - x1) * (x2 - x1) + (z2 - z1) * (z2 - z1));
                     if ((!clickAnyRot || hoverRotX) && !this.rotationArgs.yAxisRotationOnly) {
                        vector1.set(0.0, x1, z1);
                        vector2.set(0.0, x2, z2);
                        if (this.rotationArgs.localRotation != null) {
                           this.rotationArgs.localRotation.transform(vector1);
                           this.rotationArgs.localRotation.transform(vector2);
                        }

                        boolean firstPointInside = clickAnyRot
                           || vector1.x * deltaToCamera.field_1352 + vector1.y * deltaToCamera.field_1351 + vector1.z * deltaToCamera.field_1350 < planarK;
                        boolean secondPointInside = clickAnyRot
                           || vector2.x * deltaToCamera.field_1352 + vector2.y * deltaToCamera.field_1351 + vector2.z * deltaToCamera.field_1350 < planarK;
                        if (firstPointInside) {
                           if (secondPointInside) {
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(0.0F, x1, z1).method_39415(colourRotX).method_22914(0.0F, (x2 - x1) / length, (z2 - z1) / length),
                                 this.lineWidth
                              );
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(0.0F, x2, z2).method_39415(colourRotX).method_22914(0.0F, (x2 - x1) / length, (z2 - z1) / length),
                                 this.lineWidth
                              );
                           } else {
                              boolean intersected = Intersectiond.intersectLineSegmentPlane(
                                 vector1.x,
                                 vector1.y,
                                 vector1.z,
                                 vector2.x,
                                 vector2.y,
                                 vector2.z,
                                 deltaToCamera.field_1352,
                                 deltaToCamera.field_1351,
                                 deltaToCamera.field_1350,
                                 -planarK,
                                 intersection
                              );
                              if (intersected) {
                                 if (this.rotationArgs.localRotation != null) {
                                    this.rotationArgs.localRotation.transformInverse(intersection);
                                 }

                                 float intersectY = (float)intersection.y;
                                 float intersectZ = (float)intersection.z;
                                 VersionUtilsClient.legacySetLineWidthIgnored(
                                    builder.method_22912(0.0F, x1, z1).method_39415(colourRotX).method_22914(0.0F, (x2 - x1) / length, (z2 - z1) / length),
                                    this.lineWidth
                                 );
                                 VersionUtilsClient.legacySetLineWidthIgnored(
                                    builder.method_22912(0.0F, intersectY, intersectZ)
                                       .method_39415(colourRotX)
                                       .method_22914(0.0F, (x2 - x1) / length, (z2 - z1) / length),
                                    this.lineWidth
                                 );
                              }
                           }
                        } else if (secondPointInside) {
                           boolean intersected = Intersectiond.intersectLineSegmentPlane(
                              vector1.x,
                              vector1.y,
                              vector1.z,
                              vector2.x,
                              vector2.y,
                              vector2.z,
                              deltaToCamera.field_1352,
                              deltaToCamera.field_1351,
                              deltaToCamera.field_1350,
                              -planarK,
                              intersection
                           );
                           if (intersected) {
                              if (this.rotationArgs.localRotation != null) {
                                 this.rotationArgs.localRotation.transformInverse(intersection);
                              }

                              float intersectY = (float)intersection.y;
                              float intersectZ = (float)intersection.z;
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(0.0F, intersectY, intersectZ)
                                    .method_39415(colourRotX)
                                    .method_22914(0.0F, (x2 - x1) / length, (z2 - z1) / length),
                                 this.lineWidth
                              );
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(0.0F, x2, z2).method_39415(colourRotX).method_22914(0.0F, (x2 - x1) / length, (z2 - z1) / length),
                                 this.lineWidth
                              );
                           }
                        }
                     }

                     if (!clickAnyRot || hoverRotY) {
                        vector1.set(x1, 0.0, z1);
                        vector2.set(x2, 0.0, z2);
                        if (this.rotationArgs.localRotation != null) {
                           this.rotationArgs.localRotation.transform(vector1);
                           this.rotationArgs.localRotation.transform(vector2);
                        }

                        boolean firstPointInside = clickAnyRot
                           || vector1.x * deltaToCamera.field_1352 + vector1.y * deltaToCamera.field_1351 + vector1.z * deltaToCamera.field_1350 < planarK;
                        boolean secondPointInside = clickAnyRot
                           || vector2.x * deltaToCamera.field_1352 + vector2.y * deltaToCamera.field_1351 + vector2.z * deltaToCamera.field_1350 < planarK;
                        if (firstPointInside) {
                           if (secondPointInside) {
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(x1, 0.0F, z1).method_39415(colourRotY).method_22914((x2 - x1) / length, 0.0F, (z2 - z1) / length),
                                 this.lineWidth
                              );
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(x2, 0.0F, z2).method_39415(colourRotY).method_22914((x2 - x1) / length, 0.0F, (z2 - z1) / length),
                                 this.lineWidth
                              );
                           } else {
                              boolean intersected = Intersectiond.intersectLineSegmentPlane(
                                 vector1.x,
                                 vector1.y,
                                 vector1.z,
                                 vector2.x,
                                 vector2.y,
                                 vector2.z,
                                 deltaToCamera.field_1352,
                                 deltaToCamera.field_1351,
                                 deltaToCamera.field_1350,
                                 -planarK,
                                 intersection
                              );
                              if (intersected) {
                                 if (this.rotationArgs.localRotation != null) {
                                    this.rotationArgs.localRotation.transformInverse(intersection);
                                 }

                                 float intersectX = (float)intersection.x;
                                 float intersectZ = (float)intersection.z;
                                 VersionUtilsClient.legacySetLineWidthIgnored(
                                    builder.method_22912(x1, 0.0F, z1).method_39415(colourRotY).method_22914((x2 - x1) / length, 0.0F, (z2 - z1) / length),
                                    this.lineWidth
                                 );
                                 VersionUtilsClient.legacySetLineWidthIgnored(
                                    builder.method_22912(intersectX, 0.0F, intersectZ)
                                       .method_39415(colourRotY)
                                       .method_22914((x2 - x1) / length, 0.0F, (z2 - z1) / length),
                                    this.lineWidth
                                 );
                              }
                           }
                        } else if (secondPointInside) {
                           boolean intersected = Intersectiond.intersectLineSegmentPlane(
                              vector1.x,
                              vector1.y,
                              vector1.z,
                              vector2.x,
                              vector2.y,
                              vector2.z,
                              deltaToCamera.field_1352,
                              deltaToCamera.field_1351,
                              deltaToCamera.field_1350,
                              -planarK,
                              intersection
                           );
                           if (intersected) {
                              if (this.rotationArgs.localRotation != null) {
                                 this.rotationArgs.localRotation.transformInverse(intersection);
                              }

                              float intersectX = (float)intersection.x;
                              float intersectZ = (float)intersection.z;
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(intersectX, 0.0F, intersectZ)
                                    .method_39415(colourRotY)
                                    .method_22914((x2 - x1) / length, 0.0F, (z2 - z1) / length),
                                 this.lineWidth
                              );
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(x2, 0.0F, z2).method_39415(colourRotY).method_22914((x2 - x1) / length, 0.0F, (z2 - z1) / length),
                                 this.lineWidth
                              );
                           }
                        }
                     }

                     if ((!clickAnyRot || hoverRotZ) && !this.rotationArgs.yAxisRotationOnly) {
                        vector1.set(x1, z1, 0.0);
                        vector2.set(x2, z2, 0.0);
                        if (this.rotationArgs.localRotation != null) {
                           this.rotationArgs.localRotation.transform(vector1);
                           this.rotationArgs.localRotation.transform(vector2);
                        }

                        boolean firstPointInside = clickAnyRot
                           || vector1.x * deltaToCamera.field_1352 + vector1.y * deltaToCamera.field_1351 + vector1.z * deltaToCamera.field_1350 < planarK;
                        boolean secondPointInside = clickAnyRot
                           || vector2.x * deltaToCamera.field_1352 + vector2.y * deltaToCamera.field_1351 + vector2.z * deltaToCamera.field_1350 < planarK;
                        if (firstPointInside) {
                           if (secondPointInside) {
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(x1, z1, 0.0F).method_39415(colourRotZ).method_22914((x2 - x1) / length, (z2 - z1) / length, 0.0F),
                                 this.lineWidth
                              );
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(x2, z2, 0.0F).method_39415(colourRotZ).method_22914((x2 - x1) / length, (z2 - z1) / length, 0.0F),
                                 this.lineWidth
                              );
                           } else {
                              boolean intersected = Intersectiond.intersectLineSegmentPlane(
                                 vector1.x,
                                 vector1.y,
                                 vector1.z,
                                 vector2.x,
                                 vector2.y,
                                 vector2.z,
                                 deltaToCamera.field_1352,
                                 deltaToCamera.field_1351,
                                 deltaToCamera.field_1350,
                                 -planarK,
                                 intersection
                              );
                              if (intersected) {
                                 if (this.rotationArgs.localRotation != null) {
                                    this.rotationArgs.localRotation.transformInverse(intersection);
                                 }

                                 float intersectX = (float)intersection.x;
                                 float intersectY = (float)intersection.y;
                                 VersionUtilsClient.legacySetLineWidthIgnored(
                                    builder.method_22912(x1, z1, 0.0F).method_39415(colourRotZ).method_22914((x2 - x1) / length, (z2 - z1) / length, 0.0F),
                                    this.lineWidth
                                 );
                                 VersionUtilsClient.legacySetLineWidthIgnored(
                                    builder.method_22912(intersectX, intersectY, 0.0F)
                                       .method_39415(colourRotZ)
                                       .method_22914((x2 - x1) / length, (z2 - z1) / length, 0.0F),
                                    this.lineWidth
                                 );
                              }
                           }
                        } else if (secondPointInside) {
                           boolean intersected = Intersectiond.intersectLineSegmentPlane(
                              vector1.x,
                              vector1.y,
                              vector1.z,
                              vector2.x,
                              vector2.y,
                              vector2.z,
                              deltaToCamera.field_1352,
                              deltaToCamera.field_1351,
                              deltaToCamera.field_1350,
                              -planarK,
                              intersection
                           );
                           if (intersected) {
                              if (this.rotationArgs.localRotation != null) {
                                 this.rotationArgs.localRotation.transformInverse(intersection);
                              }

                              float intersectX = (float)intersection.x;
                              float intersectY = (float)intersection.y;
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(intersectX, intersectY, 0.0F)
                                    .method_39415(colourRotZ)
                                    .method_22914((x2 - x1) / length, (z2 - z1) / length, 0.0F),
                                 this.lineWidth
                              );
                              VersionUtilsClient.legacySetLineWidthIgnored(
                                 builder.method_22912(x2, z2, 0.0F).method_39415(colourRotZ).method_22914((x2 - x1) / length, (z2 - z1) / length, 0.0F),
                                 this.lineWidth
                              );
                           }
                        }
                     }
                  }
               }

               if (this.showScale && this.scalingArgs != null && this.clickedTarget instanceof VisualGizmoTarget.Scale1D scale1D) {
                  float end = (axisLen + coneLen + axisLen / 5.0F) * this.scalingArgs.amount - boxSize;
                  if (this.scalingArgs.scaleAll) {
                     VersionUtilsClient.legacySetLineWidthIgnored(
                        builder.method_22912(mX * boxSize, 0.0F, 0.0F).method_39415(colourAxisX).method_22914(1.0F, 0.0F, 0.0F), this.lineWidth
                     );
                     VersionUtilsClient.legacySetLineWidthIgnored(
                        builder.method_22912(mX * end, 0.0F, 0.0F).method_39415(colourAxisX).method_22914(1.0F, 0.0F, 0.0F), this.lineWidth
                     );
                     VersionUtilsClient.legacySetLineWidthIgnored(
                        builder.method_22912(0.0F, mY * boxSize, 0.0F).method_39415(colourAxisY).method_22914(0.0F, 1.0F, 0.0F), this.lineWidth
                     );
                     VersionUtilsClient.legacySetLineWidthIgnored(
                        builder.method_22912(0.0F, mY * end, 0.0F).method_39415(colourAxisY).method_22914(0.0F, 1.0F, 0.0F), this.lineWidth
                     );
                     VersionUtilsClient.legacySetLineWidthIgnored(
                        builder.method_22912(0.0F, 0.0F, mZ * boxSize).method_39415(colourAxisZ).method_22914(0.0F, 0.0F, 1.0F), this.lineWidth
                     );
                     VersionUtilsClient.legacySetLineWidthIgnored(
                        builder.method_22912(0.0F, 0.0F, mZ * end).method_39415(colourAxisZ).method_22914(0.0F, 0.0F, 1.0F), this.lineWidth
                     );
                  } else {
                     switch (scale1D.clickedAxis()) {
                        case field_11048:
                           VersionUtilsClient.legacySetLineWidthIgnored(
                              builder.method_22912(mX * boxSize, 0.0F, 0.0F).method_39415(colourAxisX).method_22914(1.0F, 0.0F, 0.0F), this.lineWidth
                           );
                           VersionUtilsClient.legacySetLineWidthIgnored(
                              builder.method_22912(mX * end, 0.0F, 0.0F).method_39415(colourAxisX).method_22914(1.0F, 0.0F, 0.0F), this.lineWidth
                           );
                           break;
                        case field_11052:
                           VersionUtilsClient.legacySetLineWidthIgnored(
                              builder.method_22912(0.0F, mY * boxSize, 0.0F).method_39415(colourAxisY).method_22914(0.0F, 1.0F, 0.0F), this.lineWidth
                           );
                           VersionUtilsClient.legacySetLineWidthIgnored(
                              builder.method_22912(0.0F, mY * end, 0.0F).method_39415(colourAxisY).method_22914(0.0F, 1.0F, 0.0F), this.lineWidth
                           );
                           break;
                        case field_11051:
                           VersionUtilsClient.legacySetLineWidthIgnored(
                              builder.method_22912(0.0F, 0.0F, mZ * boxSize).method_39415(colourAxisZ).method_22914(0.0F, 0.0F, 1.0F), this.lineWidth
                           );
                           VersionUtilsClient.legacySetLineWidthIgnored(
                              builder.method_22912(0.0F, 0.0F, mZ * end).method_39415(colourAxisZ).method_22914(0.0F, 0.0F, 1.0F), this.lineWidth
                           );
                     }
                  }
               }
            }
         );
      vertexDatas.positionColor()
         .update(
            class_5596.field_27379,
            class_290.field_1576,
            builder -> {
               if (this.showMove) {
                  Shapes.shadedCone(
                     builder, new class_243(mX * axisLen, 0.0, 0.0), new class_243(mX * (axisLen + coneLen), 0.0, 0.0), 0, coneRadius, colourAxisX
                  );
                  Shapes.shadedCone(
                     builder, new class_243(0.0, mY * axisLen, 0.0), new class_243(0.0, mY * (axisLen + coneLen), 0.0), 1, coneRadius, colourAxisY
                  );
                  Shapes.shadedCone(
                     builder, new class_243(0.0, 0.0, mZ * axisLen), new class_243(0.0, 0.0, mZ * (axisLen + coneLen)), 2, coneRadius, colourAxisZ
                  );
               }

               if (this.showRotationFan && this.rotationArgs != null && this.clickedTarget instanceof VisualGizmoTarget.Rotate rotate) {
                  float tau = (float) (Math.PI * 2);
                  float startAngle = Math.min(rotate.startAngle(), rotate.startAngle() + this.rotationArgs.pendingRotationRadians);
                  startAngle %= tau;
                  if (startAngle < 0.0F) {
                     startAngle += tau;
                  }

                  float endAngle = startAngle + Math.abs(this.rotationArgs.pendingRotationRadians);
                  int t0 = (int)Math.floor(startAngle / tau * 64.0F);
                  int t1 = (int)Math.ceil(endAngle / tau * 64.0F);

                  for (int t = t0; t < t1; t++) {
                     float angle1 = Math.max(startAngle, t * tau / 64.0F);
                     float angle2 = Math.min(endAngle, (t + 1) * tau / 64.0F);
                     float x1 = 5.0F * class_3532.method_15374(angle1);
                     float x2 = 5.0F * class_3532.method_15374(angle2);
                     float z1 = 5.0F * class_3532.method_15362(angle1);
                     float z2 = 5.0F * class_3532.method_15362(angle2);
                     if (hoverRotX) {
                        builder.method_22912(0.0F, 0.0F, 0.0F).method_39415(0);
                        builder.method_22912(0.0F, z1, x1).method_39415(colourRotX);
                        builder.method_22912(0.0F, z2, x2).method_39415(colourRotX);
                        builder.method_22912(0.0F, z2, x2).method_39415(colourRotX);
                        builder.method_22912(0.0F, z1, x1).method_39415(colourRotX);
                        builder.method_22912(0.0F, 0.0F, 0.0F).method_39415(0);
                     } else if (hoverRotY) {
                        builder.method_22912(0.0F, 0.0F, 0.0F).method_39415(0);
                        builder.method_22912(x1, 0.0F, z1).method_39415(colourRotY);
                        builder.method_22912(x2, 0.0F, z2).method_39415(colourRotY);
                        builder.method_22912(x2, 0.0F, z2).method_39415(colourRotY);
                        builder.method_22912(x1, 0.0F, z1).method_39415(colourRotY);
                        builder.method_22912(0.0F, 0.0F, 0.0F).method_39415(0);
                     } else if (hoverRotZ) {
                        builder.method_22912(0.0F, 0.0F, 0.0F).method_39415(0);
                        builder.method_22912(z1, x1, 0.0F).method_39415(colourRotZ);
                        builder.method_22912(z2, x2, 0.0F).method_39415(colourRotZ);
                        builder.method_22912(z2, x2, 0.0F).method_39415(colourRotZ);
                        builder.method_22912(z1, x1, 0.0F).method_39415(colourRotZ);
                        builder.method_22912(0.0F, 0.0F, 0.0F).method_39415(0);
                     }
                  }
               }

               if (this.showMove2D) {
                  builder.method_22912(0.0F, mY * boxSize * 5.5F, mZ * boxSize * 5.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 5.5F, mZ * boxSize * 8.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 8.5F, mZ * boxSize * 5.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 8.5F, mZ * boxSize * 8.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 8.5F, mZ * boxSize * 5.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 5.5F, mZ * boxSize * 8.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 5.5F, mZ * boxSize * 8.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 8.5F, mZ * boxSize * 5.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 8.5F, mZ * boxSize * 8.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 8.5F, mZ * boxSize * 5.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 5.5F, mZ * boxSize * 8.5F).method_39415(colour2DX);
                  builder.method_22912(0.0F, mY * boxSize * 5.5F, mZ * boxSize * 5.5F).method_39415(colour2DX);
                  builder.method_22912(mX * boxSize * 5.5F, 0.0F, mZ * boxSize * 5.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 5.5F, 0.0F, mZ * boxSize * 8.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 8.5F, 0.0F, mZ * boxSize * 5.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 8.5F, 0.0F, mZ * boxSize * 8.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 8.5F, 0.0F, mZ * boxSize * 5.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 5.5F, 0.0F, mZ * boxSize * 8.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 5.5F, 0.0F, mZ * boxSize * 8.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 8.5F, 0.0F, mZ * boxSize * 5.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 8.5F, 0.0F, mZ * boxSize * 8.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 8.5F, 0.0F, mZ * boxSize * 5.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 5.5F, 0.0F, mZ * boxSize * 8.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 5.5F, 0.0F, mZ * boxSize * 5.5F).method_39415(colour2DY);
                  builder.method_22912(mX * boxSize * 5.5F, mY * boxSize * 5.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 5.5F, mY * boxSize * 8.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 8.5F, mY * boxSize * 5.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 8.5F, mY * boxSize * 8.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 8.5F, mY * boxSize * 5.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 5.5F, mY * boxSize * 8.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 5.5F, mY * boxSize * 8.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 8.5F, mY * boxSize * 5.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 8.5F, mY * boxSize * 8.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 8.5F, mY * boxSize * 5.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 5.5F, mY * boxSize * 8.5F, 0.0F).method_39415(colour2DZ);
                  builder.method_22912(mX * boxSize * 5.5F, mY * boxSize * 5.5F, 0.0F).method_39415(colour2DZ);
               }

               if (this.showScale) {
                  if (this.clickedTarget instanceof VisualGizmoTarget.Scale1D scale1D && this.scalingArgs != null) {
                     boolean x = this.scalingArgs.scaleAll || scale1D.clickedAxis() == class_2351.field_11048;
                     boolean y = this.scalingArgs.scaleAll || scale1D.clickedAxis() == class_2351.field_11052;
                     boolean z = this.scalingArgs.scaleAll || scale1D.clickedAxis() == class_2351.field_11051;
                     if (x) {
                        float offsetX = mX * (axisLen + coneLen + axisLen / 5.0F) * this.scalingArgs.amount;
                        Shapes.shadedBoxTriangles(builder, offsetX - boxSize, -boxSize, -boxSize, offsetX + boxSize, boxSize, boxSize, -65536);
                     }

                     if (y) {
                        float offsetY = mY * (axisLen + coneLen + axisLen / 5.0F) * this.scalingArgs.amount;
                        Shapes.shadedBoxTriangles(builder, boxSize, offsetY - boxSize, -boxSize, boxSize, offsetY + boxSize, boxSize, -16711936);
                     }

                     if (z) {
                        float offsetZ = mZ * (axisLen + coneLen + axisLen / 5.0F) * this.scalingArgs.amount;
                        Shapes.shadedBoxTriangles(builder, boxSize, -boxSize, offsetZ - boxSize, boxSize, boxSize, offsetZ + boxSize, -16776961);
                     }
                  } else {
                     int colourX = this.hoveredTarget instanceof VisualGizmoTarget.Scale1D scale1D && scale1D.clickedAxis() == class_2351.field_11048
                        ? -65536
                        : -2130771968;
                     int colourY = this.hoveredTarget instanceof VisualGizmoTarget.Scale1D scale1D && scale1D.clickedAxis() == class_2351.field_11052
                        ? -16711936
                        : -2147418368;
                     int colourZ = this.hoveredTarget instanceof VisualGizmoTarget.Scale1D scale1D && scale1D.clickedAxis() == class_2351.field_11051
                        ? -16776961
                        : -2147483393;
                     float offsetX = mX * (axisLen + coneLen + axisLen / 5.0F);
                     Shapes.shadedBoxTriangles(builder, offsetX - boxSize, -boxSize, -boxSize, offsetX + boxSize, boxSize, boxSize, colourX);
                     float offsetY = mY * (axisLen + coneLen + axisLen / 5.0F);
                     Shapes.shadedBoxTriangles(builder, -boxSize, offsetY - boxSize, -boxSize, boxSize, offsetY + boxSize, boxSize, colourY);
                     float offsetZ = mZ * (axisLen + coneLen + axisLen / 5.0F);
                     Shapes.shadedBoxTriangles(builder, -boxSize, -boxSize, offsetZ - boxSize, boxSize, boxSize, offsetZ + boxSize, colourZ);
                  }
               }
            }
         );
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (obj != null && obj.getClass() == this.getClass()) {
         GizmoAxesRenderArguments that = (GizmoAxesRenderArguments)obj;
         return this.showMove == that.showMove
            && Objects.equals(this.rotationArgs, that.rotationArgs)
            && this.showRotationFan == that.showRotationFan
            && this.showMove2D == that.showMove2D
            && this.showScale == that.showScale
            && Objects.equals(this.scalingArgs, that.scalingArgs)
            && this.plusX == that.plusX
            && this.plusY == that.plusY
            && this.plusZ == that.plusZ
            && Objects.equals(this.clickedTarget, that.clickedTarget)
            && Objects.equals(this.hoveredTarget, that.hoveredTarget)
            && Float.floatToIntBits(this.lineWidth) == Float.floatToIntBits(that.lineWidth);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(
         this.showMove,
         this.rotationArgs,
         this.showRotationFan,
         this.showMove2D,
         this.showScale,
         this.scalingArgs,
         this.plusX,
         this.plusY,
         this.plusZ,
         this.clickedTarget,
         this.hoveredTarget,
         this.lineWidth
      );
   }

   public record RotationArgs(class_243 normalizedDeltaToCamera, boolean yAxisRotationOnly, Quaternionfc localRotation, float pendingRotationRadians) {
   }

   public record ScalingArgs(float amount, boolean scaleAll) {
   }
}
