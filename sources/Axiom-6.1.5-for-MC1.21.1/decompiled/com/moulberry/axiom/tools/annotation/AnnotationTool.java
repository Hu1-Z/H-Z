package com.moulberry.axiom.tools.annotation;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.annotations.AnnotationHistoryElement;
import com.moulberry.axiom.annotations.AnnotationUpdateAction;
import com.moulberry.axiom.annotations.data.AnnotationData;
import com.moulberry.axiom.annotations.data.BoxOutlineAnnotationData;
import com.moulberry.axiom.annotations.data.FreehandOutlineAnnotationData;
import com.moulberry.axiom.annotations.data.ImageAnnotationData;
import com.moulberry.axiom.annotations.data.LineAnnotationData;
import com.moulberry.axiom.annotations.data.LinesOutlineAnnotationData;
import com.moulberry.axiom.annotations.data.TextAnnotationData;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.packets.AxiomServerboundAnnotationUpdate;
import com.moulberry.axiom.packets.SupportedProtocol;
import com.moulberry.axiom.pather.ToolPatherPoint;
import com.moulberry.axiom.pather.ToolPatherVec3;
import com.moulberry.axiom.rasterization.Rasterization2D;
import com.moulberry.axiom.rasterization.Rasterization3D;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.annotations.Annotation;
import com.moulberry.axiom.render.annotations.Annotations;
import com.moulberry.axiom.render.annotations.LineAnnotation;
import com.moulberry.axiom.render.annotations.OutlineAnnotation;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.utils.PositionUtils;
import imgui.moulberry92.ImGui;
import imgui.moulberry92.type.ImString;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector2i;
import org.joml.Vector3f;

public class AnnotationTool implements Tool {
   public static EnumSet<AnnotationsDisabled> annotationsDisabled = EnumSet.noneOf(AnnotationsDisabled.class);
   private boolean raycastFluids = true;
   @Nullable
   private ToolPatherVec3 linePather = null;
   private class_2382 startQuantized = null;
   private class_2382 lastQuantized = null;
   private class_2350 currentDirection = null;
   private class_2350 lastUsedDirection = null;
   private class_243 lastRaycastPosition = null;
   private final List<class_243> raycastPositions = new ArrayList<>();
   private final ByteList quantizedLineOffsets = new ByteArrayList();
   private final int[] outlineMode = new int[]{0};
   private static final int OUTLINE_MODE_FREEHAND = 0;
   private static final int OUTLINE_MODE_LINES = 1;
   private static final int OUTLINE_MODE_BOX = 2;
   private ToolPatherPoint outlinePather = null;
   private class_2338 startOutline = null;
   private final class_2339 lastOutlinePos = new class_2339();
   private int outlineOffsetIndex = 0;
   private final ByteArrayList outlineOffsets = new ByteArrayList();
   private final LongArrayList outlineLines = new LongArrayList();
   private class_2338 outlineBoxStart = null;
   private boolean maxBoxSizeReached = false;
   private class_241 deleteMouseDragStart = null;
   public Gizmo selectedGizmo = null;
   public UUID lastSelectedAnnotation = null;
   public UUID selectedAnnotation = null;
   public UUID justPlacedAnnotation = null;
   private final int[] tool = new int[]{0};
   private static final int TOOL_DRAW = 0;
   private static final int TOOL_OUTLINE = 1;
   private static final int TOOL_TEXT = 2;
   private static final int TOOL_IMAGE = 3;
   private static final int TOOL_ERASE = 4;
   private static final int TOOL_MOVE = 5;
   private static final String[] TOOL_NAMES = new String[]{"Draw", "Outline", "Text", "Image", "Erase", "Move"};
   private static final String[] TOOL_ICONS = new String[]{"\ue924", "\ue927", "\ue925", "\ue926", "\ue922", "\ue923"};
   private boolean textShadow = true;
   private final int[] textScale = new int[]{1};
   private final int[] billboardMode = new int[]{0};
   private final ImString textContent = new ImString();
   private final float[] colour = new float[]{1.0F, 1.0F, 1.0F};
   private final float[] opacity = new float[]{1.0F};
   private final float[] lineWidth = new float[]{2.0F};
   private final int[] imageWidth = new int[]{8};
   private final ImString imageUrl = new ImString();

   public AnnotationTool() {
      this.textContent.inputData.isResizable = true;
      this.imageUrl.inputData.isResizable = true;
   }

   @Override
   public void reset() {
      this.linePather = null;
      this.startQuantized = null;
      this.lastQuantized = null;
      this.currentDirection = null;
      this.lastUsedDirection = null;
      this.lastRaycastPosition = null;
      this.raycastPositions.clear();
      this.quantizedLineOffsets.clear();
      this.outlinePather = null;
      this.startOutline = null;
      this.outlineOffsetIndex = 0;
      this.outlineOffsets.clear();
      this.outlineBoxStart = null;
      this.maxBoxSizeReached = false;
      this.outlineLines.clear();
      this.deleteMouseDragStart = null;
      this.lastRaycastPosition = null;
      this.raycastPositions.clear();
      this.selectedGizmo = null;
      this.selectedAnnotation = null;
      this.lastSelectedAnnotation = null;
      this.justPlacedAnnotation = null;
      OutlineAnnotation.resetCachedStatic();
   }

   private static boolean compatibleSign(int a, int b) {
      return Math.abs(a) > 1 && Math.abs(b) > 0 ? a > 0 == b > 0 : true;
   }

   public static boolean leftQuantizedCloserToEdge(int a, int b) {
      a %= 16;
      if (a > 8) {
         a -= 16;
      }

      if (a < -8) {
         a += 16;
      }

      b %= 16;
      if (b > 8) {
         b -= 16;
      }

      if (b < -8) {
         b += 16;
      }

      return Math.abs(a) < Math.abs(b);
   }

   private static class_2382 quantize(class_243 vec3) {
      return new class_2382((int)Math.round(vec3.field_1352 * 16.0), (int)Math.round(vec3.field_1351 * 16.0), (int)Math.round(vec3.field_1350 * 16.0));
   }

   @Override
   public UserAction.ActionResult callAction(UserAction action, Object object) {
      if (!annotationsDisabled.isEmpty()) {
         return UserAction.ActionResult.NOT_HANDLED;
      }

      switch (action) {
         case RIGHT_MOUSE:
            if (this.tool[0] != 1) {
               this.reset();
            } else {
               switch (this.outlineMode[0]) {
                  case 0:
                     this.reset();
                     break;
                  case 1:
                     if (this.outlineLines.isEmpty()) {
                        this.reset();
                     }
                     break;
                  case 2:
                     if (this.outlineBoxStart == null) {
                        this.reset();
                     }
               }
            }

            switch (this.tool[0]) {
               case 0:
                  RayCaster.RaycastResult resultx = Tool.raycastBlock(false, false, this.raycastFluids);
                  if (resultx != null) {
                     this.linePather = new ToolPatherVec3();
                     this.startQuantized = quantize(resultx.getLocation());
                     this.lastRaycastPosition = resultx.getLocation();
                     this.lastUsedDirection = resultx.getDirection();
                     this.lastQuantized = this.startQuantized;
                  }
                  break;
               case 1:
                  RayCaster.RaycastResult result = Tool.raycastBlock(false, false, this.raycastFluids);
                  if (result != null) {
                     switch (this.outlineMode[0]) {
                        case 0:
                           this.outlinePather = new ToolPatherPoint(false);
                           this.outlinePather.includeFluids = this.raycastFluids;
                           this.outlineOffsetIndex = 0;
                           this.outlineOffsets.clear();
                           OutlineAnnotation.resetCachedStatic();
                           break;
                        case 1:
                           if (this.outlineLines.isEmpty()) {
                              this.outlineLines.add(result.blockPos().method_10063());
                              OutlineAnnotation.resetCachedStatic();
                           } else {
                              long lastPos = this.outlineLines.getLong(this.outlineLines.size() - 1);
                              class_2338 from = class_2338.method_10092(lastPos);
                              class_2338 to = result.blockPos();
                              if (!from.equals(to)) {
                                 this.outlineLines.add(to.method_10063());
                                 OutlineAnnotation.resetCachedStatic();
                              }
                           }
                           break;
                        case 2:
                           if (this.outlineBoxStart == null) {
                              this.outlineBoxStart = result.blockPos();
                              this.maxBoxSizeReached = false;
                           } else {
                              int minX = Math.min(this.outlineBoxStart.method_10263(), result.blockPos().method_10263());
                              int minY = Math.min(this.outlineBoxStart.method_10264(), result.blockPos().method_10264());
                              int minZ = Math.min(this.outlineBoxStart.method_10260(), result.blockPos().method_10260());
                              int maxX = Math.max(this.outlineBoxStart.method_10263(), result.blockPos().method_10263());
                              int maxY = Math.max(this.outlineBoxStart.method_10264(), result.blockPos().method_10264());
                              int maxZ = Math.max(this.outlineBoxStart.method_10260(), result.blockPos().method_10260());
                              int size = (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
                              if (size <= 1000000) {
                                 BoxOutlineAnnotationData annotation = new BoxOutlineAnnotationData(
                                    minX, minY, minZ, maxX, maxY, maxZ, colourFromFloat(this.colour[0], this.colour[1], this.colour[2])
                                 );
                                 Annotations.pushCreateAnnotation(annotation);
                              }

                              this.reset();
                           }
                     }
                  }
                  break;
               case 2:
                  RayCaster.RaycastResult resultxxx = Tool.raycastBlock(false, false, this.raycastFluids);
                  if (resultxxx != null) {
                     TextAnnotationData data = this.createTextAnnotationData(
                        resultxxx.getLocation().method_46409(), calculateFallbackYaw(), resultxxx.direction()
                     );
                     if (data != null) {
                        this.justPlacedAnnotation = Annotations.pushCreateAnnotation(data);
                        if (this.billboardMode[0] == 0 || this.billboardMode[0] == 2 && resultxxx.direction().method_10166() == class_2351.field_11052) {
                           this.justPlacedAnnotation = null;
                        }
                     }
                  }
                  break;
               case 3:
                  RayCaster.RaycastResult resultxx = Tool.raycastBlock(false, false, this.raycastFluids);
                  if (resultxx != null) {
                     ImageAnnotationData annotation = this.createImageAnnotationData(
                        resultxx.getLocation().method_46409(), calculateFallbackYaw(), resultxx.direction()
                     );
                     this.justPlacedAnnotation = Annotations.pushCreateAnnotation(annotation);
                     if (this.billboardMode[0] == 0 || this.billboardMode[0] == 2 && resultxx.direction().method_10166() == class_2351.field_11052) {
                        this.justPlacedAnnotation = null;
                     }
                  }
                  break;
               case 4:
                  this.deleteMouseDragStart = new class_241(EditorUI.getIO().getMousePosX(), EditorUI.getIO().getMousePosY());
            }

            return UserAction.ActionResult.USED_STOP;
         case UNDO:
            if (this.canBeResetByUndo()) {
               this.reset();
            } else if (!this.outlineLines.isEmpty()) {
               this.outlineLines.removeLong(this.outlineLines.size() - 1);
               OutlineAnnotation.resetCachedStatic();
               if (this.outlineLines.isEmpty()) {
                  this.reset();
               }
            } else {
               Annotations.undo();
            }

            return UserAction.ActionResult.USED_STOP;
         case REDO:
            if (!this.canBeResetByUndo() && this.outlineLines.isEmpty()) {
               Annotations.redo();
               return UserAction.ActionResult.USED_STOP;
            }

            return UserAction.ActionResult.USED_STOP;
         case LEFT_MOUSE:
            if (this.tool[0] == 5 && !EditorUI.isCtrlOrCmdDown()) {
               for (Entry<UUID, Annotation> entry : Annotations.visibleAnnotations()) {
                  Annotation annotation = entry.getValue();
                  Gizmo gizmo = annotation.getGizmo();
                  if (gizmo != null && gizmo.leftClick()) {
                     this.selectedGizmo = gizmo;
                     this.selectedAnnotation = entry.getKey();
                     this.lastSelectedAnnotation = null;
                     return UserAction.ActionResult.USED_STOP;
                  }
               }
            } else if (this.selectedGizmo != null && this.selectedGizmo.leftClick()) {
               return UserAction.ActionResult.USED_STOP;
            }

            this.selectedGizmo = null;
            this.selectedAnnotation = null;
            this.lastSelectedAnnotation = null;
         default:
            return UserAction.ActionResult.NOT_HANDLED;
         case DELETE:
            if (this.selectedGizmo != null) {
               for (Entry<UUID, Annotation> entry : Annotations.visibleAnnotations()) {
                  Annotation annotation = entry.getValue();
                  if (this.selectedGizmo == annotation.getGizmo()) {
                     Annotations.push(AnnotationHistoryElement.makeDeleteAnnotation(entry.getKey(), entry.getValue().getData()));
                     return UserAction.ActionResult.USED_STOP;
                  }
               }
            }

            this.reset();
            return UserAction.ActionResult.USED_STOP;
      }
   }

   private static float calculateFallbackYaw() {
      float yaw = class_310.method_1551().field_1724.method_36454();
      float roundedYaw = Math.round(yaw / 90.0F) * 90;
      float difference = Math.abs(class_3532.method_15393(yaw - roundedYaw));
      return difference < 7.5 ? roundedYaw : yaw;
   }

   private TextAnnotationData createTextAnnotationData(Vector3f position, float fallbackYaw, class_2350 direction) {
      String textContent = ImGuiHelper.getString(this.textContent);
      if (!textContent.isBlank()) {
         int colour = colourFromFloat(this.colour[0], this.colour[1], this.colour[2]) & 16777215;
         colour |= (int)(this.opacity[0] * 255.0F) << 24;
         return new TextAnnotationData(
            textContent, position, new Quaternionf(), direction, fallbackYaw, this.textScale[0], this.billboardMode[0], colour, this.textShadow
         );
      } else {
         return null;
      }
   }

   private ImageAnnotationData createImageAnnotationData(Vector3f position, float fallbackYaw, class_2350 direction) {
      return new ImageAnnotationData(
         ImGuiHelper.getString(this.imageUrl), position, new Quaternionf(), direction, fallbackYaw, this.imageWidth[0], this.opacity[0], this.billboardMode[0]
      );
   }

   private boolean canBeResetByUndo() {
      return this.deleteMouseDragStart != null || this.outlineBoxStart != null || this.outlinePather != null || this.linePather != null;
   }

   private static int colourFromFloat(float red, float green, float blue) {
      int redI = (int)(red * 255.0F);
      int greenI = (int)(green * 255.0F);
      int blueI = (int)(blue * 255.0F);
      return 0xFF000000 | redI << 16 | greenI << 8 | blueI;
   }

   @Override
   public void render(AxiomWorldRenderContext rc) {
      if (annotationsDisabled.isEmpty()) {
         this.update(rc.position());
         if (this.startQuantized != null && !this.quantizedLineOffsets.isEmpty()) {
            LineAnnotation.drawStatic(
               rc, this.startQuantized, this.quantizedLineOffsets, this.lineWidth[0], colourFromFloat(this.colour[0], this.colour[1], this.colour[2])
            );
         }

         if (this.startOutline != null) {
            FreehandOutlineAnnotationData data = new FreehandOutlineAnnotationData(
               this.startOutline, this.outlineOffsets.elements(), this.outlineOffsetIndex, colourFromFloat(this.colour[0], this.colour[1], this.colour[2])
            );
            OutlineAnnotation.drawStatic(rc, class_310.method_1551().field_1687, data);
         }

         if (!this.outlineLines.isEmpty()) {
            RayCaster.RaycastResult result = Tool.raycastBlock(false, false, this.raycastFluids);
            long[] positions;
            if (result != null) {
               positions = new long[this.outlineLines.size() + 1];
               this.outlineLines.toArray(positions);
               positions[positions.length - 1] = result.blockPos().method_10063();
            } else {
               positions = this.outlineLines.toLongArray();
            }

            LinesOutlineAnnotationData data = new LinesOutlineAnnotationData(positions, colourFromFloat(this.colour[0], this.colour[1], this.colour[2]));
            OutlineAnnotation.drawStatic(rc, class_310.method_1551().field_1687, data);
         }

         if (this.outlineBoxStart != null) {
            RayCaster.RaycastResult result = Tool.raycastBlock(false, false, this.raycastFluids);
            if (result != null) {
               int minX = Math.min(this.outlineBoxStart.method_10263(), result.blockPos().method_10263());
               int minY = Math.min(this.outlineBoxStart.method_10264(), result.blockPos().method_10264());
               int minZ = Math.min(this.outlineBoxStart.method_10260(), result.blockPos().method_10260());
               int maxX = Math.max(this.outlineBoxStart.method_10263(), result.blockPos().method_10263());
               int maxY = Math.max(this.outlineBoxStart.method_10264(), result.blockPos().method_10264());
               int maxZ = Math.max(this.outlineBoxStart.method_10260(), result.blockPos().method_10260());
               int size = (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
               this.maxBoxSizeReached = size > 1000000;
               if (!this.maxBoxSizeReached) {
                  BoxOutlineAnnotationData data = new BoxOutlineAnnotationData(
                     minX, minY, minZ, maxX, maxY, maxZ, colourFromFloat(this.colour[0], this.colour[1], this.colour[2])
                  );
                  OutlineAnnotation.drawStatic(rc, class_310.method_1551().field_1687, data);
               }
            }
         }

         boolean showedSelectedGizmo = false;
         if (this.tool[0] == 5) {
            class_243 lookDirection = Tool.getLookDirection();
            boolean isLeftDown = Tool.isMouseDown(0);
            boolean isCtrlDown = EditorUI.isCtrlOrCmdDown();
            boolean showGizmos = !isCtrlDown;

            for (Entry<UUID, Annotation> entry : Annotations.visibleAnnotations()) {
               Annotation annotation = entry.getValue();
               Gizmo gizmo = annotation.getGizmo();
               if (gizmo != null) {
                  gizmo.enableAxes = gizmo == this.selectedGizmo;
                  if (gizmo == this.selectedGizmo) {
                     showedSelectedGizmo = true;
                  }

                  boolean wasGrabbed = gizmo.isGrabbed();
                  class_243 previousTarget = gizmo.getTargetVec();
                  gizmo.update(rc.nanos(), lookDirection, isLeftDown, isCtrlDown, true);
                  class_243 currentTarget = gizmo.getTargetVec();
                  if (!previousTarget.equals(currentTarget)) {
                     Annotations.push(
                        new AnnotationHistoryElement(
                           new AnnotationUpdateAction.MoveAnnotation(entry.getKey(), previousTarget.method_46409()),
                           new AnnotationUpdateAction.MoveAnnotation(entry.getKey(), currentTarget.method_46409())
                        )
                     );
                  }

                  if (wasGrabbed && gizmo.isGrabbed()) {
                     gizmo.render(rc, isCtrlDown);
                     showGizmos = false;
                  }
               }
            }

            if (showGizmos) {
               for (Entry<UUID, Annotation> entry : Annotations.visibleAnnotations()) {
                  Annotation annotation = entry.getValue();
                  Gizmo gizmo = annotation.getGizmo();
                  if (gizmo != null) {
                     gizmo.render(rc, false);
                  }
               }
            }
         } else if (this.selectedGizmo != null) {
            boolean isLeftDown = Tool.isMouseDown(0);
            boolean isCtrlDown = EditorUI.isCtrlOrCmdDown();

            for (Entry<UUID, Annotation> entry : Annotations.visibleAnnotations()) {
               Annotation annotation = entry.getValue();
               Gizmo gizmo = annotation.getGizmo();
               if (gizmo != null && gizmo == this.selectedGizmo) {
                  gizmo.enableAxes = true;
                  showedSelectedGizmo = true;
                  boolean wasGrabbed = gizmo.isGrabbed();
                  class_243 previousTarget = gizmo.getTargetVec();
                  gizmo.update(rc.nanos(), Tool.getLookDirection(), isLeftDown, isCtrlDown, true);
                  class_243 currentTarget = gizmo.getTargetVec();
                  if (!previousTarget.equals(currentTarget)) {
                     Annotations.push(
                        new AnnotationHistoryElement(
                           new AnnotationUpdateAction.MoveAnnotation(entry.getKey(), previousTarget.method_46409()),
                           new AnnotationUpdateAction.MoveAnnotation(entry.getKey(), currentTarget.method_46409())
                        )
                     );
                  }

                  if (wasGrabbed && gizmo.isGrabbed()) {
                     gizmo.render(rc, isCtrlDown);
                  } else if (!isCtrlDown) {
                     gizmo.render(rc, false);
                  }
               }
            }
         }

         if (!showedSelectedGizmo) {
            this.selectedGizmo = null;
            this.selectedAnnotation = null;
            this.lastSelectedAnnotation = null;
         }
      }
   }

   private void update(class_243 cameraPos) {
      if (Tool.cancelUsing()) {
         this.reset();
      }

      this.updateErase();
      this.updateOutline();
      this.updateDraw(cameraPos);
   }

   private void updateErase() {
      if (this.deleteMouseDragStart != null && !Tool.isMouseDown(1)) {
         class_241 end = new class_241(ImGui.getMousePosX(), ImGui.getMousePosY());
         Annotations.erase(this.deleteMouseDragStart, end);
         this.reset();
      }
   }

   private void updateOutline() {
      if (this.outlinePather != null) {
         this.outlinePather.update((x, y, z) -> {
            if (this.startOutline == null) {
               this.startOutline = new class_2338(x, y, z);
               this.lastOutlinePos.method_10103(x, y, z);
               OutlineAnnotation.resetCachedStatic();
            } else {
               int dx = x - this.lastOutlinePos.method_10263();
               int dy = y - this.lastOutlinePos.method_10264();
               int dz = z - this.lastOutlinePos.method_10260();
               if (dx != 0 || dy != 0 || dz != 0) {
                  class_2350 direction = PositionUtils.directionFromDelta(dx, dy, dz);
                  Objects.requireNonNull(direction);
                  byte directionValue = (byte)direction.method_10146();
                  int indexModulo = this.outlineOffsetIndex % 3;
                  if (indexModulo == 0) {
                     this.outlineOffsets.add(directionValue);
                  } else {
                     byte last = this.outlineOffsets.getByte(this.outlineOffsets.size() - 1);
                     if (indexModulo == 1) {
                        this.outlineOffsets.set(this.outlineOffsets.size() - 1, (byte)(last + directionValue * 6));
                     } else {
                        this.outlineOffsets.set(this.outlineOffsets.size() - 1, (byte)(last + directionValue * 6 * 6));
                     }
                  }

                  this.outlineOffsetIndex++;
                  this.lastOutlinePos.method_10103(x, y, z);
                  OutlineAnnotation.resetCachedStatic();
               }
            }
         });
         if (!Tool.isMouseDown(1)) {
            FreehandOutlineAnnotationData annotation = new FreehandOutlineAnnotationData(
               this.startOutline, this.outlineOffsets.toByteArray(), this.outlineOffsetIndex, colourFromFloat(this.colour[0], this.colour[1], this.colour[2])
            );
            Annotations.pushCreateAnnotation(annotation);
            this.reset();
         }
      }
   }

   private void updateDraw(class_243 cameraPos) {
      if (this.linePather != null) {
         class_2382 cameraPosition = quantize(cameraPos);
         double distanceSq = cameraPos.method_1025(this.lastRaycastPosition);
         double distance = Math.sqrt(distanceSq);
         int levelOfDetail = (int)Math.max(1.0, Math.ceil(distance / 16.0));
         double threshold = levelOfDetail / 16.0;
         double thresholdSq = threshold * threshold;
         this.linePather
            .update(
               raycastResult -> {
                  boolean emitPoint = this.lastRaycastPosition.method_1025(raycastResult.getLocation()) > thresholdSq;
                  emitPoint |= this.currentDirection == null || this.currentDirection != raycastResult.direction();
                  if (emitPoint && !this.raycastPositions.isEmpty()) {
                     double sumX = 0.0;
                     double sumY = 0.0;
                     double sumZ = 0.0;
                     int sumCount = 0;

                     for (class_243 raycastPosition : this.raycastPositions) {
                        sumX += raycastPosition.field_1352;
                        sumY += raycastPosition.field_1351;
                        sumZ += raycastPosition.field_1350;
                        sumCount++;
                     }

                     class_243 position = new class_243(sumX / sumCount, sumY / sumCount, sumZ / sumCount);
                     class_2382 quantized = quantize(position);
                     if (!quantized.equals(this.lastQuantized)) {
                        this.handleDrawFromTo(
                           cameraPosition, this.lastQuantized, quantized, this.lastUsedDirection.method_10166(), this.currentDirection.method_10166()
                        );
                        this.lastQuantized = quantized;
                        this.lastUsedDirection = this.currentDirection;
                        this.lastRaycastPosition = position;
                     }

                     this.raycastPositions.clear();
                  }

                  this.currentDirection = raycastResult.direction();
                  this.raycastPositions.add(raycastResult.getLocation());
               }
            );
         if (!Tool.isMouseDown(1)) {
            if (!this.quantizedLineOffsets.isEmpty()) {
               LineAnnotationData annotation = new LineAnnotationData(
                  this.startQuantized,
                  this.quantizedLineOffsets.toByteArray(),
                  this.lineWidth[0],
                  colourFromFloat(this.colour[0], this.colour[1], this.colour[2])
               );
               Annotations.pushCreateAnnotation(annotation);
            }

            this.reset();
         }
      }
   }

   private void handleDrawFromTo(class_2382 cameraPosition, class_2382 from, class_2382 to, class_2351 fromAxis, class_2351 toAxis) {
      if (!from.equals(to)) {
         if (fromAxis != toAxis) {
            class_2382 middle = switch (fromAxis) {
               case field_11048 -> new class_2382(from.method_10263(), to.method_10264(), to.method_10260());
               case field_11052 -> new class_2382(to.method_10263(), from.method_10264(), to.method_10260());
               case field_11051 -> new class_2382(to.method_10263(), to.method_10264(), from.method_10260());
               default -> throw new IncompatibleClassChangeError();
            };
            this.handleDrawFromTo(cameraPosition, from, middle, fromAxis, fromAxis);
            this.handleDrawFromTo(cameraPosition, middle, to, toAxis, toAxis);
         } else {
            if (fromAxis.method_10173(from.method_10263(), from.method_10264(), from.method_10260())
               != fromAxis.method_10173(to.method_10263(), to.method_10264(), to.method_10260())) {
               switch (fromAxis) {
                  case field_11048:
                     Vector2i from2d = new Vector2i(from.method_10264(), from.method_10260());
                     Vector2i to2d = new Vector2i(to.method_10264(), to.method_10260());
                     if (cameraPosition.method_10262(from) > cameraPosition.method_10262(to)) {
                        Vector2i temp = from2d;
                        from2d = to2d;
                        to2d = temp;
                     }

                     Vector2i middle = Rasterization2D.bresenhamReturn(from2d, to2d, (y, z) -> y % 16 != 0 && z % 16 != 0 ? null : new Vector2i(y, z));
                     if (middle == null) {
                        middle = new Vector2i((to.method_10264() + from.method_10264()) / 2, (to.method_10260() + from.method_10260()) / 2);
                     }

                     class_2351 axis = leftQuantizedCloserToEdge(middle.x, middle.y) ? class_2351.field_11052 : class_2351.field_11051;
                     this.handleDrawFromTo(cameraPosition, from, new class_2382(from.method_10263(), middle.x, middle.y), fromAxis, fromAxis);
                     this.handleDrawFromTo(
                        cameraPosition,
                        new class_2382(from.method_10263(), middle.x, middle.y),
                        new class_2382(to.method_10263(), middle.x, middle.y),
                        axis,
                        axis
                     );
                     this.handleDrawFromTo(cameraPosition, new class_2382(to.method_10263(), middle.x, middle.y), to, toAxis, toAxis);
                     return;
                  case field_11052:
                     Vector2i from2d = new Vector2i(from.method_10263(), from.method_10260());
                     Vector2i to2d = new Vector2i(to.method_10263(), to.method_10260());
                     if (cameraPosition.method_10262(from) > cameraPosition.method_10262(to)) {
                        Vector2i temp = from2d;
                        from2d = to2d;
                        to2d = temp;
                     }

                     Vector2i middle = Rasterization2D.bresenhamReturn(from2d, to2d, (x, z) -> x % 16 != 0 && z % 16 != 0 ? null : new Vector2i(x, z));
                     if (middle == null) {
                        middle = new Vector2i((to.method_10263() + from.method_10263()) / 2, (to.method_10260() + from.method_10260()) / 2);
                     }

                     class_2351 axis = leftQuantizedCloserToEdge(middle.x, middle.y) ? class_2351.field_11048 : class_2351.field_11051;
                     this.handleDrawFromTo(cameraPosition, from, new class_2382(middle.x, from.method_10264(), middle.y), fromAxis, fromAxis);
                     this.handleDrawFromTo(
                        cameraPosition,
                        new class_2382(middle.x, from.method_10264(), middle.y),
                        new class_2382(middle.x, to.method_10264(), middle.y),
                        axis,
                        axis
                     );
                     this.handleDrawFromTo(cameraPosition, new class_2382(middle.x, to.method_10264(), middle.y), to, toAxis, toAxis);
                     return;
                  case field_11051:
                     Vector2i from2d = new Vector2i(from.method_10263(), from.method_10264());
                     Vector2i to2d = new Vector2i(to.method_10263(), to.method_10264());
                     if (cameraPosition.method_10262(from) > cameraPosition.method_10262(to)) {
                        Vector2i temp = from2d;
                        from2d = to2d;
                        to2d = temp;
                     }

                     Vector2i middle = Rasterization2D.bresenhamReturn(from2d, to2d, (x, y) -> x % 16 != 0 && y % 16 != 0 ? null : new Vector2i(x, y));
                     if (middle == null) {
                        middle = new Vector2i((to.method_10263() + from.method_10263()) / 2, (to.method_10264() + from.method_10264()) / 2);
                     }

                     class_2351 axis = leftQuantizedCloserToEdge(middle.x, middle.y) ? class_2351.field_11048 : class_2351.field_11052;
                     this.handleDrawFromTo(cameraPosition, from, new class_2382(middle.x, middle.y, from.method_10260()), fromAxis, fromAxis);
                     this.handleDrawFromTo(
                        cameraPosition,
                        new class_2382(middle.x, middle.y, from.method_10260()),
                        new class_2382(middle.x, middle.y, to.method_10260()),
                        axis,
                        axis
                     );
                     this.handleDrawFromTo(cameraPosition, new class_2382(middle.x, middle.y, to.method_10260()), to, toAxis, toAxis);
                     return;
               }
            }

            class_2339 last = new class_2339(from.method_10263(), from.method_10264(), from.method_10260());
            Rasterization3D.bresenhamSkipFrom(
               from,
               to,
               (x1, y1, z1) -> {
                  int dx = x1 - last.method_10263();
                  int dy = y1 - last.method_10264();
                  int dz = z1 - last.method_10260();

                  while (!this.quantizedLineOffsets.isEmpty()) {
                     byte lastOffsetId = this.quantizedLineOffsets.getByte(this.quantizedLineOffsets.size() - 1);
                     AnnotationByteOffset lastOffset = AnnotationByteOffset.idToOffset(lastOffsetId);
                     if (lastOffset.axis() != fromAxis
                        || !compatibleSign(lastOffset.dx(), dx)
                        || !compatibleSign(lastOffset.dy(), dy)
                        || !compatibleSign(lastOffset.dz(), dz)) {
                        break;
                     }

                     int combinedOffsetId = AnnotationByteOffset.offsetToId(lastOffset.dx() + dx, lastOffset.dy() + dy, lastOffset.dz() + dz, lastOffset.axis());
                     if (combinedOffsetId < 0) {
                        break;
                     }

                     this.quantizedLineOffsets.removeByte(this.quantizedLineOffsets.size() - 1);
                     dx += lastOffset.dx();
                     dy += lastOffset.dy();
                     dz += lastOffset.dz();
                  }

                  if (dx != 0 || dy != 0 || dz != 0) {
                     int offset = AnnotationByteOffset.offsetToId(dx, dy, dz, fromAxis);
                     if (offset == -1) {
                        throw new FaultyImplementationError();
                     }

                     this.quantizedLineOffsets.add((byte)offset);
                  }

                  last.method_10103(x1, y1, z1);
               }
            );
         }
      }
   }

   @Override
   public void displayImguiOptions() {
      if (!ClientEvents.serverSupportsProtocol(SupportedProtocol.ANNOTATION_UPDATE)) {
         ImGui.textWrapped("⚠ The server does not allow creating annotations");
      } else if (annotationsDisabled.contains(AnnotationsDisabled.UNAVAILABLE)) {
         ImGui.textWrapped("⚠ Annotations in Multiplayer is a Commercial License feature. Click for more information");
         ImGuiHelper.openCommercialLicenseOnClick();
      } else if (!this.outlineLines.isEmpty()) {
         if (ImGui.button("Finish Lines")) {
            LinesOutlineAnnotationData annotation = new LinesOutlineAnnotationData(
               this.outlineLines.toLongArray(), colourFromFloat(this.colour[0], this.colour[1], this.colour[2])
            );
            Annotations.pushCreateAnnotation(annotation);
            this.reset();
         }
      } else {
         ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.annotation"));
         float toolButtonSizeX = (32.0F + ImGui.getStyle().getFramePaddingX() * 2.0F) * EditorUI.getUiScale();
         float toolButtonSizeY = (32.0F + ImGui.getStyle().getFramePaddingY() * 2.0F) * EditorUI.getUiScale();
         float strideX = toolButtonSizeX + ImGui.getStyle().getItemInnerSpacingX();
         float strideY = toolButtonSizeY + ImGui.getStyle().getItemInnerSpacingY();
         int rows = Math.max(1, (int)Math.ceil(strideX * TOOL_NAMES.length / (ImGui.getContentRegionAvailX() + toolButtonSizeX / 3.0F)));
         int buttonsPerRow = (int)Math.ceil((float)TOOL_NAMES.length / rows);
         float currentX = ImGui.getCursorPosX();
         float currentY = ImGui.getCursorPosY();
         float originalX = currentX;
         int buttonActiveCol = ImGui.getColorU32(23);
         ImGui.pushFont(EditorUI.icons, EditorUI.icons.getLegacySize());
         int activeTool = this.tool[0];

         for (int i = 0; i <= 5; i++) {
            if (i > 0 && i % buttonsPerRow == 0) {
               currentX = originalX;
               currentY += strideY;
            }

            ImGui.setCursorPos(currentX, currentY);
            if (i == activeTool) {
               ImGuiHelper.pushStyleColor(21, buttonActiveCol);
            }

            ImGui.pushID(i);
            if (ImGui.button(TOOL_ICONS[i], toolButtonSizeX, toolButtonSizeY) && i != activeTool) {
               this.tool[0] = i;
               this.reset();
            }

            ImGui.popID();
            if (i == activeTool) {
               ImGuiHelper.popStyleColor();
            }

            if (ImGui.isItemHovered()) {
               ImGui.popFont();
               ImGui.beginTooltip();
               ImGui.textUnformatted(TOOL_NAMES[i]);
               ImGui.endTooltip();
               ImGui.pushFont(EditorUI.icons, EditorUI.icons.getLegacySize());
            }

            currentX += strideX;
         }

         ImGui.popFont();
         if (this.deleteMouseDragStart != null) {
            float mouseX = ImGui.getMousePosX();
            float mouseY = ImGui.getMousePosY();
            float minX = Math.min(this.deleteMouseDragStart.field_1343, mouseX);
            float maxX = Math.max(this.deleteMouseDragStart.field_1343, mouseX);
            float minY = Math.min(this.deleteMouseDragStart.field_1342, mouseY);
            float maxY = Math.max(this.deleteMouseDragStart.field_1342, mouseY);
            ImGui.getForegroundDrawList().addRectFilled(minX, minY, maxX, maxY, -2147483393, 4);
            ImGui.getForegroundDrawList().addRect(minX, minY, maxX, maxY, -16776961);
         }

         if (this.tool[0] == 0) {
            ImGuiHelper.separatorWithText("Options");
            ImGui.sliderFloat("Line Width", this.lineWidth, 1.0F, 8.0F);
            ImGuiHelper.colorPicker3WithBlockDrop("Color", this.colour);
         } else if (this.tool[0] == 1) {
            ImGuiHelper.separatorWithText("Options");
            ImGuiHelper.combo("Mode", this.outlineMode, new String[]{"Freehand", "Lines", "Box"});
            if (this.outlineMode[0] == 2 && this.maxBoxSizeReached) {
               ImGui.textWrapped("⚠ Maximum outline box size reached. Boxes with a volume of >1,000,000 are disallowed for performance reasons");
            } else {
               ImGuiHelper.colorPicker3WithBlockDrop("Color", this.colour);
            }
         } else if (this.tool[0] == 2) {
            ImGuiHelper.separatorWithText("Options");
            this.renderTextOptions();
         } else if (this.tool[0] == 3) {
            ImGuiHelper.separatorWithText("Options");
            this.renderImageOptions();
         } else if (this.tool[0] == 5 && this.selectedAnnotation != null) {
            AnnotationData annotationData = Annotations.getData(this.selectedAnnotation);
            if (!Objects.equals(this.lastSelectedAnnotation, this.selectedAnnotation)) {
               this.lastSelectedAnnotation = this.selectedAnnotation;
               if (annotationData instanceof TextAnnotationData textAnnotationData) {
                  this.textShadow = textAnnotationData.shadow();
                  this.textScale[0] = Math.round(textAnnotationData.scale());
                  this.billboardMode[0] = textAnnotationData.billboardMode();
                  this.textContent.set(textAnnotationData.text());
                  this.colour[0] = (textAnnotationData.colour() >> 16 & 0xFF) / 255.0F;
                  this.colour[1] = (textAnnotationData.colour() >> 8 & 0xFF) / 255.0F;
                  this.colour[2] = (textAnnotationData.colour() & 0xFF) / 255.0F;
                  this.opacity[0] = (textAnnotationData.colour() >> 24 & 0xFF) / 255.0F;
               } else if (annotationData instanceof ImageAnnotationData imageAnnotationData) {
                  this.imageWidth[0] = Math.round(imageAnnotationData.width());
                  this.billboardMode[0] = imageAnnotationData.billboardMode();
                  this.imageUrl.set(imageAnnotationData.imageUrl());
                  this.opacity[0] = imageAnnotationData.opacity();
               }
            }

            if (annotationData instanceof TextAnnotationData oldData) {
               ImGuiHelper.separatorWithText("Options");
               this.renderTextOptions();
               if (ImGui.button("Update")) {
                  TextAnnotationData newData = this.createTextAnnotationData(oldData.position(), oldData.fallbackYaw(), oldData.direction());
                  if (!Objects.equals(newData, oldData)) {
                     Annotations.pushUpdateAnnotation(this.selectedAnnotation, oldData, newData);
                     this.justPlacedAnnotation = this.selectedAnnotation;
                  }
               }
            } else if (annotationData instanceof ImageAnnotationData oldData) {
               ImGuiHelper.separatorWithText("Options");
               this.renderImageOptions();
               if (ImGui.button("Update")) {
                  ImageAnnotationData newData = this.createImageAnnotationData(oldData.position(), oldData.fallbackYaw(), oldData.direction());
                  if (!Objects.equals(newData, oldData)) {
                     Annotations.pushUpdateAnnotation(this.selectedAnnotation, oldData, newData);
                     this.justPlacedAnnotation = this.selectedAnnotation;
                  }
               }
            }
         }

         if (this.tool[0] != 5 && this.tool[0] != 4) {
            ImGui.separator();
            if (ImGui.checkbox("Raycast Fluids", this.raycastFluids)) {
               this.raycastFluids = !this.raycastFluids;
            }
         }

         ImGui.separator();
         int annotationCount = Annotations.totalCount();
         int visibleAnnotationCount = Annotations.visibleAnnotations().size();
         ImGui.textUnformatted("Total Annotations: " + annotationCount);
         ImGui.textUnformatted("Annotations in range: " + visibleAnnotationCount);
         if (this.tool[0] == 2 && ImGui.button("View All Text Annotations")) {
            EditorWindowType.TEXT_ANNOTATIONS.setOpen(true);
         }

         if (this.tool[0] == 4 && annotationCount > 0) {
            boolean allowedToClearAll = AxiomClient.hasPermission(AxiomPermission.ANNOTATION_CLEARALL);
            if (!allowedToClearAll) {
               ImGui.beginDisabled();
            }

            if (ImGui.button("Clear ALL Annotations") && allowedToClearAll) {
               ImGui.openPopup("##ConfirmClear");
            }

            if (!allowedToClearAll) {
               ImGui.endDisabled();
               ImGuiHelper.tooltip("Server has not given you permission to clear all annotations", 1024);
            }

            if (ImGui.beginPopup("##ConfirmClear") && allowedToClearAll) {
               ImGui.pushTextWrapPos(300.0F);
               ImGui.textWrapped("Are you sure? If you clear all annotations in this world, it won't be possible to recover them!");
               ImGui.popTextWrapPos();
               if (ImGui.button("I'm sure! Delete them")) {
                  new AxiomServerboundAnnotationUpdate(List.of(new AnnotationUpdateAction.ClearAllAnnotations())).send();
                  Annotations.clear();
                  ImGui.closeCurrentPopup();
               }

               ImGui.sameLine();
               if (ImGui.button("Cancel")) {
                  ImGui.closeCurrentPopup();
               }

               ImGui.endPopup();
            }
         }
      }
   }

   private void renderImageOptions() {
      ImGui.sliderInt("Width", this.imageWidth, 1, 64);
      ImGuiHelper.combo("Billboard", this.billboardMode, new String[]{"Fixed", "Horizontal", "Vertical", "Center"});
      ImGui.inputText("Image URL", this.imageUrl);
      ImGui.sliderFloat("Opacity", this.opacity, 0.2F, 1.0F);
   }

   private void renderTextOptions() {
      if (ImGui.checkbox("Shadow", this.textShadow)) {
         this.textShadow = !this.textShadow;
      }

      ImGui.sliderInt("Scale", this.textScale, 1, 32);
      ImGuiHelper.combo("Billboard", this.billboardMode, new String[]{"Fixed", "Horizontal", "Vertical", "Center"});
      ImGui.inputTextMultiline("Text", this.textContent);
      char[] charPresets = new char[]{'✔', '✖', '☠', '☢', '❤', '⬆', '⬇', '➡', '⬅', '✏'};

      for (int i = 0; i < charPresets.length; i++) {
         if (i > 0 && i % 5 != 0) {
            ImGui.sameLine();
         }

         if (ImGui.button(String.valueOf(charPresets[i]))) {
            this.textContent.set(String.valueOf(charPresets[i]));
         }
      }

      ImGuiHelper.colorPicker3WithBlockDrop("Color", this.colour);
      ImGui.sliderFloat("Opacity", this.opacity, 0.2F, 1.0F);
   }

   @Override
   public String name() {
      return AxiomI18n.get("axiom.tool.annotation");
   }

   @Override
   public void writeSettings(class_2487 tag) {
   }

   @Override
   public void loadSettings(class_2487 tag) {
   }

   @Override
   public char iconChar() {
      return '\ue921';
   }

   @Override
   public String keybindId() {
      return "annotation";
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.TOOL_ANNOTATION);
   }
}
