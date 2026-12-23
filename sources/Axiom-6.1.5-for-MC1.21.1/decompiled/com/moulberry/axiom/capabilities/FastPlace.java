package com.moulberry.axiom.capabilities;

import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.hooks.MinecraftExt;
import com.moulberry.axiom.restrictions.ClientRestrictions;
import com.moulberry.axiom.utils.BooleanWrapper;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.joml.Intersectiond;
import org.joml.Vector2d;

public class FastPlace {
   private static class_243 lastEyePosition;
   private static class_243 lastView;
   private static class_243 lastPlacedEyePosition = null;
   private static class_2338 lastPlacedPosition = null;
   private static int lastPlacedPositionTicks = 0;
   private static Object2IntMap<class_2338> placedPositions = new Object2IntOpenHashMap();
   private static class_2338 lastResetRightClickDelayPosition = null;
   private static boolean forceResetRightClickAfterSuccess = false;
   private static int fastPlaceDisabledTimer = 0;
   public static boolean collectingPlacedBlockPositions = false;
   public static boolean didFastPlaceMovementPlacement = false;

   public static void tick() {
      if (!BuilderToolManager.isToolSlotActive()) {
         if (Capability.FAST_PLACE.isEnabled() && !Capability.REPLACE_MODE.isEnabled()) {
            if (fastPlaceDisabledTimer > 0) {
               fastPlaceDisabledTimer--;
               forceResetRightClickAfterSuccess = false;
            } else {
               class_310 mc = class_310.method_1551();
               MinecraftExt ext = (MinecraftExt)mc;
               if (ext.axiom$getRightClickDelay() > 0) {
                  class_239 hitResult = class_310.method_1551().field_1765;
                  if (hitResult != null && hitResult.method_17783() == class_240.field_1332) {
                     class_2338 blockPos = ((class_3965)hitResult).method_17777();
                     boolean should = forceResetRightClickAfterSuccess || !Objects.equals(lastResetRightClickDelayPosition, blockPos);
                     if (!placedPositions.containsKey(blockPos) && should) {
                        ((MinecraftExt)mc).axiom$setRightClickDelay(0);
                        lastResetRightClickDelayPosition = blockPos;
                        forceResetRightClickAfterSuccess = false;
                     }
                  }
               }

               Object2IntMap<class_2338> newPlacedPositions = new Object2IntOpenHashMap();
               ObjectIterator var6 = placedPositions.object2IntEntrySet().iterator();

               while (var6.hasNext()) {
                  Entry<class_2338, Integer> entry = (Entry<class_2338, Integer>)var6.next();
                  if (entry.getValue() > 0) {
                     newPlacedPositions.put(entry.getKey(), entry.getValue() - 1);
                  }
               }

               placedPositions = newPlacedPositions;
               if (lastPlacedPosition != null) {
                  if (lastPlacedPositionTicks > 0) {
                     lastPlacedPositionTicks--;
                  } else {
                     lastPlacedPosition = null;
                     lastPlacedEyePosition = null;
                  }
               }
            }
         } else {
            placedPositions.clear();
            forceResetRightClickAfterSuccess = false;
         }
      }
   }

   public static void disableTemporarily() {
      fastPlaceDisabledTimer = 5;
   }

   public static void resetPlacedPositions() {
      placedPositions.clear();
      lastPlacedPosition = null;
      lastPlacedEyePosition = null;
   }

   public static void addPlacedPosition(class_2338 blockPos) {
      placedPositions.put(blockPos, 3);
      lastPlacedPosition = blockPos;
      lastPlacedEyePosition = lastEyePosition;
      lastPlacedPositionTicks = 10;
   }

   public static void setLastView(class_243 lastPosition, class_243 lastView) {
      lastEyePosition = lastPosition;
      FastPlace.lastView = lastView;
   }

   public static boolean handleFastPlace(class_638 level, class_746 localPlayer, class_636 gameMode) {
      boolean success = handleFastPlaceInner(level, localPlayer, gameMode);
      forceResetRightClickAfterSuccess |= success;
      return success;
   }

   public static boolean handleFastPlaceInner(class_638 level, class_746 localPlayer, class_636 gameMode) {
      if (fastPlaceDisabledTimer > 0) {
         return false;
      }

      if (Capability.FAST_PLACE.isEnabled() && !Capability.REPLACE_MODE.isEnabled()) {
         BooleanWrapper swung = new BooleanWrapper(false);
         float range = (float)localPlayer.method_55754();
         int infiniteReachLimit = ClientRestrictions.getInfiniteReachLimit();
         if (Capability.INFINITE_REACH.isEnabled() && infiniteReachLimit > range) {
            range = infiniteReachLimit;
         }

         Set<FastPlace.TriedHit> triedThisTick = new HashSet<>();

         for (int i = 0; i <= 128; i++) {
            float amount = i / 128.0F;
            class_3965 hit = interpHit(localPlayer, amount, level, range, infiniteReachLimit);
            if (triedThisTick.add(new FastPlace.TriedHit(hit.method_17777(), hit.method_17780()))) {
               boolean cont = handleFastPlaceAt(hit, localPlayer, gameMode, swung, false);
               if (!cont) {
                  return swung.value;
               }
            }
         }

         if (!swung.value) {
            triedThisTick.clear();
            class_243 eyePosition = localPlayer.method_33571();
            class_243 viewVector = localPlayer.method_5828(1.0F);
            if (lastPlacedPosition != null && lastPlacedEyePosition != null) {
               class_243 delta = eyePosition.method_1020(lastPlacedEyePosition);
               double deltaLengthSqr = delta.method_1027();
               double newLastEyePositionDeltaSqr = deltaLengthSqr;
               if (deltaLengthSqr < 64.0 && deltaLengthSqr > 0.25) {
                  class_243 movePlaceFrom = class_243.method_24953(lastPlacedPosition);
                  class_243 movePlaceTo = movePlaceFrom.method_1019(delta);
                  class_243 placeRay = delta.method_1021(-1.0 / Math.sqrt(deltaLengthSqr));
                  class_243 planeNormal;
                  double planeD;
                  if (Math.abs(placeRay.method_1026(viewVector)) > 0.99) {
                     planeNormal = null;
                     planeD = 0.0;
                  } else {
                     planeNormal = placeRay.method_1036(viewVector);
                     planeD = planeNormal.method_1026(eyePosition);
                  }

                  while (true) {
                     RayCaster.RaycastResult result = RayCaster.raycast(level, movePlaceTo, placeRay, false, false);
                     if (result == null
                        || !result.blockPos().equals(lastPlacedPosition)
                        || !triedThisTick.add(new FastPlace.TriedHit(result.getBlockPos(), result.getDirection()))) {
                        break;
                     }

                     class_2338 offset = result.blockPos().method_10093(result.direction());
                     boolean intersects;
                     if (planeNormal != null) {
                        class_243 offsetCenter = class_243.method_24953(offset);
                        double projectionIntervalRadius = 0.5 * Math.abs(planeNormal.method_10216())
                           + 0.5 * Math.abs(planeNormal.method_10214())
                           + 0.5 * Math.abs(planeNormal.method_10215());
                        double distanceFromPlane = planeNormal.method_1026(offsetCenter) - planeD;
                        intersects = Math.abs(distanceFromPlane) <= projectionIntervalRadius;
                     } else {
                        intersects = Intersectiond.intersectRayAab(
                           eyePosition.method_10216(),
                           eyePosition.method_10214(),
                           eyePosition.method_10215(),
                           viewVector.method_10216(),
                           viewVector.method_10214(),
                           viewVector.method_10215(),
                           offset.method_10263(),
                           offset.method_10264(),
                           offset.method_10260(),
                           offset.method_10263() + 1,
                           offset.method_10264() + 1,
                           offset.method_10260() + 1,
                           new Vector2d()
                        );
                     }

                     if (!intersects) {
                        break;
                     }

                     class_243 predictedNewLastEyePosition = lastPlacedEyePosition.method_43206(result.direction(), 1.0);
                     double predictedNewLastEyePositionDeltaSqr = predictedNewLastEyePosition.method_1025(eyePosition);
                     if (predictedNewLastEyePositionDeltaSqr > newLastEyePositionDeltaSqr) {
                        break;
                     }

                     class_3965 blockHitResult = new class_3965(result.getLocation(), result.direction(), result.blockPos(), false);
                     class_2338 previousPlacedPosition = lastPlacedPosition;
                     class_243 previousLastEyePosition = lastPlacedEyePosition;
                     didFastPlaceMovementPlacement = true;
                     boolean cont = handleFastPlaceAt(blockHitResult, localPlayer, gameMode, swung, true);
                     didFastPlaceMovementPlacement = false;
                     if (!cont || previousPlacedPosition == lastPlacedPosition) {
                        return swung.value;
                     }

                     class_2351 axis = result.direction().method_10166();
                     lastPlacedEyePosition = lastPlacedEyePosition.method_38499(
                        axis, previousLastEyePosition.method_18043(axis) + lastPlacedPosition.method_30558(axis) - previousPlacedPosition.method_30558(axis)
                     );
                     newLastEyePositionDeltaSqr = lastPlacedEyePosition.method_1025(eyePosition);
                  }
               }
            }
         }

         return swung.value;
      } else {
         return false;
      }
   }

   private static class_3965 interpHit(class_746 localPlayer, double amount, class_638 level, float range, int infiniteReachLimit) {
      class_243 eye = lastEyePosition.method_35590(localPlayer.method_33571(), amount);
      class_243 view = lastView.method_35590(localPlayer.method_5828(1.0F), amount);
      class_243 end = eye.method_1031(view.field_1352 * range, view.field_1351 * range, view.field_1350 * range);
      class_3965 hitResult = level.method_17742(new class_3959(eye, end, class_3960.field_17559, class_242.field_1348, localPlayer));
      if (hitResult.method_17783() == class_240.field_1333 && Capability.INFINITE_REACH.isEnabled() && infiniteReachLimit < 0) {
         RayCaster.RaycastResult result = RayCaster.raycast(level, eye, view, false, false);
         if (result != null) {
            hitResult = new class_3965(result.getLocation(), result.direction(), result.blockPos(), false);
         }
      }

      return hitResult;
   }

   private static boolean handleFastPlaceAt(class_3965 hitResult, class_746 localPlayer, class_636 gameMode, BooleanWrapper swung, boolean bypassPlacedCheck) {
      if (hitResult.method_17783() == class_240.field_1332 && (bypassPlacedCheck || !placedPositions.containsKey(hitResult.method_17777()))) {
         for (class_1268 interactionHand : class_1268.values()) {
            class_1799 itemInHand = localPlayer.method_5998(interactionHand);
            if (!itemInHand.method_7960() && !(itemInHand.method_7909() instanceof class_1747)) {
               return false;
            }

            collectingPlacedBlockPositions = true;
            class_1269 interactionResult = gameMode.method_2896(localPlayer, interactionHand, hitResult);
            collectingPlacedBlockPositions = false;
            if (interactionResult.method_23665()) {
               if (!swung.value && VersionUtils.shouldSwing(interactionResult)) {
                  swung.value = true;
                  VersionUtils.helperLivingEntitySwing(localPlayer, class_1268.field_5808, Dummy.DEFAULT, false);
               }

               return fastPlaceDisabledTimer == 0;
            }

            if (fastPlaceDisabledTimer > 0) {
               return false;
            }
         }

         return true;
      } else {
         return true;
      }
   }

   private record TriedHit(class_2338 pos, class_2350 direction) {
   }
}
