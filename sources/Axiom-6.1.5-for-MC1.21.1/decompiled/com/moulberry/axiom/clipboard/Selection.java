package com.moulberry.axiom.clipboard;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.packets.SupportedProtocol;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.restrictions.ClientRestrictions;
import com.moulberry.axiom.utils.EntityDataUtils;
import com.moulberry.axiom.world_modification.Dispatcher;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_310;
import net.minecraft.class_638;

public class Selection {
   private static SelectionBuffer buffer = SelectionBuffer.EMPTY;
   private static boolean renderSelection = true;
   public static boolean copyWithAir = false;
   public static boolean copyWithEntities = false;
   public static boolean makeNextCopyIncludeAir = false;

   public static void render(AxiomWorldRenderContext rc, boolean outlineOnly) {
      if (renderSelection) {
         buffer.render(rc, outlineOnly);
      }
   }

   public static SelectionBuffer getSelectionBuffer() {
      return buffer;
   }

   public static boolean shouldRenderSelection() {
      return renderSelection;
   }

   public static void setShouldRenderSelection(boolean renderSelection) {
      Selection.renderSelection = renderSelection;
   }

   public static int selectedBlockCount() {
      return buffer.size();
   }

   public static boolean contains(int x, int y, int z) {
      return !EditorUI.isActive() ? true : buffer.contains(x, y, z);
   }

   public static void setBuffer(SelectionBuffer selectionBuffer) {
      selectionBuffer = selectionBuffer.optimize();
      selectionBuffer = ClientRestrictions.constrainSelection(selectionBuffer);
      if (buffer != selectionBuffer) {
         buffer.close();
         buffer = selectionBuffer;
      }
   }

   public static void setBufferWithHistory(SelectionBuffer selectionBuffer) {
      if (selectionBuffer.isEmpty()) {
         clearSelection();
      } else {
         class_2338 oldCenter = buffer.center();
         int oldCount = buffer.size();
         SelectionHistoryElement oldElement = buffer.createHistoryElement();
         setBuffer(selectionBuffer);
         buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
      }
   }

   public static void set(ChunkedBooleanRegion booleanRegion) {
      setBufferWithHistory(new SelectionBuffer.Set(booleanRegion));
   }

   public static void modify(UnaryOperator<ChunkedBooleanRegion> consumer) {
      setBuffer(buffer.modify(consumer, true));
   }

   public static void modifyWithHistory(UnaryOperator<ChunkedBooleanRegion> consumer, boolean history) {
      setBuffer(buffer.modify(consumer, history));
   }

   public static void move(int x, int y, int z, boolean history) {
      setBuffer(buffer.move(x, y, z, history));
   }

   public static void addAABB(class_2338 min, class_2338 max) {
      setBuffer(buffer.addAABB(min, max, true));
   }

   public static void subtractAABB(class_2338 min, class_2338 max) {
      setBuffer(buffer.subtractAABB(min, max, true));
   }

   public static void intersectAABB(class_2338 min, class_2338 max) {
      setBuffer(buffer.intersectAABB(min, max, true));
   }

   public static void addAABBWithHistory(class_2338 min, class_2338 max, boolean history) {
      setBuffer(buffer.addAABB(min, max, history));
   }

   public static void addSet(PositionSet positionSet) {
      if (!positionSet.isEmpty()) {
         setBuffer(buffer.addSet(positionSet, true));
      }
   }

   public static void subtractSet(PositionSet positionSet) {
      if (!positionSet.isEmpty()) {
         setBuffer(buffer.subtractSet(positionSet, true));
      }
   }

   public static void intersectSet(PositionSet positionSet) {
      setBuffer(buffer.intersectSet(positionSet, true));
   }

   public static void clearSelection() {
      Dispatcher.clearActiveSelectionHistory();
      setBuffer(SelectionBuffer.EMPTY);
   }

   public static void clearSelectionNoHistory() {
      setBuffer(SelectionBuffer.EMPTY);
   }

   public static UserAction.ActionResult callAction(UserAction action, Object object) {
      if (!EditorUI.isActive()) {
         return UserAction.ActionResult.NOT_HANDLED;
      }

      switch (action) {
         case COPY:
            callCopy(makeNextCopyIncludeAir || copyWithAir, copyWithEntities);
            makeNextCopyIncludeAir = false;
            return UserAction.ActionResult.USED_STOP;
         case DELETE:
            callDelete();
            return UserAction.ActionResult.USED_STOP;
         case CUT:
            callCut(copyWithAir, copyWithEntities);
            return UserAction.ActionResult.USED_STOP;
         case DUPLICATE:
            callDuplicate(copyWithAir, copyWithEntities);
            return UserAction.ActionResult.USED_STOP;
         case ENTER:
            clearSelection();
            return UserAction.ActionResult.USED_STOP;
         default:
            return UserAction.ActionResult.NOT_HANDLED;
      }
   }

   private static void callDelete() {
      buffer.callDelete();
      clearSelection();
   }

   private static void performCopyLikeAction(boolean copyAir, boolean copyEntities, boolean cut, boolean putInClipboard, boolean startPlacement) {
      copyEntities &= ClientEvents.serverSupportsProtocol(SupportedProtocol.REQUEST_ENTITY);
      class_2338 center = buffer.center();
      if (center != null) {
         if (Placement.INSTANCE.isPlacing()) {
            Placement.INSTANCE.stopPlacement();
         }

         float preferredYaw = 135.0F;
         class_1297 cameraEntity = class_310.method_1551().field_1719;
         if (cameraEntity != null) {
            double dx = cameraEntity.method_23317() - center.method_10263();
            double dz = cameraEntity.method_23321() - center.method_10260();
            preferredYaw = (float)(-Math.toDegrees(Math.atan2(dx, dz)));
         }

         float preferredYawFinal = preferredYaw;
         List<UUID> requestedEntities = new ArrayList<>();
         if (copyEntities) {
            class_638 level = class_310.method_1551().field_1687;
            if (level != null) {
               for (class_1297 entity : level.method_18112()) {
                  if (entity != null
                     && !entity.method_31481()
                     && entity.method_5864().method_5893()
                     && buffer.contains(entity.method_31477(), entity.method_31478(), entity.method_31479())) {
                     requestedEntities.add(entity.method_5667());
                  }
               }
            }
         }

         buffer.callCopy(cut, copyAir).thenAccept(copyResult -> {
            if (copyResult != null && !copyResult.chunkedBlockRegion().isEmpty()) {
               if (requestedEntities.isEmpty()) {
                  finalizeCopyLikeAction(copyResult, List.of(), copyAir, putInClipboard, startPlacement, preferredYawFinal, center);
               } else {
                  Dispatcher.requestEntityData(requestedEntities, entityData -> {
                     List<class_2487> entities = new ArrayList<>(entityData.values());

                     for (class_2487 entityx : entities) {
                        EntityDataUtils.offsetEntityRecursive(entityx, class_243.method_24954(copyResult.realOffset()));
                     }

                     finalizeCopyLikeAction(copyResult, entities, copyAir, putInClipboard, startPlacement, preferredYawFinal, center);
                  });
               }
            }
         });
      }

      clearSelection();
   }

   private static void finalizeCopyLikeAction(
      SelectionBuffer.CopyResult copyResult,
      List<class_2487> entities,
      boolean includesAir,
      boolean putInClipboard,
      boolean startPlacement,
      float preferredYaw,
      class_2338 center
   ) {
      if (putInClipboard) {
         Clipboard.INSTANCE.setClipboard(copyResult.chunkedBlockRegion(), copyResult.blockEntities(), entities, "", preferredYaw, includesAir);
      }

      if (startPlacement) {
         ChunkedBlockRegion blockBuffer = copyResult.chunkedBlockRegion();
         class_2338 newCenter = center.method_10069(
            (blockBuffer.max().method_10263() + blockBuffer.min().method_10263()) / 2,
            (blockBuffer.max().method_10264() + blockBuffer.min().method_10264()) / 2,
            (blockBuffer.max().method_10260() + blockBuffer.min().method_10260()) / 2
         );
         String formattedCount = NumberFormat.getInstance().format(blockBuffer.count());
         String description = AxiomI18n.get("axiom.history_description.placed", formattedCount);
         Placement.INSTANCE.startPlacement(newCenter, blockBuffer, copyResult.blockEntities(), entities, includesAir, description);
      }
   }

   private static void callCut(boolean copyAir, boolean copyEntities) {
      performCopyLikeAction(copyAir, copyEntities, true, Axiom.configuration.internal.cutAlsoCopiesToClipboard, true);
   }

   public static void callCopy(boolean copyAir, boolean copyEntities) {
      performCopyLikeAction(copyAir, copyEntities, false, true, false);
   }

   private static void callDuplicate(boolean copyAir, boolean copyEntities) {
      performCopyLikeAction(copyAir, copyEntities, false, false, true);
   }
}
