package com.moulberry.axiom.pather;

import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.rasterization.Rasterization3D;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiomclientapi.funcinterfaces.TriIntConsumer;
import java.util.Arrays;
import java.util.Comparator;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;

public class ToolPatherPoint implements com.moulberry.axiomclientapi.pathers.ToolPatherPoint {
   private class_243 lastPosition = null;
   private class_243 lastLookDirection = null;
   public boolean includeNonSolid;
   public boolean includeFluids;
   private static final class_2351[][][] AXIS_PERMUTATIONS = computeAxisPermutationArray();
   private static final class_2351[][] AXIS_PERMUTATIONS_NO_X_PRIO_Y = new class_2351[][]{
      {class_2351.field_11052, class_2351.field_11051}, {class_2351.field_11051, class_2351.field_11052}
   };
   private static final class_2351[][] AXIS_PERMUTATIONS_NO_X_PRIO_Z = new class_2351[][]{
      {class_2351.field_11051, class_2351.field_11052}, {class_2351.field_11052, class_2351.field_11051}
   };
   private static final class_2351[][] AXIS_PERMUTATIONS_NO_Y_PRIO_X = new class_2351[][]{
      {class_2351.field_11048, class_2351.field_11051}, {class_2351.field_11051, class_2351.field_11048}
   };
   private static final class_2351[][] AXIS_PERMUTATIONS_NO_Y_PRIO_Z = new class_2351[][]{
      {class_2351.field_11051, class_2351.field_11048}, {class_2351.field_11048, class_2351.field_11051}
   };
   private static final class_2351[][] AXIS_PERMUTATIONS_NO_Z_PRIO_X = new class_2351[][]{
      {class_2351.field_11048, class_2351.field_11052}, {class_2351.field_11052, class_2351.field_11048}
   };
   private static final class_2351[][] AXIS_PERMUTATIONS_NO_Z_PRIO_Y = new class_2351[][]{
      {class_2351.field_11052, class_2351.field_11048}, {class_2351.field_11048, class_2351.field_11052}
   };

   public ToolPatherPoint(boolean includeNonSolid) {
      this.includeNonSolid = includeNonSolid;
      this.includeFluids = Tool.defaultIncludeFluids() && this.includeNonSolid;
   }

   public ToolPatherPoint() {
      this(true);
   }

   public void update(TriIntConsumer consumer) {
      class_1297 entity = class_310.method_1551().field_1724;
      if (entity != null && entity == class_310.method_1551().field_1719) {
         class_243 lookDirection = null;
         if (EditorUI.isActive()) {
            if (EditorUI.isMovingCamera()) {
               return;
            }

            lookDirection = EditorUI.getMouseLookVector();
         } else if (class_310.method_1551().field_1719 != null) {
            lookDirection = class_310.method_1551().field_1719.method_5720();
         }

         if (lookDirection != null) {
            class_243 start = entity.method_33571();
            if (this.lastLookDirection != null && this.lastPosition != null) {
               double dot = this.lastLookDirection.method_1026(lookDirection);
               double angleChange = Math.toDegrees(Math.acos(dot));
               int steps = 1;
               if (angleChange > 1.0) {
                  steps = (int)Math.ceil(angleChange);
               }

               for (int i = 1; i <= steps; i++) {
                  float f = (float)i / steps;
                  class_243 look = this.lastLookDirection.method_35590(lookDirection, f);
                  RayCaster.RaycastResult raycastResult = RayCaster.raycast(entity.method_37908(), start, look, false, this.includeFluids, this.includeNonSolid);
                  if (raycastResult != null) {
                     class_243 withinBlock = raycastResult.getPositionWithinBlock();
                     smartDDASkipFrom(entity.method_37908(), this.lastPosition, withinBlock, this.includeNonSolid, consumer);
                     this.lastPosition = withinBlock;
                  }
               }

               this.lastLookDirection = lookDirection;
            } else {
               RayCaster.RaycastResult raycastResult = RayCaster.raycast(
                  entity.method_37908(), start, lookDirection, false, this.includeFluids, this.includeNonSolid
               );
               if (raycastResult != null) {
                  this.lastLookDirection = lookDirection;
                  this.lastPosition = raycastResult.getPositionWithinBlock();
                  consumer.accept(raycastResult.blockPos().method_10263(), raycastResult.blockPos().method_10264(), raycastResult.blockPos().method_10260());
               }
            }
         }
      }
   }

   public static void smartDDASkipFrom(class_1937 world, class_243 from, class_243 to, boolean includeNonSolid, TriIntConsumer consumer) {
      int fromX = (int)Math.floor(from.field_1352);
      int fromY = (int)Math.floor(from.field_1351);
      int fromZ = (int)Math.floor(from.field_1350);
      int toX = (int)Math.floor(to.field_1352);
      int toY = (int)Math.floor(to.field_1351);
      int toZ = (int)Math.floor(to.field_1350);
      if (fromX != toX || fromY != toY || fromZ != toZ) {
         int dx = Math.abs(toX - fromX);
         int dy = Math.abs(toY - fromY);
         int dz = Math.abs(toZ - fromZ);
         if (dx + dy + dz == 1) {
            consumer.accept(toX, toY, toZ);
         } else {
            if (dx <= 1 && dy <= 1 && dz <= 1) {
               class_243 ray = to.method_1020(from).method_1029();
               double deltaDistX = Math.abs(1.0 / ray.field_1352);
               double deltaDistY = Math.abs(1.0 / ray.field_1351);
               double deltaDistZ = Math.abs(1.0 / ray.field_1350);
               double sideDistX = (ray.field_1352 > 0.0 ? 1.0 - from.field_1352 + fromX : from.field_1352 - fromX) * deltaDistX;
               double sideDistY = (ray.field_1351 > 0.0 ? 1.0 - from.field_1351 + fromY : from.field_1351 - fromY) * deltaDistY;
               double sideDistZ = (ray.field_1350 > 0.0 ? 1.0 - from.field_1350 + fromZ : from.field_1350 - fromZ) * deltaDistZ;
               if (Double.isNaN(sideDistX)) {
                  sideDistX = Double.POSITIVE_INFINITY;
               }

               if (Double.isNaN(sideDistY)) {
                  sideDistY = Double.POSITIVE_INFINITY;
               }

               if (Double.isNaN(sideDistZ)) {
                  sideDistZ = Double.POSITIVE_INFINITY;
               }

               class_2339 mutableBlockPos = new class_2339();
               class_2351[][] axisPermutations;
               if (dx == 0) {
                  if (sideDistY < sideDistZ) {
                     axisPermutations = AXIS_PERMUTATIONS_NO_X_PRIO_Y;
                  } else {
                     axisPermutations = AXIS_PERMUTATIONS_NO_X_PRIO_Z;
                  }
               } else if (dy == 0) {
                  if (sideDistX < sideDistZ) {
                     axisPermutations = AXIS_PERMUTATIONS_NO_Y_PRIO_X;
                  } else {
                     axisPermutations = AXIS_PERMUTATIONS_NO_Y_PRIO_Z;
                  }
               } else if (dz == 0) {
                  if (sideDistX < sideDistY) {
                     axisPermutations = AXIS_PERMUTATIONS_NO_Z_PRIO_X;
                  } else {
                     axisPermutations = AXIS_PERMUTATIONS_NO_Z_PRIO_Y;
                  }
               } else {
                  axisPermutations = AXIS_PERMUTATIONS[calculatePriorityIndex(sideDistX, sideDistY, sideDistZ)];
               }

               for (class_2351[] axisPermutation : axisPermutations) {
                  int x = fromX;
                  int y = fromY;
                  int z = fromZ;

                  for (class_2351 axis : axisPermutation) {
                     switch (axis) {
                        case field_11048:
                           x = toX;
                           break;
                        case field_11052:
                           y = toY;
                           break;
                        case field_11051:
                           z = toZ;
                     }

                     if (x == toX && y == toY && z == toZ) {
                        x = fromX;
                        y = fromY;
                        z = fromZ;

                        for (class_2351 axis2 : axisPermutation) {
                           switch (axis2) {
                              case field_11048:
                                 x = toX;
                                 break;
                              case field_11052:
                                 y = toY;
                                 break;
                              case field_11051:
                                 z = toZ;
                           }

                           consumer.accept(x, y, z);
                        }

                        return;
                     }

                     class_2680 blockState = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                     if (blockState.method_26215() || !includeNonSolid && blockState.method_45474()) {
                        break;
                     }
                  }
               }
            }

            Rasterization3D.ddaSkipFrom(from, to, consumer);
         }
      }
   }

   private static class_2351[][][] computeAxisPermutationArray() {
      class_2351[][] axes = new class_2351[][]{
         {class_2351.field_11048, class_2351.field_11052, class_2351.field_11051},
         {class_2351.field_11048, class_2351.field_11051, class_2351.field_11052},
         {class_2351.field_11052, class_2351.field_11048, class_2351.field_11051},
         {class_2351.field_11052, class_2351.field_11051, class_2351.field_11048},
         {class_2351.field_11051, class_2351.field_11048, class_2351.field_11052},
         {class_2351.field_11051, class_2351.field_11052, class_2351.field_11048}
      };
      class_2351[][][] allAxisByPriority = new class_2351[6][][];

      for (int prio = 0; prio < 6; prio++) {
         class_2351[][] sortedAxes = Arrays.copyOf(axes, 6);
         class_2351[] order = axes[prio];
         Arrays.sort(sortedAxes, Comparator.comparingInt(triple -> {
            int priority = 0;
            if (triple[0] == order[0]) {
               priority -= 1000;
            } else if (triple[0] == order[1]) {
               priority -= 100;
            }

            if (triple[1] == order[0]) {
               priority -= 10;
            } else if (triple[1] == order[1]) {
               priority--;
            }

            return priority;
         }));
         allAxisByPriority[prio] = sortedAxes;
      }

      return allAxisByPriority;
   }

   private static int calculatePriorityIndex(double sideDistX, double sideDistY, double sideDistZ) {
      if (sideDistX < sideDistY && sideDistX < sideDistZ) {
         return sideDistY < sideDistZ ? 0 : 1;
      } else if (sideDistY < sideDistZ) {
         return sideDistX < sideDistZ ? 2 : 3;
      } else {
         return sideDistX < sideDistY ? 4 : 5;
      }
   }
}
