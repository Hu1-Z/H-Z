package com.moulberry.axiom.tools.box_select;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.editor.tutorial.Tutorial;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.mask.elements.ConstantMaskElement;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.renderable.BoundingBoxStyle;
import com.moulberry.axiom.render.renderable.RenderableBoundingBox;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.Tool;
import imgui.moulberry92.ImGui;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;

public class BoxSelectTool implements Tool {
   private class_2338 dragOrigin = null;
   private boolean dragging = false;
   private Gizmo firstGizmo = null;
   private Gizmo secondGizmo = null;
   private Gizmo centerGizmo = null;
   private final int[] mode = new int[]{1};
   private static final int MODE_REPLACE = 0;
   private static final int MODE_ADD = 1;
   private static final int MODE_SUBTRACT = 2;
   private static final int MODE_INTERSECT = 3;
   private final int[] inputMode = new int[]{0};
   private final int[] position = new int[3];
   private final int[] size = new int[3];
   private final RenderableBoundingBox renderableBoundingBox = new RenderableBoundingBox();

   public boolean handleScroll(int xScroll, int yScroll) {
      if (this.firstGizmo == null || this.secondGizmo == null || this.centerGizmo == null) {
         return false;
      }

      if (EditorUI.isCtrlOrCmdDown() && !this.firstGizmo.isGrabbed() && !this.secondGizmo.isGrabbed() && !this.centerGizmo.isGrabbed()) {
         return false;
      }

      class_2338 oldCenterPos = this.centerGizmo.getTargetPosition();
      class_243 lookDirection = Tool.getLookDirection();
      if (this.centerGizmo.enableAxes && lookDirection != null) {
         this.centerGizmo.handleScroll(xScroll, yScroll, EditorUI.isCtrlOrCmdDown(), lookDirection);
      }

      class_2338 oldFirstPos = this.firstGizmo.getTargetPosition();
      class_2338 oldSecondPos = this.secondGizmo.getTargetPosition();
      if (!this.centerGizmo.getTargetPosition().equals(oldCenterPos)) {
         class_2338 delta = this.centerGizmo.getTargetPosition().method_10059(oldCenterPos);
         this.firstGizmo.moveTo(this.firstGizmo.getTargetPosition().method_10081(delta));
         this.secondGizmo.moveTo(this.secondGizmo.getTargetPosition().method_10081(delta));
      }

      if (this.firstGizmo.enableAxes && lookDirection != null) {
         this.firstGizmo.handleScroll(xScroll, yScroll, EditorUI.isCtrlOrCmdDown(), lookDirection);
      }

      if (this.secondGizmo.enableAxes && lookDirection != null) {
         this.secondGizmo.handleScroll(xScroll, yScroll, EditorUI.isCtrlOrCmdDown(), lookDirection);
      }

      if (!oldFirstPos.equals(this.firstGizmo.getTargetPosition()) || !oldSecondPos.equals(this.secondGizmo.getTargetPosition())) {
         this.updateGizmoState(oldFirstPos, oldSecondPos);
      }

      return true;
   }

   @Override
   public UserAction.ActionResult callAction(UserAction action, Object object) {
      switch (action) {
         case CUT:
         case COPY:
         case DELETE:
            if (this.dragOrigin != null) {
               RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
               if (result == null) {
                  return UserAction.ActionResult.NOT_HANDLED;
               }

               this.setupGizmos(this.dragOrigin, result.getBlockPos());
            }

            if (this.firstGizmo == null) {
               return UserAction.ActionResult.NOT_HANDLED;
            }

            this.reset();
            return UserAction.ActionResult.USED_CONT;
         case ENTER:
            if (this.dragOrigin != null) {
               RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
               if (result == null) {
                  return UserAction.ActionResult.NOT_HANDLED;
               }

               this.setupGizmos(this.dragOrigin, result.getBlockPos());
            }

            if (this.firstGizmo == null) {
               return UserAction.ActionResult.NOT_HANDLED;
            }

            this.reset();
            return UserAction.ActionResult.USED_STOP;
         case LEFT_MOUSE:
            if (this.leftClick()) {
               return UserAction.ActionResult.USED_STOP;
            }

            return UserAction.ActionResult.NOT_HANDLED;
         case RIGHT_MOUSE:
            this.rightClick();
            return UserAction.ActionResult.USED_STOP;
         case SCROLL:
            UserAction.ScrollAmount scrollObject = (UserAction.ScrollAmount)object;
            if (this.handleScroll(scrollObject.scrollX(), scrollObject.scrollY())) {
               return UserAction.ActionResult.USED_STOP;
            }

            return UserAction.ActionResult.NOT_HANDLED;
         case UNDO:
            if (this.firstGizmo == null && this.dragOrigin == null) {
               return UserAction.ActionResult.NOT_HANDLED;
            }

            this.resetWithoutApplyingSelection();
            return UserAction.ActionResult.USED_STOP;
         default:
            return UserAction.ActionResult.NOT_HANDLED;
      }
   }

   private void applyActiveSelection() {
      class_2338 one = this.firstGizmo.getTargetPosition();
      class_2338 two = this.secondGizmo.getTargetPosition();
      int minX = Math.min(one.method_10263(), two.method_10263());
      int minY = Math.min(one.method_10264(), two.method_10264());
      int minZ = Math.min(one.method_10260(), two.method_10260());
      int maxX = Math.max(one.method_10263(), two.method_10263());
      int maxY = Math.max(one.method_10264(), two.method_10264());
      int maxZ = Math.max(one.method_10260(), two.method_10260());
      MaskElement maskElement = MaskManager.getSelectionMask();
      if (maskElement instanceof ConstantMaskElement constantMaskElement) {
         if (constantMaskElement.getConstant()) {
            int mode = this.mode[0];
            if (mode == 0) {
               Selection.clearSelection();
               Selection.addAABB(new class_2338(minX, minY, minZ), new class_2338(maxX, maxY, maxZ));
            } else if (mode == 1) {
               Selection.addAABB(new class_2338(minX, minY, minZ), new class_2338(maxX, maxY, maxZ));
            } else if (mode == 2) {
               Selection.subtractAABB(new class_2338(minX, minY, minZ), new class_2338(maxX, maxY, maxZ));
            } else {
               if (mode != 3) {
                  throw new FaultyImplementationError();
               }

               Selection.intersectAABB(new class_2338(minX, minY, minZ), new class_2338(maxX, maxY, maxZ));
            }
         }
      } else {
         MaskContext maskContext = new MaskContext(Objects.requireNonNull(class_310.method_1551().field_1687));
         PositionSet positionSet = new PositionSet();

         for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
               for (int z = minZ; z <= maxZ; z++) {
                  maskContext.setPosition(x, y, z);
                  if (maskElement.test(maskContext)) {
                     positionSet.add(x, y, z);
                  }
               }
            }
         }

         int mode = this.mode[0];
         if (mode == 0) {
            Selection.clearSelection();
            Selection.addSet(positionSet);
         } else if (mode == 1) {
            Selection.addSet(positionSet);
         } else if (mode == 2) {
            Selection.subtractSet(positionSet);
         } else {
            if (mode != 3) {
               throw new FaultyImplementationError();
            }

            Selection.intersectSet(positionSet);
         }
      }
   }

   @Override
   public void reset() {
      if (this.firstGizmo != null) {
         this.applyActiveSelection();
      }

      this.resetWithoutApplyingSelection();
   }

   private void resetWithoutApplyingSelection() {
      this.dragOrigin = null;
      this.firstGizmo = null;
      this.secondGizmo = null;
      this.centerGizmo = null;
      this.renderableBoundingBox.clear();
      Arrays.fill(this.position, 0);
      Arrays.fill(this.size, 0);
   }

   private boolean leftClick() {
      if (this.firstGizmo != null && this.secondGizmo != null && this.centerGizmo != null) {
         if (EditorUI.isCtrlOrCmdDown() && !this.firstGizmo.isGrabbed() && !this.secondGizmo.isGrabbed() && !this.centerGizmo.isGrabbed()) {
            return false;
         }

         if (this.centerGizmo.leftClick()) {
            this.firstGizmo.enableAxes = false;
            this.secondGizmo.enableAxes = false;
            return true;
         }

         if (this.firstGizmo.leftClick()) {
            this.centerGizmo.enableAxes = false;
            this.secondGizmo.enableAxes = false;
            return true;
         }

         if (this.secondGizmo.leftClick()) {
            this.centerGizmo.enableAxes = false;
            this.firstGizmo.enableAxes = false;
            return true;
         }
      }

      return false;
   }

   private void rightClick() {
      if (this.dragOrigin == null) {
         RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
         if (result != null) {
            this.reset();
            this.dragOrigin = result.getBlockPos();
            this.dragging = true;
            boolean isEmpty = Selection.getSelectionBuffer().isEmpty();
            if (this.mode[0] == 0 && !isEmpty) {
               Selection.clearSelection();
            } else if (isEmpty && (this.mode[0] == 3 || this.mode[0] == 2)) {
               this.mode[0] = 0;
            }
         }
      } else if (!this.dragging) {
         RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
         if (result != null) {
            for (int i = 0; i < 3; i++) {
               class_2351 axis = class_2351.field_23780[i];
               this.position[i] = Math.min(this.dragOrigin.method_30558(axis), result.getBlockPos().method_30558(axis));
               this.size[i] = Math.abs(this.dragOrigin.method_30558(axis) - result.getBlockPos().method_30558(axis)) + 1;
            }

            this.setupGizmos(this.dragOrigin, result.getBlockPos());
         }
      }
   }

   @Override
   public void render(AxiomWorldRenderContext rc) {
      if (this.firstGizmo != null) {
         Objects.requireNonNull(this.secondGizmo);
         Objects.requireNonNull(this.centerGizmo);
         Selection.render(rc, true);
         class_2338 oldCenterPos = this.centerGizmo.getTargetPosition();
         class_243 lookDirection = Tool.getLookDirection();
         boolean isLeftDown = Tool.isMouseDown(0);
         boolean isCtrlDown = EditorUI.isCtrlOrCmdDown();
         boolean showGizmo = !EditorUI.isActive() || !isCtrlDown;
         this.centerGizmo.update(rc.nanos(), lookDirection, isLeftDown, isCtrlDown, showGizmo);
         this.centerGizmo
            .setAxisDirections(
               rc.x() > this.centerGizmo.getTargetPosition().method_10263(),
               rc.y() > this.centerGizmo.getTargetPosition().method_10264(),
               rc.z() > this.centerGizmo.getTargetPosition().method_10260()
            );
         class_2338 oldFirstPos = this.firstGizmo.getTargetPosition();
         class_2338 oldSecondPos = this.secondGizmo.getTargetPosition();
         if (!this.centerGizmo.getTargetPosition().equals(oldCenterPos)) {
            class_2338 delta = this.centerGizmo.getTargetPosition().method_10059(oldCenterPos);
            this.firstGizmo.moveTo(this.firstGizmo.getTargetPosition().method_10081(delta));
            this.secondGizmo.moveTo(this.secondGizmo.getTargetPosition().method_10081(delta));
         }

         this.firstGizmo.update(rc.nanos(), lookDirection, isLeftDown, isCtrlDown, showGizmo);
         this.secondGizmo.update(rc.nanos(), lookDirection, isLeftDown, isCtrlDown, showGizmo);
         if (!oldFirstPos.equals(this.firstGizmo.getTargetPosition()) || !oldSecondPos.equals(this.secondGizmo.getTargetPosition())) {
            this.updateGizmoState(oldFirstPos, oldSecondPos);
         }

         if (showGizmo || this.firstGizmo.isGrabbed() || this.secondGizmo.isGrabbed() || this.centerGizmo.isGrabbed()) {
            this.firstGizmo.render(rc, isCtrlDown);
            this.secondGizmo.render(rc, isCtrlDown);
            this.centerGizmo.render(rc, isCtrlDown);
         }

         this.renderableBoundingBox.render(rc, BoundingBoxStyle.SOLID, this.firstGizmo.getInterpPosition(), this.secondGizmo.getInterpPosition());
      } else {
         if (this.dragOrigin == null) {
            Selection.render(rc, false);
         } else {
            Selection.render(rc, true);
            RayCaster.RaycastResult result = Tool.raycastBlock(false, true, true);
            if (result == null) {
               if (this.dragging) {
                  if (!Tool.isMouseDown(1)) {
                     this.dragOrigin = null;
                  }

                  Arrays.fill(this.position, 0);
                  Arrays.fill(this.size, 0);
                  return;
               }

               return;
            }

            for (int i = 0; i < 3; i++) {
               class_2351 axis = class_2351.field_23780[i];
               this.position[i] = Math.min(this.dragOrigin.method_30558(axis), result.getBlockPos().method_30558(axis));
               this.size[i] = Math.abs(this.dragOrigin.method_30558(axis) - result.getBlockPos().method_30558(axis)) + 1;
            }

            if (this.dragging && !Tool.isMouseDown(1)) {
               if (this.dragOrigin.equals(result.getBlockPos())) {
                  this.dragging = false;
               } else {
                  for (int i = 0; i < 3; i++) {
                     class_2351 axis = class_2351.field_23780[i];
                     this.position[i] = Math.min(this.dragOrigin.method_30558(axis), result.getBlockPos().method_30558(axis));
                     this.size[i] = Math.abs(this.dragOrigin.method_30558(axis) - result.getBlockPos().method_30558(axis)) + 1;
                  }

                  this.setupGizmos(this.dragOrigin, result.getBlockPos());
               }
            } else {
               this.renderableBoundingBox
                  .render(
                     rc,
                     BoundingBoxStyle.SOLID,
                     this.dragOrigin.method_10263(),
                     this.dragOrigin.method_10264(),
                     this.dragOrigin.method_10260(),
                     result.getBlockPos().method_10263(),
                     result.getBlockPos().method_10264(),
                     result.getBlockPos().method_10260()
                  );
            }
         }
      }
   }

   private void setupGizmos(class_2338 first, class_2338 second) {
      float offsetX = first.method_10263() <= second.method_10263() ? -0.5F : 0.5F;
      float offsetY = first.method_10264() <= second.method_10264() ? -0.5F : 0.5F;
      float offsetZ = first.method_10260() <= second.method_10260() ? -0.5F : 0.5F;
      float centerX = (first.method_10263() + second.method_10263()) / 2.0F;
      float centerY = (first.method_10264() + second.method_10264()) / 2.0F;
      float centerZ = (first.method_10260() + second.method_10260()) / 2.0F;
      this.firstGizmo = new Gizmo(first, new class_243(offsetX, offsetY, offsetZ));
      this.secondGizmo = new Gizmo(second, new class_243(-offsetX, -offsetY, -offsetZ));
      this.centerGizmo = new Gizmo(
         class_2338.method_49637(centerX, centerY, centerZ),
         new class_243(centerX - Math.floor(centerX), centerY - Math.floor(centerY), centerZ - Math.floor(centerZ))
      );
      boolean firstXGreater = this.firstGizmo.getInterpPosition().method_10216() > this.secondGizmo.getInterpPosition().method_10216();
      boolean firstYGreater = this.firstGizmo.getInterpPosition().method_10214() > this.secondGizmo.getInterpPosition().method_10214();
      boolean firstZGreater = this.firstGizmo.getInterpPosition().method_10215() > this.secondGizmo.getInterpPosition().method_10215();
      this.firstGizmo.setAxisDirections(firstXGreater, firstYGreater, firstZGreater);
      this.secondGizmo.setAxisDirections(!firstXGreater, !firstYGreater, !firstZGreater);
      this.firstGizmo.enableAxes = false;
      this.secondGizmo.enableAxes = true;
      this.centerGizmo.enableAxes = false;
      this.dragOrigin = null;
   }

   private void updateGizmoState(class_2338 oldFirstPos, class_2338 oldSecondPos) {
      this.maybeSwapOffsetsForAxis(oldFirstPos, oldSecondPos, class_2351.field_11048);
      this.maybeSwapOffsetsForAxis(oldFirstPos, oldSecondPos, class_2351.field_11052);
      this.maybeSwapOffsetsForAxis(oldFirstPos, oldSecondPos, class_2351.field_11051);
      class_2338 firstPos = this.firstGizmo.getTargetPosition();
      class_2338 secondPos = this.secondGizmo.getTargetPosition();
      boolean firstXGreater = this.firstGizmo.getInterpPosition().method_10216() > this.secondGizmo.getInterpPosition().method_10216();
      boolean firstYGreater = this.firstGizmo.getInterpPosition().method_10214() > this.secondGizmo.getInterpPosition().method_10214();
      boolean firstZGreater = this.firstGizmo.getInterpPosition().method_10215() > this.secondGizmo.getInterpPosition().method_10215();
      this.firstGizmo.setAxisDirections(firstXGreater, firstYGreater, firstZGreater);
      this.secondGizmo.setAxisDirections(!firstXGreater, !firstYGreater, !firstZGreater);
      float centerX = (firstPos.method_10263() + secondPos.method_10263()) / 2.0F;
      float centerY = (firstPos.method_10264() + secondPos.method_10264()) / 2.0F;
      float centerZ = (firstPos.method_10260() + secondPos.method_10260()) / 2.0F;
      this.centerGizmo.moveTo(class_2338.method_49637(centerX, centerY, centerZ));
      this.centerGizmo.setOffset(new class_243(centerX - Math.floor(centerX), centerY - Math.floor(centerY), centerZ - Math.floor(centerZ)));

      for (int i = 0; i < 3; i++) {
         class_2351 axis = class_2351.field_23780[i];
         this.position[i] = Math.min(firstPos.method_30558(axis), secondPos.method_30558(axis));
         this.size[i] = Math.abs(firstPos.method_30558(axis) - secondPos.method_30558(axis)) + 1;
      }
   }

   private void maybeSwapOffsetsForAxis(class_2338 oldFirstPos, class_2338 oldSecondPos, class_2351 axis) {
      int size = this.firstGizmo.getTargetPosition().method_30558(axis) - this.secondGizmo.getTargetPosition().method_30558(axis);
      if (size > 0 && this.firstGizmo.getOffset().method_18043(axis) < 0.0 || size < 0 && this.firstGizmo.getOffset().method_18043(axis) > 0.0) {
         double temp = this.firstGizmo.getOffset().method_18043(axis);
         this.firstGizmo.setOffset(this.firstGizmo.getOffset().method_38499(axis, this.secondGizmo.getOffset().method_18043(axis)));
         this.secondGizmo.setOffset(this.secondGizmo.getOffset().method_38499(axis, temp));
         int firstDelta = oldFirstPos.method_30558(axis) - this.firstGizmo.getTargetPosition().method_30558(axis);
         if (firstDelta > 0) {
            this.firstGizmo.moveTo(this.firstGizmo.getTargetPosition().method_30513(axis, 1));
         } else if (firstDelta < 0) {
            this.firstGizmo.moveTo(this.firstGizmo.getTargetPosition().method_30513(axis, -1));
         }

         int secondDelta = oldSecondPos.method_30558(axis) - this.secondGizmo.getTargetPosition().method_30558(axis);
         if (secondDelta > 0) {
            this.secondGizmo.moveTo(this.secondGizmo.getTargetPosition().method_30513(axis, 1));
         } else if (secondDelta < 0) {
            this.secondGizmo.moveTo(this.secondGizmo.getTargetPosition().method_30513(axis, -1));
         }
      }
   }

   private void updateGizmosFromPositionSize() {
      for (int i = 0; i < 4; i++) {
         if (i == 3) {
            return;
         }

         if (this.position[i] != 0 || this.size[i] != 0) {
            break;
         }
      }

      if (this.firstGizmo == null) {
         class_2338 first = new class_2338(this.position[0], this.position[1], this.position[2]);
         class_2338 second = first.method_10069(this.size[0] - 1, this.size[1] - 1, this.size[2] - 1);
         this.setupGizmos(first, second);
      } else {
         class_2338 oldFirstPos = this.firstGizmo.getTargetPosition();
         class_2338 oldSecondPos = this.secondGizmo.getTargetPosition();
         class_2339 newFirstPos = new class_2339();
         class_2339 newSecondPos = new class_2339();

         for (int i = 0; i < 3; i++) {
            class_2351 axis = class_2351.field_23780[i];
            int oldFirstPosAxis = oldFirstPos.method_30558(axis);
            int oldSecondPosAxis = oldSecondPos.method_30558(axis);
            class_2339 lesser;
            class_2339 greater;
            if (oldFirstPosAxis < oldSecondPosAxis) {
               lesser = newFirstPos;
               greater = newSecondPos;
            } else if (oldFirstPosAxis > oldSecondPosAxis) {
               lesser = newSecondPos;
               greater = newFirstPos;
            } else {
               double firstOffsetAxis = this.firstGizmo.getOffset().method_18043(axis);
               double secondOffsetAxis = this.secondGizmo.getOffset().method_18043(axis);
               if (firstOffsetAxis < secondOffsetAxis) {
                  lesser = newFirstPos;
                  greater = newSecondPos;
               } else {
                  if (!(firstOffsetAxis > secondOffsetAxis)) {
                     throw new FaultyImplementationError("Offsets are equal");
                  }

                  lesser = newSecondPos;
                  greater = newFirstPos;
               }
            }

            if (this.size[i] == 0) {
               this.size[i] = 1;
            } else if (this.size[i] < 0) {
               this.position[i] = this.position[i] + this.size[i];
               this.size[i] = Math.abs(this.size[i]);
            }

            switch (axis) {
               case field_11048:
                  lesser.method_33097(this.position[i]);
                  greater.method_33097(this.position[i] + this.size[i] - 1);
                  break;
               case field_11052:
                  lesser.method_33098(this.position[i]);
                  greater.method_33098(this.position[i] + this.size[i] - 1);
                  break;
               case field_11051:
                  lesser.method_33099(this.position[i]);
                  greater.method_33099(this.position[i] + this.size[i] - 1);
            }
         }

         this.firstGizmo.moveTo(newFirstPos);
         this.secondGizmo.moveTo(newSecondPos);
         if (!oldFirstPos.equals(this.firstGizmo.getTargetPosition()) || !oldSecondPos.equals(this.secondGizmo.getTargetPosition())) {
            this.updateGizmoState(oldFirstPos, oldSecondPos);
         }
      }
   }

   private void shrinkToFit() {
      if (this.firstGizmo != null) {
         class_638 level = class_310.method_1551().field_1687;
         if (level != null) {
            int minWorldSectionY = level.method_32891();
            class_2338 firstPosition = this.firstGizmo.getTargetPosition();
            class_2338 secondPosition = this.secondGizmo.getTargetPosition();
            class_2339 minPosition = new class_2339(
               Math.min(firstPosition.method_10263(), secondPosition.method_10263()),
               Math.max(Math.min(firstPosition.method_10264(), secondPosition.method_10264()), level.method_31607()),
               Math.min(firstPosition.method_10260(), secondPosition.method_10260())
            );
            class_2339 maxPosition = new class_2339(
               Math.max(firstPosition.method_10263(), secondPosition.method_10263()),
               Math.min(Math.max(firstPosition.method_10264(), secondPosition.method_10264()), level.method_31600() - 1),
               Math.max(firstPosition.method_10260(), secondPosition.method_10260())
            );
            int minSectionX = minPosition.method_10263() >> 4;
            int minSectionY = minPosition.method_10264() >> 4;
            int minSectionZ = minPosition.method_10260() >> 4;
            int maxSectionX = maxPosition.method_10263() >> 4;
            int maxSectionY = maxPosition.method_10264() >> 4;
            int maxSectionZ = maxPosition.method_10260() >> 4;
            boolean foundAnyBlock = false;
            int locMinX = minPosition.method_10263() & 15;
            int locMinY = minPosition.method_10264() & 15;
            int locMinZ = minPosition.method_10260() & 15;
            int locMaxX = maxPosition.method_10263() & 15;
            int locMaxY = maxPosition.method_10264() & 15;
            int locMaxZ = maxPosition.method_10260() & 15;

            for (int x = minSectionX; x <= maxSectionX; x++) {
               int fromX = x == minSectionX ? locMinX : 0;
               int toX = x == maxSectionX ? locMaxX : 15;
               int foundMinX = toX + 1;

               label599:
               for (int z = minSectionZ; z <= maxSectionZ; z++) {
                  int fromZ = z == minSectionZ ? locMinZ : 0;
                  int toZ = z == maxSectionZ ? locMaxZ : 15;
                  class_2818 chunk = level.method_8497(x, z);

                  for (int y = minSectionY; y <= maxSectionY; y++) {
                     int fromY = y == minSectionY ? locMinY : 0;
                     int toY = y == maxSectionY ? locMaxY : 15;
                     class_2826 section = chunk.method_38259(y - minWorldSectionY);
                     if (!section.method_38292()) {
                        class_2841<class_2680> states = section.method_12265();

                        label589:
                        for (int lx = fromX; lx < foundMinX; lx++) {
                           for (int ly = fromY; ly <= toY; ly++) {
                              for (int lz = fromZ; lz <= toZ; lz++) {
                                 if (!((class_2680)states.method_12321(lx, ly, lz)).method_26215()) {
                                    foundMinX = lx;
                                    break label589;
                                 }
                              }
                           }
                        }

                        if (foundMinX == fromX) {
                           break label599;
                        }
                     }
                  }
               }

               if (foundMinX < toX + 1) {
                  foundAnyBlock = true;
                  minPosition.method_33097(x * 16 + foundMinX);
                  minSectionX = minPosition.method_10263() >> 4;
                  locMinX = minPosition.method_10263() & 15;
                  break;
               }
            }

            if (!foundAnyBlock) {
               this.resetWithoutApplyingSelection();
            } else {
               for (int x = maxSectionX; x >= minSectionX; x--) {
                  int fromX = x == minSectionX ? locMinX : 0;
                  int toX = x == maxSectionX ? locMaxX : 15;
                  int foundMaxX = fromX - 1;

                  label556:
                  for (int z = minSectionZ; z <= maxSectionZ; z++) {
                     int fromZ = z == minSectionZ ? locMinZ : 0;
                     int toZ = z == maxSectionZ ? locMaxZ : 15;
                     class_2818 chunk = level.method_8497(x, z);

                     for (int y = minSectionY; y <= maxSectionY; y++) {
                        int fromY = y == minSectionY ? locMinY : 0;
                        int toY = y == maxSectionY ? locMaxY : 15;
                        class_2826 section = chunk.method_38259(y - minWorldSectionY);
                        if (!section.method_38292()) {
                           class_2841<class_2680> states = section.method_12265();

                           label546:
                           for (int lx = toX; lx > foundMaxX; lx--) {
                              for (int ly = fromY; ly <= toY; ly++) {
                                 for (int lz = fromZ; lz <= toZ; lz++) {
                                    if (!((class_2680)states.method_12321(lx, ly, lz)).method_26215()) {
                                       foundMaxX = lx;
                                       break label546;
                                    }
                                 }
                              }
                           }

                           if (foundMaxX == toX) {
                              break label556;
                           }
                        }
                     }
                  }

                  if (foundMaxX > fromX - 1) {
                     maxPosition.method_33097(x * 16 + foundMaxX);
                     maxSectionX = maxPosition.method_10263() >> 4;
                     locMaxX = maxPosition.method_10263() & 15;
                     break;
                  }
               }

               for (int z = minSectionZ; z <= maxSectionZ; z++) {
                  int fromZ = z == minSectionZ ? locMinZ : 0;
                  int toZ = z == maxSectionZ ? locMaxZ : 15;
                  int foundMinZ = toZ + 1;

                  label513:
                  for (int x = minSectionX; x <= maxSectionX; x++) {
                     int fromX = x == minSectionX ? locMinX : 0;
                     int toX = x == maxSectionX ? locMaxX : 15;
                     class_2818 chunk = level.method_8497(x, z);

                     for (int y = minSectionY; y <= maxSectionY; y++) {
                        int fromY = y == minSectionY ? locMinY : 0;
                        int toY = y == maxSectionY ? locMaxY : 15;
                        class_2826 section = chunk.method_38259(y - minWorldSectionY);
                        if (!section.method_38292()) {
                           class_2841<class_2680> states = section.method_12265();

                           label503:
                           for (int lz = fromZ; lz < foundMinZ; lz++) {
                              for (int lx = fromX; lx <= toX; lx++) {
                                 for (int ly = fromY; ly <= toY; ly++) {
                                    if (!((class_2680)states.method_12321(lx, ly, lz)).method_26215()) {
                                       foundMinZ = lz;
                                       break label503;
                                    }
                                 }
                              }
                           }

                           if (foundMinZ == fromZ) {
                              break label513;
                           }
                        }
                     }
                  }

                  if (foundMinZ < toZ + 1) {
                     minPosition.method_33099(z * 16 + foundMinZ);
                     minSectionZ = minPosition.method_10260() >> 4;
                     locMinZ = minPosition.method_10260() & 15;
                     break;
                  }
               }

               for (int z = maxSectionZ; z >= minSectionZ; z--) {
                  int fromZ = z == minSectionZ ? locMinZ : 0;
                  int toZ = z == maxSectionZ ? locMaxZ : 15;
                  int foundMaxZ = fromZ - 1;

                  label470:
                  for (int x = minSectionX; x <= maxSectionX; x++) {
                     int fromX = x == minSectionX ? locMinX : 0;
                     int toX = x == maxSectionX ? locMaxX : 15;
                     class_2818 chunk = level.method_8497(x, z);

                     for (int y = minSectionY; y <= maxSectionY; y++) {
                        int fromY = y == minSectionY ? locMinY : 0;
                        int toY = y == maxSectionY ? locMaxY : 15;
                        class_2826 section = chunk.method_38259(y - minWorldSectionY);
                        if (!section.method_38292()) {
                           class_2841<class_2680> states = section.method_12265();

                           label460:
                           for (int lz = toZ; lz > foundMaxZ; lz--) {
                              for (int lx = fromX; lx <= toX; lx++) {
                                 for (int ly = fromY; ly <= toY; ly++) {
                                    if (!((class_2680)states.method_12321(lx, ly, lz)).method_26215()) {
                                       foundMaxZ = lz;
                                       break label460;
                                    }
                                 }
                              }
                           }

                           if (foundMaxZ == toZ) {
                              break label470;
                           }
                        }
                     }
                  }

                  if (foundMaxZ > fromZ - 1) {
                     maxPosition.method_33099(z * 16 + foundMaxZ);
                     maxSectionZ = maxPosition.method_10260() >> 4;
                     locMaxZ = maxPosition.method_10260() & 15;
                     break;
                  }
               }

               for (int y = minSectionY; y <= maxSectionY; y++) {
                  int fromY = y == minSectionY ? locMinY : 0;
                  int toY = y == maxSectionY ? locMaxY : 15;
                  int foundMinY = toY + 1;

                  label427:
                  for (int z = minSectionZ; z <= maxSectionZ; z++) {
                     int fromZ = z == minSectionZ ? locMinZ : 0;
                     int toZ = z == maxSectionZ ? locMaxZ : 15;

                     for (int x = minSectionX; x <= maxSectionX; x++) {
                        int fromX = x == minSectionX ? locMinX : 0;
                        int toX = x == maxSectionX ? locMaxX : 15;
                        class_2818 chunk = level.method_8497(x, z);
                        class_2826 section = chunk.method_38259(y - minWorldSectionY);
                        if (!section.method_38292()) {
                           class_2841<class_2680> states = section.method_12265();

                           label417:
                           for (int ly = fromY; ly < foundMinY; ly++) {
                              for (int lx = fromX; lx <= toX; lx++) {
                                 for (int lz = fromZ; lz <= toZ; lz++) {
                                    if (!((class_2680)states.method_12321(lx, ly, lz)).method_26215()) {
                                       foundMinY = ly;
                                       break label417;
                                    }
                                 }
                              }
                           }

                           if (foundMinY == fromY) {
                              break label427;
                           }
                        }
                     }
                  }

                  if (foundMinY < toY + 1) {
                     minPosition.method_33098(y * 16 + foundMinY);
                     minSectionY = minPosition.method_10264() >> 4;
                     locMinY = minPosition.method_10264() & 15;
                     break;
                  }
               }

               for (int y = maxSectionY; y >= minSectionY; y--) {
                  int fromY = y == minSectionY ? locMinY : 0;
                  int toY = y == maxSectionY ? locMaxY : 15;
                  int foundMaxY = fromY - 1;

                  label384:
                  for (int z = minSectionZ; z <= maxSectionZ; z++) {
                     int fromZ = z == minSectionZ ? locMinZ : 0;
                     int toZ = z == maxSectionZ ? locMaxZ : 15;

                     for (int x = minSectionX; x <= maxSectionX; x++) {
                        int fromX = x == minSectionX ? locMinX : 0;
                        int toX = x == maxSectionX ? locMaxX : 15;
                        class_2818 chunk = level.method_8497(x, z);
                        class_2826 section = chunk.method_38259(y - minWorldSectionY);
                        if (!section.method_38292()) {
                           class_2841<class_2680> states = section.method_12265();

                           label374:
                           for (int ly = toY; ly > foundMaxY; ly--) {
                              for (int lx = fromX; lx <= toX; lx++) {
                                 for (int lz = fromZ; lz <= toZ; lz++) {
                                    if (!((class_2680)states.method_12321(lx, ly, lz)).method_26215()) {
                                       foundMaxY = ly;
                                       break label374;
                                    }
                                 }
                              }
                           }

                           if (foundMaxY == toY) {
                              break label384;
                           }
                        }
                     }
                  }

                  if (foundMaxY > fromY - 1) {
                     maxPosition.method_33098(y * 16 + foundMaxY);
                     break;
                  }
               }

               this.position[0] = minPosition.method_10263();
               this.position[1] = minPosition.method_10264();
               this.position[2] = minPosition.method_10260();
               this.size[0] = maxPosition.method_10263() - minPosition.method_10263() + 1;
               this.size[1] = maxPosition.method_10264() - minPosition.method_10264() + 1;
               this.size[2] = maxPosition.method_10260() - minPosition.method_10260() + 1;
               this.updateGizmosFromPositionSize();
            }
         }
      }
   }

   @Override
   public void displayImguiOptions() {
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.box_select"));
      ImGuiHelper.combo(
         AxiomI18n.get("axiom.tool.box_select.input_mode"),
         this.inputMode,
         new String[]{AxiomI18n.get("axiom.tool.box_select.input_mode.position_and_size"), AxiomI18n.get("axiom.tool.box_select.input_mode.pos1_and_pos2")}
      );
      boolean changed = false;
      if (this.inputMode[0] == 0) {
         changed |= ImGuiHelper.inputInt(AxiomI18n.get("axiom.tool.box_select.position"), this.position);
         changed |= ImGuiHelper.inputInt(AxiomI18n.get("axiom.tool.box_select.size"), this.size);
      } else {
         int[] pos1 = new int[]{0, 0, 0};
         int[] pos2 = new int[]{0, 0, 0};
         if (this.firstGizmo != null) {
            class_2338 first = this.firstGizmo.getTargetPosition();
            pos1[0] = first.method_10263();
            pos1[1] = first.method_10264();
            pos1[2] = first.method_10260();
         }

         if (this.secondGizmo != null) {
            class_2338 second = this.secondGizmo.getTargetPosition();
            pos2[0] = second.method_10263();
            pos2[1] = second.method_10264();
            pos2[2] = second.method_10260();
         }

         changed |= ImGuiHelper.inputInt(AxiomI18n.get("axiom.tool.box_select.pos1"), pos1);
         ImGui.sameLine();
         if (ImGui.button("Set##SetPos1")) {
            class_2338 blockPos = class_310.method_1551().field_1724.method_24515();
            pos1[0] = blockPos.method_10263();
            pos1[1] = blockPos.method_10264();
            pos1[2] = blockPos.method_10260();
            changed = true;
         }

         ImGuiHelper.tooltip("Set Pos1 to the player's current position");
         changed |= ImGuiHelper.inputInt(AxiomI18n.get("axiom.tool.box_select.pos2"), pos2);
         ImGui.sameLine();
         if (ImGui.button("Set##SetPos2")) {
            class_2338 blockPos = class_310.method_1551().field_1724.method_24515();
            pos2[0] = blockPos.method_10263();
            pos2[1] = blockPos.method_10264();
            pos2[2] = blockPos.method_10260();
            changed = true;
         }

         ImGuiHelper.tooltip("Set Pos2 to the player's current position");
         if (changed) {
            if (this.firstGizmo != null && this.secondGizmo != null) {
               class_2338 oldFirstPos = this.firstGizmo.getTargetPosition();
               class_2338 oldSecondPos = this.secondGizmo.getTargetPosition();
               this.firstGizmo.moveTo(new class_2338(pos1[0], pos1[1], pos1[2]));
               this.secondGizmo.moveTo(new class_2338(pos2[0], pos2[1], pos2[2]));
               this.maybeSwapOffsetsForAxis(oldFirstPos, oldSecondPos, class_2351.field_11048);
               this.maybeSwapOffsetsForAxis(oldFirstPos, oldSecondPos, class_2351.field_11052);
               this.maybeSwapOffsetsForAxis(oldFirstPos, oldSecondPos, class_2351.field_11051);
            } else {
               this.setupGizmos(new class_2338(pos1[0], pos1[1], pos1[2]), new class_2338(pos2[0], pos2[1], pos2[2]));
            }

            this.position[0] = Math.min(pos1[0], pos2[0]);
            this.position[1] = Math.min(pos1[1], pos2[1]);
            this.position[2] = Math.min(pos1[2], pos2[2]);
            this.size[0] = Math.abs(pos1[0] - pos2[0]) + 1;
            this.size[1] = Math.abs(pos1[1] - pos2[1]) + 1;
            this.size[2] = Math.abs(pos1[2] - pos2[2]) + 1;
         }
      }

      boolean sizePositive = this.size[0] >= 0 && this.size[1] >= 0 && this.size[2] >= 0;
      if ((changed || !sizePositive) && (!ImGui.isAnyItemActive() || sizePositive)) {
         this.updateGizmosFromPositionSize();
      }

      boolean shrinkDisabled = this.firstGizmo == null;
      if (shrinkDisabled) {
         ImGui.beginDisabled();
      }

      if (ImGui.button(AxiomI18n.get("axiom.tool.box_select.shrink"))) {
         this.shrinkToFit();
      }

      if (shrinkDisabled) {
         ImGui.endDisabled();
      }

      ImGui.sameLine();
      ImGuiHelper.helpMarker(AxiomI18n.get("axiom.tool.box_select.shrink_description"));
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.selection"));
      ImGuiHelper.combo(
         AxiomI18n.get("axiom.tool.selection.mode"),
         this.mode,
         new String[]{
            AxiomI18n.get("axiom.tool.selection.replace"),
            AxiomI18n.get("axiom.tool.selection.add"),
            AxiomI18n.get("axiom.tool.selection.subtract"),
            AxiomI18n.get("axiom.tool.selection.intersect")
         }
      );
      if (this.firstGizmo != null) {
         ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.selection.actions"));
         if (ImGui.button(AxiomI18n.get("axiom.tool.selection.confirm_selection", Keybinds.CONFIRM.longKeyIdentifier()))) {
            this.reset();
         }
      } else if (Selection.selectedBlockCount() > 0) {
         ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.selection.actions"));
         if (ImGui.button(AxiomI18n.get("axiom.tool.selection.clear_selection", Keybinds.CONFIRM.longKeyIdentifier()))) {
            Selection.clearSelection();
         }

         if (Selection.getSelectionBuffer() instanceof SelectionBuffer.AABB aabb && ImGui.button("Unconfirm")) {
            Selection.clearSelection();
            class_2338 min = aabb.min();
            class_2338 max = aabb.max();
            this.position[0] = min.method_10263();
            this.position[1] = min.method_10264();
            this.position[2] = min.method_10260();
            this.size[0] = max.method_10263() - min.method_10263() + 1;
            this.size[1] = max.method_10264() - min.method_10264() + 1;
            this.size[2] = max.method_10260() - min.method_10260() + 1;
            this.updateGizmosFromPositionSize();
         }
      }

      if (Axiom.configuration.entityManipulation.showMarkerEntities) {
         if (this.firstGizmo != null) {
            if (ImGui.button(AxiomI18n.get("axiom.tool.box_select.box_select.create_marker_region"))) {
               class_2338 first = this.firstGizmo.getTargetPosition();
               class_2338 second = this.secondGizmo.getTargetPosition();
               MarkerEntityManipulator.spawnNewMarkerRegion(first, second);
            }
         } else if (Selection.getSelectionBuffer() instanceof SelectionBuffer.AABB aabb
            && ImGui.button(AxiomI18n.get("axiom.tool.box_select.box_select.create_marker_region"))) {
            class_2338 first = aabb.min();
            class_2338 second = aabb.max();
            MarkerEntityManipulator.spawnNewMarkerRegion(first, second);
         }
      }
   }

   @Override
   public String name() {
      return AxiomI18n.get("axiom.tool.box_select");
   }

   @Override
   public Tutorial getTutorial() {
      return Tutorial.BOX_SELECT_TOOL;
   }

   @Override
   public void writeSettings(class_2487 tag) {
      tag.method_10567("SelectionMode", (byte)this.mode[0]);
   }

   @Override
   public void loadSettings(class_2487 tag) {
      this.mode[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "SelectionMode", 1);
   }

   @Override
   public char iconChar() {
      return '\ue903';
   }

   @Override
   public String keybindId() {
      return "box_select";
   }

   @Override
   public int defaultKeybind() {
      return 547;
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.TOOL_BOXSELECT);
   }
}
