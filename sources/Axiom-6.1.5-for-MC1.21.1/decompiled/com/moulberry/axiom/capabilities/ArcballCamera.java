package com.moulberry.axiom.capabilities;

import com.moulberry.axiom.editor.EditorUI;
import net.minecraft.class_1313;
import net.minecraft.class_1656;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import net.minecraft.class_2183.class_2184;

public class ArcballCamera {
   private static class_243 target = null;
   private static float targetDistance = 0.0F;
   private static boolean wasFlying = false;

   public static void handlePlayerTravel(class_746 localPlayer) {
      if (isLocked()) {
         if (!allowCameraLock(localPlayer)) {
            target = null;
            return;
         }

         targetDistance = (float)target.method_1022(localPlayer.method_33571());
         lookAt(localPlayer, target);
         localPlayer.method_22862();
      }
   }

   public static void handlePlayerTurn(class_746 localPlayer) {
      if (isLocked()) {
         if (!allowCameraLock(localPlayer)) {
            target = null;
            return;
         }

         updatePosition(localPlayer);
         localPlayer.method_22862();
      }
   }

   public static void addTargetDistance(int delta) {
      if (isLocked()) {
         if (!allowCameraLock(class_310.method_1551().field_1724)) {
            target = null;
            return;
         }

         if (delta != 0) {
            float wheel = Math.signum(delta);
            float move = targetDistance * 0.05F;
            if (move > 4.0F) {
               move = 4.0F + (float)Math.sqrt(move - 4.0F);
            }

            move *= wheel;
            if (EditorUI.isMoveQuickDown()) {
               move *= 2.0F;
            }

            targetDistance = Math.max(1.0F, targetDistance - move);
         }

         updatePosition(class_310.method_1551().field_1724);
      }
   }

   private static void updatePosition(class_746 localPlayer) {
      class_243 look = localPlayer.method_5720();
      class_243 position = target.method_1020(look.method_1021(targetDistance));
      class_243 delta = position.method_1020(localPlayer.method_33571());
      localPlayer.method_5784(class_1313.field_6308, delta);
      lookAt(localPlayer, target);
      localPlayer.method_18799(class_243.field_1353);
   }

   public static void lock(class_243 target, float distance) {
      class_746 localPlayer = class_310.method_1551().field_1724;
      if (!isLocked() && allowCameraLock(localPlayer)) {
         class_1656 abilities = localPlayer.method_31549();
         wasFlying = abilities.field_7479;
         if (!abilities.field_7479) {
            abilities.field_7479 = true;
            localPlayer.method_7355();
         }

         ArcballCamera.target = target;
         targetDistance = distance;
         lookAt(localPlayer, target);
      }
   }

   private static void lookAt(class_746 localPlayer, class_243 target) {
      float yRot = localPlayer.method_36454();
      localPlayer.method_5702(class_2184.field_9851, target);
      if (Math.cos(Math.toRadians(localPlayer.method_36455())) < 1.0E-5) {
         localPlayer.method_36456(yRot);
      } else {
         float clampedDelta = class_3532.method_15393(localPlayer.method_36454() - yRot);
         localPlayer.method_36456(yRot + clampedDelta);
      }
   }

   public static void unlock() {
      if (target != null) {
         target = null;
         class_746 localPlayer = class_310.method_1551().field_1724;
         if (localPlayer != null) {
            class_1656 abilities = localPlayer.method_31549();
            if (abilities.field_7479 != wasFlying && abilities.field_7478) {
               abilities.field_7479 = wasFlying;
               localPlayer.method_7355();
            }
         }
      }
   }

   public static boolean isLocked() {
      return target != null;
   }

   private static boolean allowCameraLock(class_746 localPlayer) {
      return localPlayer != null && localPlayer.method_31549().field_7478;
   }
}
