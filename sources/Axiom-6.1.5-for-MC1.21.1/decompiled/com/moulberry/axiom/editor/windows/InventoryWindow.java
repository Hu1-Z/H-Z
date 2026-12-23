package com.moulberry.axiom.editor.windows;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.custom_blocks.CustomBlockImplementation;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.editor.BlockList;
import com.moulberry.axiom.editor.ButtonSpacingSpec;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.palette.ActiveBlockHistory;
import com.moulberry.axiom.editor.widgets.SelectBlockWidget;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.utils.ItemStackDataHelper;
import imgui.moulberry92.ImGui;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_746;

public class InventoryWindow {
   private static final SelectBlockWidget selectBlockWidget = new SelectBlockWidget(false);

   public static void render(ActiveBlockHistory activeBlockHistory, BlockList blockList) {
      if (EditorWindowType.INVENTORY.isOpen()) {
         int buttonSize = (int)(28.0F * EditorUI.getUiScale());
         class_746 player = class_310.method_1551().field_1724;
         if (player != null) {
            if (!Axiom.configuration.internal.dockedInventoryWithPalette && EditorWindowType.PALETTE.isOpen()) {
               Axiom.configuration.internal.dockedInventoryWithPalette = true;
               if (PaletteWindow.lastDockId != Integer.MIN_VALUE) {
                  ImGui.setNextWindowDockID(PaletteWindow.lastDockId);
               }
            }

            if (EditorWindowType.INVENTORY.begin("###Inventory", true)) {
               ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.editorui.window.inventory.hotbar"));
               float availX = (float)Math.floor(ImGui.getContentRegionAvailX());
               availX = Math.max(availX, buttonSize * 4);
               ButtonSpacingSpec spec = ButtonSpacingSpec.calculate(availX, buttonSize, 9, 6.0F, false);
               CustomBlockState toSetActive = null;
               float currentX = ImGui.getCursorPosX();
               float originalPositionX = currentX;
               float currentY = ImGui.getCursorPosY();
               int rowCount = 0;

               for (int id = 0; id < 36; id++) {
                  if (id == 9) {
                     ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.editorui.window.inventory.inventory"));
                     currentX = ImGui.getCursorPosX();
                     originalPositionX = currentX;
                     currentY = ImGui.getCursorPosY();
                     rowCount = 0;
                  }

                  CustomBlockState customBlockState;
                  if (EditorUI.inventoryOverrides.containsKey(id)) {
                     customBlockState = ((EditorUI.EditorInventoryOverride)EditorUI.inventoryOverrides.get(id)).blockState();
                  } else {
                     class_1799 inventoryItem = player.method_31548().method_5438(id);
                     customBlockState = ItemStackDataHelper.itemStackToBlockState(inventoryItem);
                  }

                  ImGui.setCursorPos(currentX, currentY);
                  if (ImGuiHelper.blockStateButton(customBlockState, id, buttonSize)) {
                     toSetActive = customBlockState;
                  }

                  CustomBlockState override = ImGuiHelper.blockStateDragDrop(customBlockState);
                  boolean overrideExact = override != null;
                  if (ImGui.isItemClicked(1)) {
                     selectBlockWidget.open(id);
                  }

                  selectBlockWidget.render(AxiomI18n.get("axiom.widget.select_block"), blockList, id);
                  if (override == null) {
                     override = selectBlockWidget.getResultState();
                  }

                  if (override != null) {
                     class_1799 itemStack = override.getCustomBlock().axiom$asItemStack();
                     if (customBlockState.getCustomBlock() instanceof CustomBlockImplementation) {
                        ItemStackDataHelper.setCustomBlockPlacer(itemStack, customBlockState.getCustomBlock().axiom$getIdentifier().toString());
                     } else if (overrideExact) {
                        ItemStackDataHelper.copyPropertiesToItemStack(override.getVanillaState(), itemStack);
                     }

                     EditorUI.inventoryOverrides.put(id, new EditorUI.EditorInventoryOverride(itemStack, override));
                  }

                  if (ImGui.isItemHovered()) {
                     ImGui.setMouseCursor(7);
                  }

                  if (++rowCount == spec.buttonsPerRow()) {
                     currentX = originalPositionX;
                     currentY += buttonSize + spec.spacingY();
                     rowCount = 0;
                  } else {
                     currentX += buttonSize + spec.spacingX();
                  }
               }

               if (toSetActive != null) {
                  activeBlockHistory.setActive(toSetActive);
               }
            }

            EditorWindowType.INVENTORY.end();
         }
      }
   }
}
