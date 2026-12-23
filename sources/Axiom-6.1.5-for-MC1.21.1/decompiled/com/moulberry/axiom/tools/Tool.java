package com.moulberry.axiom.tools;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.editor.tutorial.Tutorial;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.renderable.RenderableVoxelOutline;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.utils.InputHelper;
import com.moulberry.axiom.utils.NamedDaemonThreadFactory;
import com.moulberry.axiom.world_modification.HistoryBuffer;
import java.util.EnumSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_3726;
import net.minecraft.class_638;
import org.jetbrains.annotations.Nullable;

public interface Tool {
   ExecutorService sharedSingleThreadExecutor = Executors.newSingleThreadExecutor(new NamedDaemonThreadFactory("AxiomSharedToolExecutor"));
   ForkJoinPool sharedPoolThreadExecutor = (ForkJoinPool)Executors.newWorkStealingPool();
   RenderableVoxelOutline renderableVoxelOutline = new RenderableVoxelOutline();

   static class_2680 getActiveBlock() {
      return EditorUI.isActive() ? EditorUI.getActiveBlock() : class_2246.field_10340.method_9564();
   }

   @Nullable
   static class_243 getLookDirection() {
      if (class_310.method_1551().field_1705.field_2035.field_1755 != null) {
         return null;
      } else if (EditorUI.isActive()) {
         return EditorUI.isMovingCamera() ? null : EditorUI.getMouseLookVector();
      } else {
         return class_310.method_1551().field_1719 != null ? class_310.method_1551().field_1719.method_5720() : null;
      }
   }

   static boolean isShiftDown() {
      return EditorUI.isActive() ? EditorUI.getIO().getKeyShift() : InputHelper.isShiftDownRaw(class_310.method_1551().method_22683().method_4490());
   }

   static boolean isMouseDown(int button) {
      if (EditorUI.isActive()) {
         return button == 1 ? Keybinds.USE_TOOL.isDownIgnoreMods() : EditorUI.getIO().getMouseDown(button);
      } else if (button == 0) {
         return class_310.method_1551().field_1690.field_1886.method_1434();
      } else if (button == 1) {
         return class_310.method_1551().field_1690.field_1904.method_1434();
      } else if (button == 2) {
         return class_310.method_1551().field_1690.field_1871.method_1434();
      } else {
         throw new UnsupportedOperationException("Unknown mouse button id: " + button);
      }
   }

   static boolean cancelUsing() {
      return class_310.method_1551().field_1687 == null
         || class_310.method_1551().field_1724 == null
         || class_310.method_1551().field_1705.field_2035.field_1755 != null
         || !EditorUI.isEnabled();
   }

   static boolean defaultIncludeFluids() {
      return Axiom.configuration.blockAttributes.makeFluidHitboxesSolid;
   }

   static RayCaster.RaycastResult raycastBlock() {
      return raycastBlock(false, true, defaultIncludeFluids());
   }

   static RayCaster.RaycastResult raycastBlock(boolean includeSelection, boolean includeNonSolid, boolean includeFluids) {
      class_1937 level = class_310.method_1551().field_1687;
      if (level == null) {
         return null;
      }

      class_1297 entity = class_310.method_1551().field_1719;
      if (entity == null) {
         return null;
      }

      class_243 view = getLookDirection();
      if (view == null) {
         return null;
      }

      class_243 start = entity.method_5836(1.0F);
      includeFluids &= !entity.method_5777(class_3486.field_15517) && !entity.method_5777(class_3486.field_15518);
      return RayCaster.raycast(level, start, view, includeSelection, includeFluids, includeNonSolid);
   }

   static void renderRaycastOverlay(AxiomWorldRenderContext rc, RayCaster.RaycastResult result) {
      if (result != null) {
         renderRaycastOverlay(rc, result.blockPos());
      }
   }

   static void renderRaycastOverlay(AxiomWorldRenderContext rc, class_2338 pos) {
      if (pos != null) {
         class_638 level = class_310.method_1551().field_1687;
         if (level == null) {
            return;
         }

         class_2680 blockState = level.method_8320(pos);
         class_265 voxelShape = blockState.method_26172(level, pos, class_3726.method_16194());
         renderableVoxelOutline.render(rc, pos, voxelShape, -668862);
      }
   }

   default UserAction.ActionResult callAction(UserAction action, Object object) {
      return UserAction.ActionResult.NOT_HANDLED;
   }

   default void displayImguiOptions() {
   }

   void reset();

   default void toolDeselected() {
   }

   void render(AxiomWorldRenderContext var1);

   default class_241 renderAdjustment(float mouseX, float mouseY, class_241 mouseDelta) {
      return mouseDelta;
   }

   default boolean initiateAdjustment() {
      return false;
   }

   String name();

   default Tutorial getTutorial() {
      return null;
   }

   default String listenForEsc() {
      return null;
   }

   default String listenForEnter() {
      return null;
   }

   default void afterBlockBufferUndo() {
   }

   default void afterBlockBufferRedo() {
   }

   void writeSettings(class_2487 var1);

   void loadSettings(class_2487 var1);

   char iconChar();

   default boolean showToolSmoothing() {
      return false;
   }

   String keybindId();

   default int defaultKeybind() {
      return 0;
   }

   default HistoryBuffer<?> historyBuffer() {
      return null;
   }

   EnumSet<AxiomPermission> requiredPermissions();
}
