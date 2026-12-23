package com.moulberry.axiom.configuration;

import net.minecraft.class_1074;

public enum FlightDirection {
   HORIZONTAL("axiom.contextmenu.flight_direction.horizontal"),
   CAMERA("axiom.contextmenu.flight_direction.camera");

   private final String text;

   FlightDirection(String text) {
      this.text = text;
   }

   @Override
   public String toString() {
      return class_1074.method_4662(this.text, new Object[0]);
   }
}
