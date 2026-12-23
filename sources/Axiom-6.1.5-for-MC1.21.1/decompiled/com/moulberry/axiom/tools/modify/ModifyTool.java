package com.moulberry.axiom.tools.modify;

import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.clipboard.SelectionHistoryElement;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.funcinterfaces.TriIntPredicate;
import com.moulberry.axiom.hooks.ScreenRenderHook;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.mask.elements.ConstantMaskElement;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.scaling.RotSprite;
import com.moulberry.axiom.scaling.Scale3x;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.utils.PositionUtils;
import com.moulberry.axiom.utils.ProjectedText;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.utils.RenderHelper;
import imgui.moulberry92.ImGui;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;
import net.minecraft.class_124;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4587.class_4665;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class ModifyTool implements Tool {
   private final int[] mode = new int[]{0};
   private final int[] revolveAngle = new int[]{360};
   private final int[] axis = new int[]{1};
   private final int[] count = new int[]{1};
   private final int[] translationType = new int[]{0};
   private final int[] translationX = new int[]{1};
   private final int[] translationY = new int[]{0};
   private final int[] translationZ = new int[]{0};
   private final int[] rotationCount = new int[]{7};
   private final int[] rotationType = new int[]{0};
   private final float[] rotationX = new float[]{0.0F};
   private final float[] rotationY = new float[]{45.0F};
   private final float[] rotationZ = new float[]{0.0F};
   private boolean arrayRotateAddTranslation = false;
   private final int[] arrayRotateTranslationX = new int[]{0};
   private final int[] arrayRotateTranslationY = new int[]{7};
   private final int[] arrayRotateTranslationZ = new int[]{0};
   private final int[] twistDegrees = new int[]{45};
   private final float[] twistAxis = new float[]{0.0F, 1.0F, 0.0F};
   private static final AxiomVertexData revolveOverlayVertexData = new AxiomVertexData();
   private static ModifyTool.RevolveOverlayArgs lastRevolveOverlayArgs = null;
   private static final AxiomVertexData arrayTranslateVertexData = new AxiomVertexData();
   private static ModifyTool.ArrayTranslateOverlayArgs lastArrayTranslateOverlayArgs = null;
   private static final AxiomVertexData arrayRotateVertexData = new AxiomVertexData();
   private static ModifyTool.ArrayRotateOverlayArgs lastArrayRotateOverlayArgs = null;
   private static final AxiomVertexData twistVertexData = new AxiomVertexData();
   private static ModifyTool.TwistOverlayArgs lastTwistOverlayArgs = null;

   @Override
   public void reset() {
   }

   @Override
   public UserAction.ActionResult callAction(UserAction action, Object object) {
      switch (action) {
         case RIGHT_MOUSE:
            int mode = this.mode[0];
            if (mode == 0) {
               this.rightClickRevolve();
            } else if (mode == 1) {
               this.rightClickArrayTranslate();
            } else if (mode == 2) {
               this.rightClickArrayRotate();
            } else if (mode == 3) {
               this.rightClickTwist();
            }

            return UserAction.ActionResult.USED_STOP;
         default:
            return UserAction.ActionResult.NOT_HANDLED;
      }
   }

   @Nullable
   private static TriIntPredicate createMaskPredicate() {
      MaskElement maskElement = MaskManager.getDestMaskWithoutDefaultSelection();
      if (maskElement instanceof ConstantMaskElement constantMaskElement) {
         return constantMaskElement.getConstant() ? (x, y, z) -> true : null;
      } else {
         MaskContext maskContext = new MaskContext(Objects.requireNonNull(class_310.method_1551().field_1687));
         return (x, y, z) -> {
            maskContext.setPosition(x, y, z);
            return maskElement.test(maskContext);
         };
      }
   }

   public void rightClickRevolve() {
      RayCaster.RaycastResult result = Tool.raycastBlock();
      if (result != null) {
         SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
         if (!selectionBuffer.isEmpty()) {
            class_638 level = class_310.method_1551().field_1687;
            if (level != null) {
               class_2338 translation = class_2338.field_10980;
               if (this.arrayRotateAddTranslation) {
                  translation = new class_2338(this.arrayRotateTranslationX[0], this.arrayRotateTranslationY[0], this.arrayRotateTranslationZ[0]);
               }

               TriIntPredicate mask = createMaskPredicate();
               if (mask != null) {
                  double angle = Math.toRadians(this.revolveAngle[0]);
                  int axis = this.axis[0];
                  ChunkedBlockRegion chunkedBlockRegion = ModifyRevolve.revolve(level, selectionBuffer, result.blockPos(), angle, axis, translation, mask);
                  if (!chunkedBlockRegion.isEmpty()) {
                     SelectionHistoryElement historyElement = Selection.getSelectionBuffer().createHistoryElement();
                     Selection.clearSelection();
                     String countString = NumberFormat.getInstance().format(chunkedBlockRegion.count());
                     String historyDescription = AxiomI18n.get("axiom.history_description.modified", countString);
                     RegionHelper.pushBlockRegionChange(chunkedBlockRegion, null, historyDescription, 0, historyElement);
                  }
               }
            }
         }
      }
   }

   public void rightClickArrayTranslate() {
      RayCaster.RaycastResult result = Tool.raycastBlock();
      if (result != null) {
         class_638 level = class_310.method_1551().field_1687;
         if (level != null) {
            SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
            class_2338 max = selectionBuffer.max();
            class_2338 min = selectionBuffer.min();
            if (!selectionBuffer.isEmpty() && max != null && min != null) {
               TriIntPredicate mask = createMaskPredicate();
               if (mask != null) {
                  ChunkedBlockRegion chunkedBlockRegion = new ChunkedBlockRegion();
                  int count = this.count[0];
                  int deltaX;
                  int deltaY;
                  int deltaZ;
                  if (this.translationType[0] == 0) {
                     deltaX = this.translationX[0] * (max.method_10263() - min.method_10263() + 1);
                     deltaY = this.translationY[0] * (max.method_10264() - min.method_10264() + 1);
                     deltaZ = this.translationZ[0] * (max.method_10260() - min.method_10260() + 1);
                  } else {
                     deltaX = this.translationX[0];
                     deltaY = this.translationY[0];
                     deltaZ = this.translationZ[0];
                  }

                  class_2339 mutableBlockPos = new class_2339();
                  if (selectionBuffer instanceof SelectionBuffer.AABB aabb) {
                     int minX = aabb.min().method_10263();
                     int minY = aabb.min().method_10264();
                     int minZ = aabb.min().method_10260();
                     int maxX = aabb.max().method_10263();
                     int maxY = aabb.max().method_10264();
                     int maxZ = aabb.max().method_10260();

                     for (int x = minX; x <= maxX; x++) {
                        for (int y = minY; y <= maxY; y++) {
                           for (int z = minZ; z <= maxZ; z++) {
                              class_2680 blockState = level.method_8320(mutableBlockPos.method_10103(x, y, z));

                              for (int i = 1; i < count + 1; i++) {
                                 if (mask.test(x + deltaX * i, y + deltaY * i, z + deltaZ * i)) {
                                    chunkedBlockRegion.addBlockWithoutDirty(x + deltaX * i, y + deltaY * i, z + deltaZ * i, blockState);
                                 }
                              }
                           }
                        }
                     }
                  } else if (selectionBuffer instanceof SelectionBuffer.Set set) {
                     set.forEach((xx, yx, zx) -> {
                        class_2680 blockStatex = level.method_8320(mutableBlockPos.method_10103(xx, yx, zx));

                        for (int ix = 1; ix < count + 1; ix++) {
                           if (mask.test(xx + deltaX * ix, yx + deltaY * ix, zx + deltaZ * ix)) {
                              chunkedBlockRegion.addBlockWithoutDirty(xx + deltaX * ix, yx + deltaY * ix, zx + deltaZ * ix, blockStatex);
                           }
                        }
                     });
                  }

                  SelectionHistoryElement historyElement = Selection.getSelectionBuffer().createHistoryElement();
                  Selection.move(deltaX * count, deltaY * count, deltaZ * count, false);
                  String countString = NumberFormat.getInstance().format(chunkedBlockRegion.count());
                  String historyDescription = AxiomI18n.get("axiom.history_description.modified", countString);
                  RegionHelper.pushBlockRegionChange(chunkedBlockRegion, null, historyDescription, 0, historyElement);
               }
            }
         }
      }
   }

   public void rightClickArrayRotate() {
      RayCaster.RaycastResult result = Tool.raycastBlock();
      if (result != null) {
         class_638 level = class_310.method_1551().field_1687;
         if (level != null) {
            SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
            class_2338 max = selectionBuffer.max();
            class_2338 min = selectionBuffer.min();
            if (!selectionBuffer.isEmpty() && max != null && min != null) {
               int offsetX = Math.floorDiv(max.method_10263() + min.method_10263(), 2);
               int offsetY = Math.floorDiv(max.method_10264() + min.method_10264(), 2);
               int offsetZ = Math.floorDiv(max.method_10260() + min.method_10260(), 2);
               ChunkedBlockRegion in = new ChunkedBlockRegion();
               class_2339 mutableBlockPos = new class_2339();
               if (selectionBuffer instanceof SelectionBuffer.AABB aabb) {
                  int minX = aabb.min().method_10263();
                  int minY = aabb.min().method_10264();
                  int minZ = aabb.min().method_10260();
                  int maxX = aabb.max().method_10263();
                  int maxY = aabb.max().method_10264();
                  int maxZ = aabb.max().method_10260();

                  for (int x = minX; x <= maxX; x++) {
                     for (int y = minY; y <= maxY; y++) {
                        for (int z = minZ; z <= maxZ; z++) {
                           class_2680 blockState = level.method_8320(mutableBlockPos.method_10103(x, y, z));
                           if (!blockState.method_26215()) {
                              in.addBlockWithoutDirty(x - offsetX, y - offsetY, z - offsetZ, blockState);
                           }
                        }
                     }
                  }
               } else if (selectionBuffer instanceof SelectionBuffer.Set set) {
                  set.forEach((x, y, z) -> {
                     class_2680 blockState = level.method_8320(mutableBlockPos.method_10103(x, y, z));
                     if (!blockState.method_26215()) {
                        in.addBlockWithoutDirty(x - offsetX, y - offsetY, z - offsetZ, blockState);
                     }
                  });
               }

               ChunkedBlockRegion scaled = Scale3x.scale3x(in, false);
               int deltaX = result.blockPos().method_10263() - offsetX;
               int deltaY = result.blockPos().method_10264() - offsetY;
               int deltaZ = result.blockPos().method_10260() - offsetZ;
               ChunkedBlockRegion out = new ChunkedBlockRegion();
               int rotationCount = this.rotationCount[0];
               float rotationX;
               float rotationY;
               float rotationZ;
               if (this.rotationType[0] == 0) {
                  rotationX = 0.0F;
                  rotationY = (float) (Math.PI * 2) / (rotationCount + 1);
                  rotationZ = 0.0F;
               } else {
                  rotationX = (float)Math.toRadians(this.rotationX[0]);
                  rotationY = (float)Math.toRadians(this.rotationY[0]);
                  rotationZ = (float)Math.toRadians(this.rotationZ[0]);
               }

               for (int i = 1; i <= rotationCount; i++) {
                  Matrix4f matrix4f = new Matrix4f();
                  matrix4f.rotateYXZ(rotationY * i, rotationX * i, rotationZ * i);
                  Vector4f offset = new Vector4f(deltaX, deltaY, deltaZ, 1.0F);
                  matrix4f.transform(offset);
                  class_2338 position = new class_2338(
                     result.blockPos().method_10263() - Math.round(offset.x),
                     result.blockPos().method_10264() - Math.round(offset.y),
                     result.blockPos().method_10260() - Math.round(offset.z)
                  );
                  if (this.arrayRotateAddTranslation) {
                     position = position.method_10069(
                        Math.round((float)(this.arrayRotateTranslationX[0] * i) / rotationCount),
                        Math.round((float)(this.arrayRotateTranslationY[0] * i) / rotationCount),
                        Math.round((float)(this.arrayRotateTranslationZ[0] * i) / rotationCount)
                     );
                  }

                  RotSprite.rotateCachedWithOutput(scaled, matrix4f, out, position.method_10263(), position.method_10264(), position.method_10260());
               }

               MaskElement maskElement = MaskManager.getDestMaskWithoutDefaultSelection();
               if (maskElement instanceof ConstantMaskElement constantMaskElement) {
                  if (!constantMaskElement.getConstant()) {
                     return;
                  }
               } else {
                  MaskContext maskContext = new MaskContext(Objects.requireNonNull(class_310.method_1551().field_1687));
                  ChunkedBlockRegion checkMaskIn = out;
                  ChunkedBlockRegion checkMaskOut = new ChunkedBlockRegion();
                  checkMaskIn.forEachEntry((x, y, z, blockState) -> {
                     maskContext.setPosition(x, y, z);
                     if (maskElement.test(maskContext)) {
                        checkMaskOut.addBlockWithoutDirty(x, y, z, blockState);
                     }
                  });
                  out = checkMaskOut;
               }

               SelectionHistoryElement historyElement = Selection.getSelectionBuffer().createHistoryElement();
               Selection.clearSelection();
               String countString = NumberFormat.getInstance().format(out.count());
               String historyDescription = AxiomI18n.get("axiom.history_description.modified", countString);
               RegionHelper.pushBlockRegionChange(out, null, historyDescription, 0, historyElement);
            }
         }
      }
   }

   public void rightClickTwist() {
      class_638 level = class_310.method_1551().field_1687;
      if (level != null) {
         SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
         class_2338 max = selectionBuffer.max();
         class_2338 min = selectionBuffer.min();
         if (!selectionBuffer.isEmpty() && max != null && min != null) {
            float angleDegrees = this.twistDegrees[0];
            float axisX = this.twistAxis[0];
            float axisY = this.twistAxis[1];
            float axisZ = this.twistAxis[2];
            float invLength = 1.0F / (float)Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
            if (Float.isFinite(invLength)) {
               axisX *= invLength;
               axisY *= invLength;
               axisZ *= invLength;
               TriIntPredicate mask = createMaskPredicate();
               if (mask != null) {
                  ChunkedBlockRegion out = ModifyTwist.twist(angleDegrees, axisX, axisY, axisZ, mask);
                  if (out != null) {
                     SelectionHistoryElement historyElement = Selection.getSelectionBuffer().createHistoryElement();
                     Selection.clearSelection();
                     String countString = NumberFormat.getInstance().format(out.count());
                     String historyDescription = AxiomI18n.get("axiom.history_description.modified", countString);
                     RegionHelper.pushBlockRegionChange(out, null, historyDescription, 0, historyElement);
                  }
               }
            }
         }
      }
   }

   @Override
   public void render(AxiomWorldRenderContext rc) {
      Selection.render(rc, false);
      int mode = this.mode[0];
      if (mode == 0) {
         RayCaster.RaycastResult result = Tool.raycastBlock();
         if (result == null) {
            return;
         }

         renderRevolveOverlay(rc, result, this.axis[0]);
      } else if (mode == 1) {
         renderArrayTranslateOverlay(rc, this.count[0], this.translationType[0], this.translationX[0], this.translationY[0], this.translationZ[0]);
      } else if (mode == 2) {
         RayCaster.RaycastResult result = Tool.raycastBlock();
         if (result == null) {
            return;
         }

         int axis;
         if (this.rotationType[0] == 0) {
            axis = 1;
         } else if (this.rotationX[0] != 0.0F && this.rotationY[0] == 0.0F && this.rotationZ[0] == 0.0F) {
            axis = 0;
         } else if (this.rotationX[0] == 0.0F && this.rotationY[0] != 0.0F && this.rotationZ[0] == 0.0F) {
            axis = 1;
         } else if (this.rotationX[0] == 0.0F && this.rotationY[0] == 0.0F && this.rotationZ[0] != 0.0F) {
            axis = 2;
         } else {
            axis = -1;
         }

         if (axis >= 0) {
            renderRevolveOverlay(rc, result, axis);
         }

         renderArrayRotateOverlay(
            rc,
            result.blockPos(),
            this.rotationCount[0],
            this.rotationType[0],
            this.rotationX[0],
            this.rotationY[0],
            this.rotationZ[0],
            this.arrayRotateAddTranslation,
            this.arrayRotateTranslationX[0],
            this.arrayRotateTranslationY[0],
            this.arrayRotateTranslationZ[0]
         );
      } else if (mode == 3) {
         renderTwistOverlay(rc, this.twistDegrees[0], this.twistAxis[0], this.twistAxis[1], this.twistAxis[2]);
      }
   }

   private static void renderRevolveOverlay(AxiomWorldRenderContext rc, RayCaster.RaycastResult result, int axis) {
      class_2338 offsetTarget = result.blockPos().method_10093(result.direction());
      class_2338 center = Selection.getSelectionBuffer().center();
      class_2338 min = Selection.getSelectionBuffer().min();
      class_2338 max = Selection.getSelectionBuffer().max();
      if (center != null && min != null && max != null) {
         class_2338 target;
         if (axis == 0) {
            int x = Math.max(min.method_10263(), Math.min(max.method_10263(), offsetTarget.method_10263()));
            target = new class_2338(x, result.blockPos().method_10264(), result.blockPos().method_10260());
         } else if (axis == 1) {
            int y = Math.max(min.method_10264(), Math.min(max.method_10264(), offsetTarget.method_10264()));
            target = new class_2338(result.blockPos().method_10263(), y, result.blockPos().method_10260());
         } else {
            int z = Math.max(min.method_10260(), Math.min(max.method_10260(), offsetTarget.method_10260()));
            target = new class_2338(result.blockPos().method_10263(), result.blockPos().method_10264(), z);
         }

         class_2338 furthest = PositionUtils.findFurthestPoint(min, max, target);
         class_2338 furthestDelta = furthest.method_10059(target);
         class_2338 opposite = target.method_10059(furthestDelta);
         if (axis == 0) {
            opposite = new class_2338(target.method_10263(), opposite.method_10264(), opposite.method_10260());
         } else if (axis == 1) {
            opposite = new class_2338(opposite.method_10263(), target.method_10264(), opposite.method_10260());
         } else if (axis == 2) {
            opposite = new class_2338(opposite.method_10263(), opposite.method_10264(), target.method_10260());
         }

         class_2338 closest = PositionUtils.findClosestPoint(min, max, target);
         class_4587 matrices = rc.poseStack();
         matrices.method_22903();
         matrices.method_22904(target.method_10263() - rc.x(), target.method_10264() - rc.y(), target.method_10260() - rc.z());
         class_243 inner = class_243.method_24954(closest.method_10059(target));
         float innerLength = (float)inner.method_1033();
         class_243 delta = inner.method_1029();
         inner = inner.method_1031(0.5 - delta.field_1352 * 0.5, 0.5 - delta.field_1351 * 0.5, 0.5 - delta.field_1350 * 0.5);
         class_243 outer = class_243.method_24954(opposite.method_10059(target));
         float outerLength = (float)outer.method_1033();
         delta = outer.method_1029();
         outer = outer.method_1031(0.5 + delta.field_1352 * 0.5, 0.5 + delta.field_1351 * 0.5, 0.5 + delta.field_1350 * 0.5);
         ModifyTool.RevolveOverlayArgs revolveOverlayArgs = new ModifyTool.RevolveOverlayArgs(axis, outer, inner, RenderHelper.baseLineWidth);
         if (!Objects.equals(lastRevolveOverlayArgs, revolveOverlayArgs)) {
            lastRevolveOverlayArgs = revolveOverlayArgs;
            class_243 outerF = outer;
            class_243 innerF = inner;
            revolveOverlayVertexData.update(
               class_5596.field_27377, class_290.field_29337, builder -> buildRevolveOverlayLines(builder, axis, outerF, innerF, outerLength, innerLength)
            );
         }

         AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
         RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, revolveOverlayVertexData.upload());
         RenderHelper.popModelViewStack();
         ProjectedText.renderProjectedText(
            String.format("%.1f", outerLength),
            matrices,
            rc.projection(),
            (opposite.method_10263() - target.method_10263()) / 2.0F + 0.5F,
            (opposite.method_10264() - target.method_10264()) / 2.0F + 0.5F,
            (opposite.method_10260() - target.method_10260()) / 2.0F + 0.5F
         );
         if (innerLength >= 0.25) {
            ProjectedText.renderProjectedText(
               String.format("%.1f", innerLength),
               matrices,
               rc.projection(),
               (closest.method_10263() - target.method_10263()) / 2.0F + 0.5F,
               (closest.method_10264() - target.method_10264()) / 2.0F + 0.5F,
               (closest.method_10260() - target.method_10260()) / 2.0F + 0.5F
            );
         }

         matrices.method_22909();
         if (axis == 0) {
            ScreenRenderHook.setOverlayText(
               class_2561.method_43470("Offset: ")
                  .method_27692(class_124.field_1054)
                  .method_10852(class_2561.method_43470(result.blockPos().method_10264() - center.method_10264() + " ").method_27692(class_124.field_1060))
                  .method_10852(class_2561.method_43470(result.blockPos().method_10260() - center.method_10260() + "").method_27692(class_124.field_1075))
            );
         } else if (axis == 1) {
            ScreenRenderHook.setOverlayText(
               class_2561.method_43470("Offset: ")
                  .method_27692(class_124.field_1054)
                  .method_10852(class_2561.method_43470(result.blockPos().method_10263() - center.method_10263() + " ").method_27692(class_124.field_1061))
                  .method_10852(class_2561.method_43470(result.blockPos().method_10260() - center.method_10260() + "").method_27692(class_124.field_1075))
            );
         } else if (axis == 2) {
            ScreenRenderHook.setOverlayText(
               class_2561.method_43470("Offset: ")
                  .method_27692(class_124.field_1054)
                  .method_10852(class_2561.method_43470(result.blockPos().method_10263() - center.method_10263() + " ").method_27692(class_124.field_1061))
                  .method_10852(class_2561.method_43470(result.blockPos().method_10264() - center.method_10264() + "").method_27692(class_124.field_1060))
            );
         }
      }
   }

   private static void buildRevolveOverlayLines(class_4588 bufferBuilder, int axis, class_243 outer, class_243 inner, float outerLength, float innerLength) {
      drawLine(bufferBuilder, 0.5F, 0.5F, 0.5F, (float)outer.field_1352, (float)outer.field_1351, (float)outer.field_1350, true);
      drawLine(bufferBuilder, 0.5F, 0.5F, 0.5F, (float)inner.field_1352, (float)inner.field_1351, (float)inner.field_1350, false);
      float centerX = 0.5F;
      float centerY = 0.5F;
      float centerZ = 0.5F;
      float lastX = 0.0F;
      float lastZ = 1.0F;

      for (int i = 1; i <= 360; i++) {
         float x = (float)Math.sin(Math.toRadians(i));
         float z = (float)Math.cos(Math.toRadians(i));
         if (axis == 0) {
            drawLine(
               bufferBuilder,
               centerX,
               centerY + lastX * outerLength,
               centerZ + lastZ * outerLength,
               centerX,
               centerY + x * outerLength,
               centerZ + z * outerLength,
               true
            );
            drawLine(
               bufferBuilder,
               centerX,
               centerY + lastX * innerLength,
               centerZ + lastZ * innerLength,
               centerX,
               centerY + x * innerLength,
               centerZ + z * innerLength,
               false
            );
         } else if (axis == 1) {
            drawLine(
               bufferBuilder,
               centerX + lastX * outerLength,
               centerY,
               centerZ + lastZ * outerLength,
               centerX + x * outerLength,
               centerY,
               centerZ + z * outerLength,
               true
            );
            drawLine(
               bufferBuilder,
               centerX + lastX * innerLength,
               centerY,
               centerZ + lastZ * innerLength,
               centerX + x * innerLength,
               centerY,
               centerZ + z * innerLength,
               false
            );
         } else if (axis == 2) {
            drawLine(
               bufferBuilder,
               centerX + lastX * outerLength,
               centerY + lastZ * outerLength,
               centerZ,
               centerX + x * outerLength,
               centerY + z * outerLength,
               centerZ,
               true
            );
            drawLine(
               bufferBuilder,
               centerX + lastX * innerLength,
               centerY + lastZ * innerLength,
               centerZ,
               centerX + x * innerLength,
               centerY + z * innerLength,
               centerZ,
               false
            );
         }

         lastX = x;
         lastZ = z;
      }
   }

   private static void renderArrayTranslateOverlay(
      AxiomWorldRenderContext rc, int count, int translationType, int translationX, int translationY, int translationZ
   ) {
      if (count <= 1024) {
         SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
         class_2338 max = selectionBuffer.max();
         class_2338 min = selectionBuffer.min();
         if (!selectionBuffer.isEmpty() && max != null && min != null) {
            int deltaX;
            int deltaY;
            int deltaZ;
            if (translationType == 0) {
               deltaX = translationX * (max.method_10263() - min.method_10263() + 1);
               deltaY = translationY * (max.method_10264() - min.method_10264() + 1);
               deltaZ = translationZ * (max.method_10260() - min.method_10260() + 1);
            } else {
               deltaX = translationX;
               deltaY = translationY;
               deltaZ = translationZ;
            }

            float sizeX = max.method_10263() + 1 - min.method_10263();
            float sizeY = max.method_10264() + 1 - min.method_10264();
            float sizeZ = max.method_10260() + 1 - min.method_10260();
            ModifyTool.ArrayTranslateOverlayArgs args = new ModifyTool.ArrayTranslateOverlayArgs(
               count, deltaX, deltaY, deltaZ, sizeX, sizeY, sizeZ, RenderHelper.baseLineWidth
            );
            if (!Objects.equals(lastArrayTranslateOverlayArgs, args)) {
               lastArrayTranslateOverlayArgs = args;
               arrayTranslateVertexData.update(
                  class_5596.field_27377,
                  class_290.field_29337,
                  builder -> {
                     for (int i = 1; i < count + 1; i++) {
                        Shapes.lineBox(
                           builder, deltaX * i, deltaY * i, deltaZ * i, sizeX + deltaX * i, sizeY + deltaY * i, sizeZ + deltaZ * i, RenderHelper.baseLineWidth
                        );
                     }
                  }
               );
            }

            class_4587 matrices = rc.poseStack();
            matrices.method_22903();
            matrices.method_22904(min.method_10263() - rc.x(), min.method_10264() - rc.y(), min.method_10260() - rc.z());
            RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
            AxiomRenderer.setShaderColour(0.33F, 1.0F, 1.0F, 1.0F);
            AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, arrayTranslateVertexData.upload());
            AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
            RenderHelper.popModelViewStack();
            matrices.method_22909();
         } else {
            arrayTranslateVertexData.close();
            lastArrayTranslateOverlayArgs = null;
         }
      }
   }

   private static void renderArrayRotateOverlay(
      AxiomWorldRenderContext rc,
      class_2338 target,
      int count,
      int rotationType,
      float rotationXDeg,
      float rotationYDeg,
      float rotationZDeg,
      boolean arrayRotateAddTranslation,
      int arrayRotateTranslationX,
      int arrayRotateTranslationY,
      int arrayRotateTranslationZ
   ) {
      if (count <= 1024) {
         SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
         class_2338 max = selectionBuffer.max();
         class_2338 min = selectionBuffer.min();
         if (!selectionBuffer.isEmpty() && max != null && min != null) {
            float rotationX;
            float rotationY;
            float rotationZ;
            if (rotationType == 0) {
               rotationX = 0.0F;
               rotationY = (float) (Math.PI * 2) / (count + 1);
               rotationZ = 0.0F;
            } else {
               rotationX = (float)Math.toRadians(rotationXDeg);
               rotationY = (float)Math.toRadians(rotationYDeg);
               rotationZ = (float)Math.toRadians(rotationZDeg);
            }

            ModifyTool.ArrayRotateOverlayArgs args = new ModifyTool.ArrayRotateOverlayArgs(
               count,
               rotationX,
               rotationY,
               rotationZ,
               target,
               min,
               max,
               arrayRotateAddTranslation,
               arrayRotateTranslationX,
               arrayRotateTranslationY,
               arrayRotateTranslationZ,
               RenderHelper.baseLineWidth
            );
            if (!Objects.equals(lastArrayRotateOverlayArgs, args)) {
               lastArrayRotateOverlayArgs = args;
               arrayRotateVertexData.update(
                  class_5596.field_27377,
                  class_290.field_29337,
                  builder -> {
                     int offsetX = Math.floorDiv(max.method_10263() + min.method_10263(), 2);
                     int offsetY = Math.floorDiv(max.method_10264() + min.method_10264(), 2);
                     int offsetZ = Math.floorDiv(max.method_10260() + min.method_10260(), 2);
                     int deltaX = target.method_10263() - offsetX;
                     int deltaY = target.method_10264() - offsetY;
                     int deltaZ = target.method_10260() - offsetZ;
                     class_4587 transformPoseStack = new class_4587();

                     for (int i = 1; i <= count; i++) {
                        float red = 0.33333334F;
                        float green = 1.0F;
                        float blue = 1.0F;
                        Matrix4f matrix4f = new Matrix4f();
                        matrix4f.rotateYXZ(rotationY * i, rotationX * i, rotationZ * i);
                        Vector4f offset = new Vector4f(deltaX, deltaY, deltaZ, 1.0F);
                        matrix4f.transform(offset);
                        transformPoseStack.method_22903();
                        transformPoseStack.method_22904(-Math.round(offset.x) + 0.5, -Math.round(offset.y) + 0.5, -Math.round(offset.z) + 0.5);
                        if (arrayRotateAddTranslation) {
                           transformPoseStack.method_46416(
                              Math.round((float)(arrayRotateTranslationX * i) / count),
                              Math.round((float)(arrayRotateTranslationY * i) / count),
                              Math.round((float)(arrayRotateTranslationZ * i) / count)
                           );
                        }

                        class_4665 pose = transformPoseStack.method_23760();
                        pose.method_23761().rotateYXZ(rotationY * i, rotationX * i, rotationZ * i);
                        pose.method_23762().rotateYXZ(rotationY * i, rotationX * i, rotationZ * i);
                        Shapes.lineBox(
                           transformPoseStack,
                           builder,
                           min.method_10263() - 0.5F - offsetX,
                           min.method_10264() - 0.5F - offsetY,
                           min.method_10260() - 0.5F - offsetZ,
                           max.method_10263() + 0.5F - offsetX,
                           max.method_10264() + 0.5F - offsetY,
                           max.method_10260() + 0.5F - offsetZ,
                           red,
                           green,
                           blue,
                           1.0F,
                           red,
                           green,
                           blue,
                           RenderHelper.baseLineWidth
                        );
                        transformPoseStack.method_22909();
                     }
                  }
               );
            }

            class_4587 matrices = rc.poseStack();
            matrices.method_22903();
            matrices.method_22904(target.method_10263() - rc.x(), target.method_10264() - rc.y(), target.method_10260() - rc.z());
            RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
            AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, arrayRotateVertexData.upload());
            RenderHelper.popModelViewStack();
            matrices.method_22909();
         } else {
            arrayRotateVertexData.clear();
            lastArrayRotateOverlayArgs = null;
         }
      }
   }

   private static void renderTwistOverlay(AxiomWorldRenderContext rc, int angleDegrees, float axisX, float axisY, float axisZ) {
      SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
      class_2338 max = selectionBuffer.max();
      class_2338 min = selectionBuffer.min();
      if (!selectionBuffer.isEmpty() && max != null && min != null) {
         float invLength = 1.0F / (float)Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
         if (Float.isFinite(invLength)) {
            axisX *= invLength;
            axisY *= invLength;
            axisZ *= invLength;
            float axisXF = axisX;
            float axisYF = axisY;
            float axisZF = axisZ;
            int offsetX = Math.floorDiv(max.method_10263() + min.method_10263(), 2);
            int offsetY = Math.floorDiv(max.method_10264() + min.method_10264(), 2);
            int offsetZ = Math.floorDiv(max.method_10260() + min.method_10260(), 2);
            ModifyTool.TwistOverlayArgs args = new ModifyTool.TwistOverlayArgs(angleDegrees, axisX, axisY, axisZ, min, max, RenderHelper.baseLineWidth);
            if (!Objects.equals(lastTwistOverlayArgs, args)) {
               lastTwistOverlayArgs = args;
               twistVertexData.update(class_5596.field_27377, class_290.field_29337, bufferBuilder -> {
                  float minDot = Float.MAX_VALUE;
                  float maxDot = Float.MIN_VALUE;
                  int minX = min.method_10263();
                  int minY = min.method_10264();
                  int minZ = min.method_10260();
                  int maxX = max.method_10263();
                  int maxY = max.method_10264();
                  int maxZ = max.method_10260();

                  for (int x = minX; x <= maxX + 1; x = maxX + 1) {
                     for (int y = minY; y <= maxY + 1; y = maxY + 1) {
                        for (int z = minZ; z <= maxZ + 1; z = maxZ + 1) {
                           float dot = (x - offsetX) * axisXF + (y - offsetY) * axisYF + (z - offsetZ) * axisZF;
                           minDot = Math.min(minDot, dot);
                           maxDot = Math.max(maxDot, dot);
                           if (z == maxZ + 1) {
                              break;
                           }
                        }

                        if (y == maxY + 1) {
                           break;
                        }
                     }

                     if (x == maxX + 1) {
                        break;
                     }
                  }

                  if (!(maxDot - minDot < 1.0E-4)) {
                     float red = 0.33333334F;
                     float green = 1.0F;
                     float blue = 1.0F;
                     Matrix4f matrix = new Matrix4f();
                     Vector4f vector4f = new Vector4f();
                     Vector3f[] last = new Vector3f[4];

                     for (class_2351 axis : class_2351.values()) {
                        Arrays.fill(last, null);

                        for (int v = min.method_30558(axis); v <= max.method_30558(axis) + 1; v++) {
                           for (int i = 0; i < 4; i++) {
                              int x;
                              int y;
                              int z;
                              switch (axis) {
                                 case field_11048:
                                    x = v;
                                    y = (i & 1) != 0 ? max.method_10264() + 1 : min.method_10264();
                                    z = (i & 2) != 0 ? max.method_10260() + 1 : min.method_10260();
                                    break;
                                 case field_11052:
                                    x = (i & 1) != 0 ? max.method_10263() + 1 : min.method_10263();
                                    y = v;
                                    z = (i & 2) != 0 ? max.method_10260() + 1 : min.method_10260();
                                    break;
                                 case field_11051:
                                    x = (i & 1) != 0 ? max.method_10263() + 1 : min.method_10263();
                                    y = (i & 2) != 0 ? max.method_10264() + 1 : min.method_10264();
                                    z = v;
                                    break;
                                 default:
                                    throw new FaultyImplementationError();
                              }

                              float dot = (x - offsetX) * axisXF + (y - offsetY) * axisYF + (z - offsetZ) * axisZF;
                              float angle = (float)Math.toRadians(angleDegrees) * (dot - minDot) / (maxDot - minDot);
                              matrix.rotation(angle, axisXF, axisYF, axisZF);
                              vector4f.set(x - offsetX - 0.5, y - offsetY - 0.5, z - offsetZ - 0.5, 1.0);
                              matrix.transform(vector4f);
                              float currX = vector4f.x + 0.5F;
                              float currY = vector4f.y + 0.5F;
                              float currZ = vector4f.z + 0.5F;
                              if (last[i] == null) {
                                 last[i] = new Vector3f(currX, currY, currZ);
                              } else {
                                 Shapes.line(bufferBuilder, red, green, blue, currX, currY, currZ, last[i].x, last[i].y, last[i].z);
                                 last[i].set(currX, currY, currZ);
                              }
                           }
                        }
                     }
                  }
               });
            }

            class_4587 matrices = rc.poseStack();
            matrices.method_22903();
            matrices.method_22904(offsetX - rc.x(), offsetY - rc.y(), offsetZ - rc.z());
            RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
            AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, twistVertexData.upload());
            RenderHelper.popModelViewStack();
            matrices.method_22909();
         }
      } else {
         twistVertexData.clear();
         lastTwistOverlayArgs = null;
      }
   }

   private static void drawLine(class_4588 bufferBuilder, float fromX, float fromY, float fromZ, float toX, float toY, float toZ, boolean green) {
      Shapes.line(bufferBuilder, green ? 0.1F : 1.0F, green ? 1.0F : 0.1F, 0.1F, fromX, fromY, fromZ, toX, toY, toZ);
   }

   @Override
   public void displayImguiOptions() {
      ImGuiHelper.combo("Mode", this.mode, new String[]{"Revolve", "Translate Copies", "Rotate Copies", "Twist"});
      String action = Keybinds.USE_TOOL.longKeyIdentifier();
      int mode = this.mode[0];
      if (mode == 0) {
         ImGui.sliderInt("Angle", this.revolveAngle, 0, 360);
         ImGuiHelper.combo("Axis", this.axis, new String[]{"X", "Y", "Z"});
         if (ImGui.checkbox("Add Translation", this.arrayRotateAddTranslation)) {
            this.arrayRotateAddTranslation = !this.arrayRotateAddTranslation;
         }

         if (this.arrayRotateAddTranslation) {
            ImGuiHelper.inputInt("Total X", this.arrayRotateTranslationX);
            ImGuiHelper.inputInt("Total Y", this.arrayRotateTranslationY);
            ImGuiHelper.inputInt("Total Z", this.arrayRotateTranslationZ);
         }

         if (Selection.getSelectionBuffer().isEmpty()) {
            ImGui.textUnformatted("⚠ Missing selection");
         } else {
            ImGui.textUnformatted(action + " to revolve around point");
         }
      } else if (mode == 1) {
         ImGui.sliderInt("Count", this.count, 1, 100);
         ImGuiHelper.combo("Type", this.translationType, new String[]{"Relative", "Absolute"});
         ImGuiHelper.tooltip("Relative - Offsets blocks by multiples of the selection size\nAbsolute - Offsets blocks by exact coordinates");
         String text = this.translationType[0] == 0 ? "Factor" : "Offset";
         ImGuiHelper.inputInt(text + " X", this.translationX);
         ImGuiHelper.inputInt(text + " Y", this.translationY);
         ImGuiHelper.inputInt(text + " Z", this.translationZ);
         if (Selection.getSelectionBuffer().isEmpty()) {
            ImGui.textUnformatted("⚠ Missing selection");
         } else {
            ImGui.textUnformatted(action + " to translate");
         }
      } else if (mode == 2) {
         ImGui.sliderInt("Count", this.rotationCount, 1, 100);
         ImGuiHelper.combo("Type", this.rotationType, new String[]{"Equidistant", "Custom Angle"});
         if (this.rotationType[0] == 1) {
            ImGuiHelper.inputFloat("Degrees X", this.rotationX);
            ImGuiHelper.inputFloat("Degrees Y", this.rotationY);
            ImGuiHelper.inputFloat("Degrees Z", this.rotationZ);
         }

         if (ImGui.checkbox("Add Translation", this.arrayRotateAddTranslation)) {
            this.arrayRotateAddTranslation = !this.arrayRotateAddTranslation;
         }

         if (this.arrayRotateAddTranslation) {
            ImGuiHelper.inputInt("Total X", this.arrayRotateTranslationX);
            ImGuiHelper.inputInt("Total Y", this.arrayRotateTranslationY);
            ImGuiHelper.inputInt("Total Z", this.arrayRotateTranslationZ);
         }

         if (Selection.getSelectionBuffer().isEmpty()) {
            ImGui.textUnformatted("⚠ Missing selection");
         } else {
            ImGui.textUnformatted(action + " to array rotate around point");
         }
      } else if (mode == 3) {
         ImGuiHelper.inputInt("Degrees", this.twistDegrees);
         ImGuiHelper.inputFloat("Axis", this.twistAxis);
         if (Selection.getSelectionBuffer().isEmpty()) {
            ImGui.textUnformatted("⚠ Missing selection");
         } else {
            ImGui.textUnformatted(action + " to twist selection");
         }
      }
   }

   @Override
   public String name() {
      return "Modify";
   }

   @Override
   public void writeSettings(class_2487 tag) {
   }

   @Override
   public void loadSettings(class_2487 tag) {
   }

   @Override
   public char iconChar() {
      return '\ue91e';
   }

   @Override
   public String keybindId() {
      return "modify";
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.TOOL_MODIFY, AxiomPermission.BUILD_SECTION);
   }

   private record ArrayRotateOverlayArgs(
      int count,
      float rotationX,
      float rotationY,
      float rotationZ,
      class_2338 target,
      class_2338 min,
      class_2338 max,
      boolean arrayRotateAddTranslation,
      int arrayRotateTranslationX,
      int arrayRotateTranslationY,
      int arrayRotateTranslationZ,
      float lineWidth
   ) {
   }

   private record ArrayTranslateOverlayArgs(int count, int deltaX, int deltaY, int deltaZ, float sizeX, float sizeY, float sizeZ, float lineWidth) {
   }

   private record RevolveOverlayArgs(int axis, class_243 inner, class_243 outer, float lineWidth) {
   }

   private record TwistOverlayArgs(int angleDegrees, float axisX, float axisY, float axisZ, class_2338 min, class_2338 max, float lineWidth) {
   }
}
