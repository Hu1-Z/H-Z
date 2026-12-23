package com.moulberry.axiom.editor.windows;

import com.moulberry.axiom.editor.ImGuiHelper;
import imgui.moulberry92.ImGui;

public class BrushStudioWindow {
   public static void render() {
      if (ImGui.begin("Brush Studio")) {
         if (ImGui.beginChild("Category", 175.0F, -1.0F, true)) {
            ImGui.selectable("Shape", true);
            ImGui.selectable("Texture");
            ImGui.selectable("Taper");
            ImGui.selectable("Dynamics");
         }

         ImGui.endChild();
         ImGui.sameLine();
         if (ImGui.beginChild("Properties", -175.0F, -1.0F, true)) {
            ImGuiHelper.combo("##Shape", new int[]{0}, new String[]{"Sphere", "Cube", "Octahedron", "Cylinder", "Capsule"});
            ImGui.textUnformatted("1");
            ImGui.textUnformatted("2");
            ImGui.textUnformatted("3");
         }

         ImGui.endChild();
         ImGui.sameLine();
         if (ImGui.beginChild("Preview", -1.0F, -1.0F, true)) {
            ImGui.textUnformatted("1");
            ImGui.textUnformatted("2");
            ImGui.textUnformatted("3");
         }

         ImGui.endChild();
      }

      ImGui.end();
   }
}
