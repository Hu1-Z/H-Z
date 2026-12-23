package com.moulberry.axiom.clipboard;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ServerConfig;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.render.renderable.BoundingBoxStyle;
import com.moulberry.axiom.render.renderable.RenderableBoundingBox;
import com.moulberry.axiom.utils.IntWrapper;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.ClientBlockEntitySerializer;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import com.moulberry.axiom.world_modification.Dispatcher;
import com.moulberry.axiom.world_modification.HistoryEntry;
import com.moulberry.axiomclientapi.funcinterfaces.TriIntConsumer;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.UnaryOperator;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2818.class_2819;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface SelectionBuffer {
   SelectionBuffer.Empty EMPTY = new SelectionBuffer.Empty();

   int size();

   @Nullable
   class_2338 center();

   @Nullable
   class_2338 min();

   @Nullable
   class_2338 max();

   SelectionHistoryElement createHistoryElement();

   SelectionBuffer optimize();

   boolean contains(int var1, int var2, int var3);

   boolean isEmpty();

   SelectionBuffer modify(UnaryOperator<ChunkedBooleanRegion> var1, boolean var2);

   SelectionBuffer addAABB(class_2338 var1, class_2338 var2, boolean var3);

   SelectionBuffer subtractAABB(class_2338 var1, class_2338 var2, boolean var3);

   SelectionBuffer intersectAABB(class_2338 var1, class_2338 var2, boolean var3);

   SelectionBuffer addSet(PositionSet var1, boolean var2);

   SelectionBuffer subtractSet(PositionSet var1, boolean var2);

   SelectionBuffer intersectSet(PositionSet var1, boolean var2);

   SelectionBuffer move(int var1, int var2, int var3, boolean var4);

   default void callDelete() {
      this.callDelete(0);
   }

   void callDelete(int var1);

   CompletableFuture<SelectionBuffer.CopyResult> callCopy(boolean var1, boolean var2);

   void forEach(TriIntConsumer var1);

   void render(AxiomWorldRenderContext var1, boolean var2);

   default void close() {
   }

   default void pushActiveSelectionHistory(class_2338 oldCenter, int oldCount, SelectionHistoryElement oldElement) {
      int newCount = this.size();
      int selectionDelta = newCount - oldCount;
      SelectionHistoryElement newElement = this.createHistoryElement();
      String historyDescription;
      if (selectionDelta > 0) {
         if (oldCount == 0) {
            historyDescription = AxiomI18n.get("axiom.history_description.selected", NumberFormat.getInstance().format(newCount));
         } else {
            historyDescription = AxiomI18n.get("axiom.history_description.selected_additional", NumberFormat.getInstance().format(selectionDelta));
         }
      } else if (selectionDelta < 0) {
         if (newCount == 0) {
            historyDescription = AxiomI18n.get("axiom.history_description.deselected_all");
         } else {
            historyDescription = AxiomI18n.get("axiom.history_description.deselected", NumberFormat.getInstance().format(-selectionDelta));
         }
      } else {
         historyDescription = AxiomI18n.get("axiom.history_description.selected", NumberFormat.getInstance().format(newCount));
      }

      class_2338 center = this.center();
      if (center == null) {
         if (oldCenter == null) {
            return;
         }

         center = oldCenter;
      }

      Dispatcher.pushActiveSelection(new HistoryEntry<>(newElement, oldElement, center, historyDescription, 0));
   }

   static boolean addAABBToBooleanRegion(ChunkedBooleanRegion selectionRegion, class_2338 min, class_2338 max) {
      boolean changed = false;
      int minX = min.method_10263();
      int minY = min.method_10264();
      int minZ = min.method_10260();
      int maxX = max.method_10263();
      int maxY = max.method_10264();
      int maxZ = max.method_10260();

      for (int x = minX; x <= maxX; x++) {
         for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
               changed |= selectionRegion.add(x, y, z);
            }
         }
      }

      return changed;
   }

   final class AABB implements SelectionBuffer {
      private final class_2338 min;
      private final class_2338 max;
      private final RenderableBoundingBox renderableBoundingBox = new RenderableBoundingBox();

      public AABB(class_2338 min, class_2338 max) {
         if (min.method_10263() <= max.method_10263() && min.method_10264() <= max.method_10264() && min.method_10260() <= max.method_10260()) {
            this.min = min.method_10062();
            this.max = max.method_10062();
         } else {
            int minX = Math.min(min.method_10263(), max.method_10263());
            int minY = Math.min(min.method_10264(), max.method_10264());
            int minZ = Math.min(min.method_10260(), max.method_10260());
            int maxX = Math.max(min.method_10263(), max.method_10263());
            int maxY = Math.max(min.method_10264(), max.method_10264());
            int maxZ = Math.max(min.method_10260(), max.method_10260());
            this.min = new class_2338(minX, minY, minZ);
            this.max = new class_2338(maxX, maxY, maxZ);
         }
      }

      @Override
      public boolean equals(Object o) {
         return !(o instanceof SelectionBuffer.AABB aabb) ? false : this.min.equals(aabb.min) && this.max.equals(aabb.max);
      }

      @Override
      public int hashCode() {
         int result = this.min.hashCode();
         return 31 * result + this.max.hashCode();
      }

      @Override
      public void close() {
         this.renderableBoundingBox.clear();
      }

      @Override
      public int size() {
         return (this.max.method_10263() - this.min.method_10263() + 1)
            * (this.max.method_10264() - this.min.method_10264() + 1)
            * (this.max.method_10260() - this.min.method_10260() + 1);
      }

      @Override
      public class_2338 center() {
         return new class_2338(
            Math.floorDiv(this.max.method_10263() + this.min.method_10263(), 2),
            Math.floorDiv(this.max.method_10264() + this.min.method_10264(), 2),
            Math.floorDiv(this.max.method_10260() + this.min.method_10260(), 2)
         );
      }

      @Override
      public class_2338 min() {
         return this.min;
      }

      @Override
      public class_2338 max() {
         return this.max;
      }

      @Override
      public SelectionHistoryElement createHistoryElement() {
         return new SelectionHistoryElement.AABB(this.min, this.max);
      }

      @Override
      public boolean contains(int x, int y, int z) {
         return x >= this.min.method_10263()
            && x <= this.max.method_10263()
            && y >= this.min.method_10264()
            && y <= this.max.method_10264()
            && z >= this.min.method_10260()
            && z <= this.max.method_10260();
      }

      @Override
      public boolean isEmpty() {
         return false;
      }

      @Override
      public SelectionBuffer modify(UnaryOperator<ChunkedBooleanRegion> consumer, boolean history) {
         ChunkedBooleanRegion selectionRegion = new ChunkedBooleanRegion();
         SelectionBuffer.addAABBToBooleanRegion(selectionRegion, this.min, this.max);
         return new SelectionBuffer.Set(selectionRegion).modify(consumer, history);
      }

      @Override
      public SelectionBuffer addAABB(class_2338 min, class_2338 max, boolean history) {
         if (aabbCompletelyOverlapsAabb(this.min, this.max, min, max)) {
            return this;
         }

         if (aabbCompletelyOverlapsAabb(min, max, this.min, this.max)) {
            SelectionBuffer buffer = new SelectionBuffer.AABB(min, max);
            if (history) {
               buffer.pushActiveSelectionHistory(this.center(), this.size(), this.createHistoryElement());
            }

            return buffer;
         } else {
            if (min.method_10263() == this.min.method_10263() && max.method_10263() == this.max.method_10263()) {
               if (min.method_10264() == this.min.method_10264() && max.method_10264() == this.max.method_10264()) {
                  if (areLineSegmentsContinuous(min.method_10260(), max.method_10260(), this.min.method_10260(), this.max.method_10260())) {
                     SelectionBuffer buffer = new SelectionBuffer.AABB(
                        new class_2338(min.method_10263(), min.method_10264(), Math.min(min.method_10260(), this.min.method_10260())),
                        new class_2338(max.method_10263(), max.method_10264(), Math.max(max.method_10260(), this.max.method_10260()))
                     );
                     if (history) {
                        buffer.pushActiveSelectionHistory(this.center(), this.size(), this.createHistoryElement());
                     }

                     return buffer;
                  }
               } else if (min.method_10260() == this.min.method_10260()
                  && max.method_10260() == this.max.method_10260()
                  && areLineSegmentsContinuous(min.method_10264(), max.method_10264(), this.min.method_10264(), this.max.method_10264())) {
                  SelectionBuffer buffer = new SelectionBuffer.AABB(
                     new class_2338(min.method_10263(), Math.min(min.method_10264(), this.min.method_10264()), min.method_10260()),
                     new class_2338(max.method_10263(), Math.max(max.method_10264(), this.max.method_10264()), max.method_10260())
                  );
                  if (history) {
                     buffer.pushActiveSelectionHistory(this.center(), this.size(), this.createHistoryElement());
                  }

                  return buffer;
               }
            } else if (min.method_10264() == this.min.method_10264()
               && max.method_10264() == this.max.method_10264()
               && min.method_10260() == this.min.method_10260()
               && max.method_10260() == this.max.method_10260()
               && areLineSegmentsContinuous(min.method_10263(), max.method_10263(), this.min.method_10263(), this.max.method_10263())) {
               SelectionBuffer buffer = new SelectionBuffer.AABB(
                  new class_2338(Math.min(min.method_10263(), this.min.method_10263()), min.method_10264(), min.method_10260()),
                  new class_2338(Math.max(max.method_10263(), this.max.method_10263()), max.method_10264(), max.method_10260())
               );
               if (history) {
                  buffer.pushActiveSelectionHistory(this.center(), this.size(), this.createHistoryElement());
               }

               return buffer;
            }

            ChunkedBooleanRegion selectionRegion = new ChunkedBooleanRegion();
            SelectionBuffer.addAABBToBooleanRegion(selectionRegion, this.min, this.max);
            return new SelectionBuffer.Set(selectionRegion).addAABB(min, max, history);
         }
      }

      @Override
      public SelectionBuffer subtractAABB(class_2338 min, class_2338 max, boolean history) {
         if (!lineSegmentsIntersect(min.method_10263(), max.method_10263(), this.min.method_10263(), this.max.method_10263())) {
            return this;
         }

         if (!lineSegmentsIntersect(min.method_10264(), max.method_10264(), this.min.method_10264(), this.max.method_10264())) {
            return this;
         }

         if (!lineSegmentsIntersect(min.method_10260(), max.method_10260(), this.min.method_10260(), this.max.method_10260())) {
            return this;
         }

         boolean overlapsMinX = min.method_10263() <= this.min.method_10263();
         boolean overlapsMaxX = max.method_10263() >= this.max.method_10263();
         boolean completelyOverlapX = overlapsMinX && overlapsMaxX;
         boolean overlapsMinY = min.method_10264() <= this.min.method_10264();
         boolean overlapsMaxY = max.method_10264() >= this.max.method_10264();
         boolean completelyOverlapY = overlapsMinY && overlapsMaxY;
         boolean overlapsMinZ = min.method_10260() <= this.min.method_10260();
         boolean overlapsMaxZ = max.method_10260() >= this.max.method_10260();
         boolean completelyOverlapZ = overlapsMinZ && overlapsMaxZ;
         if (completelyOverlapX && completelyOverlapY && completelyOverlapZ) {
            if (history) {
               Dispatcher.clearActiveSelectionHistory();
            }

            return EMPTY;
         } else {
            class_2338 oldCenter = this.center();
            int oldCount = this.size();
            SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
            if ((overlapsMinX || overlapsMaxX) && completelyOverlapY && completelyOverlapZ) {
               int minX = this.min.method_10263();
               int maxX = this.max.method_10263();
               if (overlapsMinX) {
                  minX = max.method_10263() + 1;
               } else {
                  maxX = min.method_10263() - 1;
               }

               SelectionBuffer buffer = new SelectionBuffer.AABB(
                  new class_2338(minX, this.min.method_10264(), this.min.method_10260()),
                  new class_2338(maxX, this.max.method_10264(), this.max.method_10260())
               );
               if (history) {
                  buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
               }

               return buffer;
            } else if (completelyOverlapX && (overlapsMinY || overlapsMaxY) && completelyOverlapZ) {
               int minY = this.min.method_10264();
               int maxY = this.max.method_10264();
               if (overlapsMinY) {
                  minY = max.method_10264() + 1;
               } else {
                  maxY = min.method_10264() - 1;
               }

               SelectionBuffer buffer = new SelectionBuffer.AABB(
                  new class_2338(this.min.method_10263(), minY, this.min.method_10260()),
                  new class_2338(this.max.method_10263(), maxY, this.max.method_10260())
               );
               if (history) {
                  buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
               }

               return buffer;
            } else if (completelyOverlapX && completelyOverlapY && (overlapsMinZ || overlapsMaxZ)) {
               int minZ = this.min.method_10260();
               int maxZ = this.max.method_10260();
               if (overlapsMinZ) {
                  minZ = max.method_10260() + 1;
               } else {
                  maxZ = min.method_10260() - 1;
               }

               SelectionBuffer buffer = new SelectionBuffer.AABB(
                  new class_2338(this.min.method_10263(), this.min.method_10264(), minZ),
                  new class_2338(this.max.method_10263(), this.max.method_10264(), maxZ)
               );
               if (history) {
                  buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
               }

               return buffer;
            } else {
               ChunkedBooleanRegion selectionRegion = new ChunkedBooleanRegion();
               SelectionBuffer.addAABBToBooleanRegion(selectionRegion, this.min, this.max);
               return new SelectionBuffer.Set(selectionRegion).subtractAABB(min, max, history);
            }
         }
      }

      @Override
      public SelectionBuffer intersectAABB(class_2338 min, class_2338 max, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         int minX = Math.max(min.method_10263(), this.min.method_10263());
         int minY = Math.max(min.method_10264(), this.min.method_10264());
         int minZ = Math.max(min.method_10260(), this.min.method_10260());
         int maxX = Math.min(max.method_10263(), this.max.method_10263());
         int maxY = Math.min(max.method_10264(), this.max.method_10264());
         int maxZ = Math.min(max.method_10260(), this.max.method_10260());
         if (minX <= maxX && minY <= maxY && minZ <= maxZ) {
            SelectionBuffer buffer = new SelectionBuffer.AABB(new class_2338(minX, minY, minZ), new class_2338(maxX, maxY, maxZ));
            if (history) {
               buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
            }

            return buffer;
         } else {
            if (history) {
               Dispatcher.clearActiveSelectionHistory();
            }

            return EMPTY;
         }
      }

      @Override
      public SelectionBuffer addSet(PositionSet set, boolean history) {
         ChunkedBooleanRegion selectionRegion = new ChunkedBooleanRegion();
         SelectionBuffer.addAABBToBooleanRegion(selectionRegion, this.min, this.max);
         return new SelectionBuffer.Set(selectionRegion).addSet(set, history);
      }

      @Override
      public SelectionBuffer subtractSet(PositionSet set, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         ChunkedBooleanRegion region = new ChunkedBooleanRegion();
         int minX = this.min.method_10263();
         int minY = this.min.method_10264();
         int minZ = this.min.method_10260();
         int maxX = this.max.method_10263();
         int maxY = this.max.method_10264();
         int maxZ = this.max.method_10260();

         for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
               for (int z = minZ; z <= maxZ; z++) {
                  if (!set.contains(x, y, z)) {
                     region.add(x, y, z);
                  }
               }
            }
         }

         SelectionBuffer buffer = new SelectionBuffer.Set(region).optimize();
         if (history) {
            buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
         }

         return buffer;
      }

      @Override
      public SelectionBuffer intersectSet(PositionSet set, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         ChunkedBooleanRegion region = new ChunkedBooleanRegion();
         int minX = this.min.method_10263();
         int minY = this.min.method_10264();
         int minZ = this.min.method_10260();
         int maxX = this.max.method_10263();
         int maxY = this.max.method_10264();
         int maxZ = this.max.method_10260();

         for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
               for (int z = minZ; z <= maxZ; z++) {
                  if (set.contains(x, y, z)) {
                     region.add(x, y, z);
                  }
               }
            }
         }

         SelectionBuffer buffer = new SelectionBuffer.Set(region).optimize();
         if (history) {
            buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
         }

         return buffer;
      }

      @Override
      public SelectionBuffer move(int x, int y, int z, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         SelectionBuffer buffer = new SelectionBuffer.AABB(this.min.method_10069(x, y, z), this.max.method_10069(x, y, z));
         if (history) {
            buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
         }

         return buffer;
      }

      @Override
      public void callDelete(int extraModifiers) {
         class_638 world = class_310.method_1551().field_1687;
         if (world != null) {
            BlockBuffer setOperation = new BlockBuffer();
            class_2339 mutableBlockPos = new class_2339();
            int changeCount = 0;
            class_2680 air = class_2246.field_10124.method_9564();

            for (int x = this.min.method_10263(); x <= this.max.method_10263(); x++) {
               for (int y = this.min.method_10264(); y <= this.max.method_10264(); y++) {
                  for (int z = this.min.method_10260(); z <= this.max.method_10260(); z++) {
                     class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                     if (!block.method_26215()) {
                        setOperation.set(x, y, z, air);
                        changeCount++;
                     }
                  }
               }
            }

            String countString = NumberFormat.getInstance().format(changeCount);
            String historyDescription = AxiomI18n.get("axiom.history_description.deleted", countString);
            RegionHelper.pushBlockBufferChange(setOperation, this.center(), historyDescription, HistoryEntry.MODIFIER_SELECT_ON_BACKSTEP | extraModifiers, null);
         }
      }

      @Override
      public CompletableFuture<SelectionBuffer.CopyResult> callCopy(boolean cut, boolean copyAir) {
         class_638 world = class_310.method_1551().field_1687;
         if (world == null) {
            return CompletableFuture.completedFuture(null);
         }

         class_2338 offset = this.center();
         BlockBuffer forwards = cut ? new BlockBuffer() : null;
         BlockBuffer backwards = cut ? new BlockBuffer() : null;
         IntWrapper changeCount = cut ? new IntWrapper() : null;
         class_2680 air = class_2246.field_10124.method_9564();
         LongSet needNbt = new LongOpenHashSet();
         LongSet needChunks = new LongOpenHashSet();
         ChunkedBlockRegion blockBuffer = new ChunkedBlockRegion();
         ByteArrayOutputStream baos = new ByteArrayOutputStream();
         Long2ObjectMap<CompressedBlockEntity> loadedNbt = new Long2ObjectOpenHashMap();
         class_2339 mutableBlockPos = new class_2339();
         int minSectionX = this.min.method_10263() >> 4;
         int minSectionY = Math.max(world.method_32891(), this.min.method_10264() >> 4);
         int minSectionZ = this.min.method_10260() >> 4;
         int maxSectionX = this.max.method_10263() >> 4;
         int maxSectionY = Math.min(world.method_31597() - 1, this.max.method_10264() >> 4);
         int maxSectionZ = this.max.method_10260() >> 4;
         ServerConfig serverConfig = AxiomClient.serverConfig;

         for (int sx = minSectionX; sx <= maxSectionX; sx++) {
            for (int sz = minSectionZ; sz <= maxSectionZ; sz++) {
               class_2818 chunk = (class_2818)world.method_8402(sx, sz, class_2806.field_12803, false);
               if (chunk == null) {
                  for (int sy = minSectionY; sy <= maxSectionY; sy++) {
                     needChunks.add(class_2338.method_10064(sx, sy, sz));
                  }
               } else {
                  for (int sy = minSectionY; sy <= maxSectionY; sy++) {
                     class_2826 section = chunk.method_38259(chunk.method_31603(sy));
                     if (!section.method_38292() || copyAir) {
                        int lx = Math.max(0, this.min.method_10263() - sx * 16);
                        int ux = Math.min(15, this.max.method_10263() - sx * 16);
                        int ly = Math.max(0, this.min.method_10264() - sy * 16);
                        int uy = Math.min(15, this.max.method_10264() - sy * 16);
                        int lz = Math.max(0, this.min.method_10260() - sz * 16);
                        int uz = Math.min(15, this.max.method_10260() - sz * 16);
                        class_2841<class_2680> container = section.method_12265();

                        for (int x = lx; x <= ux; x++) {
                           for (int y = ly; y <= uy; y++) {
                              for (int z = lz; z <= uz; z++) {
                                 class_2680 blockState = (class_2680)container.method_12321(x, y, z);
                                 if (copyAir || !blockState.method_26215()) {
                                    if (cut) {
                                       forwards.set(x + sx * 16, y + sy * 16, z + sz * 16, air);
                                       backwards.set(x + sx * 16, y + sy * 16, z + sz * 16, blockState);
                                       changeCount.value++;
                                    }

                                    blockBuffer.addBlock(
                                       x + sx * 16 - offset.method_10263(),
                                       y + sy * 16 - offset.method_10264(),
                                       z + sz * 16 - offset.method_10260(),
                                       blockState
                                    );
                                    if (serverConfig.blocksWithCustomData().contains(blockState.method_26204())) {
                                       needNbt.add(class_2338.method_10064(x + sx * 16, y + sy * 16, z + sz * 16));
                                    } else if (blockState.method_31709()) {
                                       mutableBlockPos.method_10103(x + sx * 16, y + sy * 16, z + sz * 16);
                                       class_2586 blockEntity = chunk.method_12201(mutableBlockPos, class_2819.field_12859);
                                       if (blockEntity != null) {
                                          class_2487 nbt = ClientBlockEntitySerializer.serialize(blockEntity, world.method_30349());
                                          if (nbt != null) {
                                             if (!nbt.method_33133()) {
                                                CompressedBlockEntity compressedBlockEntity = CompressedBlockEntity.compress(nbt, baos);
                                                long pos = class_2338.method_10064(
                                                   x + sx * 16 - offset.method_10263(),
                                                   y + sy * 16 - offset.method_10264(),
                                                   z + sz * 16 - offset.method_10260()
                                                );
                                                if (cut) {
                                                   backwards.putBlockEntity(x + sx * 16, y + sy * 16, z + sz * 16, compressedBlockEntity);
                                                }

                                                loadedNbt.put(pos, compressedBlockEntity);
                                             }
                                          } else {
                                             needNbt.add(mutableBlockPos.method_10063());
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (needNbt.isEmpty() && needChunks.isEmpty()) {
            if (cut && !blockBuffer.isEmpty()) {
               class_2338 newOffset = offset.method_10069(
                  (blockBuffer.max().method_10263() + blockBuffer.min().method_10263()) / 2,
                  (blockBuffer.max().method_10264() + blockBuffer.min().method_10264()) / 2,
                  (blockBuffer.max().method_10260() + blockBuffer.min().method_10260()) / 2
               );
               String countString = NumberFormat.getInstance().format(changeCount.value);
               String historyDescription = AxiomI18n.get("axiom.history_description.cut", countString);
               Dispatcher.push(
                  new HistoryEntry<>(forwards, backwards, newOffset, historyDescription, HistoryEntry.MODIFIER_CUT | HistoryEntry.MODIFIER_SELECT_ON_BACKSTEP)
               );
            }

            return CompletableFuture.completedFuture(new SelectionBuffer.CopyResult(blockBuffer, loadedNbt, offset.method_35830(-1)));
         } else {
            CompletableFuture<SelectionBuffer.CopyResult> future = new CompletableFuture<>();
            int minX = this.min.method_10263();
            int minY = this.min.method_10264();
            int minZ = this.min.method_10260();
            int maxX = this.max.method_10263();
            int maxY = this.max.method_10264();
            int maxZ = this.max.method_10260();
            Dispatcher.requestChunkData(
               needNbt,
               needChunks,
               true,
               (compressedBlockEntities, chunkSections) -> {
                  chunkSections.forEach(
                     (posx, containerx) -> {
                        if (containerx != null) {
                           int sx = class_2338.method_10061(posx);
                           int sy = class_2338.method_10071(posx);
                           int sz = class_2338.method_10083(posx);
                           int lx = Math.max(0, minX - sx * 16);
                           int ux = Math.min(15, maxX - sx * 16);
                           int lyx = Math.max(0, minY - sy * 16);
                           int uyx = Math.min(15, maxY - sy * 16);
                           int lzx = Math.max(0, minZ - sz * 16);
                           int uzx = Math.min(15, maxZ - sz * 16);

                           for (int xx = lx; xx <= ux; xx++) {
                              for (int yx = lyx; yx <= uyx; yx++) {
                                 for (int zx = lzx; zx <= uzx; zx++) {
                                    class_2680 blockStatex = (class_2680)containerx.method_12321(xx, yx, zx);
                                    if (copyAir || !blockStatex.method_26215()) {
                                       if (cut) {
                                          forwards.set(xx + sx * 16, yx + sy * 16, zx + sz * 16, air);
                                          backwards.set(xx + sx * 16, yx + sy * 16, zx + sz * 16, blockStatex);
                                          changeCount.value++;
                                       }

                                       blockBuffer.addBlock(
                                          xx + sx * 16 - offset.method_10263(),
                                          yx + sy * 16 - offset.method_10264(),
                                          zx + sz * 16 - offset.method_10260(),
                                          blockStatex
                                       );
                                    }
                                 }
                              }
                           }
                        }
                     }
                  );
                  compressedBlockEntities.forEach((posx, compressedBlockEntityx) -> {
                     int xx = class_2338.method_10061(posx);
                     int yx = class_2338.method_10071(posx);
                     int zx = class_2338.method_10083(posx);
                     int xo = xx - offset.method_10263();
                     int yo = yx - offset.method_10264();
                     int zo = zx - offset.method_10260();
                     if (cut) {
                        backwards.putBlockEntity(xx, yx, zx, compressedBlockEntityx);
                     }

                     loadedNbt.put(class_2338.method_10064(xo, yo, zo), compressedBlockEntityx);
                  });
                  if (cut && !blockBuffer.isEmpty()) {
                     class_2338 newOffset = offset.method_10069(
                        (blockBuffer.max().method_10263() + blockBuffer.min().method_10263()) / 2,
                        (blockBuffer.max().method_10264() + blockBuffer.min().method_10264()) / 2,
                        (blockBuffer.max().method_10260() + blockBuffer.min().method_10260()) / 2
                     );
                     String countString = NumberFormat.getInstance().format(changeCount.value);
                     String historyDescription = AxiomI18n.get("axiom.history_description.cut", countString);
                     Dispatcher.push(
                        new HistoryEntry<>(
                           forwards, backwards, newOffset, historyDescription, HistoryEntry.MODIFIER_CUT | HistoryEntry.MODIFIER_SELECT_ON_BACKSTEP
                        )
                     );
                  }

                  future.complete(new SelectionBuffer.CopyResult(blockBuffer, loadedNbt, offset.method_35830(-1)));
               }
            );
            return future;
         }
      }

      @Override
      public void forEach(TriIntConsumer consumer) {
         int minX = this.min.method_10263();
         int minY = this.min.method_10264();
         int minZ = this.min.method_10260();
         int maxX = this.max.method_10263();
         int maxY = this.max.method_10264();
         int maxZ = this.max.method_10260();

         for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
               for (int z = minZ; z <= maxZ; z++) {
                  consumer.accept(x, y, z);
               }
            }
         }
      }

      @Override
      public void render(AxiomWorldRenderContext rc, boolean outlineOnly) {
         this.renderableBoundingBox
            .render(
               rc,
               outlineOnly ? BoundingBoxStyle.SELECTED_OUTLINE : BoundingBoxStyle.SELECTED_SOLID,
               this.min.method_10263(),
               this.min.method_10264(),
               this.min.method_10260(),
               this.max.method_10263(),
               this.max.method_10264(),
               this.max.method_10260()
            );
      }

      @Override
      public SelectionBuffer optimize() {
         if (this.min.method_10263() > this.max.method_10263()) {
            this.close();
            return EMPTY;
         } else if (this.min.method_10264() > this.max.method_10264()) {
            this.close();
            return EMPTY;
         } else if (this.min.method_10260() > this.max.method_10260()) {
            this.close();
            return EMPTY;
         } else {
            return this;
         }
      }

      private static boolean aabbCompletelyOverlapsAabb(class_2338 min1, class_2338 max1, class_2338 min2, class_2338 max2) {
         return min1.method_10263() <= min2.method_10263()
            && min1.method_10264() <= min2.method_10264()
            && min1.method_10260() <= min2.method_10260()
            && max1.method_10263() >= max2.method_10263()
            && max1.method_10264() >= max2.method_10264()
            && max1.method_10260() >= max2.method_10260();
      }

      private static boolean areLineSegmentsContinuous(int min1, int max1, int min2, int max2) {
         int size1 = max1 - min1 + 1;
         int size2 = max2 - min2 + 1;
         float mid1 = min1 + max1;
         float mid2 = min2 + max2;
         float midDiff = Math.abs(mid1 - mid2);
         return midDiff <= size1 + size2;
      }

      private static boolean lineSegmentsIntersect(int min1, int max1, int min2, int max2) {
         int size1 = max1 - min1 + 1;
         int size2 = max2 - min2 + 1;
         float mid1 = min1 + max1;
         float mid2 = min2 + max2;
         float midDiff = Math.abs(mid1 - mid2);
         return midDiff < size1 + size2;
      }
   }

   record CopyResult(ChunkedBlockRegion chunkedBlockRegion, Long2ObjectMap<CompressedBlockEntity> blockEntities, class_2338 realOffset) {
   }

   class Empty implements SelectionBuffer {
      @Override
      public int size() {
         return 0;
      }

      @Nullable
      @Override
      public class_2338 center() {
         return null;
      }

      @Nullable
      @Override
      public class_2338 min() {
         return null;
      }

      @Nullable
      @Override
      public class_2338 max() {
         return null;
      }

      @Override
      public SelectionHistoryElement createHistoryElement() {
         return SelectionHistoryElement.EMPTY;
      }

      @Override
      public boolean contains(int x, int y, int z) {
         return true;
      }

      @Override
      public boolean isEmpty() {
         return true;
      }

      @Override
      public SelectionBuffer modify(UnaryOperator<ChunkedBooleanRegion> consumer, boolean history) {
         return new SelectionBuffer.Set(new ChunkedBooleanRegion()).modify(consumer, history);
      }

      @Override
      public SelectionBuffer addAABB(class_2338 min, class_2338 max, boolean history) {
         SelectionBuffer buffer = new SelectionBuffer.AABB(min, max);
         if (history) {
            buffer.pushActiveSelectionHistory(null, 0, SelectionHistoryElement.EMPTY);
         }

         return buffer;
      }

      @Override
      public SelectionBuffer subtractAABB(class_2338 min, class_2338 max, boolean history) {
         return this;
      }

      @Override
      public SelectionBuffer intersectAABB(class_2338 min, class_2338 max, boolean history) {
         return this;
      }

      @Override
      public SelectionBuffer addSet(PositionSet set, boolean history) {
         SelectionBuffer buffer = new SelectionBuffer.Set(new ChunkedBooleanRegion(set));
         if (history) {
            buffer.pushActiveSelectionHistory(null, 0, SelectionHistoryElement.EMPTY);
         }

         return buffer;
      }

      @Override
      public SelectionBuffer subtractSet(PositionSet set, boolean history) {
         return this;
      }

      @Override
      public SelectionBuffer intersectSet(PositionSet set, boolean history) {
         return this;
      }

      @Override
      public SelectionBuffer move(int x, int y, int z, boolean history) {
         return this;
      }

      @Override
      public void callDelete(int extraModifiers) {
      }

      @Override
      public CompletableFuture<SelectionBuffer.CopyResult> callCopy(boolean cut, boolean copyAir) {
         return CompletableFuture.completedFuture(null);
      }

      @Override
      public void forEach(TriIntConsumer consumer) {
      }

      @Override
      public void render(AxiomWorldRenderContext rc, boolean outlineOnly) {
      }

      @Override
      public SelectionBuffer optimize() {
         return this;
      }
   }

   final class Set implements SelectionBuffer {
      public ChunkedBooleanRegion selectionRegion;
      private SelectionHistoryElement cachedHistoryElement = null;

      public Set(ChunkedBooleanRegion selectionRegion) {
         this.selectionRegion = selectionRegion;
      }

      @Override
      public void close() {
         if (this.selectionRegion != null) {
            this.selectionRegion.close();
            this.selectionRegion = null;
         }
      }

      @Override
      public int size() {
         return this.selectionRegion.count();
      }

      @NotNull
      @Override
      public class_2338 center() {
         return this.selectionRegion.getCenter();
      }

      @Nullable
      @Override
      public class_2338 min() {
         return this.selectionRegion.min();
      }

      @Nullable
      @Override
      public class_2338 max() {
         return this.selectionRegion.max();
      }

      @Override
      public SelectionHistoryElement createHistoryElement() {
         if (this.cachedHistoryElement == null) {
            this.cachedHistoryElement = new SelectionHistoryElement.Set(this.selectionRegion.copyPositionSet());
         }

         return this.cachedHistoryElement;
      }

      @Override
      public boolean contains(int x, int y, int z) {
         return this.selectionRegion.contains(x, y, z);
      }

      @Override
      public boolean isEmpty() {
         assert this.selectionRegion.count() > 0;
         return false;
      }

      @Override
      public SelectionBuffer modify(UnaryOperator<ChunkedBooleanRegion> consumer, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         this.cachedHistoryElement = null;
         ChunkedBooleanRegion chunkedBooleanRegion = consumer.apply(this.selectionRegion);
         if (chunkedBooleanRegion != this.selectionRegion) {
            this.selectionRegion.close();
            this.selectionRegion = chunkedBooleanRegion;
         }

         if (this.selectionRegion.count() == 0) {
            if (history) {
               Dispatcher.clearActiveSelectionHistory();
            }

            this.close();
            return EMPTY;
         } else {
            SelectionBuffer buffer = this.optimize();
            if (history) {
               buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
            }

            return buffer;
         }
      }

      @Override
      public SelectionBuffer addAABB(class_2338 min, class_2338 max, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         SelectionBuffer buffer;
         if (min.method_10263() <= this.selectionRegion.min().method_10263()
            && min.method_10264() <= this.selectionRegion.min().method_10264()
            && min.method_10260() <= this.selectionRegion.min().method_10260()
            && max.method_10263() >= this.selectionRegion.max().method_10263()
            && max.method_10264() >= this.selectionRegion.max().method_10264()
            && max.method_10260() >= this.selectionRegion.max().method_10260()) {
            this.close();
            buffer = new SelectionBuffer.AABB(min, max);
         } else {
            if (!SelectionBuffer.addAABBToBooleanRegion(this.selectionRegion, min, max)) {
               return this;
            }

            this.cachedHistoryElement = null;
            buffer = this.optimize();
         }

         if (history) {
            buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
         }

         return buffer;
      }

      @Override
      public SelectionBuffer subtractAABB(class_2338 min, class_2338 max, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         if (!this.selectionRegion.subtractAABB(min, max)) {
            return this;
         }

         this.cachedHistoryElement = null;
         if (this.selectionRegion.count() == 0) {
            if (history) {
               Dispatcher.clearActiveSelectionHistory();
            }

            this.close();
            return EMPTY;
         } else {
            SelectionBuffer buffer = this.optimize();
            if (history) {
               buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
            }

            return buffer;
         }
      }

      @Override
      public SelectionBuffer intersectAABB(class_2338 min, class_2338 max, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         if (!this.selectionRegion.intersectAABB(min, max)) {
            return this;
         }

         this.cachedHistoryElement = null;
         if (this.selectionRegion.count() == 0) {
            if (history) {
               Dispatcher.clearActiveSelectionHistory();
            }

            this.close();
            return EMPTY;
         } else {
            SelectionBuffer buffer = this.optimize();
            if (history) {
               buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
            }

            return buffer;
         }
      }

      @Override
      public SelectionBuffer addSet(PositionSet set, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         this.cachedHistoryElement = null;
         set.forEach(this.selectionRegion::add);
         SelectionBuffer buffer = this.optimize();
         if (history) {
            buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
         }

         return buffer;
      }

      @Override
      public SelectionBuffer subtractSet(PositionSet set, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         ChunkedBooleanRegion region = new ChunkedBooleanRegion();
         this.selectionRegion.forEach((x, y, z) -> {
            if (!set.contains(x, y, z)) {
               region.add(x, y, z);
            }
         });
         SelectionBuffer buffer = new SelectionBuffer.Set(region).optimize();
         if (history) {
            buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
         }

         return buffer;
      }

      @Override
      public SelectionBuffer intersectSet(PositionSet set, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         ChunkedBooleanRegion region = new ChunkedBooleanRegion();
         if (set.count() < this.selectionRegion.count()) {
            set.forEach((x, y, z) -> {
               if (this.selectionRegion.contains(x, y, z)) {
                  region.add(x, y, z);
               }
            });
         } else {
            this.selectionRegion.forEach((x, y, z) -> {
               if (set.contains(x, y, z)) {
                  region.add(x, y, z);
               }
            });
         }

         SelectionBuffer buffer = new SelectionBuffer.Set(region).optimize();
         if (history) {
            buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
         }

         return buffer;
      }

      @Override
      public SelectionBuffer move(int x, int y, int z, boolean history) {
         class_2338 oldCenter = this.center();
         int oldCount = this.size();
         SelectionHistoryElement oldElement = history ? this.createHistoryElement() : null;
         ChunkedBooleanRegion region = new ChunkedBooleanRegion();
         this.forEach((x1, y1, z1) -> region.add(x + x1, y + y1, z + z1));
         SelectionBuffer buffer = new SelectionBuffer.Set(region).optimize();
         if (history) {
            buffer.pushActiveSelectionHistory(oldCenter, oldCount, oldElement);
         }

         return buffer;
      }

      @Override
      public void callDelete(int extraModifiers) {
         class_638 world = class_310.method_1551().field_1687;
         if (world != null) {
            BlockBuffer setOperation = new BlockBuffer();
            AtomicInteger changeCount = new AtomicInteger();
            class_2339 mutableBlockPos = new class_2339();
            this.selectionRegion.forEach((x, y, z) -> {
               class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
               if (!block.method_26215()) {
                  setOperation.set(x, y, z, class_2246.field_10124.method_9564());
                  changeCount.incrementAndGet();
               }
            });
            String countString = NumberFormat.getInstance().format(changeCount.get());
            String historyDescription = AxiomI18n.get("axiom.history_description.deleted", countString);
            RegionHelper.pushBlockBufferChange(setOperation, this.center(), historyDescription, HistoryEntry.MODIFIER_SELECT_ON_BACKSTEP | extraModifiers, null);
         }
      }

      @Override
      public CompletableFuture<SelectionBuffer.CopyResult> callCopy(boolean cut, boolean copyAir) {
         class_638 world = class_310.method_1551().field_1687;
         if (world == null) {
            return CompletableFuture.completedFuture(null);
         }

         class_2338 offset = this.center();
         BlockBuffer forwards = cut ? new BlockBuffer() : null;
         BlockBuffer backwards = cut ? new BlockBuffer() : null;
         IntWrapper changeCount = cut ? new IntWrapper() : null;
         class_2680 air = class_2246.field_10124.method_9564();
         LongSet needNbt = new LongOpenHashSet();
         LongSet needChunks = new LongOpenHashSet();
         ChunkedBlockRegion blockBuffer = new ChunkedBlockRegion();
         ByteArrayOutputStream baos = new ByteArrayOutputStream();
         Long2ObjectMap<CompressedBlockEntity> loadedNbt = new Long2ObjectOpenHashMap();
         class_2339 mutableBlockPos = new class_2339();
         Long2ObjectMap<class_2841<class_2680>> containers = new Long2ObjectOpenHashMap();
         PositionSet positionSet = this.selectionRegion.unsafeGetPositionSet();
         ServerConfig serverConfig = AxiomClient.serverConfig;
         LongIterator longIterator = positionSet.chunkKeySet().longIterator();

         while (longIterator.hasNext()) {
            long pos = longIterator.nextLong();
            int cx = class_2338.method_10061(pos);
            int cy = class_2338.method_10071(pos);
            int cz = class_2338.method_10083(pos);
            int sectionIndex = world.method_31603(cy);
            if (sectionIndex >= 0 && sectionIndex < world.method_32890()) {
               class_2818 chunk = (class_2818)world.method_8402(cx, cz, class_2806.field_12803, false);
               if (chunk == null) {
                  needChunks.add(pos);
               } else {
                  class_2826 section = chunk.method_38259(sectionIndex);
                  if (!section.method_38292() || copyAir) {
                     containers.put(pos, section.method_12265());
                  }
               }
            }
         }

         containers.forEach((pos, container) -> {
            short[] array = positionSet.getChunk(pos);
            if (array != null) {
               int wcx = class_2338.method_10061(pos) * 16;
               int wcy = class_2338.method_10071(pos) * 16;
               int wcz = class_2338.method_10083(pos) * 16;
               int offsetX = wcx - offset.method_10263();
               int offsetY = wcy - offset.method_10264();
               int offsetZ = wcz - offset.method_10260();
               int index = 0;

               for (int z = 0; z < 16; z++) {
                  for (int y = 0; y < 16; y++) {
                     short v = array[index++];
                     if (v != 0) {
                        for (int x = 0; x < 16; x++) {
                           if ((v & 1 << x) != 0) {
                              class_2680 blockState = (class_2680)container.method_12321(x, y, z);
                              if (copyAir || !blockState.method_26215()) {
                                 if (cut) {
                                    forwards.set(x + wcx, y + wcy, z + wcz, air);
                                    backwards.set(x + wcx, y + wcy, z + wcz, blockState);
                                    changeCount.value++;
                                 }

                                 blockBuffer.addBlock(x + offsetX, y + offsetY, z + offsetZ, blockState);
                                 if (serverConfig.blocksWithCustomData().contains(blockState.method_26204())) {
                                    needNbt.add(class_2338.method_10064(x + wcx, y + wcy, z + wcz));
                                 } else if (blockState.method_31709()) {
                                    class_2586 blockEntity = world.method_8321(mutableBlockPos.method_10103(x + wcx, y + wcy, z + wcz));
                                    if (blockEntity != null) {
                                       class_2487 nbt = ClientBlockEntitySerializer.serialize(blockEntity, world.method_30349());
                                       if (nbt != null) {
                                          if (!nbt.method_33133()) {
                                             CompressedBlockEntity compressedBlockEntity = CompressedBlockEntity.compress(nbt, baos);
                                             long blockEntityPos = class_2338.method_10064(x + offsetX, y + offsetY, z + offsetZ);
                                             if (cut) {
                                                backwards.putBlockEntity(x + wcx, y + wcy, z + wcz, compressedBlockEntity);
                                             }

                                             loadedNbt.put(blockEntityPos, compressedBlockEntity);
                                          }
                                       } else {
                                          needNbt.add(mutableBlockPos.method_10063());
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         });
         if (needNbt.isEmpty() && needChunks.isEmpty()) {
            if (cut && !blockBuffer.isEmpty()) {
               class_2338 newOffset = offset.method_10069(
                  (blockBuffer.max().method_10263() + blockBuffer.min().method_10263()) / 2,
                  (blockBuffer.max().method_10264() + blockBuffer.min().method_10264()) / 2,
                  (blockBuffer.max().method_10260() + blockBuffer.min().method_10260()) / 2
               );
               String countString = NumberFormat.getInstance().format(changeCount.value);
               String historyDescription = AxiomI18n.get("axiom.history_description.cut", countString);
               Dispatcher.push(
                  new HistoryEntry<>(forwards, backwards, newOffset, historyDescription, HistoryEntry.MODIFIER_CUT | HistoryEntry.MODIFIER_SELECT_ON_BACKSTEP)
               );
            }

            return CompletableFuture.completedFuture(new SelectionBuffer.CopyResult(blockBuffer, loadedNbt, offset.method_35830(-1)));
         } else {
            PositionSet positionSetCopied = positionSet.copy();
            CompletableFuture<SelectionBuffer.CopyResult> future = new CompletableFuture<>();
            Dispatcher.requestChunkData(
               needNbt,
               needChunks,
               true,
               (compressedBlockEntities, chunkSections) -> {
                  chunkSections.forEach((pos, container) -> {
                     if (container != null) {
                        short[] array = positionSetCopied.getChunk(pos);
                        if (array != null) {
                           int wcx = class_2338.method_10061(pos) * 16;
                           int wcy = class_2338.method_10071(pos) * 16;
                           int wcz = class_2338.method_10083(pos) * 16;
                           int offsetX = wcx - offset.method_10263();
                           int offsetY = wcy - offset.method_10264();
                           int offsetZ = wcz - offset.method_10260();
                           int index = 0;

                           for (int z = 0; z < 16; z++) {
                              for (int y = 0; y < 16; y++) {
                                 short v = array[index++];
                                 if (v != 0) {
                                    for (int x = 0; x < 16; x++) {
                                       if ((v & 1 << x) != 0) {
                                          class_2680 blockState = (class_2680)container.method_12321(x, y, z);
                                          if (copyAir || !blockState.method_26215()) {
                                             if (cut) {
                                                forwards.set(x + wcx, y + wcy, z + wcz, air);
                                                backwards.set(x + wcx, y + wcy, z + wcz, blockState);
                                                changeCount.value++;
                                             }

                                             blockBuffer.addBlock(x + offsetX, y + offsetY, z + offsetZ, blockState);
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  });
                  compressedBlockEntities.forEach((pos, compressedBlockEntity) -> {
                     int x = class_2338.method_10061(pos);
                     int y = class_2338.method_10071(pos);
                     int z = class_2338.method_10083(pos);
                     int xo = x - offset.method_10263();
                     int yo = y - offset.method_10264();
                     int zo = z - offset.method_10260();
                     if (cut) {
                        backwards.putBlockEntity(x, y, z, compressedBlockEntity);
                     }

                     loadedNbt.put(class_2338.method_10064(xo, yo, zo), compressedBlockEntity);
                  });
                  if (cut && !blockBuffer.isEmpty()) {
                     class_2338 newOffset = offset.method_10069(
                        (blockBuffer.max().method_10263() + blockBuffer.min().method_10263()) / 2,
                        (blockBuffer.max().method_10264() + blockBuffer.min().method_10264()) / 2,
                        (blockBuffer.max().method_10260() + blockBuffer.min().method_10260()) / 2
                     );
                     String countString = NumberFormat.getInstance().format(changeCount.value);
                     String historyDescriptionx = AxiomI18n.get("axiom.history_description.cut", countString);
                     Dispatcher.push(
                        new HistoryEntry<>(
                           forwards, backwards, newOffset, historyDescriptionx, HistoryEntry.MODIFIER_CUT | HistoryEntry.MODIFIER_SELECT_ON_BACKSTEP
                        )
                     );
                  }

                  future.complete(new SelectionBuffer.CopyResult(blockBuffer, loadedNbt, offset.method_35830(-1)));
               }
            );
            return future;
         }
      }

      @Override
      public void forEach(TriIntConsumer consumer) {
         this.selectionRegion.forEach(consumer);
      }

      @Override
      public void render(AxiomWorldRenderContext rc, boolean outlineOnly) {
         this.selectionRegion.render(rc, class_243.field_1353, outlineOnly ? 4 : 7);
      }

      @Override
      public SelectionBuffer optimize() {
         if (this.selectionRegion.count() <= 0) {
            this.close();
            return EMPTY;
         }

         if (this.selectionRegion.count() > 0) {
            class_2338 max = this.selectionRegion.max();
            class_2338 min = this.selectionRegion.min();
            int volume = (max.method_10263() - min.method_10263() + 1)
               * (max.method_10264() - min.method_10264() + 1)
               * (max.method_10260() - min.method_10260() + 1);
            if (volume <= this.selectionRegion.count()) {
               SelectionBuffer aabb = new SelectionBuffer.AABB(this.selectionRegion.min(), this.selectionRegion.max());
               this.close();
               return aabb;
            }
         }

         return this;
      }

      @Override
      public boolean equals(Object obj) {
         if (obj == this) {
            return true;
         } else if (obj != null && obj.getClass() == this.getClass()) {
            SelectionBuffer.Set that = (SelectionBuffer.Set)obj;
            return Objects.equals(this.selectionRegion, that.selectionRegion);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.selectionRegion);
      }
   }
}
