package com.moulberry.axiom.operations;

import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.collections.Position2ObjectMap;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.utils.IntWrapper;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.world_modification.BlockBuffer;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public class FillNearestOperation {
   private static final class_2680 AIR = class_2246.field_10124.method_9564();

   public static void fillNearest() {
      SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
      if (selectionBuffer instanceof SelectionBuffer.AABB aabb) {
         fillNearestAABB(aabb);
      } else if (selectionBuffer instanceof SelectionBuffer.Set set) {
         fillNearestSet(set);
      }
   }

   private static void fillNearestAABB(SelectionBuffer.AABB aabb) {
      class_638 world = class_310.method_1551().field_1687;
      if (world != null) {
         int minX = aabb.min().method_10263();
         int minY = aabb.min().method_10264();
         int minZ = aabb.min().method_10260();
         int maxX = aabb.max().method_10263();
         int maxY = aabb.max().method_10264();
         int maxZ = aabb.max().method_10260();
         minY = Math.max(world.method_31607(), minY);
         maxY = Math.min(world.method_31600() - 1, maxY);
         Position2ObjectMap<FillNearestOperation.PropagateData> propagateDataMap = new Position2ObjectMap<>(k -> new FillNearestOperation.PropagateData[4096]);
         LongArrayFIFOQueue propagateQueue = new LongArrayFIFOQueue();
         class_2339 mutableBlockPos = new class_2339();

         for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
               class_2680 maxBlock = world.method_8320(mutableBlockPos.method_10103(x, maxY + 1, z));
               if (!maxBlock.method_26215()) {
                  FillNearestOperation.PropagateDataBlock maxPropagateDataBlock = new FillNearestOperation.PropagateDataBlock(
                     class_2338.method_10064(x, maxY + 1, z), maxBlock
                  );
                  initialPropagateTo(world, x, maxY, z, mutableBlockPos, propagateDataMap, propagateQueue, maxPropagateDataBlock);
               }

               class_2680 minBlock = world.method_8320(mutableBlockPos.method_10103(x, minY - 1, z));
               if (!minBlock.method_26215()) {
                  FillNearestOperation.PropagateDataBlock minPropagateDataBlock = new FillNearestOperation.PropagateDataBlock(
                     class_2338.method_10064(x, minY - 1, z), minBlock
                  );
                  initialPropagateTo(world, x, minY, z, mutableBlockPos, propagateDataMap, propagateQueue, minPropagateDataBlock);
               }
            }
         }

         for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
               class_2680 maxBlock = world.method_8320(mutableBlockPos.method_10103(x, y, maxZ + 1));
               if (!maxBlock.method_26215()) {
                  FillNearestOperation.PropagateDataBlock maxPropagateDataBlock = new FillNearestOperation.PropagateDataBlock(
                     class_2338.method_10064(x, y, maxZ + 1), maxBlock
                  );
                  initialPropagateTo(world, x, y, maxZ, mutableBlockPos, propagateDataMap, propagateQueue, maxPropagateDataBlock);
               }

               class_2680 minBlock = world.method_8320(mutableBlockPos.method_10103(x, y, minZ - 1));
               if (!minBlock.method_26215()) {
                  FillNearestOperation.PropagateDataBlock minPropagateDataBlock = new FillNearestOperation.PropagateDataBlock(
                     class_2338.method_10064(x, y, minZ - 1), minBlock
                  );
                  initialPropagateTo(world, x, y, minZ, mutableBlockPos, propagateDataMap, propagateQueue, minPropagateDataBlock);
               }
            }
         }

         for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
               class_2680 maxBlock = world.method_8320(mutableBlockPos.method_10103(maxX + 1, y, z));
               if (!maxBlock.method_26215()) {
                  FillNearestOperation.PropagateDataBlock maxPropagateDataBlock = new FillNearestOperation.PropagateDataBlock(
                     class_2338.method_10064(maxX + 1, y, z), maxBlock
                  );
                  initialPropagateTo(world, maxX, y, z, mutableBlockPos, propagateDataMap, propagateQueue, maxPropagateDataBlock);
               }

               class_2680 minBlock = world.method_8320(mutableBlockPos.method_10103(minX - 1, y, z));
               if (!minBlock.method_26215()) {
                  FillNearestOperation.PropagateDataBlock minPropagateDataBlock = new FillNearestOperation.PropagateDataBlock(
                     class_2338.method_10064(minX - 1, y, z), minBlock
                  );
                  initialPropagateTo(world, minX, y, z, mutableBlockPos, propagateDataMap, propagateQueue, minPropagateDataBlock);
               }
            }
         }

         for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
               for (int y = minY; y <= maxY; y++) {
                  class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                  if (!block.method_26215()) {
                     FillNearestOperation.PropagateDataBlock propagateDataBlock = new FillNearestOperation.PropagateDataBlock(
                        class_2338.method_10064(x, y, z), block
                     );
                     propagateDataMap.put(x, y, z, new FillNearestOperation.PropagateData(0, null));
                     if (x < maxX) {
                        initialPropagateTo(world, x + 1, y, z, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                     }

                     if (x > minX) {
                        initialPropagateTo(world, x - 1, y, z, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                     }

                     if (y < maxY) {
                        initialPropagateTo(world, x, y + 1, z, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                     }

                     if (y > minY) {
                        initialPropagateTo(world, x, y - 1, z, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                     }

                     if (z < maxZ) {
                        initialPropagateTo(world, x, y, z + 1, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                     }

                     if (z > minZ) {
                        initialPropagateTo(world, x, y, z - 1, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                     }
                  }
               }
            }
         }

         while (!propagateQueue.isEmpty()) {
            long pos = propagateQueue.dequeueLong();
            int x = class_2338.method_10061(pos);
            int y = class_2338.method_10071(pos);
            int z = class_2338.method_10083(pos);
            FillNearestOperation.PropagateData propagateData = propagateDataMap.get(x, y, z);
            propagateData.queued = false;
            if (x < maxX) {
               propagateTo(x + 1, y, z, propagateDataMap, propagateQueue, propagateData.blocks);
            }

            if (x > minX) {
               propagateTo(x - 1, y, z, propagateDataMap, propagateQueue, propagateData.blocks);
            }

            if (y < maxY) {
               propagateTo(x, y + 1, z, propagateDataMap, propagateQueue, propagateData.blocks);
            }

            if (y > minY) {
               propagateTo(x, y - 1, z, propagateDataMap, propagateQueue, propagateData.blocks);
            }

            if (z < maxZ) {
               propagateTo(x, y, z + 1, propagateDataMap, propagateQueue, propagateData.blocks);
            }

            if (z > minZ) {
               propagateTo(x, y, z - 1, propagateDataMap, propagateQueue, propagateData.blocks);
            }
         }

         BlockBuffer setOperation = new BlockBuffer();
         BlockBuffer previousBlocksForUndo = new BlockBuffer();
         IntWrapper changeCount = new IntWrapper();
         propagateDataMap.forEachEntry((x, y, z, data) -> {
            if (data.blocks != null) {
               class_2680 blockState = data.blocks.get(0).blockState;
               setOperation.set(x, y, z, blockState);
               previousBlocksForUndo.set(x, y, z, AIR);
               changeCount.value++;
            }
         });
         if (changeCount.value != 0) {
            String countString = NumberFormat.getInstance().format(changeCount.value);
            String historyDescription = AxiomI18n.get("axiom.history_description.fill_nearest", countString);
            RegionHelper.pushBlockBufferChange(setOperation, aabb.center(), historyDescription, null);
         }
      }
   }

   private static void fillNearestSet(SelectionBuffer.Set set) {
      class_638 world = class_310.method_1551().field_1687;
      if (world != null) {
         Position2ObjectMap<FillNearestOperation.PropagateData> propagateDataMap = new Position2ObjectMap<>(k -> new FillNearestOperation.PropagateData[4096]);
         LongArrayFIFOQueue propagateQueue = new LongArrayFIFOQueue();
         class_2339 mutableBlockPos = new class_2339();
         ChunkedBooleanRegion region = set.selectionRegion;
         region.forEach(
            (x, y, z) -> {
               class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
               if (!block.method_26215()) {
                  FillNearestOperation.PropagateDataBlock propagateDataBlock = new FillNearestOperation.PropagateDataBlock(
                     class_2338.method_10064(x, y, z), block
                  );
                  propagateDataMap.put(x, y, z, new FillNearestOperation.PropagateData(0, null));
                  if (region.contains(x + 1, y, z)) {
                     initialPropagateTo(world, x + 1, y, z, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                  }

                  if (region.contains(x - 1, y, z)) {
                     initialPropagateTo(world, x - 1, y, z, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                  }

                  if (region.contains(x, y + 1, z)) {
                     initialPropagateTo(world, x, y + 1, z, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                  }

                  if (region.contains(x, y - 1, z)) {
                     initialPropagateTo(world, x, y - 1, z, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                  }

                  if (region.contains(x, y, z + 1)) {
                     initialPropagateTo(world, x, y, z + 1, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                  }

                  if (region.contains(x, y, z - 1)) {
                     initialPropagateTo(world, x, y, z - 1, mutableBlockPos, propagateDataMap, propagateQueue, propagateDataBlock);
                  }
               } else {
                  if (!region.contains(x + 1, y, z)) {
                     class_2680 neighbor = world.method_8320(mutableBlockPos.method_10103(x + 1, y, z));
                     if (!neighbor.method_26215()) {
                        FillNearestOperation.PropagateDataBlock propagateNeighbor = new FillNearestOperation.PropagateDataBlock(
                           class_2338.method_10064(x + 1, y, z), neighbor
                        );
                        initialPropagateToAssumeAir(x, y, z, propagateDataMap, propagateQueue, propagateNeighbor);
                        return;
                     }
                  }

                  if (!region.contains(x - 1, y, z)) {
                     class_2680 neighbor = world.method_8320(mutableBlockPos.method_10103(x - 1, y, z));
                     if (!neighbor.method_26215()) {
                        FillNearestOperation.PropagateDataBlock propagateNeighbor = new FillNearestOperation.PropagateDataBlock(
                           class_2338.method_10064(x - 1, y, z), neighbor
                        );
                        initialPropagateToAssumeAir(x, y, z, propagateDataMap, propagateQueue, propagateNeighbor);
                        return;
                     }
                  }

                  if (!region.contains(x, y + 1, z)) {
                     class_2680 neighbor = world.method_8320(mutableBlockPos.method_10103(x, y + 1, z));
                     if (!neighbor.method_26215()) {
                        FillNearestOperation.PropagateDataBlock propagateNeighbor = new FillNearestOperation.PropagateDataBlock(
                           class_2338.method_10064(x, y + 1, z), neighbor
                        );
                        initialPropagateToAssumeAir(x, y, z, propagateDataMap, propagateQueue, propagateNeighbor);
                        return;
                     }
                  }

                  if (!region.contains(x, y - 1, z)) {
                     class_2680 neighbor = world.method_8320(mutableBlockPos.method_10103(x, y - 1, z));
                     if (!neighbor.method_26215()) {
                        FillNearestOperation.PropagateDataBlock propagateNeighbor = new FillNearestOperation.PropagateDataBlock(
                           class_2338.method_10064(x, y - 1, z), neighbor
                        );
                        initialPropagateToAssumeAir(x, y, z, propagateDataMap, propagateQueue, propagateNeighbor);
                        return;
                     }
                  }

                  if (!region.contains(x, y, z + 1)) {
                     class_2680 neighbor = world.method_8320(mutableBlockPos.method_10103(x, y, z + 1));
                     if (!neighbor.method_26215()) {
                        FillNearestOperation.PropagateDataBlock propagateNeighbor = new FillNearestOperation.PropagateDataBlock(
                           class_2338.method_10064(x, y, z + 1), neighbor
                        );
                        initialPropagateToAssumeAir(x, y, z, propagateDataMap, propagateQueue, propagateNeighbor);
                        return;
                     }
                  }

                  if (!region.contains(x, y, z - 1)) {
                     class_2680 neighbor = world.method_8320(mutableBlockPos.method_10103(x, y, z - 1));
                     if (!neighbor.method_26215()) {
                        FillNearestOperation.PropagateDataBlock propagateNeighbor = new FillNearestOperation.PropagateDataBlock(
                           class_2338.method_10064(x, y, z - 1), neighbor
                        );
                        initialPropagateToAssumeAir(x, y, z, propagateDataMap, propagateQueue, propagateNeighbor);
                     }
                  }
               }
            }
         );

         while (!propagateQueue.isEmpty()) {
            long pos = propagateQueue.dequeueLong();
            int x = class_2338.method_10061(pos);
            int y = class_2338.method_10071(pos);
            int z = class_2338.method_10083(pos);
            FillNearestOperation.PropagateData propagateData = propagateDataMap.get(x, y, z);
            propagateData.queued = false;
            if (region.contains(x + 1, y, z)) {
               propagateTo(x + 1, y, z, propagateDataMap, propagateQueue, propagateData.blocks);
            }

            if (region.contains(x - 1, y, z)) {
               propagateTo(x - 1, y, z, propagateDataMap, propagateQueue, propagateData.blocks);
            }

            if (region.contains(x, y + 1, z)) {
               propagateTo(x, y + 1, z, propagateDataMap, propagateQueue, propagateData.blocks);
            }

            if (region.contains(x, y - 1, z)) {
               propagateTo(x, y - 1, z, propagateDataMap, propagateQueue, propagateData.blocks);
            }

            if (region.contains(x, y, z + 1)) {
               propagateTo(x, y, z + 1, propagateDataMap, propagateQueue, propagateData.blocks);
            }

            if (region.contains(x, y, z - 1)) {
               propagateTo(x, y, z - 1, propagateDataMap, propagateQueue, propagateData.blocks);
            }
         }

         BlockBuffer setOperation = new BlockBuffer();
         BlockBuffer previousBlocksForUndo = new BlockBuffer();
         IntWrapper changeCount = new IntWrapper();
         propagateDataMap.forEachEntry((x, y, z, data) -> {
            if (data.blocks != null) {
               class_2680 blockState = data.blocks.get(0).blockState;
               setOperation.set(x, y, z, blockState);
               previousBlocksForUndo.set(x, y, z, AIR);
               changeCount.value++;
            }
         });
         if (changeCount.value != 0) {
            String countString = NumberFormat.getInstance().format(changeCount.value);
            String historyDescription = AxiomI18n.get("axiom.history_description.fill_nearest", countString);
            RegionHelper.pushBlockBufferChange(setOperation, set.center(), historyDescription, null);
         }
      }
   }

   private static void initialPropagateTo(
      class_1937 level,
      int x,
      int y,
      int z,
      class_2339 mutableBlockPos,
      Position2ObjectMap<FillNearestOperation.PropagateData> propagateDataMap,
      LongArrayFIFOQueue propagateQueue,
      FillNearestOperation.PropagateDataBlock propagateDataBlock
   ) {
      class_2680 state = level.method_8320(mutableBlockPos.method_10103(x, y, z));
      if (state.method_26215()) {
         FillNearestOperation.PropagateData propagateData = propagateDataMap.get(x, y, z);
         if (propagateData == null) {
            List<FillNearestOperation.PropagateDataBlock> list = new ArrayList<>();
            list.add(propagateDataBlock);
            propagateData = new FillNearestOperation.PropagateData(1, list);
            propagateData.queued = true;
            propagateDataMap.put(x, y, z, propagateData);
            propagateQueue.enqueue(class_2338.method_10064(x, y, z));
         } else if (propagateData.minDistanceSq != 0) {
            propagateData.blocks.add(propagateDataBlock);
         }
      }
   }

   private static void initialPropagateToAssumeAir(
      int x,
      int y,
      int z,
      Position2ObjectMap<FillNearestOperation.PropagateData> propagateDataMap,
      LongArrayFIFOQueue propagateQueue,
      FillNearestOperation.PropagateDataBlock propagateDataBlock
   ) {
      FillNearestOperation.PropagateData propagateData = propagateDataMap.get(x, y, z);
      if (propagateData == null) {
         List<FillNearestOperation.PropagateDataBlock> list = new ArrayList<>();
         list.add(propagateDataBlock);
         propagateData = new FillNearestOperation.PropagateData(1, list);
         propagateData.queued = true;
         propagateDataMap.put(x, y, z, propagateData);
         propagateQueue.enqueue(class_2338.method_10064(x, y, z));
      } else if (propagateData.minDistanceSq != 0) {
         propagateData.blocks.add(propagateDataBlock);
      }
   }

   private static void propagateTo(
      int x,
      int y,
      int z,
      Position2ObjectMap<FillNearestOperation.PropagateData> propagateDataMap,
      LongArrayFIFOQueue propagateQueue,
      List<FillNearestOperation.PropagateDataBlock> blocks
   ) {
      FillNearestOperation.PropagateData propagateData = propagateDataMap.get(x, y, z);
      if (propagateData == null || propagateData.minDistanceSq != 0) {
         int minDistanceSq = Integer.MAX_VALUE;
         FillNearestOperation.PropagateDataBlock minPropagate = null;

         for (FillNearestOperation.PropagateDataBlock block : blocks) {
            int dx = class_2338.method_10061(block.origin) - x;
            int dy = class_2338.method_10071(block.origin) - y;
            int dz = class_2338.method_10083(block.origin) - z;
            int distanceSq = dx * dx + dy * dy + dz * dz;
            if (distanceSq < minDistanceSq) {
               minDistanceSq = distanceSq;
               minPropagate = block;
            }
         }

         if (propagateData == null) {
            List<FillNearestOperation.PropagateDataBlock> list = new ArrayList<>();
            list.add(minPropagate);
            propagateData = new FillNearestOperation.PropagateData(minDistanceSq, list);
            propagateData.queued = true;
            propagateDataMap.put(x, y, z, propagateData);
            propagateQueue.enqueue(class_2338.method_10064(x, y, z));
         } else if (minDistanceSq < propagateData.minDistanceSq) {
            propagateData.minDistanceSq = minDistanceSq;
            propagateData.blocks.clear();
            propagateData.blocks.add(minPropagate);
            if (!propagateData.queued) {
               propagateQueue.enqueue(class_2338.method_10064(x, y, z));
               propagateData.queued = true;
            }
         } else if (minDistanceSq == propagateData.minDistanceSq) {
            propagateData.blocks.add(minPropagate);
         }
      }
   }

   private static final class PropagateData {
      private int minDistanceSq;
      private boolean queued = false;
      private final List<FillNearestOperation.PropagateDataBlock> blocks;

      PropagateData(int minDistanceSq, List<FillNearestOperation.PropagateDataBlock> blocks) {
         this.minDistanceSq = minDistanceSq;
         this.blocks = blocks;
      }
   }

   private record PropagateDataBlock(long origin, class_2680 blockState) {
   }
}
