package com.moulberry.axiom.buildertools;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.FlightSpeedAdjustment;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.operations.FillOperation;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.world_modification.Dispatcher;
import com.moulberry.axiom.world_modification.HistoryEntry;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.List;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3965;

public class BuilderToolManager {
   private static final List<BuilderTool> tools = List.of(
      new MoveBuilderTool(),
      new CloneBuilderTool(),
      new StackBuilderTool(),
      new SmearBuilderTool(),
      new ExtrudeBuilderTool(),
      new EraseBuilderTool(),
      new MirrorBuilderTool()
   );
   private static boolean toolSlotActive = false;
   private static int toolSlotSelected = 0;
   public static boolean copyAir = false;
   public static boolean copyEntities = true;
   public static boolean keepExisting = false;
   private static final IntSet FILL_HISTORY_POSITIONS = new IntOpenHashSet();

   public static int scroll(int from, int to, int dir) {
      if (FlightSpeedAdjustment.isEnabled()) {
         FlightSpeedAdjustment.scroll(dir);
         return from;
      }

      if (!canUseBuilderTools()) {
         return -1;
      }

      if (!toolSlotActive && !Axiom.configuration.builderTools.showBuilderToolSlot) {
         return -1;
      }

      if (toolSlotActive) {
         if (tools.get(toolSlotSelected).scroll(dir)) {
            return from;
         }

         setToolSlotActive(false);
         return dir > 0 ? 8 : 0;
      } else if (from == 8 && to == 0) {
         setToolSlotActive(true);
         return from;
      } else if (from == 0 && to == 8) {
         setToolSlotActive(true);
         return from;
      } else {
         return -1;
      }
   }

   public static boolean canUseBuilderTools() {
      if (!AxiomClient.isAxiomActive()) {
         return false;
      }

      for (BuilderTool tool : tools) {
         if (AxiomClient.hasPermissions(tool.requiredPermissions())) {
            return true;
         }
      }

      return false;
   }

   public static void ensureSelectedToolIsUsable() {
      int start = toolSlotSelected;

      do {
         BuilderTool selected = tools.get(toolSlotSelected);
         if (AxiomClient.hasPermissions(selected.requiredPermissions())) {
            return;
         }

         toolSlotSelected++;
         if (toolSlotSelected >= tools.size()) {
            toolSlotSelected = 0;
         }
      } while (toolSlotSelected != start);

      toolSlotActive = false;
   }

   public static void setToolSlotActive(boolean active) {
      if (!active || canUseBuilderTools()) {
         if (toolSlotActive != active) {
            tools.get(toolSlotSelected).reset(true);
            toolSlotActive = active;
            BuilderTool.renderableBoxWithArrow.clear();
            FILL_HISTORY_POSITIONS.clear();
         }

         ensureSelectedToolIsUsable();
      }
   }

   public static boolean isToolSlotActive() {
      if (!canUseBuilderTools()) {
         toolSlotActive = false;
         return false;
      } else {
         return !EditorUI.isActive() && toolSlotActive;
      }
   }

   public static boolean selectedToolIs(Class<? extends BuilderTool> clazz) {
      return clazz.isAssignableFrom(tools.get(toolSlotSelected).getClass());
   }

   public static int getToolSlotSelected() {
      return toolSlotSelected;
   }

   public static int getToolCount() {
      return tools.size();
   }

   public static List<BuilderTool> getTools() {
      return tools;
   }

   public static String getToolName(int index) {
      return tools.get(index).getName();
   }

   public static BuilderTool getToolForIndex(int slot) {
      slot %= tools.size();
      return tools.get(slot);
   }

   public static void setToolSlotSelected(int slot) {
      slot %= tools.size();
      int oldSlot = toolSlotSelected;
      toolSlotSelected = slot;
      ensureSelectedToolIsUsable();
      if (oldSlot != toolSlotSelected) {
         FILL_HISTORY_POSITIONS.clear();
         BuilderToolSelectionState.Restore restore = tools.get(oldSlot).getSelectionRestore();
         tools.get(oldSlot).reset(true);
         tools.get(toolSlotSelected).reset(true);
         BuilderTool.renderableBoxWithArrow.clear();
         if (restore != null) {
            tools.get(toolSlotSelected).applySelectionRestore(restore);
         }
      }
   }

   public static boolean shouldRenderBlockOutline(class_2338 blockPos) {
      return tools.get(toolSlotSelected).shouldRenderBlockOutline(blockPos);
   }

   public static void renderScreen(class_332 guiGraphics, int screenWidth, int screenHeight, float partialTick) {
      tools.get(toolSlotSelected).renderScreen(guiGraphics, screenWidth, screenHeight, partialTick);
   }

   public static void renderWorld(AxiomWorldRenderContext rc) {
      tools.get(toolSlotSelected).renderWorld(rc);
   }

   public static List<String> getKeyHints() {
      return tools.get(toolSlotSelected).getKeyHints();
   }

   public static boolean setPos1(class_2338 position) {
      FILL_HISTORY_POSITIONS.clear();
      return tools.get(toolSlotSelected).setPos1(position);
   }

   public static boolean setPos2(class_2338 position) {
      FILL_HISTORY_POSITIONS.clear();
      return tools.get(toolSlotSelected).setPos2(position);
   }

   public static UserAction.ActionResult callAction(UserAction userAction, Object object) {
      if (!isToolSlotActive()) {
         return UserAction.ActionResult.NOT_HANDLED;
      }

      switch (userAction) {
         case UNDO:
            if (FILL_HISTORY_POSITIONS.contains(Dispatcher.getHistoryPosition(false))) {
               return UserAction.ActionResult.NOT_HANDLED;
            } else {
               if (tools.get(toolSlotSelected).canBeReset()) {
                  tools.get(toolSlotSelected).reset(false);
                  return UserAction.ActionResult.USED_STOP;
               }

               return UserAction.ActionResult.NOT_HANDLED;
            }
         case REDO:
            if (FILL_HISTORY_POSITIONS.contains(Dispatcher.getHistoryPosition(false) + 1)) {
               return UserAction.ActionResult.NOT_HANDLED;
            } else {
               if (tools.get(toolSlotSelected).canBeReset()) {
                  return UserAction.ActionResult.USED_STOP;
               }

               return UserAction.ActionResult.NOT_HANDLED;
            }
         case LEFT_MOUSE:
            tools.get(toolSlotSelected).leftClick(class_310.method_1551().field_1765);
            if (class_310.method_1551().field_1765 instanceof class_3965) {
               FILL_HISTORY_POSITIONS.clear();
            }

            return UserAction.ActionResult.USED_STOP;
         case RIGHT_MOUSE:
            tools.get(toolSlotSelected).rightClick(class_310.method_1551().field_1765);
            if (class_310.method_1551().field_1765 instanceof class_3965) {
               FILL_HISTORY_POSITIONS.clear();
            }

            return UserAction.ActionResult.USED_STOP;
         default:
            return UserAction.ActionResult.NOT_HANDLED;
      }
   }

   public static void middleClick(class_239 hitResult) {
      tools.get(toolSlotSelected).middleClick(hitResult);
      if (hitResult instanceof class_3965) {
         FILL_HISTORY_POSITIONS.clear();
      }
   }

   public static void handleInput(boolean nudgeForwards, boolean nudgeBackwards, boolean delete) {
      if (class_310.method_1551().field_1705.field_2035.field_1755 == null) {
         tools.get(toolSlotSelected).handleInput(nudgeForwards, nudgeBackwards, delete);
         if (nudgeForwards || nudgeBackwards || delete) {
            FILL_HISTORY_POSITIONS.clear();
         }
      }
   }

   public static boolean hasSelection() {
      return !isToolSlotActive() ? false : tools.get(toolSlotSelected).getSelectionRestore() != null;
   }

   public static void fillSelection(class_2680 blockState) {
      BuilderToolSelectionState.Restore selection = tools.get(toolSlotSelected).getSelectionRestore();
      if (selection != null) {
         Axiom.configuration.internal.usedBuilderToolFill = true;
         int oldPosition = Dispatcher.getHistoryPosition(false);
         if (selection.pos1() != null && selection.pos2() != null) {
            FillOperation.fillAABB(selection.pos1(), selection.pos2(), blockState, FillOperation.FILL_ALL, HistoryEntry.MODIFIER_CAN_BE_UNDONE_INGAME);
         } else if (selection.set() != null) {
            FillOperation.fillSet(selection.set(), selection.setCenter(), blockState, FillOperation.FILL_ALL, HistoryEntry.MODIFIER_CAN_BE_UNDONE_INGAME);
         }

         int newPosition = Dispatcher.getHistoryPosition(false);
         if (newPosition != oldPosition) {
            FILL_HISTORY_POSITIONS.add(newPosition);
         }
      }
   }
}
