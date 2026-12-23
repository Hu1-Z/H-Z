package com.moulberry.axiom.editor.windows.clipboard;

import com.moulberry.axiom.clipboard.Clipboard;
import com.moulberry.axiom.clipboard.ClipboardObject;
import com.moulberry.axiom.clipboard.Placement;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.editor.tutorial.TutorialManager;
import com.moulberry.axiom.editor.tutorial.TutorialStage;
import com.moulberry.axiom.i18n.AxiomI18n;
import imgui.moulberry92.ImGui;
import imgui.moulberry92.ImGuiViewport;
import java.text.NumberFormat;
import net.minecraft.class_2350.class_2351;

public class ClipboardWindow {
   private static int tutorialAutoSkipCountdown = 100;

   public static void render() {
      boolean openBlueprintBrowser = false;
      boolean openCtxMenu = false;
      boolean showTutorial = TutorialManager.getCurrentStage() == TutorialStage.CLIPBOARD;
      if (EditorWindowType.CLIPBOARD.isOpen() || showTutorial) {
         ImGuiViewport viewport = ImGui.getMainViewport();
         ImGui.setNextWindowSize(200.0F, viewport.getSizeY() / 3.0F, 4);
         ImGui.setNextWindowPos(viewport.getPosX() + 20.0F, viewport.getPosY() + viewport.getSizeY() / 9.0F, 4);
         if (EditorWindowType.CLIPBOARD.begin("###Clipboard", true)) {
            ClipboardObject clipboard = Clipboard.INSTANCE.getClipboard();
            int buttonSize = (int)(64.0F * EditorUI.getUiScale());
            if (clipboard == null) {
               openBlueprintBrowser = ImGui.button(AxiomI18n.get("axiom.editorui.window.clipboard.empty"), buttonSize, buttonSize);
               openCtxMenu = ImGui.isItemClicked(1);
               ImGui.textDisabled(AxiomI18n.get("axiom.editorui.window.clipboard.copy_hint", Keybinds.COPY.shortKeyIdentifier()));
            } else {
               long thumbnailTextureId = clipboard.thumbnailTextureId();
               int imageSize = (int)(96.0F * EditorUI.getUiScale());
               if (thumbnailTextureId == ImGuiHelper.INVALID_TEXTURE) {
                  openBlueprintBrowser = ImGui.button("##TooBig", imageSize, imageSize);
               } else {
                  ImGui.pushStyleVar(11, 2.0F, 2.0F);
                  openBlueprintBrowser = ImGui.imageButton("##ClipboardThumbnail", clipboard.thumbnailTextureId(), imageSize, imageSize, 0.0F, 1.0F, 1.0F, 0.0F);
                  ImGui.popStyleVar();
               }

               openCtxMenu = ImGui.isItemClicked(1);
               ImGui.sameLine();
               ImGui.beginGroup();
               ImGui.textUnformatted(clipboard.name().isBlank() ? AxiomI18n.get("axiom.editorui.window.blueprint_browser.unnamed_blueprint") : clipboard.name());
               int blockCount = clipboard.blockRegion().count();
               int blockEntityCount = clipboard.blockEntities().size();
               int entityCount = clipboard.entities().size();
               if (blockCount == 1) {
                  ImGui.textUnformatted(AxiomI18n.get("axiom.editorui.window.clipboard.single_block"));
               } else {
                  ImGui.textUnformatted(AxiomI18n.get("axiom.editorui.window.clipboard.n_blocks", NumberFormat.getNumberInstance().format(blockCount)));
               }

               if (blockEntityCount == 1) {
                  ImGui.textUnformatted(AxiomI18n.get("axiom.editorui.window.clipboard.single_block_entity"));
               } else if (blockEntityCount > 1) {
                  ImGui.textUnformatted(
                     AxiomI18n.get("axiom.editorui.window.clipboard.n_block_entities", NumberFormat.getNumberInstance().format(blockEntityCount))
                  );
               }

               boolean pastingEntities = Placement.INSTANCE.pasteEntities;
               String extra = "";
               if (!pastingEntities) {
                  ImGui.beginDisabled();
                  extra = " (disabled)";
               }

               if (entityCount == 1) {
                  ImGui.textUnformatted(AxiomI18n.get("axiom.editorui.window.clipboard.single_entity") + extra);
               } else if (entityCount > 1) {
                  ImGui.textUnformatted(
                     AxiomI18n.get("axiom.editorui.window.clipboard.n_entities", NumberFormat.getNumberInstance().format(entityCount)) + extra
                  );
               }

               if (!pastingEntities) {
                  ImGui.endDisabled();
               }

               ImGui.endGroup();
            }

            if (!Placement.INSTANCE.isPlacing() && clipboard != null) {
               ImGui.textDisabled(AxiomI18n.get("axiom.editorui.window.clipboard.paste_hint", Keybinds.PASTE.shortKeyIdentifier()));
            }

            if (showTutorial) {
               TutorialStage.CLIPBOARD.render(ImGui.getWindowPos(), ImGui.getWindowSize());
            }
         } else if (showTutorial) {
            if (tutorialAutoSkipCountdown > 0) {
               tutorialAutoSkipCountdown--;
            } else {
               TutorialManager.nextTutorialStage();
            }
         }

         EditorWindowType.CLIPBOARD.end();
         if (openBlueprintBrowser) {
            BlueprintBrowserWindow.open(null, false);
         }

         if (openCtxMenu) {
            ImGui.openPopup("###ClipboardCtxMenu");
         }

         if (ImGuiHelper.beginPopup("###ClipboardCtxMenu")) {
            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.window.clipboard.clear"))) {
               Clipboard.INSTANCE.clearClipboard();
            }

            if (ImGui.menuItem("Rotate Clockwise (X)")) {
               Clipboard.INSTANCE.rotate(class_2351.field_11048, -1);
            }

            if (ImGui.menuItem("Rotate Clockwise (Y)")) {
               Clipboard.INSTANCE.rotate(class_2351.field_11052, -1);
            }

            if (ImGui.menuItem("Rotate Clockwise (Z)")) {
               Clipboard.INSTANCE.rotate(class_2351.field_11051, -1);
            }

            if (ImGui.menuItem("Flip (X)")) {
               Clipboard.INSTANCE.flip(class_2351.field_11048);
            }

            if (ImGui.menuItem("Flip (Y)")) {
               Clipboard.INSTANCE.flip(class_2351.field_11052);
            }

            if (ImGui.menuItem("Flip (Z)")) {
               Clipboard.INSTANCE.flip(class_2351.field_11051);
            }

            ImGui.endPopup();
         }
      }
   }
}
