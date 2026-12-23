package com.moulberry.axiom.editor.keybinds;

import com.moulberry.axiom.Axiom;

public class KeybindDefaults {
   public static void loadAxiom() {
      Keybinds.ROTATE_CAMERA.set(-1, false, false, false, false);
      Keybinds.PICK_BLOCK.set(-3, false, false, false, false);
      Keybinds.USE_TOOL.set(-2, false, false, false, false);
      Keybinds.ARCBALL_CAMERA.set(-1, false, true, false, false);
      Keybinds.PAN_CAMERA.set(-2, false, true, false, false);
      Keybinds.CROSSHAIR_CAMERA.set(-2, false, false, false, false);
      Keybinds.ADJUST_RADIUS.set(-3, false, true, false, false);
      Keybinds.UNDO.set(571, false, true, false, false);
      Keybinds.REDO.set(570, false, true, false, false);
      Keybinds.CUT.set(569, false, true, false, false);
      Keybinds.COPY.set(548, false, true, false, false);
      Keybinds.PASTE.set(567, false, true, false, false);
      Keybinds.SAVE_BLUEPRINT.set(561, false, true, false, false);
      Keybinds.SHOW_SELECTION.set(0, false, false, false, false);
      Keybinds.SHOW_BIOMES.set(547, false, true, false, false);
      Keybinds.QUICK_FILL.set(551, false, true, false, false);
      Keybinds.QUICK_REPLACE.set(563, false, true, false, false);
      Keybinds.ROTATE_PLACEMENT.set(563, false, true, false, false);
      Keybinds.FLIP_PLACEMENT.set(551, false, true, false, false);
      if (Axiom.configuration != null) {
         Axiom.configuration.keybinds.useVanillaMovement = true;
      }

      Keybinds.MOVE_QUICK.set(527, false, false, false, false);
      Keybinds.MOVE_FORWARD.set(568, false, false, false, false);
      Keybinds.MOVE_LEFT.set(546, false, false, false, false);
      Keybinds.MOVE_BACKWARD.set(564, false, false, false, false);
      Keybinds.MOVE_RIGHT.set(549, false, false, false, false);
      Keybinds.MOVE_UP.set(524, false, false, false, false);
      Keybinds.MOVE_DOWN.set(528, false, false, false, false);
   }

   public static void loadBlender() {
      loadAxiom();
      Keybinds.ROTATE_CAMERA.set(-2, false, false, false, false);
      Keybinds.PICK_BLOCK.set(-1, false, true, false, false);
      Keybinds.USE_TOOL.set(-1, false, false, false, false);
      Keybinds.ARCBALL_CAMERA.set(-3, false, false, false, false);
      Keybinds.PAN_CAMERA.set(-3, false, true, false, false);
      Keybinds.CROSSHAIR_CAMERA.set(-1, false, false, false, false);
      Keybinds.ADJUST_RADIUS.set(-2, false, true, false, false);
      Keybinds.UNDO.set(571, false, true, false, false);
      Keybinds.REDO.set(571, true, true, false, false);
   }
}
