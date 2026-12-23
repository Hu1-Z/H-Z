package com.moulberry.axiom.configuration;

import net.minecraft.class_1074;

public enum BuilderToolMiddleClick {
   EXTEND_SELECT("axiom.config.builder_tools.middle_click.extend_select"),
   MAGIC_SELECT("axiom.config.builder_tools.middle_click.magic_select");

   private final String text;

   BuilderToolMiddleClick(String text) {
      this.text = text;
   }

   @Override
   public String toString() {
      return class_1074.method_4662(this.text, new Object[0]);
   }
}
