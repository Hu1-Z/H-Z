package com.moulberry.axiom.pather;

import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.collections.Position2dToIntMap;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.utils.BlockHelper;
import com.moulberry.axiom.utils.BooleanWrapper;
import com.moulberry.axiomclientapi.funcinterfaces.TriIntConsumer;
import com.moulberry.axiomclientapi.pathers.BallShape;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2335;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2350.class_2352;

public class ToolPatherSurface implements com.moulberry.axiomclientapi.pathers.ToolPatherUnique {
   private final int[] sphere;
   private final int[][] cardinal;
   private final Position2dToIntMap heightMap = new Position2dToIntMap(Integer.MIN_VALUE);
   private final PositionSet checked = new PositionSet();
   private MaskContext maskContext = null;
   private class_2339 lastBlockPosition = null;
   private class_243 lastPosition = null;
   private class_243 lastLookDirection = null;
   private final MaskElement maskElement;
   private final int surfaceDirection;
   private final class_2335 axisCycle;
   private final class_2335 axisCycleInverse;

   public ToolPatherSurface(int radius, BallShape ballShape, MaskElement mask, class_2350 direction) {
      radius = Math.max(0, radius);
      this.maskElement = mask;
      this.surfaceDirection = direction.method_10171() == class_2352.field_11060 ? -1 : 1;
      this.axisCycle = class_2335.method_10057(direction.method_10166(), class_2351.field_11052);
      this.axisCycleInverse = this.axisCycle.method_10055();
      IntList sphere = new IntArrayList();
      List<IntList> cardinal = List.of(new IntArrayList(), new IntArrayList(), new IntArrayList(), new IntArrayList());
      float radiusSq = (radius + 0.5F) * (radius + 0.5F);

      for (int x = -radius; x <= radius; x++) {
         for (int z = -radius; z <= radius; z++) {
            for (int y = radius; y >= 0; y--) {
               float distanceSq = ballShape.distanceSq(x, y, z);
               if (distanceSq <= radiusSq) {
                  sphere.add(x);
                  sphere.add(y);
                  sphere.add(z);
                  if (x <= 0) {
                     IntList list = cardinal.get(0);
                     list.add(x);
                     list.add(y);
                     list.add(z);
                  }

                  if (z <= 0) {
                     IntList list = cardinal.get(1);
                     list.add(x);
                     list.add(y);
                     list.add(z);
                  }

                  if (x >= 0) {
                     IntList list = cardinal.get(2);
                     list.add(x);
                     list.add(y);
                     list.add(z);
                  }

                  if (z >= 0) {
                     IntList list = cardinal.get(3);
                     list.add(x);
                     list.add(y);
                     list.add(z);
                  }
                  break;
               }
            }
         }
      }

      this.sphere = sphere.toIntArray();
      this.cardinal = new int[4][];

      for (int i = 0; i < 4; i++) {
         this.cardinal[i] = cardinal.get(i).toIntArray();
      }
   }

   public boolean update(TriIntConsumer consumer) {
      class_1297 entity = class_310.method_1551().field_1724;
      if (entity != null && entity == class_310.method_1551().field_1719) {
         class_243 lookDirection = null;
         if (EditorUI.isActive()) {
            if (EditorUI.isMovingCamera()) {
               return false;
            }

            lookDirection = EditorUI.getMouseLookVector();
         } else if (class_310.method_1551().field_1719 != null) {
            lookDirection = class_310.method_1551().field_1719.method_5720();
         }

         if (lookDirection == null) {
            return false;
         }

         class_243 start = entity.method_33571();
         boolean includeFluids = Tool.defaultIncludeFluids();
         class_1937 level = entity.method_37908();
         if (this.maskContext == null) {
            this.maskContext = new MaskContext(level);
         }

         int xo = this.axisCycleInverse.method_10056(0, this.surfaceDirection, 0, class_2351.field_11048);
         int yo = this.axisCycleInverse.method_10056(0, this.surfaceDirection, 0, class_2351.field_11052);
         int zo = this.axisCycleInverse.method_10056(0, this.surfaceDirection, 0, class_2351.field_11051);
         if (this.lastLookDirection != null && this.lastBlockPosition != null) {
            BooleanWrapper changed = new BooleanWrapper(false);
            double dot = this.lastLookDirection.method_1026(lookDirection);
            double angleChange = Math.toDegrees(Math.acos(dot));
            int steps = 1;
            if (angleChange > 1.0) {
               steps = (int)Math.ceil(angleChange);
            }

            for (int i = 1; i <= steps; i++) {
               float f = (float)i / steps;
               class_243 look = this.lastLookDirection.method_35590(lookDirection, f);
               RayCaster.RaycastResult raycastResult = RayCaster.raycast(level, start, look, false, includeFluids, false);
               if (raycastResult != null) {
                  class_243 withinBlock = raycastResult.getPositionWithinBlock();
                  if (raycastResult.getBlockPos().equals(this.lastBlockPosition)) {
                     this.lastPosition = withinBlock;
                  } else {
                     ToolPatherPoint.smartDDASkipFrom(
                        level,
                        this.lastPosition,
                        withinBlock,
                        false,
                        (x, yx, z) -> {
                           int rawDx = x - this.lastBlockPosition.method_10263();
                           int rawDy = yx - this.lastBlockPosition.method_10264();
                           int rawDz = z - this.lastBlockPosition.method_10260();
                           int dx = this.axisCycleInverse.method_10056(rawDx, rawDy, rawDz, class_2351.field_11048);
                           int dy = this.axisCycleInverse.method_10056(rawDx, rawDy, rawDz, class_2351.field_11052);
                           int dz = this.axisCycleInverse.method_10056(rawDx, rawDy, rawDz, class_2351.field_11051);
                           int[] offsets;
                           if (dy != 0) {
                              offsets = this.sphere;
                           } else if (dx == 0) {
                              if (dz == 0) {
                                 return;
                              }

                              if (dz == 1) {
                                 offsets = this.cardinal[3];
                              } else {
                                 if (dz != -1) {
                                    throw new FaultyImplementationError("Not a direction: dx=" + dx + " dy=" + dy + " dz=" + dz);
                                 }

                                 offsets = this.cardinal[1];
                              }
                           } else {
                              if (dz != 0) {
                                 throw new FaultyImplementationError("Not a direction: dx=" + dx + " dy=" + dy + " dz=" + dz);
                              }

                              if (dx == 1) {
                                 offsets = this.cardinal[2];
                              } else {
                                 if (dx != -1) {
                                    throw new FaultyImplementationError("Not a direction: dx=" + dx + " dy=" + dy + " dz=" + dz);
                                 }

                                 offsets = this.cardinal[0];
                              }
                           }

                           for (int j = 0; j < offsets.length; j += 3) {
                              int a = offsets[j] + this.axisCycle.method_10056(x, yx, z, class_2351.field_11048);
                              int height = offsets[j + 1];
                              int c = offsets[j + 2] + this.axisCycle.method_10056(x, yx, z, class_2351.field_11051);
                              int lastB = this.axisCycle.method_10056(x, yx, z, class_2351.field_11052) * this.surfaceDirection;
                              int fromB = lastB - height;
                              int toB = lastB + height;
                              int oldBx = this.heightMap.get(a, c);
                              if (fromB < oldBx) {
                                 fromB = oldBx;
                              }

                              if (oldBx <= toB) {
                                 for (int bx = toB; bx >= fromB; bx--) {
                                    int x1x = this.axisCycleInverse.method_10056(a, bx * this.surfaceDirection, c, class_2351.field_11048);
                                    int y1x = this.axisCycleInverse.method_10056(a, bx * this.surfaceDirection, c, class_2351.field_11052);
                                    int z1x = this.axisCycleInverse.method_10056(a, bx * this.surfaceDirection, c, class_2351.field_11051);
                                    if (this.checked.add(x1x, y1x, z1x)) {
                                       this.maskContext.setPosition(x1x, y1x, z1x);
                                       if (this.maskContext.hasCollision()
                                          && !BlockHelper.hasCollision(this.maskContext.getBlockStateWithOffset(xo, yo, zo))
                                          && (this.maskElement == null || this.maskElement.test(this.maskContext))) {
                                          this.heightMap.put(a, c, bx);
                                          changed.value = true;
                                          consumer.accept(x1x, y1x, z1x);
                                          break;
                                       }
                                    }
                                 }
                              }
                           }

                           this.lastBlockPosition.method_10103(x, yx, z);
                        }
                     );
                     this.lastPosition = withinBlock;
                  }
               }
            }

            this.lastLookDirection = lookDirection;
            return changed.value;
         } else {
            RayCaster.RaycastResult raycastResult = RayCaster.raycast(level, start, lookDirection, false, includeFluids, false);
            if (raycastResult != null) {
               this.lastLookDirection = lookDirection;
               this.lastBlockPosition = raycastResult.getBlockPos().method_25503();
               this.lastPosition = raycastResult.getPositionWithinBlock();
               int x = this.lastBlockPosition.method_10263();
               int y = this.lastBlockPosition.method_10264();
               int z = this.lastBlockPosition.method_10260();

               for (int i = 0; i < this.sphere.length; i += 3) {
                  int a = this.sphere[i] + this.axisCycle.method_10056(x, y, z, class_2351.field_11048);
                  int height = this.sphere[i + 1];
                  int c = this.sphere[i + 2] + this.axisCycle.method_10056(x, y, z, class_2351.field_11051);
                  int lastB = this.axisCycle.method_10056(x, y, z, class_2351.field_11052) * this.surfaceDirection;
                  int fromB = lastB - height;
                  int toB = lastB + height;
                  int oldB = this.heightMap.get(a, c);
                  if (fromB < oldB) {
                     fromB = oldB;
                  }

                  if (oldB <= toB) {
                     for (int b = toB; b >= fromB; b--) {
                        int x1 = this.axisCycleInverse.method_10056(a, b * this.surfaceDirection, c, class_2351.field_11048);
                        int y1 = this.axisCycleInverse.method_10056(a, b * this.surfaceDirection, c, class_2351.field_11052);
                        int z1 = this.axisCycleInverse.method_10056(a, b * this.surfaceDirection, c, class_2351.field_11051);
                        if (this.checked.add(x1, y1, z1)) {
                           this.maskContext.setPosition(x1, y1, z1);
                           if (this.maskContext.hasCollision()
                              && !BlockHelper.hasCollision(this.maskContext.getBlockStateWithOffset(xo, yo, zo))
                              && (this.maskElement == null || this.maskElement.test(this.maskContext))) {
                              this.heightMap.put(a, c, b);
                              consumer.accept(x1, y1, z1);
                              break;
                           }
                        }
                     }
                  }
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }
}
