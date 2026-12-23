package com.moulberry.axiom.capabilities;

import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.mixin.MultiPlayerGameModeAccessor;
import com.moulberry.axiom.restrictions.ClientRestrictions;
import java.util.Objects;
import net.minecraft.class_1268;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class Bulldozer {
   private static int instabreakCountdown;
   private static class_243 lastView;

   public static void resetInstabreakCountdown() {
      instabreakCountdown = 10;
   }

   public static void increaseInstabreakCountdown() {
      if (instabreakCountdown < 10) {
         instabreakCountdown++;
      }
   }

   public static void setLastView(class_243 lastView) {
      Bulldozer.lastView = lastView;
   }

   public static boolean handleInstabreak(class_638 level, class_746 localPlayer, class_636 gameMode) {
      int infiniteReachLimit = ClientRestrictions.getInfiniteReachLimit();
      if (instabreakCountdown > 0 || lastView == null || Capability.INFINITE_REACH.isEnabled() && (infiniteReachLimit < 0 || infiniteReachLimit > 16)) {
         int delay = ((MultiPlayerGameModeAccessor)gameMode).getDestroyDelay();
         int newDelay = Math.max(0, delay - 5 + instabreakCountdown / 2);
         ((MultiPlayerGameModeAccessor)gameMode).setDestroyDelay(newDelay);
         if (instabreakCountdown > 0) {
            instabreakCountdown--;
         }

         return false;
      } else {
         float range = (float)localPlayer.method_55754();
         if (Capability.INFINITE_REACH.isEnabled() && infiniteReachLimit > range) {
            range = infiniteReachLimit;
         }

         class_2338 lastPosition = null;
         boolean swung = false;

         for (int i = 0; i < 128; i++) {
            class_243 eye = localPlayer.method_5836(i / 128.0F);
            class_243 view = lastView.method_35590(localPlayer.method_5828(1.0F), i / 128.0F);
            class_243 end = eye.method_1031(view.field_1352 * range, view.field_1351 * range, view.field_1350 * range);
            class_3965 hitResult = level.method_17742(new class_3959(eye, end, class_3960.field_17559, class_242.field_1348, localPlayer));
            if (hitResult.method_17783() == class_240.field_1332 && !Objects.equals(lastPosition, hitResult.method_17777())) {
               lastPosition = hitResult.method_17777();
               ((MultiPlayerGameModeAccessor)gameMode).setDestroyDelay(0);
               gameMode.method_2902(hitResult.method_17777(), hitResult.method_17780());
               if (!swung) {
                  swung = true;
                  VersionUtils.helperLivingEntitySwing(localPlayer, class_1268.field_5808, Dummy.DEFAULT, false);
               }
            }
         }

         return swung;
      }
   }
}
