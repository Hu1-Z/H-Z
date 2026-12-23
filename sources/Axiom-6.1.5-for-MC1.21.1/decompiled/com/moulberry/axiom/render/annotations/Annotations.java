package com.moulberry.axiom.render.annotations;

import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.annotations.AnnotationHistoryElement;
import com.moulberry.axiom.annotations.AnnotationUpdateAction;
import com.moulberry.axiom.annotations.data.AnnotationData;
import com.moulberry.axiom.core_rendering.AxiomBlending;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.windows.TextAnnotationListWindow;
import com.moulberry.axiom.packets.AxiomServerboundAnnotationUpdate;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.tools.annotation.AnnotationTool;
import com.moulberry.axiom.utils.FramebufferUtils;
import com.moulberry.axiom.utils.RenderHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.class_1041;
import net.minecraft.class_241;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_4076;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL31C;

public class Annotations {
   private static final Map<UUID, Annotation> annotationsByUUID = new LinkedHashMap<>();
   private static final Map<UUID, Annotation> visibleAnnotationsByUUID = new LinkedHashMap<>();
   private static class_4076 lastSectionPos = null;
   private static Vector4f pendingErase = null;
   private static final List<AnnotationHistoryElement> history = new ArrayList<>();
   private static int historyPosition = 0;
   public static boolean hasVisibleOutlineAnnotation = false;
   private static class_276 renderTarget = null;

   public static Collection<Entry<UUID, Annotation>> allAnnotations() {
      return annotationsByUUID.entrySet();
   }

   public static Set<Entry<UUID, Annotation>> visibleAnnotations() {
      return visibleAnnotationsByUUID.entrySet();
   }

   public static int totalCount() {
      return annotationsByUUID.size();
   }

   public static void push(AnnotationHistoryElement annotationHistoryElement) {
      while (history.size() > historyPosition) {
         history.remove(history.size() - 1);
      }

      new AxiomServerboundAnnotationUpdate(annotationHistoryElement.redo()).send();
      if (!history.isEmpty() && annotationHistoryElement.singleUndo() instanceof AnnotationUpdateAction.MoveAnnotation undoMove) {
         AnnotationHistoryElement last = history.get(history.size() - 1);
         if (last.singleRedo() instanceof AnnotationUpdateAction.MoveAnnotation redoMove
            && undoMove.uuid().equals(redoMove.uuid())
            && undoMove.to().equals(redoMove.to())) {
            history.remove(history.size() - 1);
            history.add(new AnnotationHistoryElement(last.undo(), annotationHistoryElement.redo()));
            historyPosition = history.size();
            return;
         }
      }

      history.add(annotationHistoryElement);
      historyPosition = history.size();
   }

   public static UUID pushCreateAnnotation(AnnotationData annotation) {
      UUID uuid = UUID.randomUUID();
      push(
         new AnnotationHistoryElement(
            List.of(new AnnotationUpdateAction.DeleteAnnotation(uuid)), List.of(new AnnotationUpdateAction.CreateAnnotation(uuid, annotation))
         )
      );
      return uuid;
   }

   public static void pushUpdateAnnotation(UUID uuid, AnnotationData oldData, AnnotationData newData) {
      push(
         new AnnotationHistoryElement(
            List.of(new AnnotationUpdateAction.CreateAnnotation(uuid, oldData)), List.of(new AnnotationUpdateAction.CreateAnnotation(uuid, newData))
         )
      );
   }

   public static void undo() {
      if (historyPosition != 0) {
         historyPosition--;
         AnnotationHistoryElement element = history.get(historyPosition);
         new AxiomServerboundAnnotationUpdate(element.undo()).send();
      }
   }

   public static void redo() {
      if (historyPosition != history.size()) {
         AnnotationHistoryElement element = history.get(historyPosition);
         new AxiomServerboundAnnotationUpdate(element.redo()).send();
         historyPosition++;
      }
   }

   public static void add(UUID uuid, AnnotationData annotationData) {
      Annotation annotation = Annotation.fromData(annotationData);
      if (annotation != null) {
         if (ToolManager.isToolActive()
            && ToolManager.getCurrentTool() instanceof AnnotationTool annotationTool
            && uuid.equals(annotationTool.justPlacedAnnotation)) {
            annotationTool.selectedGizmo = annotation.getGizmo();
            annotationTool.selectedAnnotation = uuid;
            annotationTool.lastSelectedAnnotation = null;
            annotationTool.justPlacedAnnotation = null;
         }

         Annotation oldAnnotation = annotationsByUUID.put(uuid, annotation);
         if (oldAnnotation != null) {
            oldAnnotation.close();
         }

         if (annotation instanceof TextAnnotation) {
            TextAnnotationListWindow.invalidateTextAnnotations();
         }

         lastSectionPos = null;
      }
   }

   @Nullable
   public static AnnotationData getData(UUID uuid) {
      Annotation annotation = annotationsByUUID.get(uuid);
      return annotation != null ? annotation.getData() : null;
   }

   public static void remove(UUID uuid) {
      Annotation removed = annotationsByUUID.remove(uuid);
      if (removed != null) {
         removed.close();
         if (removed instanceof TextAnnotation) {
            TextAnnotationListWindow.invalidateTextAnnotations();
         }
      }

      removed = visibleAnnotationsByUUID.remove(uuid);
      if (removed != null) {
         removed.close();
      }
   }

   public static void move(UUID uuid, Vector3f location) {
      Annotation annotation = annotationsByUUID.get(uuid);
      if (annotation != null) {
         annotation.getData().setPosition(location);
      }
   }

   public static void rotate(UUID uuid, Quaternionf rotation) {
      Annotation annotation = annotationsByUUID.get(uuid);
      if (annotation != null) {
         annotation.getData().setRotation(rotation);
      }
   }

   public static void clear() {
      for (Annotation value : annotationsByUUID.values()) {
         value.close();
      }

      for (Annotation value : visibleAnnotationsByUUID.values()) {
         value.close();
      }

      annotationsByUUID.clear();
      visibleAnnotationsByUUID.clear();
      history.clear();
      historyPosition = 0;
   }

   public static void erase(class_241 pos1, class_241 pos2) {
      pendingErase = new Vector4f(pos1.field_1343, pos1.field_1342, pos2.field_1343, pos2.field_1342);
   }

   public static boolean showAnnotations() {
      return Axiom.configuration.visuals.showAnnotations || ToolManager.isToolActive() && ToolManager.getCurrentTool() instanceof AnnotationTool;
   }

   public static void renderPre(AxiomWorldRenderContext rc) {
      if (showAnnotations() && !annotationsByUUID.isEmpty()) {
         RenderSystem.assertOnRenderThread();
         class_4076 sectionPos = class_4076.method_18682(rc.blockPosition());
         if (!Objects.equals(lastSectionPos, sectionPos)) {
            lastSectionPos = sectionPos;
            calculateVisibleAnnotations();
         }

         if (visibleAnnotationsByUUID.isEmpty()) {
            pendingErase = null;
         } else {
            RenderHelper.legacyEndRenderBufferBatch();

            for (Entry<UUID, Annotation> entry : visibleAnnotationsByUUID.entrySet()) {
               if (!entry.getValue().renderPost()) {
                  entry.getValue().render(rc, entry.getKey(), RenderHelper.getMainRenderTarget());
               }
            }

            RenderHelper.legacyEndRenderBufferBatch();
            if (pendingErase != null) {
               eraseVisibleAnnotations(rc);
               pendingErase = null;
            }
         }
      } else {
         pendingErase = null;
      }
   }

   public static void renderPost(AxiomWorldRenderContext rc) {
      if (showAnnotations() && !visibleAnnotationsByUUID.isEmpty()) {
         RenderSystem.assertOnRenderThread();
         RenderHelper.legacyEndRenderBufferBatch();
         boolean renderedAnything = false;
         int mainWidth = RenderHelper.getMainRenderTarget().field_1482;
         int mainHeight = RenderHelper.getMainRenderTarget().field_1481;

         for (Entry<UUID, Annotation> entry : visibleAnnotationsByUUID.entrySet()) {
            if (entry.getValue().renderPost()) {
               if (!renderedAnything) {
                  renderedAnything = true;
                  renderTarget = FramebufferUtils.resizeOrCreateFramebuffer(renderTarget, mainWidth, mainHeight);
                  FramebufferUtils.clear(renderTarget, 0);
                  FramebufferUtils.copyDepth(RenderHelper.getMainRenderTarget(), renderTarget);
               }

               entry.getValue().render(rc, entry.getKey(), renderTarget);
            }
         }

         RenderHelper.legacyEndRenderBufferBatch();
         if (renderedAnything) {
            RenderHelper.getMainRenderTarget().method_1235(true);
            FramebufferUtils.blitToMainBlend(renderTarget, AxiomBlending.ONE_ONE_MINUS_SRC_ALPHA);
         }
      }
   }

   private static void calculateVisibleAnnotations() {
      for (Annotation value : visibleAnnotationsByUUID.values()) {
         value.sectionChanged();
      }

      visibleAnnotationsByUUID.clear();
      hasVisibleOutlineAnnotation = false;
      int renderDistance = class_310.method_1551().field_1690.method_38521();

      for (Entry<UUID, Annotation> entry : annotationsByUUID.entrySet()) {
         class_4076 minSectionPos = entry.getValue().getMinSectionY();
         class_4076 maxSectionPos = entry.getValue().getMaxSection();
         int deltaSectionX = Math.abs(
            Math.max(minSectionPos.method_18674(), Math.min(maxSectionPos.method_18674(), lastSectionPos.method_18674())) - lastSectionPos.method_18674()
         );
         int deltaSectionY = Math.abs(
            Math.max(minSectionPos.method_18683(), Math.min(maxSectionPos.method_18683(), lastSectionPos.method_18683())) - lastSectionPos.method_18683()
         );
         int deltaSectionZ = Math.abs(
            Math.max(minSectionPos.method_18687(), Math.min(maxSectionPos.method_18687(), lastSectionPos.method_18687())) - lastSectionPos.method_18687()
         );
         if (deltaSectionX * deltaSectionX + deltaSectionZ * deltaSectionZ <= renderDistance * renderDistance && deltaSectionY <= renderDistance) {
            visibleAnnotationsByUUID.put(entry.getKey(), entry.getValue());
            if (entry.getValue() instanceof OutlineAnnotation) {
               hasVisibleOutlineAnnotation = true;
            }
         }
      }
   }

   private static void eraseVisibleAnnotations(AxiomWorldRenderContext rc) {
      class_1041 window = class_310.method_1551().method_22683();
      float minX = (Math.min(pendingErase.x, pendingErase.z) - EditorUI.frameX) / EditorUI.frameWidth;
      float maxX = (Math.max(pendingErase.x, pendingErase.z) - EditorUI.frameX) / EditorUI.frameWidth;
      float minY = (Math.min(pendingErase.y, pendingErase.w) - EditorUI.frameY) / EditorUI.frameHeight;
      float maxY = (Math.max(pendingErase.y, pendingErase.w) - EditorUI.frameY) / EditorUI.frameHeight;
      minX = Math.max(0.0F, Math.min(1.0F, minX));
      maxX = Math.max(0.0F, Math.min(1.0F, maxX));
      minY = Math.max(0.0F, Math.min(1.0F, minY));
      maxY = Math.max(0.0F, Math.min(1.0F, maxY));
      int left = (int)(window.method_4489() * minX);
      int bottom = (int)(window.method_4506() - window.method_4506() * maxY);
      int width = (int)(window.method_4489() * (maxX - minX));
      int height = (int)(window.method_4506() * (maxY - minY));
      if (width >= 1 && height >= 1) {
         RenderHelper.legacyEndRenderBufferBatch();
         AxiomRenderer.enableScissor(left, bottom, width, height);
         List<AnnotationUpdateAction> undo = new ArrayList<>();
         List<AnnotationUpdateAction> redo = new ArrayList<>();
         int query = GL31C.glGenQueries();

         for (Entry<UUID, Annotation> entry : visibleAnnotationsByUUID.entrySet()) {
            Annotation annotation = entry.getValue();
            GL31C.glBeginQuery(35092, query);
            annotation.render(rc, entry.getKey(), RenderHelper.getMainRenderTarget());
            RenderHelper.legacyEndRenderBufferBatch();
            GL31C.glEndQuery(35092);
            if (GL31C.glGetQueryObjecti(query, 34918) > 0) {
               undo.add(new AnnotationUpdateAction.CreateAnnotation(entry.getKey(), annotation.getData()));
               redo.add(new AnnotationUpdateAction.DeleteAnnotation(entry.getKey()));
            }
         }

         GL31C.glDeleteQueries(query);
         if (!undo.isEmpty() && !redo.isEmpty()) {
            push(new AnnotationHistoryElement(undo, redo));
         }

         AxiomRenderer.disableScissor();
      }
   }
}
