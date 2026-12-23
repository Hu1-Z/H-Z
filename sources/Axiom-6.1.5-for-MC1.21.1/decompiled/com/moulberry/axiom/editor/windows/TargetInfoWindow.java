package com.moulberry.axiom.editor.windows;

import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.tools.Tool;
import imgui.moulberry92.ImGui;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_5321;
import net.minecraft.class_6880.class_6883;

public class TargetInfoWindow {
   public static void render() {
      if (EditorWindowType.TARGET_INFO.isOpen()) {
         class_1937 level = class_310.method_1551().field_1687;
         if (level != null) {
            class_1297 entity = class_310.method_1551().field_1719;
            if (entity != null) {
               if (EditorWindowType.TARGET_INFO.begin("###TargetInfo", true)) {
                  class_243 view = Tool.getLookDirection();
                  if (view == null) {
                     ImGui.textDisabled(AxiomI18n.get("axiom.editorui.window.target_info.no_target"));
                     EditorWindowType.TARGET_INFO.end();
                     return;
                  }

                  class_243 start = entity.method_5836(1.0F);
                  boolean includeFluids = !entity.method_5777(class_3486.field_15517) && !entity.method_5777(class_3486.field_15518);
                  RayCaster.RaycastResult raycastResult = RayCaster.raycast(level, start, view, false, includeFluids, true);
                  if (raycastResult == null) {
                     ImGui.textDisabled(AxiomI18n.get("axiom.editorui.window.target_info.no_target"));
                     EditorWindowType.TARGET_INFO.end();
                     return;
                  }

                  class_2338 pos = raycastResult.blockPos();
                  class_2680 targeted = level.method_8320(pos);
                  double distance = start.method_1022(raycastResult.getLocation());
                  String blockName = AxiomI18n.get(targeted.method_26204().method_9539());
                  ImGui.textUnformatted(AxiomI18n.get("axiom.editorui.window.target_info.targeted_block", blockName));
                  if (level.method_16359(pos.method_10263() >> 2, pos.method_10264() >> 2, pos.method_10260() >> 2) instanceof class_6883<class_1959> reference
                     )
                   {
                     class_5321<class_1959> oldBiomeKey = reference.method_40237();
                     ImGui.textUnformatted(AxiomI18n.get("axiom.editorui.window.target_info.targeted_biome", oldBiomeKey.method_29177().toString()));
                  }

                  ImGui.textUnformatted(AxiomI18n.get("axiom.editorui.window.target_info.position", pos.method_10263(), pos.method_10264(), pos.method_10260()));
                  ImGui.textUnformatted(AxiomI18n.get("axiom.editorui.window.target_info.distance", String.format("%.2f", distance)));
               }

               EditorWindowType.TARGET_INFO.end();
            }
         }
      }
   }
}
