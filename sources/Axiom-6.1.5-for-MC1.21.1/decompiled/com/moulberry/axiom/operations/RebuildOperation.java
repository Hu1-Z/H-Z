package com.moulberry.axiom.operations;

import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.collections.Position2FloatMap;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.Dispatcher;
import it.unimi.dsi.fastutil.objects.ObjectHeapPriorityQueue;
import java.util.Comparator;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public class RebuildOperation {
   private static final Position2FloatMap priorityMap = new Position2FloatMap(Float.MAX_VALUE);
   private static final PositionSet processed = new PositionSet();
   private static final ObjectHeapPriorityQueue<RebuildOperation.QueueObject> queue = new ObjectHeapPriorityQueue(Comparator.comparingDouble(k -> k.priority));
   private static ChunkedBlockRegion rebuildRegion = null;
   private static double currentPriority = 0.0;
   private static RebuildOperation.RebuildParameters rebuildParameters = null;

   public static void rebuild(RebuildOperation.RebuildParameters parameters) {
      SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
      ChunkedBlockRegion region = new ChunkedBlockRegion();
      class_638 level = class_310.method_1551().field_1687;
      if (level != null) {
         ChunkedBlockRegion clear = new ChunkedBlockRegion();
         class_2339 mutableBlockPos = new class_2339();
         selectionBuffer.forEach((x, y, z) -> {
            class_2680 blockState = level.method_8320(mutableBlockPos.method_10103(x, y, z));
            if (blockState.method_26204() != class_2246.field_10243) {
               region.addBlockWithoutDirty(x, y, z, blockState);
               clear.addBlockWithoutDirty(x, y, z, class_2246.field_10124.method_9564());
            }
         });
         if (!region.isEmpty()) {
            RegionHelper.pushBlockRegionChange(clear, "Animated Rebuild");
            rebuild(region, parameters);
         }
      }
   }

   public static void resetRebuildState() {
      priorityMap.clear();
      queue.clear();
      processed.clear();
      rebuildRegion = null;
      rebuildParameters = null;
      currentPriority = 0.0;
   }

   private static void rebuild(ChunkedBlockRegion region, RebuildOperation.RebuildParameters parameters) {
      resetRebuildState();
      rebuildRegion = region;
      rebuildParameters = parameters;
      region.forEachEntry((xx, yx, zx, blockState) -> {
         if (blockState.method_26204() == class_2246.field_10465) {
            queue.enqueue(new RebuildOperation.QueueObject(xx, yx, zx, parameters.startDelay * 20.0F));
            priorityMap.put(xx, yx, zx, parameters.startDelay * 20.0F);
         }
      });
      if (queue.isEmpty()) {
         class_2338 min = region.min();
         class_2338 max = region.max();
         int x = Math.floorDiv(min.method_10263() + max.method_10263(), 2);
         int y = Math.floorDiv(min.method_10264() + max.method_10264(), 2);
         int z = Math.floorDiv(min.method_10260() + max.method_10260(), 2);
         queue.enqueue(new RebuildOperation.QueueObject(x, y, z, parameters.startDelay * 20.0F));
         priorityMap.put(x, y, z, parameters.startDelay * 20.0F);
      }
   }

   public static void tick() {
      if (rebuildRegion != null && rebuildParameters != null) {
         if (class_310.method_1551().field_1724 != null && class_310.method_1551().field_1687 != null) {
            while (!queue.isEmpty()) {
               RebuildOperation.QueueObject object = (RebuildOperation.QueueObject)queue.dequeue();
               if (!processed.contains(object.x, object.y, object.z)) {
                  queue.enqueue(object);
                  currentPriority++;
                  object = (RebuildOperation.QueueObject)queue.first();
                  if (rebuildParameters.maxDelay >= 0.0F && object.priority > currentPriority + rebuildParameters.maxDelay * 20.0F) {
                     currentPriority = object.priority - rebuildParameters.maxDelay * 20.0F;
                  }

                  BlockBuffer blockBuffer = null;

                  while (true) {
                     if (queue.isEmpty()) {
                        resetRebuildState();
                        break;
                     }

                     object = (RebuildOperation.QueueObject)queue.dequeue();
                     if (object.priority > currentPriority) {
                        queue.enqueue(object);
                        break;
                     }

                     if (processed.add(object.x, object.y, object.z)) {
                        class_2680 blockState = rebuildRegion.getBlockStateOrAir(object.x, object.y, object.z);

                        for (class_2350 direction : class_2350.values()) {
                           int neighborX = object.x + direction.method_10148();
                           int neighborY = object.y + direction.method_10164();
                           int neighborZ = object.z + direction.method_10165();
                           class_2680 neighbor = rebuildRegion.getBlockStateOrNull(neighborX, neighborY, neighborZ);
                           if (neighbor != null) {
                              float penalty;
                              if (neighbor.method_26215()) {
                                 penalty = rebuildParameters.airDelay * 20.0F;
                              } else if (neighbor.method_26204() == blockState.method_26204()) {
                                 penalty = rebuildParameters.sameBlockDelay * 20.0F;
                              } else {
                                 penalty = rebuildParameters.differentBlockDelay * 20.0F;
                              }

                              if (rebuildParameters.randomExtraDelay > 0.0F) {
                                 penalty += ThreadLocalRandom.current().nextFloat(rebuildParameters.randomExtraDelay * 20.0F);
                              }

                              if (direction.method_10164() != 0) {
                                 penalty *= rebuildParameters.verticalDelayMultiplier;
                              } else {
                                 penalty *= rebuildParameters.horizontalDelayMultiplier;
                              }

                              float priority = object.priority + penalty;
                              if (priority < priorityMap.get(neighborX, neighborY, neighborZ)) {
                                 priorityMap.put(neighborX, neighborY, neighborZ, priority);
                                 queue.enqueue(new RebuildOperation.QueueObject(neighborX, neighborY, neighborZ, priority));
                              }
                           }
                        }

                        if (blockState.method_26204() != class_2246.field_10465) {
                           if (blockBuffer == null) {
                              blockBuffer = new BlockBuffer();
                           }

                           blockBuffer.set(object.x, object.y, object.z, blockState);
                        }
                     }
                  }

                  if (blockBuffer != null) {
                     Dispatcher.apply(blockBuffer, false);
                  }

                  return;
               }
            }

            resetRebuildState();
         } else {
            resetRebuildState();
         }
      }
   }

   private record QueueObject(int x, int y, int z, float priority) {
   }

   public record RebuildParameters(
      float startDelay,
      float maxDelay,
      float airDelay,
      float sameBlockDelay,
      float differentBlockDelay,
      float randomExtraDelay,
      float horizontalDelayMultiplier,
      float verticalDelayMultiplier
   ) {
   }
}
