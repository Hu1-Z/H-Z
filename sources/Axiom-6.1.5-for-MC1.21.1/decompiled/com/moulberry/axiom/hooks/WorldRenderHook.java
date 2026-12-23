package com.moulberry.axiom.hooks;

import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.capabilities.AngelPlacement;
import com.moulberry.axiom.capabilities.ArcballCamera;
import com.moulberry.axiom.capabilities.BuildSymmetry;
import com.moulberry.axiom.clipboard.ModifySelection;
import com.moulberry.axiom.clipboard.Placement;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.editor.CompletedDepthAction;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.PendingDepthAction;
import com.moulberry.axiom.editor.windows.operations.AutoshadeWindow;
import com.moulberry.axiom.editor.windows.operations.PaletteReplaceWindow;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.BiomeOverlayRenderer;
import com.moulberry.axiom.render.BlockTessellator;
import com.moulberry.axiom.render.CollisionMeshOverlayRenderer;
import com.moulberry.axiom.render.EffectRenderer;
import com.moulberry.axiom.render.ShaderManager;
import com.moulberry.axiom.render.annotations.Annotations;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.tools.fluidball.FluidBall;
import com.moulberry.axiom.tools.lasso_select.LassoSelect;
import com.moulberry.axiom.tools.lasso_select.PendingLassoSelect;
import com.moulberry.axiom.tools.ruler.RulerTool;
import com.moulberry.axiom.utils.FramebufferUtils;
import com.moulberry.axiom.utils.RenderHelper;
import com.moulberry.axiom.world_modification.Dispatcher;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2350;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_846.class_849;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector4f;

public class WorldRenderHook {
   private static CompletableFuture<float[]> waitingFullDepthFuture = null;
   private static int fullDepthWidth = -1;
   private static int fullDepthHeight = -1;
   private static CompletableFuture<float[]> waitingSingleDepthFuture = null;
   private static class_241 singleDepthFraction = null;
   private static final class_241 CENTER_FRACTION = new class_241(0.5F, 0.5F);
   public static final class_849 VERY_VISIBLE_CHUNK = new class_849() {
      public boolean method_3650(class_2350 direction, class_2350 direction2) {
         return true;
      }
   };

   private static boolean renderHookOnPost() {
      return class_310.method_29611() ? true : ToolManager.isToolActive() && ToolManager.getCurrentTool() instanceof FluidBall;
   }

   public static void renderPre(AxiomWorldRenderContext rc) {
      RenderHelper.updateBaseLineWidth(class_310.method_1551().method_22683());
      AxiomRenderer.setLineWidthLegacy(RenderHelper.baseLineWidth);
      EffectRenderer.time = rc.nanos();
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      BlockTessellator.SHARED.reset();
      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         class_243 vec3 = rc.position();
         double camX = vec3.method_10216();
         double camY = vec3.method_10214();
         double camZ = vec3.method_10215();

         for (class_1268 hand : class_1268.values()) {
            class_1799 heldItem = class_310.method_1551().field_1724.method_5998(hand);
            if (heldItem.method_7909() instanceof class_1747) {
               AngelPlacement.render(rc.poseStack(), camX, camY, camZ, rc.partialTick(), hand, heldItem);
               RenderHelper.legacyEndRenderBufferBatch();
               break;
            }
         }
      }

      if (!renderHookOnPost()) {
         renderHook(rc);
      }

      RenderHelper.legacyEndRenderBufferBatch();
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void renderPost(AxiomWorldRenderContext rc) {
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      if (renderHookOnPost()) {
         renderHook(rc);
      }

      RenderHelper.legacyEndRenderBufferBatch();
      BiomeOverlayRenderer.INSTANCE.render(rc);
      CollisionMeshOverlayRenderer.INSTANCE.render(rc);
      Annotations.renderPost(rc);
      ShaderManager.blitSelectionOutlineTarget();
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private static void renderHook(AxiomWorldRenderContext rc) {
      long oldImGuiContext = EditorUI.pushImGuiContext();

      try {
         RenderHelper.legacyEndRenderBufferBatch();
         MaskContext.frame++;
         Annotations.renderPre(rc);
         if (Annotations.showAnnotations() && Annotations.hasVisibleOutlineAnnotation) {
            ShaderManager.preCopySelectionOutlineTarget();
         }

         EditorUI.lastProjectionMatrix = new Matrix4f(rc.projection());
         EditorUI.lastViewQuaternion = new Quaternionf(rc.rotation());
         if (Placement.INSTANCE.isPlacing()) {
            Placement.INSTANCE.render(rc);
         }

         PaletteReplaceWindow.renderWorld(rc);
         if (EditorUI.isActive()) {
            AutoshadeWindow.renderWorld(rc);
            if (ModifySelection.isModifyingSelection()) {
               ModifySelection.render(rc);
            } else if (ToolManager.isToolActive()) {
               Tool currentTool = ToolManager.getCurrentTool();
               currentTool.render(rc);
            } else {
               Selection.render(rc, false);
            }
         } else {
            if (BuilderToolManager.isToolSlotActive()) {
               BuilderToolManager.renderWorld(rc);
            }

            BuildSymmetry.renderWorld(rc);
            DisplayEntityManipulator.render(rc);
         }

         MarkerEntityManipulator.render(rc);
         handleDepthFeatures(rc.projection(), rc.partialTick());
         if (Axiom.configuration.visuals.showRuler || ToolManager.isToolActive() && ToolManager.getCurrentTool() instanceof RulerTool) {
            RulerTool.renderPoints(rc);
         }

         Dispatcher.renderTracers(rc);
      } finally {
         EditorUI.popImGuiContext(oldImGuiContext);
      }
   }

   private static void handleDepthFeatures(Matrix4fc projection, float tickDelta) {
      RenderSystem.assertOnRenderThread();
      submitDepthDownloads();
      handleFinishedDepth(projection, tickDelta);
      if (waitingFullDepthFuture != null && waitingFullDepthFuture.isDone()) {
         waitingFullDepthFuture = null;
         fullDepthWidth = -1;
         fullDepthHeight = -1;
      }

      if (waitingSingleDepthFuture != null && waitingSingleDepthFuture.isDone()) {
         waitingSingleDepthFuture = null;
         singleDepthFraction = null;
      }

      submitDepthDownloads();
   }

   private static void submitDepthDownloads() {
      class_276 renderTarget = RenderHelper.getMainRenderTarget();
      if (!LassoSelect.pendingDepthBuffer.isEmpty() && waitingFullDepthFuture == null) {
         waitingFullDepthFuture = FramebufferUtils.readDepth(renderTarget, 0, 0, renderTarget.field_1482, renderTarget.field_1481);
         fullDepthWidth = renderTarget.field_1482;
         fullDepthHeight = renderTarget.field_1481;
      }

      if (!EditorUI.pendingDepthActions.isEmpty() && waitingSingleDepthFuture == null) {
         class_241 fraction = EditorUI.getMouseViewportFraction();
         fraction = new class_241(Math.max(0.0F, Math.min(1.0F, fraction.field_1343)), Math.max(0.0F, Math.min(1.0F, fraction.field_1342)));
         submitSingleDepthDownload(renderTarget, fraction);
      }

      if (ClientEvents.waitingForOrbitCameraDepth && waitingSingleDepthFuture == null) {
         submitSingleDepthDownload(renderTarget, CENTER_FRACTION);
      }
   }

   private static void submitSingleDepthDownload(class_276 renderTarget, class_241 fraction) {
      float fractionX = fraction.field_1343;
      float fractionY = 1.0F - fraction.field_1342;
      int x = Math.round((renderTarget.field_1482 - 1) * fractionX);
      int y = Math.round((renderTarget.field_1481 - 1) * fractionY);
      waitingSingleDepthFuture = FramebufferUtils.readDepth(renderTarget, x, y, 1, 1);
      singleDepthFraction = fraction;
   }

   private static void handleFinishedDepth(Matrix4fc projection, float tickDelta) {
      if (!LassoSelect.pendingDepthBuffer.isEmpty() && waitingFullDepthFuture != null && waitingFullDepthFuture.isDone()) {
         float[] pixels = waitingFullDepthFuture.join();

         for (PendingLassoSelect pending : LassoSelect.pendingDepthBuffer) {
            if (pending.width() == fullDepthWidth && pending.height() == fullDepthHeight) {
               pending.handle(pixels, new Matrix4f(projection));
            }
         }

         LassoSelect.pendingDepthBuffer.clear();
      }

      if (waitingSingleDepthFuture != null && waitingSingleDepthFuture.isDone()) {
         float pixelDepth = waitingSingleDepthFuture.join()[0];
         float distance = calculateDistanceFromDepth(projection, singleDepthFraction, pixelDepth);

         for (PendingDepthAction action : EditorUI.pendingDepthActions) {
            EditorUI.completedDepthActions.add(new CompletedDepthAction(action, distance));
         }

         EditorUI.pendingDepthActions.clear();
         if (ClientEvents.waitingForOrbitCameraDepth && CENTER_FRACTION.method_1016(singleDepthFraction)) {
            ClientEvents.waitingForOrbitCameraDepth = false;
            class_1297 cameraEntity = class_310.method_1551().field_1719;
            if (cameraEntity != null) {
               class_243 eyePosition = cameraEntity.method_5836(tickDelta);
               class_243 look = cameraEntity.method_5720();
               class_243 point = eyePosition.method_1019(look.method_1021(distance));
               int minBuildHeight = cameraEntity.method_37908().method_31607();
               if (point.field_1351 < minBuildHeight) {
                  double yDelta = minBuildHeight - point.field_1351;
                  if (Math.abs(look.field_1351) > 1.0E-4) {
                     double scale = yDelta / look.field_1351;
                     point = point.method_1019(look.method_1021(scale));
                  }
               }

               class_243 raycastStart = point.method_1019(look.method_1021(-1.0));
               class_243 raycastEnd = point.method_1019(look.method_1021(1.0));
               class_3965 result = cameraEntity.method_37908()
                  .method_17742(new class_3959(raycastStart, raycastEnd, class_3960.field_17559, class_242.field_1348, cameraEntity));
               if (!result.method_17781() && result.method_17783() == class_240.field_1332) {
                  point = result.method_17784();
               }

               ArcballCamera.lock(point, (float)point.method_1022(eyePosition));
            }
         }
      }
   }

   private static float calculateDistanceFromDepth(Matrix4fc projection, class_241 fraction, float z) {
      Matrix4f matrix = new Matrix4f(projection);
      matrix.invert();
      if (!RenderHelper.isZZeroToOne()) {
         z = z * 2.0F - 1.0F;
      }

      Vector4f forwards = new Vector4f(fraction.field_1343 * 2.0F - 1.0F, fraction.field_1342 * 2.0F - 1.0F, z, 1.0F);
      forwards.mul(matrix);
      float a = forwards.x / forwards.w;
      float b = forwards.y / forwards.w;
      float c = forwards.z / forwards.w;
      float distance = (float)Math.sqrt(a * a + b * b + c * c);
      float far = RenderHelper.getFarFromProjectionMatrix(projection);
      if (distance > far / 2.0F) {
         distance = Math.min(distance, class_310.method_1551().field_1690.method_38521() * 16);
      }

      class_1297 cameraEntity = class_310.method_1551().field_1719;
      if (cameraEntity != null) {
         RayCaster.RaycastResult result = Tool.raycastBlock();
         if (result != null) {
            double raycastDistance = result.getLocation().method_1022(cameraEntity.method_33571());
            distance = Math.min((float)raycastDistance, distance);
         }
      }

      return distance;
   }
}
