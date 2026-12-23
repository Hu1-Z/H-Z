package com.moulberry.axiom.pather;

import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.editor.EditorUI;
import java.util.function.Consumer;
import net.minecraft.class_1297;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_310;

public class ToolPatherVec3 {
   private class_243 lastPosition;
   private class_243 lastLookDirection = null;
   private class_241 lastMousePosition = null;

   public void update(Consumer<RayCaster.RaycastResult> consumer) {
      class_1297 entity = class_310.method_1551().field_1724;
      if (entity != null && entity == class_310.method_1551().field_1719) {
         if (EditorUI.isActive()) {
            if (!EditorUI.isMovingCamera()) {
               class_243 currentLookDirection = EditorUI.getMouseLookVector();
               if (currentLookDirection != null) {
                  class_243 start = entity.method_33571();
                  if (this.lastLookDirection != null && this.lastPosition != null) {
                     for (class_241 mousePosition : EditorUI.imguiWindower.getCapturedInterframeMousePositions()) {
                        float mouseDX = mousePosition.field_1343 - this.lastMousePosition.field_1343;
                        float mouseDY = mousePosition.field_1342 - this.lastMousePosition.field_1342;
                        if (mouseDX != 0.0F || mouseDY != 0.0F) {
                           float distance = (float)Math.sqrt(mouseDX * mouseDX + mouseDY * mouseDY);
                           int mouseSteps = (int)Math.max(1.0, Math.ceil(distance));

                           for (int j = 1; j <= mouseSteps; j++) {
                              float mouseX = this.lastMousePosition.field_1343 + mouseDX * j / mouseSteps;
                              float mouseY = this.lastMousePosition.field_1342 + mouseDY * j / mouseSteps;
                              class_243 lookDirection = EditorUI.getMouseLookVector(mouseX, mouseY);
                              if (lookDirection != null) {
                                 double dot = this.lastLookDirection.method_1026(lookDirection);
                                 double angleChange = Math.toDegrees(Math.acos(dot));
                                 int steps = 1;
                                 if (angleChange > 1.0) {
                                    steps = (int)Math.ceil(angleChange);
                                 }

                                 for (int i = 1; i <= steps; i++) {
                                    double f = (float)i / steps;
                                    class_243 look = this.lastLookDirection.method_35590(lookDirection, f);
                                    RayCaster.RaycastResult raycastResult = RayCaster.raycast(entity.method_37908(), start, look, false, true, false);
                                    if (raycastResult != null && !this.lastPosition.equals(raycastResult.getLocation())) {
                                       this.lastPosition = raycastResult.getLocation();
                                       consumer.accept(raycastResult);
                                    }
                                 }

                                 this.lastLookDirection = lookDirection;
                              }
                           }

                           this.lastMousePosition = mousePosition;
                        }
                     }
                  } else {
                     RayCaster.RaycastResult raycastResult = RayCaster.raycast(entity.method_37908(), start, currentLookDirection, false, true, false);
                     if (raycastResult != null) {
                        this.lastLookDirection = currentLookDirection;
                        this.lastMousePosition = new class_241(EditorUI.getIO().getMousePosX(), EditorUI.getIO().getMousePosY());
                        this.lastPosition = raycastResult.getLocation();
                        consumer.accept(raycastResult);
                     }
                  }
               }
            }
         }
      }
   }
}
