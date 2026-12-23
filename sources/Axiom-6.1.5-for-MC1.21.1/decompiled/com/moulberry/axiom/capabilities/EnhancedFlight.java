package com.moulberry.axiom.capabilities;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.configuration.AxiomConfig;
import com.moulberry.axiom.configuration.FlightDirection;
import com.moulberry.axiom.editor.EditorUI;
import java.util.function.Consumer;
import net.minecraft.class_1313;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_746;

public class EnhancedFlight {
   public static float getFlightSpeed(class_746 player) {
      AxiomConfig.SubcategoryMovement config = Axiom.configuration.movement;
      double momentum = EditorUI.isActive() && !config.syncIngameMovementWithEditorUI ? 0.0 : Math.cbrt(config.flightMomentum / 100.0F);
      double baseMult = (1.0 - momentum * 0.91) / 0.08999999999999997;
      float sprintMultiplier = !class_310.method_1551().field_1690.field_1867.method_1434() && !player.method_5624() ? 1.0F : 2.0F;
      return (float)(player.method_31549().method_7252() * sprintMultiplier * baseMult);
   }

   public static void doFlight(class_746 player, class_243 movementInput, float flyingSpeed, Consumer<class_243> superTravel) {
      AxiomConfig.SubcategoryMovement config = Axiom.configuration.movement;
      boolean cameraDirection = EditorUI.isActive() && !config.syncIngameMovementWithEditorUI || config.flightDirection == FlightDirection.CAMERA;
      boolean originalHasNoGravity = player.method_5740();
      double oldX = player.method_23317();
      double oldY = player.method_23318();
      double oldZ = player.method_23321();
      if (cameraDirection) {
         double sin = -Math.sin(Math.toRadians(player.method_36455()));
         double cos = Math.cos(Math.toRadians(player.method_36455()));
         movementInput = new class_243(movementInput.field_1352, sin * movementInput.field_1350, cos * movementInput.field_1350);
         player.method_5875(true);
      }

      float movementY = 0.0F;
      if (player.field_3913.field_3903) {
         movementY--;
      }

      if (player.field_3913.field_3904) {
         movementY++;
      }

      if (movementY != 0.0F) {
         player.method_5784(class_1313.field_6308, new class_243(0.0, flyingSpeed * movementY * 0.98, 0.0));
         if (movementY < 0.0F && !VersionUtils.isAlwaysFlying(class_310.method_1551().field_1761)) {
            double expectedY = oldY + flyingSpeed * movementY * 0.98;
            if (Math.abs(player.method_23318() - expectedY) > 1.0E-5) {
               player.method_24830(true);
               player.method_31549().field_7479 = false;
               player.method_7355();
            }
         }
      }

      double beforeY = player.method_18798().field_1351;
      superTravel.accept(movementInput);
      double momentum = EditorUI.isActive() && !config.syncIngameMovementWithEditorUI ? 0.0 : Math.cbrt(config.flightMomentum / 100.0F);
      class_243 deltaMovement = player.method_18798();
      if (cameraDirection) {
         player.method_18800(deltaMovement.field_1352 * momentum, deltaMovement.field_1351 * 0.92857 * momentum, deltaMovement.field_1350 * momentum);
      } else {
         player.method_18800(deltaMovement.field_1352 * momentum, beforeY * 0.6 * momentum, deltaMovement.field_1350 * momentum);
      }

      if (cameraDirection && movementY >= 0.0F) {
         player.method_24830(false);
      }

      player.method_5875(originalHasNoGravity);
      player.method_38785();
      if (player.method_6128()) {
         player.method_23670();
      }
   }
}
