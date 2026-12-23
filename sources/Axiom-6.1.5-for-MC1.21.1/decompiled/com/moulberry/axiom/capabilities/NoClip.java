package com.moulberry.axiom.capabilities;

import com.moulberry.axiom.AxiomClient;
import net.minecraft.class_746;

public class NoClip {
   public static boolean canNoClip(class_746 player) {
      if (player == null || !AxiomClient.isAxiomActive()) {
         return false;
      } else {
         return !Capability.NO_CLIP.isEnabled()
            ? false
            : player.method_31549().field_7479 && !player.method_5765() && !player.method_6128() && !player.method_6113() && !player.method_5681();
      }
   }
}
