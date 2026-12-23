package com.moulberry.axiom.pather;

import com.moulberry.axiom.BuildConfig;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiomclientapi.funcinterfaces.TriIntConsumer;
import com.moulberry.axiomclientapi.pathers.BallShape;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_2350;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_2338.class_2339;
import org.jetbrains.annotations.Nullable;

public class ToolPatherUnique implements com.moulberry.axiomclientapi.pathers.ToolPatherUnique {
   private boolean realtimeUpdates;
   private final int[] sphere;
   private final int[][] cardinal;
   @Nullable
   private final PositionSet positions;
   @Nullable
   private final ChunkedBooleanRegion preview;
   private class_2339 lastBlockPosition = null;
   private class_243 lastPosition = null;
   private class_243 lastLookDirection = null;
   private boolean includeNonSolid = true;

   public ToolPatherUnique(int radius, BallShape ballShape) {
      this(radius, true, ballShape);
   }

   public ToolPatherUnique(int radius, boolean realtimeUpdates, BallShape ballShape) {
      this.realtimeUpdates = realtimeUpdates;
      if (realtimeUpdates) {
         this.positions = new PositionSet();
         this.preview = null;
      } else {
         this.positions = null;
         this.preview = new ChunkedBooleanRegion();
      }

      radius = Math.max(0, radius);
      IntList sphere = new IntArrayList();
      List<IntList> cardinal = List.of(new IntArrayList(), new IntArrayList(), new IntArrayList(), new IntArrayList(), new IntArrayList(), new IntArrayList());
      float radiusSq = (radius + 0.5F) * (radius + 0.5F);

      for (int x = -radius - 1; x <= radius + 1; x++) {
         for (int y = -radius - 1; y <= radius + 1; y++) {
            for (int z = -radius - 1; z <= radius + 1; z++) {
               float distanceSq = ballShape.distanceSq(x, y, z);
               if (distanceSq <= radiusSq) {
                  sphere.add(x);
                  sphere.add(y);
                  sphere.add(z);
               } else {
                  for (class_2350 direction : class_2350.values()) {
                     int x2 = x - direction.method_10148();
                     int y2 = y - direction.method_10164();
                     int z2 = z - direction.method_10165();
                     float distanceSq2 = ballShape.distanceSq(x2, y2, z2);
                     if (distanceSq2 <= radiusSq) {
                        IntList list = cardinal.get(direction.method_10146());
                        list.add(x2);
                        list.add(y2);
                        list.add(z2);
                     }
                  }
               }
            }
         }
      }

      this.sphere = sphere.toIntArray();
      this.cardinal = new int[6][];

      for (int i = 0; i < 6; i++) {
         this.cardinal[i] = cardinal.get(i).toIntArray();
      }
   }

   public boolean update(TriIntConsumer consumer) {
      class_1297 entity = class_310.method_1551().field_1724;
      if (entity == null || entity != class_310.method_1551().field_1719) {
         return false;
      }

      if (!EditorUI.isActive()) {
         return false;
      }

      if (EditorUI.isMovingCamera()) {
         return false;
      }

      class_243 currentLookDirection = EditorUI.getMouseLookVector();
      if (currentLookDirection == null) {
         return false;
      }

      class_243 start = entity.method_33571();
      boolean includeFluids = Tool.defaultIncludeFluids();
      if (this.lastLookDirection != null && this.lastBlockPosition != null) {
         int oldCount = this.preview != null ? this.preview.count() : this.positions.count();
         List<class_241> mousePositions = EditorUI.imguiWindower.getCapturedInterframeMousePositions();

         for (int mouseI = 0; mouseI < mousePositions.size(); mouseI++) {
            class_241 mousePosition = mousePositions.get(mouseI);
            class_243 lookDirection = EditorUI.getMouseLookVector(mousePosition.field_1343, mousePosition.field_1342);
            if (lookDirection != null) {
               double dot = this.lastLookDirection.method_1026(lookDirection);
               double angleChange = Math.toDegrees(Math.acos(dot));
               int steps = 1;
               if (angleChange > 1.0) {
                  steps = (int)Math.ceil(angleChange);
               }

               for (int i = 1; i <= steps; i++) {
                  float f = (float)i / steps;
                  class_243 look = this.lastLookDirection.method_35590(lookDirection, f);
                  RayCaster.RaycastResult raycastResult = RayCaster.raycast(entity.method_37908(), start, look, false, includeFluids, true);
                  if (raycastResult != null) {
                     class_243 withinBlock = raycastResult.getPositionWithinBlock();
                     if (raycastResult.getBlockPos().equals(this.lastBlockPosition)) {
                        this.lastPosition = withinBlock;
                     } else {
                        ToolPatherPoint.smartDDASkipFrom(entity.method_37908(), this.lastPosition, withinBlock, this.includeNonSolid, (x, y, z) -> {
                           int dx = x - this.lastBlockPosition.method_10263();
                           int dy = y - this.lastBlockPosition.method_10264();
                           int dz = z - this.lastBlockPosition.method_10260();
                           int[] offsets;
                           if (dx == 0) {
                              if (dy == 0) {
                                 if (dz == 0) {
                                    return;
                                 }

                                 if (dz == 1) {
                                    offsets = this.cardinal[3];
                                 } else {
                                    if (dz != -1) {
                                       throw new FaultyImplementationError("Not a direction: dx=" + dx + " dy=" + dy + " dz=" + dz);
                                    }

                                    offsets = this.cardinal[2];
                                 }
                              } else {
                                 if (dz != 0) {
                                    throw new FaultyImplementationError("Not a direction: dx=" + dx + " dy=" + dy + " dz=" + dz);
                                 }

                                 if (dy == 1) {
                                    offsets = this.cardinal[1];
                                 } else {
                                    if (dy != -1) {
                                       throw new FaultyImplementationError("Not a direction: dx=" + dx + " dy=" + dy + " dz=" + dz);
                                    }

                                    offsets = this.cardinal[0];
                                 }
                              }
                           } else {
                              if (dy != 0 || dz != 0) {
                                 throw new FaultyImplementationError("Not a direction: dx=" + dx + " dy=" + dy + " dz=" + dz);
                              }

                              if (dx == 1) {
                                 offsets = this.cardinal[5];
                              } else {
                                 if (dx != -1) {
                                    throw new FaultyImplementationError("Not a direction: dx=" + dx + " dy=" + dy + " dz=" + dz);
                                 }

                                 offsets = this.cardinal[4];
                              }
                           }

                           if (this.realtimeUpdates) {
                              if (this.positions == null) {
                                 throw new FaultyImplementationError();
                              }

                              for (int j = 0; j < offsets.length; j += 3) {
                                 int offsetX = offsets[j] + x;
                                 int offsetY = offsets[j + 1] + y;
                                 int offsetZ = offsets[j + 2] + z;
                                 if (this.positions.add(offsetX, offsetY, offsetZ)) {
                                    consumer.accept(offsetX, offsetY, offsetZ);
                                 }
                              }
                           } else {
                              if (this.preview == null) {
                                 throw new FaultyImplementationError();
                              }

                              for (int j = 0; j < offsets.length; j += 3) {
                                 int offsetX = offsets[j] + x;
                                 int offsetY = offsets[j + 1] + y;
                                 int offsetZ = offsets[j + 2] + z;
                                 this.preview.add(offsetX, offsetY, offsetZ);
                              }
                           }

                           this.lastBlockPosition.method_10103(x, y, z);
                        });
                        this.lastPosition = withinBlock;
                     }
                  }
               }

               this.lastLookDirection = lookDirection;
            }
         }

         int newCount = this.preview != null ? this.preview.count() : this.positions.count();
         if (BuildConfig.DEBUG && newCount < oldCount) {
            throw new FaultyImplementationError();
         } else {
            return newCount != oldCount;
         }
      } else if (BuildConfig.DEBUG && this.preview != null ? this.preview.count() == 0 : this.positions.isEmpty()) {
         RayCaster.RaycastResult raycastResult = RayCaster.raycast(
            entity.method_37908(), start, currentLookDirection, false, includeFluids, this.includeNonSolid
         );
         if (raycastResult != null) {
            this.lastLookDirection = currentLookDirection;
            this.lastBlockPosition = raycastResult.getBlockPos().method_25503();
            this.lastPosition = raycastResult.getPositionWithinBlock();
            if (this.realtimeUpdates) {
               if (this.positions == null) {
                  throw new FaultyImplementationError();
               }

               for (int i = 0; i < this.sphere.length; i += 3) {
                  int x = this.sphere[i] + this.lastBlockPosition.method_10263();
                  int y = this.sphere[i + 1] + this.lastBlockPosition.method_10264();
                  int z = this.sphere[i + 2] + this.lastBlockPosition.method_10260();
                  if (this.positions.add(x, y, z)) {
                     consumer.accept(x, y, z);
                  }
               }
            } else {
               if (this.preview == null) {
                  throw new FaultyImplementationError();
               }

               for (int i = 0; i < this.sphere.length; i += 3) {
                  int x = this.sphere[i] + this.lastBlockPosition.method_10263();
                  int y = this.sphere[i + 1] + this.lastBlockPosition.method_10264();
                  int z = this.sphere[i + 2] + this.lastBlockPosition.method_10260();
                  this.preview.add(x, y, z);
               }
            }
         }

         return true;
      } else {
         throw new FaultyImplementationError();
      }
   }

   public void finish(TriIntConsumer consumer) {
      if (!this.realtimeUpdates) {
         this.realtimeUpdates = true;
         if (this.preview == null) {
            throw new FaultyImplementationError();
         }

         this.preview.forEach(consumer);
      }
   }

   public void renderPreview(AxiomWorldRenderContext rc, int effects) {
      if (this.preview != null) {
         this.preview.render(rc, class_243.field_1353, effects);
      }
   }

   public void close() {
      if (this.preview != null) {
         this.preview.close();
      }
   }
}
