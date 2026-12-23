package com.moulberry.axiom.clipboard;

import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.utils.PositionUtils;
import com.moulberry.axiom.world_modification.Dispatcher;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_2350.class_2351;

public class ModifySelection {
   private static Gizmo gizmo = null;
   private static ChunkedBooleanRegion selectionRegion = null;
   private static float lastScaleX = 1.0F;
   private static float lastScaleY = 1.0F;
   private static float lastScaleZ = 1.0F;
   private static float appliedScaleX = 1.0F;
   private static float appliedScaleY = 1.0F;
   private static float appliedScaleZ = 1.0F;
   private static ChunkedBooleanRegion scaledSelectionRegion = null;
   private static class_243 originalSelectionCenter = class_243.field_1353;
   private static boolean hasMutatedSelectionRegion = false;

   public static UserAction.ActionResult callAction(UserAction action, Object object) {
      if (isModifyingSelection() && EditorUI.isActive() && !ToolManager.isToolActive()) {
         switch (action) {
            case ROTATE_PLACEMENT:
               rotateY();
               break;
            case FLIP_PLACEMENT:
               class_243 lookDirection = Tool.getLookDirection();
               if (lookDirection == null) {
                  lookDirection = class_310.method_1551().field_1719.method_5720();
               }

               class_2350 direction = PositionUtils.orderedByNearest(lookDirection)[0];
               flip(direction.method_10166());
               break;
            case LEFT_MOUSE:
               if (!leftClick()) {
                  return UserAction.ActionResult.NOT_HANDLED;
               }
               break;
            case SCROLL:
               UserAction.ScrollAmount scrollAmount = (UserAction.ScrollAmount)object;
               if (!handleScroll(scrollAmount.scrollX(), scrollAmount.scrollY())) {
                  return UserAction.ActionResult.NOT_HANDLED;
               }
               break;
            case UNDO:
               gizmo = null;
               selectionRegion = null;
               break;
            case REDO:
               gizmo = null;
               selectionRegion = null;
               return Dispatcher.callAction(action, object);
            case SAVE:
            case ESCAPE:
               return UserAction.ActionResult.NOT_HANDLED;
            case DELETE:
               cancelAndClearSelection();
               break;
            case ENTER:
            case PASTE:
               finish();
         }

         return UserAction.ActionResult.USED_STOP;
      } else {
         return UserAction.ActionResult.NOT_HANDLED;
      }
   }

   private static boolean leftClick() {
      return gizmo != null && (!EditorUI.isCtrlOrCmdDown() || gizmo.isGrabbed()) ? gizmo.leftClick() : false;
   }

   public static boolean handleScroll(int xScroll, int yScroll) {
      if (gizmo != null && (!EditorUI.isCtrlOrCmdDown() || gizmo.isGrabbed())) {
         class_243 look = Tool.getLookDirection();
         if (look != null) {
            gizmo.handleScroll(xScroll, yScroll, EditorUI.isCtrlOrCmdDown(), look);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void start() {
      if (!isModifyingSelection()) {
         SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
         class_2338 max = selectionBuffer.max();
         class_2338 min = selectionBuffer.min();
         if (!selectionBuffer.isEmpty() && min != null && max != null) {
            class_243 center = new class_243(
               (max.method_10263() + min.method_10263() + 1) * 0.5,
               (max.method_10264() + min.method_10264() + 1) * 0.5,
               (max.method_10260() + min.method_10260() + 1) * 0.5
            );
            class_2338 centerBlockPos = class_2338.method_49638(center);
            class_243 offsetFromCenter = new class_243(
               center.field_1352 - (centerBlockPos.method_10263() + 0.5),
               center.field_1351 - (centerBlockPos.method_10264() + 0.5),
               center.field_1350 - (centerBlockPos.method_10260() + 0.5)
            );
            ToolManager.setToolSelected(false);
            gizmo = new Gizmo(centerBlockPos, offsetFromCenter);
            gizmo.enableScale = true;
            hasMutatedSelectionRegion = false;
            originalSelectionCenter = center;
            if (selectionBuffer instanceof SelectionBuffer.Set set) {
               selectionRegion = new ChunkedBooleanRegion(set.selectionRegion.unsafeGetPositionSet());
            } else if (selectionBuffer instanceof SelectionBuffer.AABB aabb) {
               int minX = aabb.min().method_10263();
               int minY = aabb.min().method_10264();
               int minZ = aabb.min().method_10260();
               int maxX = aabb.max().method_10263();
               int maxY = aabb.max().method_10264();
               int maxZ = aabb.max().method_10260();
               ChunkedBooleanRegion region = new ChunkedBooleanRegion();

               for (int x = minX; x <= maxX; x++) {
                  for (int y = minY; y <= maxY; y++) {
                     for (int z = minZ; z <= maxZ; z++) {
                        region.add(x, y, z);
                     }
                  }
               }

               selectionRegion = region;
            } else {
               ChunkedBooleanRegion region = new ChunkedBooleanRegion();
               selectionBuffer.forEach(region::add);
               selectionRegion = region;
            }

            class_1297 camera = class_310.method_1551().field_1719;
            if (camera != null) {
               gizmo.setAxisDirections(
                  camera.method_19538().method_10216() > gizmo.getTargetPosition().method_10263(),
                  camera.method_19538().method_10214() > gizmo.getTargetPosition().method_10264(),
                  camera.method_19538().method_10215() > gizmo.getTargetPosition().method_10260()
               );
            }
         }
      }
   }

   public static void cancelAndClearSelection() {
      if (gizmo != null) {
         gizmo = null;
         selectionRegion = null;
         scaledSelectionRegion = null;
         Selection.clearSelection();
      }
   }

   public static void finish() {
      if (gizmo != null) {
         applyIfScaled();
         class_2338 offset = gizmo.getTargetPosition().method_10059(class_2338.method_49638(originalSelectionCenter));
         if (offset.equals(class_2338.field_10980)) {
            if (hasMutatedSelectionRegion) {
               Selection.set(selectionRegion);
            }
         } else {
            ChunkedBooleanRegion region = new ChunkedBooleanRegion();
            int xo = offset.method_10263();
            int yo = offset.method_10264();
            int zo = offset.method_10260();
            selectionRegion.forEach((x, y, z) -> region.add(x + xo, y + yo, z + zo));
            Selection.set(region);
         }

         selectionRegion = null;
         scaledSelectionRegion = null;
         gizmo = null;
      }
   }

   public static void applyIfScaled() {
      if (scaledSelectionRegion != null) {
         selectionRegion = scaledSelectionRegion;
         scaledSelectionRegion = null;
         appliedScaleX = 1.0F;
         appliedScaleY = 1.0F;
         appliedScaleZ = 1.0F;
         lastScaleX = 1.0F;
         lastScaleY = 1.0F;
         lastScaleZ = 1.0F;
      }
   }

   public static void rotateY() {
      applyIfScaled();
      class_2338 offsetCurrent = gizmo.getTargetPosition();
      double negateOriginalX = originalSelectionCenter.field_1352;
      double negateOriginalY = originalSelectionCenter.field_1351;
      double negateOriginalZ = originalSelectionCenter.field_1350;
      int offsetCurrentX = offsetCurrent.method_10263();
      int offsetCurrentY = offsetCurrent.method_10264();
      int offsetCurrentZ = offsetCurrent.method_10260();
      ChunkedBooleanRegion region = new ChunkedBooleanRegion();
      selectionRegion.forEach(
         (x, y, z) -> region.add(
            (int)Math.floor(offsetCurrentX - (z + 0.5 - negateOriginalZ)),
            (int)Math.floor(offsetCurrentY + y + 0.5 - negateOriginalY),
            (int)Math.floor(offsetCurrentZ + x + 0.5 - negateOriginalX)
         )
      );
      selectionRegion = region;
      originalSelectionCenter = originalSelectionCenter.method_1031(
         (int)Math.floor(offsetCurrentX + 0.5 - negateOriginalX),
         (int)Math.floor(offsetCurrentY + 0.5 - negateOriginalY),
         (int)Math.floor(offsetCurrentZ + 0.5 - negateOriginalZ)
      );
      hasMutatedSelectionRegion = true;
      class_243 offsetFromCenter = new class_243(
         originalSelectionCenter.field_1352 - (offsetCurrentX + 0.5),
         originalSelectionCenter.field_1351 - (offsetCurrentY + 0.5),
         originalSelectionCenter.field_1350 - (offsetCurrentZ + 0.5)
      );
      gizmo.setOffsetInstantly(offsetFromCenter);
   }

   public static void flip(class_2351 axis) {
      applyIfScaled();
      class_2338 offsetCurrent = gizmo.getTargetPosition();
      double negateOriginalX = originalSelectionCenter.field_1352;
      double negateOriginalY = originalSelectionCenter.field_1351;
      double negateOriginalZ = originalSelectionCenter.field_1350;
      int offsetCurrentX = offsetCurrent.method_10263();
      int offsetCurrentY = offsetCurrent.method_10264();
      int offsetCurrentZ = offsetCurrent.method_10260();
      ChunkedBooleanRegion region = new ChunkedBooleanRegion();
      switch (axis) {
         case field_11048:
            selectionRegion.forEach(
               (x, y, z) -> region.add(
                  (int)Math.floor(offsetCurrentX - (x + 0.5 - negateOriginalX)),
                  (int)Math.floor(offsetCurrentY + (y + 0.5 - negateOriginalY)),
                  (int)Math.floor(offsetCurrentZ + (z + 0.5 - negateOriginalZ))
               )
            );
            break;
         case field_11052:
            selectionRegion.forEach(
               (x, y, z) -> region.add(
                  (int)Math.floor(offsetCurrentX + (x + 0.5 - negateOriginalX)),
                  (int)Math.floor(offsetCurrentY - (y + 0.5 - negateOriginalY)),
                  (int)Math.floor(offsetCurrentZ + (z + 0.5 - negateOriginalZ))
               )
            );
            break;
         case field_11051:
            selectionRegion.forEach(
               (x, y, z) -> region.add(
                  (int)Math.floor(offsetCurrentX + (x + 0.5 - negateOriginalX)),
                  (int)Math.floor(offsetCurrentY + (y + 0.5 - negateOriginalY)),
                  (int)Math.floor(offsetCurrentZ - (z + 0.5 - negateOriginalZ))
               )
            );
      }

      selectionRegion = region;
      originalSelectionCenter = originalSelectionCenter.method_1031(
         (int)Math.floor(offsetCurrentX + 0.5 - negateOriginalX),
         (int)Math.floor(offsetCurrentY + 0.5 - negateOriginalY),
         (int)Math.floor(offsetCurrentZ + 0.5 - negateOriginalZ)
      );
      hasMutatedSelectionRegion = true;
      class_243 offsetFromCenter = new class_243(
         originalSelectionCenter.field_1352 - (offsetCurrentX + 0.5),
         originalSelectionCenter.field_1351 - (offsetCurrentY + 0.5),
         originalSelectionCenter.field_1350 - (offsetCurrentZ + 0.5)
      );
      gizmo.setOffsetInstantly(offsetFromCenter);
   }

   public static void render(AxiomWorldRenderContext rc) {
      if (gizmo != null) {
         if (EditorUI.isActive() && !ToolManager.isToolActive()) {
            class_243 lookDirection = Tool.getLookDirection();
            boolean isLeftDown = Tool.isMouseDown(0);
            boolean isCtrlDown = EditorUI.isCtrlOrCmdDown();
            boolean showGizmo = !isCtrlDown;
            if (lookDirection != null) {
               gizmo.update(rc.nanos(), lookDirection, isLeftDown, isCtrlDown, showGizmo);
               gizmo.setAxisDirections(
                  rc.x() > gizmo.getTargetPosition().method_10263(),
                  rc.y() > gizmo.getTargetPosition().method_10264(),
                  rc.z() > gizmo.getTargetPosition().method_10260()
               );
            }

            Gizmo.GizmoScale poppedScale = gizmo.popScale();
            if (poppedScale != null) {
               float scaleX = poppedScale.getScaleX();
               float scaleY = poppedScale.getScaleY();
               float scaleZ = poppedScale.getScaleZ();
               appliedScaleX *= scaleX;
               appliedScaleY *= scaleY;
               appliedScaleZ *= scaleZ;
               lastScaleX = appliedScaleX;
               lastScaleY = appliedScaleY;
               lastScaleZ = appliedScaleZ;
               scaledSelectionRegion = createScaled(appliedScaleX, appliedScaleY, appliedScaleZ);
            }

            Gizmo.GizmoScale peekedScale = gizmo.peekScale();
            if (peekedScale != null) {
               float scaleX = peekedScale.getScaleX() * appliedScaleX;
               float scaleY = peekedScale.getScaleY() * appliedScaleY;
               float scaleZ = peekedScale.getScaleZ() * appliedScaleZ;
               if (scaleX != lastScaleX || scaleY != lastScaleY || scaleZ != lastScaleZ) {
                  lastScaleX = scaleX;
                  lastScaleY = scaleY;
                  lastScaleZ = scaleZ;
                  scaledSelectionRegion = createScaled(scaleX, scaleY, scaleZ);
               }
            }

            if (scaledSelectionRegion != null) {
               class_243 translation = gizmo.getInterpPosition();
               translation = translation.method_1020(originalSelectionCenter);
               scaledSelectionRegion.render(rc, translation, 7);
            } else {
               class_243 translation = gizmo.getInterpPosition();
               translation = translation.method_1020(originalSelectionCenter);
               selectionRegion.render(rc, translation, 7);
            }

            if (gizmo.isGrabbed() || showGizmo) {
               gizmo.render(rc, isCtrlDown);
            }
         } else {
            finish();
         }
      }
   }

   public static ChunkedBooleanRegion createScaled(float scaleX, float scaleY, float scaleZ) {
      if (!(Math.abs(scaleX) < 1.0E-7) && !(Math.abs(scaleY) < 1.0E-7) && !(Math.abs(scaleZ) < 1.0E-7)) {
         class_2338 min = selectionRegion.min();
         class_2338 max = selectionRegion.max();
         double centerX = originalSelectionCenter.field_1352;
         double centerY = originalSelectionCenter.field_1351;
         double centerZ = originalSelectionCenter.field_1350;
         int minX = (int)Math.floor((min.method_10263() - centerX) * scaleX + centerX) - 1;
         int minY = (int)Math.floor((min.method_10264() - centerY) * scaleY + centerY) - 1;
         int minZ = (int)Math.floor((min.method_10260() - centerZ) * scaleZ + centerZ) - 1;
         int maxX = (int)Math.ceil((max.method_10263() + 1 - centerX) * scaleX + centerX) + 1;
         int maxY = (int)Math.ceil((max.method_10264() + 1 - centerY) * scaleY + centerY) + 1;
         int maxZ = (int)Math.ceil((max.method_10260() + 1 - centerZ) * scaleZ + centerZ) + 1;
         ChunkedBooleanRegion region = new ChunkedBooleanRegion();

         for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
               for (int z = minZ; z <= maxZ; z++) {
                  int newX = (int)Math.floor((x + 0.5F - centerX) / scaleX + centerX);
                  int newY = (int)Math.floor((y + 0.5F - centerY) / scaleY + centerY);
                  int newZ = (int)Math.floor((z + 0.5F - centerZ) / scaleZ + centerZ);
                  if (selectionRegion.contains(newX, newY, newZ)) {
                     region.add(x, y, z);
                  }
               }
            }
         }

         return region;
      } else {
         return new ChunkedBooleanRegion();
      }
   }

   public static boolean isModifyingSelection() {
      return gizmo != null;
   }
}
