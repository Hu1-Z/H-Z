package com.moulberry.axiom.editor.styles;

import com.moulberry.axiom.i18n.AxiomI18n;
import imgui.moulberry92.ImGui;
import imgui.moulberry92.ImGuiStyle;

public class BuiltinStyles {
   public static final ImGuiStyle IMGUI_DARK = new ImGuiStyle();
   public static final ImGuiStyle IMGUI_LIGHT = new ImGuiStyle();
   public static final ImGuiStyle[] BASE_STYLES = new ImGuiStyle[]{IMGUI_DARK, IMGUI_LIGHT};

   public static String[] getBaseStyleNames() {
      return new String[]{AxiomI18n.get("axiom.editorui.styles.imgui_dark"), AxiomI18n.get("axiom.editorui.styles.imgui_light")};
   }

   public static String getStringId(int index) {
      return switch (index) {
         case 1 -> "ImGuiLight";
         default -> "ImGuiDark";
      };
   }

   public static int getIndexForStringId(String id) {
      return switch (id) {
         case "ImGuiLight" -> 1;
         default -> 0;
      };
   }

   static {
      ImGui.styleColorsDark(IMGUI_DARK);
      ImGui.styleColorsLight(IMGUI_LIGHT);
   }
}
