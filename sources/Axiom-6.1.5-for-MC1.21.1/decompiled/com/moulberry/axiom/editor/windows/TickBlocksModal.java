package com.moulberry.axiom.editor.windows;

import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.packets.AxiomServerboundTickBlocks;
import com.moulberry.axiom.packets.SupportedProtocol;
import imgui.moulberry92.ImGui;
import net.minecraft.class_310;
import net.minecraft.class_638;

public class TickBlocksModal {
   private static boolean open = false;

   public static void render() {
      if (open) {
         open = false;
         ImGui.openPopup("###TickBlocksModal");
      }

      String title = AxiomI18n.get("axiom.editorui.mainmenu.operations.trigger_updates_and_tick");
      if (ImGuiHelper.beginPopupModalCloseable(title + "###TickBlocksModal", 64)) {
         ImGui.pushTextWrapPos(ImGui.getFontSize() * 35.0F);
         ImGui.textColored(-12566273, "THIS OPERATION CANNOT BE UNDONE!");
         ImGui.textWrapped("This operation cannot be undone because it causes side-effects: water flowing, sand blocks converting into falling sand, etc.");
         ImGui.textWrapped("Applying this operation to an extremely large area is likely to crash the server.");
         ImGui.textWrapped("If possible, please take a backup of the world or region before applying this operation.");
         ImGui.textColored(-12566273, "You have been warned!");
         ImGui.popTextWrapPos();
         class_638 level = class_310.method_1551().field_1687;
         boolean supported = ClientEvents.serverSupportsProtocol(SupportedProtocol.TICK_BLOCKS);
         boolean disabled = Selection.getSelectionBuffer().isEmpty() || level == null || !supported;
         if (disabled) {
            ImGui.beginDisabled();
         }

         if (ImGui.button(title)) {
            SelectionBuffer buffer = Selection.getSelectionBuffer();
            if (buffer instanceof SelectionBuffer.AABB aabb) {
               new AxiomServerboundTickBlocks(level.method_27983(), aabb.min(), aabb.max()).send();
            } else if (buffer instanceof SelectionBuffer.Set set) {
               new AxiomServerboundTickBlocks(level.method_27983(), set.selectionRegion.unsafeGetPositionSet()).send();
            }

            ImGui.closeCurrentPopup();
            Selection.clearSelection();
         }

         if (disabled) {
            ImGui.endDisabled();
            if (!supported) {
               ImGuiHelper.tooltip("Server doesn't support axiom:tick_blocks", 1024);
            } else {
               ImGuiHelper.tooltip("No active selection", 1024);
            }
         }

         ImGui.sameLine();
         if (ImGui.button("Cancel")) {
            ImGui.closeCurrentPopup();
         }

         ImGuiHelper.endPopupModalCloseable();
      }
   }

   public static void open() {
      open = true;
   }
}
