package com.moulberry.axiom.tools.ruler;

import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.render.AxiomVertexData;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.Shapes;
import com.moulberry.axiom.render.renderable.RenderableLine;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.tools.modelling.GizmoList;
import com.moulberry.axiom.utils.ProjectedText;
import com.moulberry.axiom.utils.RenderHelper;
import imgui.moulberry92.ImGui;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3726;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_638;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4fc;

public class RulerTool implements Tool {
   private static final int[] shapeMode = new int[]{0};
   private static final int[] displayMode = new int[]{0};
   private static int lastGizmoList = -1;
   private static final List<GizmoList> lines = new ArrayList<>();
   private static final List<RulerCircle> circles = new ArrayList<>();
   private class_2338 circleOrigin = null;
   private class_2351 circleAxis = null;
   private static final int[] splitSegments = new int[]{2};
   private class_2338 minimum = null;
   private class_2338 maximum = null;
   private float totalLengthEuclidean = 0.0F;
   private int totalLengthManhattan = 0;
   private static int RULER_SHAPE_LINE = 0;
   private static int RULER_SHAPE_CIRCLE = 1;
   private final RenderableLine previewRulerLine = new RenderableLine();
   private final AxiomVertexData previewRulerCircleLineVertexData = new AxiomVertexData();
   private final AxiomVertexData previewRulerCircleOutlineVertexData = new AxiomVertexData();
   private RulerCircle lastPreviewRulerCircle = null;
   private static final AxiomVertexData lineVertices = new AxiomVertexData();
   private static final AxiomVertexData blockOutlineVertices = new AxiomVertexData();
   private static boolean renderPointsDirty = true;
   private static class_243 renderPointsBasis = class_243.field_1353;

   @Override
   public void reset() {
      this.circleOrigin = null;
      this.circleAxis = null;
      this.recalculate();
   }

   private void clear() {
      lines.clear();
      circles.clear();
      this.reset();
   }

   @Override
   public UserAction.ActionResult callAction(UserAction action, Object object) {
      switch (action) {
         case RIGHT_MOUSE:
            RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
            if (result != null) {
               if (shapeMode[0] == RULER_SHAPE_LINE) {
                  for (GizmoList line : lines) {
                     if (line.hasActiveGizmo()) {
                        for (GizmoList other : lines) {
                           if (line != other) {
                              other.deselectActiveGizmo();
                           }
                        }

                        line.addGizmo(class_243.method_24953(result.blockPos()));
                        this.recalculate();
                        return UserAction.ActionResult.USED_STOP;
                     }
                  }

                  GizmoList gizmoList = new GizmoList();
                  gizmoList.addGizmo(class_243.method_24953(result.blockPos()));
                  lines.add(gizmoList);
                  this.recalculate();
               } else if (shapeMode[0] == RULER_SHAPE_CIRCLE) {
                  if (this.circleOrigin == null) {
                     this.circleOrigin = result.blockPos();
                     this.circleAxis = result.direction().method_10166();
                  } else {
                     for (RulerCircle circle : circles) {
                        circle.center().enableAxes = false;
                     }
                     class_2338 targetPos = switch (this.circleAxis) {
                        case field_11048 -> new class_2338(this.circleOrigin.method_10263(), result.blockPos().method_10264(), result.blockPos().method_10260());
                        case field_11052 -> new class_2338(result.blockPos().method_10263(), this.circleOrigin.method_10264(), result.blockPos().method_10260());
                        case field_11051 -> new class_2338(result.blockPos().method_10263(), result.blockPos().method_10264(), this.circleOrigin.method_10260());
                        default -> throw new IncompatibleClassChangeError();
                     };
                     if (!this.circleOrigin.equals(targetPos)) {
                        circles.add(new RulerCircle(this.circleOrigin, targetPos, this.circleAxis));
                     }

                     this.circleOrigin = null;
                     this.circleAxis = null;
                     this.recalculate();
                  }
               }
            }

            return UserAction.ActionResult.USED_STOP;
         case LEFT_MOUSE:
            if (shapeMode[0] == RULER_SHAPE_LINE) {
               for (GizmoList line : lines) {
                  if (line.hasActiveGizmo()) {
                     if (line.leftClick()) {
                        return UserAction.ActionResult.USED_STOP;
                     }
                     break;
                  }
               }

               for (GizmoList line : lines) {
                  if (line.leftClick()) {
                     return UserAction.ActionResult.USED_STOP;
                  }
               }
            } else if (shapeMode[0] == RULER_SHAPE_CIRCLE) {
               for (RulerCircle circle : circles) {
                  Gizmo gizmo = circle.center();
                  if (gizmo.enableAxes && gizmo.leftClick()) {
                     return UserAction.ActionResult.USED_STOP;
                  }

                  gizmo.enableAxes = false;
               }

               for (RulerCircle circle : circles) {
                  Gizmo gizmo = circle.center();
                  if (gizmo.leftClick()) {
                     for (RulerCircle other : circles) {
                        if (circle != other) {
                           other.center().enableAxes = false;
                        }
                     }

                     return UserAction.ActionResult.USED_STOP;
                  }

                  gizmo.enableAxes = false;
               }
            }

            return UserAction.ActionResult.NOT_HANDLED;
         case ESCAPE:
         case ENTER:
            boolean deselected = false;

            for (GizmoList line : lines) {
               deselected |= line.hasActiveGizmo();
               line.deselectActiveGizmo();
            }

            for (RulerCircle circle : circles) {
               deselected |= circle.center().enableAxes;
               circle.center().enableAxes = false;
            }

            if (deselected) {
               return UserAction.ActionResult.USED_STOP;
            }
            break;
         case DELETE:
            if (shapeMode[0] == RULER_SHAPE_LINE) {
               for (GizmoList line : lines) {
                  if (line.hasActiveGizmo()) {
                     line.delete();
                     this.recalculate();
                     return UserAction.ActionResult.USED_STOP;
                  }
               }
            } else if (shapeMode[0] == RULER_SHAPE_CIRCLE && circles.removeIf(circlex -> circlex.center().enableAxes)) {
               return UserAction.ActionResult.USED_STOP;
            }

            this.clear();
            break;
         case REDO:
            if (shapeMode[0] == RULER_SHAPE_LINE) {
               if (lastGizmoList >= 0 && lastGizmoList < lines.size()) {
                  GizmoList line = lines.get(lastGizmoList);
                  if (line.redo()) {
                     this.recalculate();
                     return UserAction.ActionResult.USED_STOP;
                  }
               }

               for (GizmoList line : lines) {
                  if (line.redo()) {
                     this.recalculate();
                     return UserAction.ActionResult.USED_STOP;
                  }
               }
            }

            return UserAction.ActionResult.USED_STOP;
         case UNDO:
            if (shapeMode[0] == RULER_SHAPE_LINE) {
               if (lastGizmoList >= 0 && lastGizmoList < lines.size()) {
                  GizmoList line = lines.get(lastGizmoList);
                  if (line.undo()) {
                     this.recalculate();
                     return UserAction.ActionResult.USED_STOP;
                  }
               }

               for (GizmoList line : lines) {
                  if (line.undo()) {
                     this.recalculate();
                     return UserAction.ActionResult.USED_STOP;
                  }
               }
            } else if (shapeMode[0] == RULER_SHAPE_CIRCLE && circles.removeIf(circlex -> circlex.center().enableAxes)) {
               this.recalculate();
               return UserAction.ActionResult.USED_STOP;
            }

            return UserAction.ActionResult.USED_STOP;
      }

      return UserAction.ActionResult.NOT_HANDLED;
   }

   @Override
   public void render(AxiomWorldRenderContext rc) {
      Selection.render(rc, true);
      boolean showRaycastOverlay = true;
      if (shapeMode[0] == RULER_SHAPE_LINE) {
         for (GizmoList line : lines) {
            if (line.hasGrabbedGizmo()) {
               showRaycastOverlay = false;
               break;
            }
         }
      }

      for (int i = 0; i < lines.size(); i++) {
         GizmoList line = lines.get(i);
         if (line.isEmpty() && lastGizmoList != i) {
            lines.remove(i);
            break;
         }
      }

      if (shapeMode[0] == RULER_SHAPE_LINE) {
         for (int i = 0; i < lines.size(); i++) {
            GizmoList line = lines.get(i);
            if (line.updateGizmos(rc)) {
               this.recalculate();
            }

            line.renderGizmos(rc);
            if (line.hasActiveGizmo()) {
               lastGizmoList = i;
               Gizmo last = line.getGizmos().get(line.getGizmos().size() - 1);
               if (last.enableAxes && !last.isGrabbed()) {
                  RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
                  if (result != null) {
                     class_2338 fromBlock = last.getTargetPosition();
                     class_2338 target = result.blockPos();
                     this.previewRulerLine.render(rc, class_243.method_24953(fromBlock), class_243.method_24953(target), -669118);
                     class_4587 matrices = rc.poseStack();
                     matrices.method_22903();
                     matrices.method_22904(target.method_10263() - rc.x(), target.method_10264() - rc.y(), target.method_10260() - rc.z());
                     class_2338 offsetToTarget = fromBlock.method_10059(target);
                     boolean displayDistance = displayMode[0] == 1;
                     drawDistanceTextForLine(matrices, rc.projection(), displayDistance, offsetToTarget, class_2338.field_10980, class_243.field_1353);
                     matrices.method_22909();
                  }
               }
            }
         }
      } else if (shapeMode[0] == RULER_SHAPE_CIRCLE) {
         if (!circles.isEmpty()) {
            class_243 lookDirection = Tool.getLookDirection();
            boolean isLeftDown = Tool.isMouseDown(0);
            boolean isCtrlDown = EditorUI.isCtrlOrCmdDown();
            boolean showGizmo = !EditorUI.isActive() || !isCtrlDown;
            boolean renderGizmos = showGizmo;
            boolean positionChanged = false;

            for (RulerCircle circle : circles) {
               Gizmo gizmo = circle.center();
               class_243 before = gizmo.getTargetVec();
               gizmo.update(rc.nanos(), lookDirection, isLeftDown, isCtrlDown, showGizmo);
               gizmo.setAxisDirections(
                  rc.x() > gizmo.getTargetPosition().method_10263(),
                  rc.y() > gizmo.getTargetPosition().method_10264(),
                  rc.z() > gizmo.getTargetPosition().method_10260()
               );
               if (gizmo.isGrabbed()) {
                  renderGizmos = true;
                  showRaycastOverlay = false;
               }

               class_243 after = gizmo.getTargetVec();
               if (!before.equals(after)) {
                  positionChanged = true;
               }
            }

            if (renderGizmos) {
               for (RulerCircle circle : circles) {
                  circle.center().render(rc, isCtrlDown);
               }
            }

            if (positionChanged) {
               this.recalculate();
            }
         }

         if (this.circleOrigin != null) {
            showRaycastOverlay = false;
            RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
            if (result != null) {
               class_2338 targetPos = switch (this.circleAxis) {
                  case field_11048 -> new class_2338(this.circleOrigin.method_10263(), result.blockPos().method_10264(), result.blockPos().method_10260());
                  case field_11052 -> new class_2338(result.blockPos().method_10263(), this.circleOrigin.method_10264(), result.blockPos().method_10260());
                  case field_11051 -> new class_2338(result.blockPos().method_10263(), result.blockPos().method_10264(), this.circleOrigin.method_10260());
                  default -> throw new IncompatibleClassChangeError();
               };
               RulerCircle rulerCircle = new RulerCircle(this.circleOrigin.method_10062(), targetPos, this.circleAxis);
               class_243 origin = class_243.method_24953(this.circleOrigin);
               if (!Objects.equals(this.lastPreviewRulerCircle, rulerCircle)) {
                  this.lastPreviewRulerCircle = rulerCircle;
                  this.previewRulerCircleLineVertexData
                     .update(class_5596.field_27377, class_290.field_29337, builder -> rulerCircle.drawLineFromCenterToEdge(builder, origin));
                  this.previewRulerCircleOutlineVertexData
                     .update(
                        class_5596.field_27377,
                        class_290.field_29337,
                        builder -> rulerCircle.drawCircle(builder, class_310.method_1551().field_1687, -668862, origin)
                     );
               }

               class_4587 matrices = rc.poseStack();
               matrices.method_22903();
               matrices.method_22904(origin.field_1352 - rc.x(), origin.field_1351 - rc.y(), origin.field_1350 - rc.z());
               RenderHelper.pushModelViewMatrix(matrices.method_23760().method_23761());
               AxiomRenderer.setShaderColour(0.961F, 0.796F, 0.259F, 1.0F);
               AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, this.previewRulerCircleLineVertexData.upload());
               AxiomRenderer.setShaderColour(0.961F, 0.796F, 0.259F, 0.35F);
               AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, this.previewRulerCircleLineVertexData.upload());
               AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
               AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, this.previewRulerCircleOutlineVertexData.upload());
               boolean displayDistance = displayMode[0] == 1;
               drawDistanceTextForCircle(matrices, rc.projection(), rulerCircle, displayDistance, origin);
               RenderHelper.popModelViewStack();
               matrices.method_22909();
            }
         }
      }

      if (showRaycastOverlay) {
         RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
         Tool.renderRaycastOverlay(rc, result);
      }
   }

   public static void renderPoints(AxiomWorldRenderContext rc) {
      if (lines.isEmpty() && circles.isEmpty()) {
         lineVertices.clear();
         blockOutlineVertices.clear();
         renderPointsDirty = false;
      } else {
         if (renderPointsDirty || renderPointsBasis.method_1025(rc.position()) > 65536.0) {
            class_243 basis = rc.position();
            renderPointsBasis = basis;
            lineVertices.update(class_5596.field_27377, class_290.field_29337, builder -> buildLines(builder, basis));
            blockOutlineVertices.update(class_5596.field_27377, class_290.field_29337, builder -> buildBlockOutlines(builder, basis));
         }

         class_4587 poseStack = rc.poseStack();
         poseStack.method_22903();
         poseStack.method_22904(renderPointsBasis.method_10216() - rc.x(), renderPointsBasis.method_10214() - rc.y(), renderPointsBasis.method_10215() - rc.z());
         RenderHelper.pushModelViewMatrix(poseStack.method_23760().method_23761());
         AxiomRenderer.setShaderColour(1.0F, 0.1F, 0.1F, 1.0F);
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, lineVertices.upload());
         AxiomRenderer.setShaderColour(1.0F, 0.1F, 0.1F, 0.3F);
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_IGNORE_DEPTH, null, lineVertices.upload());
         AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
         AxiomRenderer.renderPipeline(AxiomRenderPipelines.LINES_WITHOUT_WRITE_DEPTH, null, blockOutlineVertices.upload());
         RenderHelper.popModelViewStack();
         poseStack.method_22909();
         drawDistanceText(poseStack, rc.projection(), rc.position());
      }
   }

   private static void drawDistanceText(class_4587 matrix, Matrix4fc projection, class_243 origin) {
      boolean displayDistance = displayMode[0] == 1;

      for (GizmoList line : lines) {
         drawDistanceTextForLines(matrix, projection, line, displayDistance, origin);
      }

      for (RulerCircle circle : circles) {
         drawDistanceTextForCircle(matrix, projection, circle, displayDistance, origin);
      }
   }

   private static void drawDistanceTextForLines(class_4587 matrix, Matrix4fc projection, GizmoList line, boolean displayDistance, class_243 origin) {
      List<Gizmo> gizmos = line.getGizmos();

      for (int i = 0; i < gizmos.size() - 1; i++) {
         class_2338 from = gizmos.get(i).getTargetPosition();
         class_2338 to = gizmos.get(i + 1).getTargetPosition();
         drawDistanceTextForLine(matrix, projection, displayDistance, to, from, origin);
      }
   }

   private static void drawDistanceTextForLine(
      class_4587 matrix, Matrix4fc projection, boolean displayDistance, class_2338 to, class_2338 from, class_243 origin
   ) {
      float dx = to.method_10263() - from.method_10263();
      float dy = to.method_10264() - from.method_10264();
      float dz = to.method_10260() - from.method_10260();
      if (displayDistance) {
         float distance = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
         if (distance > 1.0F) {
            ProjectedText.renderProjectedText(
               String.format("+%.1f", distance),
               matrix,
               projection,
               (float)(from.method_10263() - origin.field_1352) + dx * 0.5F + 0.5F,
               (float)(from.method_10264() - origin.field_1351) + dy * 0.5F + 0.5F,
               (float)(from.method_10260() - origin.field_1350) + dz * 0.5F + 0.5F
            );
         }
      } else {
         int bx = Math.abs(to.method_10263() - from.method_10263()) + 1;
         int by = Math.abs(to.method_10264() - from.method_10264()) + 1;
         int bz = Math.abs(to.method_10260() - from.method_10260()) + 1;
         int distance = Math.max(bx, Math.max(by, bz));
         if (distance > 1) {
            ProjectedText.renderProjectedText(
               String.format("%d", distance),
               matrix,
               projection,
               (float)(from.method_10263() - origin.field_1352) + dx * 0.5F + 0.5F,
               (float)(from.method_10264() - origin.field_1351) + dy * 0.5F + 0.5F,
               (float)(from.method_10260() - origin.field_1350) + dz * 0.5F + 0.5F
            );
         }
      }
   }

   private static void drawDistanceTextForCircle(class_4587 matrix, Matrix4fc projection, RulerCircle circle, boolean displayDistance, class_243 origin) {
      class_2338 from = circle.center().getTargetPosition();
      class_2338 to = from.method_10081(circle.offset());
      float dx = to.method_10263() - from.method_10263();
      float dy = to.method_10264() - from.method_10264();
      float dz = to.method_10260() - from.method_10260();
      if (displayDistance) {
         float distance = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
         if (distance > 1.0F) {
            ProjectedText.renderProjectedText(
               String.format("r=%.1f", distance),
               matrix,
               projection,
               (float)(from.method_10263() - origin.field_1352) + dx * 0.5F + 0.5F,
               (float)(from.method_10264() - origin.field_1351) + dy * 0.5F + 0.5F,
               (float)(from.method_10260() - origin.field_1350) + dz * 0.5F + 0.5F
            );
         }

         int radius = circle.radius();
         float circumference = (float)(radius * 2 * Math.PI);
         ProjectedText.renderProjectedText(
            String.format("c=%.1f", circumference),
            matrix,
            projection,
            (float)(to.method_10263() - origin.field_1352),
            (float)(to.method_10264() - origin.field_1351),
            (float)(to.method_10260() - origin.field_1350)
         );
      } else {
         int bx = Math.abs(to.method_10263() - from.method_10263()) + 1;
         int by = Math.abs(to.method_10264() - from.method_10264()) + 1;
         int bz = Math.abs(to.method_10260() - from.method_10260()) + 1;
         int distance = Math.max(bx, Math.max(by, bz));
         if (distance > 1) {
            ProjectedText.renderProjectedText(
               String.format("r=%d", distance),
               matrix,
               projection,
               (float)(from.method_10263() - origin.field_1352) + dx * 0.5F + 0.5F,
               (float)(from.method_10264() - origin.field_1351) + dy * 0.5F + 0.5F,
               (float)(from.method_10260() - origin.field_1350) + dz * 0.5F + 0.5F
            );
         }

         int blockCountCircumference = circle.blockCount();
         ProjectedText.renderProjectedText(
            String.format("c=%d", blockCountCircumference),
            matrix,
            projection,
            (float)(to.method_10263() - origin.field_1352),
            (float)(to.method_10264() - origin.field_1351),
            (float)(to.method_10260() - origin.field_1350)
         );
      }
   }

   private static void buildBlockOutlines(class_4588 builder, class_243 origin) {
      class_638 level = class_310.method_1551().field_1687;
      if (level != null) {
         for (GizmoList line : lines) {
            for (Gizmo gizmo : line.getGizmos()) {
               class_2338 point = gizmo.getTargetPosition();
               class_2680 blockState = level.method_8320(point);
               class_265 voxelShape = blockState.method_26172(level, point, class_3726.method_16194());
               Shapes.blockOutline(
                  builder,
                  voxelShape,
                  -16399395,
                  point.method_10263() - origin.field_1352,
                  point.method_10264() - origin.field_1351,
                  point.method_10260() - origin.field_1350
               );
            }
         }

         for (RulerCircle circle : circles) {
            circle.drawCircle(builder, level, -16399395, origin);
         }
      }
   }

   private static void buildLines(class_4588 bufferBuilder, class_243 origin) {
      for (GizmoList line : lines) {
         List<Gizmo> gizmos = line.getGizmos();

         for (int i = 0; i < gizmos.size() - 1; i++) {
            class_243 from = gizmos.get(i).getTargetVec();
            class_243 to = gizmos.get(i + 1).getTargetVec();
            Shapes.line(bufferBuilder, 1.0F, 1.0F, 1.0F, from.method_1020(origin), to.method_1020(origin));
         }
      }

      for (RulerCircle circle : circles) {
         circle.drawLineFromCenterToEdge(bufferBuilder, origin);
      }
   }

   @Override
   public void displayImguiOptions() {
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.ruler"));
      ImGuiHelper.combo("Mode", shapeMode, new String[]{"Lines", "Circle"});
      ImGuiHelper.combo(
         AxiomI18n.get("axiom.tool.ruler.display"),
         displayMode,
         new String[]{AxiomI18n.get("axiom.tool.ruler.display.block_count"), AxiomI18n.get("axiom.tool.ruler.display.distance")}
      );
      ImGuiHelper.separatorWithText("Actions");
      boolean canSelectedCenter = this.minimum != null && this.maximum != null;
      if (!canSelectedCenter) {
         ImGui.beginDisabled();
      }

      if (ImGui.button(AxiomI18n.get("axiom.tool.ruler.select_center")) && canSelectedCenter) {
         Selection.clearSelection();
         int minX = Math.floorDiv(this.minimum.method_10263() + this.maximum.method_10263(), 2);
         int minY = Math.floorDiv(this.minimum.method_10264() + this.maximum.method_10264(), 2);
         int minZ = Math.floorDiv(this.minimum.method_10260() + this.maximum.method_10260(), 2);
         int maxX = (this.maximum.method_10263() - this.minimum.method_10263() & 1) == 0 ? minX : minX + 1;
         int maxY = (this.maximum.method_10264() - this.minimum.method_10264() & 1) == 0 ? minY : minY + 1;
         int maxZ = (this.maximum.method_10260() - this.minimum.method_10260() & 1) == 0 ? minZ : minZ + 1;
         Selection.addAABBWithHistory(new class_2338(minX, minY, minZ), new class_2338(maxX, maxY, maxZ), true);
         ToolManager.setToolSelected(false);
      }

      if (ImGui.button(AxiomI18n.get("axiom.tool.ruler.split")) && canSelectedCenter) {
         ImGui.openPopup("##SplitPopup");
      }

      if (!canSelectedCenter) {
         ImGui.endDisabled();
      }

      if (ImGuiHelper.beginPopup("##SplitPopup")) {
         if (splitSegments[0] < 2) {
            splitSegments[0] = 2;
         }

         ImGui.setNextItemWidth(100.0F);
         ImGui.sliderInt("Segments", splitSegments, 2, 16);
         boolean canSplit = false;

         for (GizmoList line : lines) {
            int index = line.getActiveGizmoIndex();
            if (index > 0) {
               canSplit = true;
               break;
            }
         }

         if (!canSplit) {
            ImGui.beginDisabled();
         }

         if (ImGui.button("Split") && canSplit) {
            for (GizmoList line : lines) {
               int index = line.getActiveGizmoIndex();
               if (index > 0) {
                  Gizmo previousGizmo = line.getGizmos().get(index - 1);
                  Gizmo selectedGizmo = line.getGizmos().get(index);
                  class_243 from = previousGizmo.getTargetVec();
                  class_243 to = selectedGizmo.getTargetVec();
                  class_243 delta = to.method_1020(from);
                  line.setActiveGizmo(index - 1);
                  int segments = Math.max(2, splitSegments[0]);

                  for (int i = 1; i < segments; i++) {
                     float partial = (float)i / segments;
                     class_243 mid = from.method_1019(delta.method_1021(partial));
                     line.addGizmo(mid);
                  }
               }
            }
         }

         if (!canSplit) {
            ImGui.endDisabled();
         }

         ImGui.sameLine();
         if (ImGui.button("Cancel")) {
            ImGui.closeCurrentPopup();
         }

         ImGui.endPopup();
      }

      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.ruler.information"));
      NumberFormat format = NumberFormat.getInstance();
      if (this.minimum != null && this.maximum != null) {
         ImGui.textUnformatted(AxiomI18n.get("axiom.tool.ruler.total_length_euclidean", String.format("%.2f", this.totalLengthEuclidean)));
         ImGui.textUnformatted(AxiomI18n.get("axiom.tool.ruler.total_length_manhattan", format.format(this.totalLengthManhattan)));
         ImGui.textUnformatted(
            AxiomI18n.get(
               "axiom.tool.ruler.minimum",
               format.format(this.minimum.method_10263()),
               format.format(this.minimum.method_10264()),
               format.format(this.minimum.method_10260())
            )
         );
         ImGui.textUnformatted(
            AxiomI18n.get(
               "axiom.tool.ruler.maximum",
               format.format(this.maximum.method_10263()),
               format.format(this.maximum.method_10264()),
               format.format(this.maximum.method_10260())
            )
         );
         int boundingX = this.maximum.method_10263() - this.minimum.method_10263() + 1;
         int boundingY = this.maximum.method_10264() - this.minimum.method_10264() + 1;
         int boundingZ = this.maximum.method_10260() - this.minimum.method_10260() + 1;
         ImGui.textUnformatted(AxiomI18n.get("axiom.tool.ruler.bounding_size", format.format(boundingX), format.format(boundingY), format.format(boundingZ)));
      } else {
         ImGui.beginDisabled();
         ImGui.textUnformatted(AxiomI18n.get("axiom.tool.ruler.no_information"));
         ImGui.endDisabled();
      }

      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.ruler.points"));
      if (ImGui.button("Clear (Delete)")) {
         this.clear();
      }
   }

   private void recalculate() {
      this.totalLengthEuclidean = 0.0F;
      this.totalLengthManhattan = 0;
      this.minimum = null;
      this.maximum = null;
      renderPointsDirty = true;

      for (GizmoList line : lines) {
         List<Gizmo> gizmos = line.getGizmos();
         if (!gizmos.isEmpty()) {
            for (int i = 0; i < gizmos.size() - 1; i++) {
               class_2338 one = gizmos.get(i).getTargetPosition();
               class_2338 two = gizmos.get(i + 1).getTargetPosition();
               this.totalLengthEuclidean = (float)(this.totalLengthEuclidean + Math.sqrt(one.method_10262(two)));
               this.totalLengthManhattan = this.totalLengthManhattan + one.method_19455(two);
            }

            if (this.minimum == null) {
               this.minimum = gizmos.get(0).getTargetPosition();
            }

            if (this.maximum == null) {
               this.maximum = gizmos.get(0).getTargetPosition();
            }

            for (Gizmo gizmo : gizmos) {
               class_2338 point = gizmo.getTargetPosition();
               this.minimum = new class_2338(
                  Math.min(this.minimum.method_10263(), point.method_10263()),
                  Math.min(this.minimum.method_10264(), point.method_10264()),
                  Math.min(this.minimum.method_10260(), point.method_10260())
               );
               this.maximum = new class_2338(
                  Math.max(this.maximum.method_10263(), point.method_10263()),
                  Math.max(this.maximum.method_10264(), point.method_10264()),
                  Math.max(this.maximum.method_10260(), point.method_10260())
               );
            }
         }
      }
   }

   @Override
   public String name() {
      return AxiomI18n.get("axiom.tool.ruler");
   }

   @Override
   public void writeSettings(class_2487 tag) {
      tag.method_10569("DisplayMode", displayMode[0]);
   }

   @Override
   public void loadSettings(class_2487 tag) {
      displayMode[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "DisplayMode", 0);
   }

   @Override
   public char iconChar() {
      return '\ue909';
   }

   @Override
   public String keybindId() {
      return "ruler";
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.TOOL_RULER);
   }
}
