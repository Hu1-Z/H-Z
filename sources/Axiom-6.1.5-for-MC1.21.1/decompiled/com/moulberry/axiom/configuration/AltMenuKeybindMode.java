package com.moulberry.axiom.configuration;

import net.minecraft.class_1074;

public enum AltMenuKeybindMode {
   HOLD("axiom.config.context_menu.keybind_mode.hold"),
   TOGGLE("axiom.config.context_menu.keybind_mode.toggle");

   private final String text;

   AltMenuKeybindMode(String text) {
      this.text = text;
   }

   @Override
   public String toString() {
      return class_1074.method_4662(this.text, new Object[0]);
   }
}
