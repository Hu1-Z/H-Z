package com.moulberry.axiom.displayentity;

import net.minecraft.class_3542;

public enum GizmoMode implements class_3542 {
   GLOBAL("global"),
   LOCAL("local");

   private final String name;

   GizmoMode(String name) {
      this.name = name;
   }

   public String method_15434() {
      return this.name;
   }
}
