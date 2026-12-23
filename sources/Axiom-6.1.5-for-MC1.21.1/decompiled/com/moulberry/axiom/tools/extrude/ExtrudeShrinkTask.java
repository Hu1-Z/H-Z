package com.moulberry.axiom.tools.extrude;

import com.moulberry.axiom.AsyncChunkProvider;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.utils.BlockHelper;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;

public class ExtrudeShrinkTask {
   public ChunkedBlockRegion chunkedBlockRegion = new ChunkedBlockRegion();
   public PositionSet shrinkBlocks = new PositionSet();
   public final class_2338 initialPosition;
   public final class_2350 direction;
   public final AsyncChunkProvider chunkProvider;
   public final class_2680 initialBlockState;
   public final int includeMode;
   private final boolean useChunkedBlockRegion;
   private final boolean displace;
   private final int count;
   private final boolean corners;

   public ExtrudeShrinkTask(
      class_1937 world,
      class_2338 initialPosition,
      class_2350 direction,
      int includeMode,
      boolean useChunkedBlockRegion,
      boolean displace,
      int count,
      boolean corners
   ) {
      this.chunkProvider = new AsyncChunkProvider(world);
      this.initialPosition = initialPosition;
      this.initialBlockState = this.chunkProvider.getBlockState(initialPosition);
      this.direction = direction;
      this.includeMode = includeMode;
      this.useChunkedBlockRegion = useChunkedBlockRegion;
      this.displace = displace;
      this.count = Math.max(1, count);
      this.corners = corners;
   }

   public void perform(int until) {
      int[] perpendicular = ExtrudeExpandTask.calculatePerpendicularFaces(this.direction, this.corners);
      switch (this.includeMode) {
         case 2:
            if (!BlockHelper.hasCollision(this.initialBlockState)) {
               return;
            }
            break;
         case 3:
            if (this.initialBlockState.method_26215()) {
               return;
            }
      }

      int hoverDirX = this.direction.method_10148();
      int hoverDirY = this.direction.method_10164();
      int hoverDirZ = this.direction.method_10165();
      PositionSet checked = new PositionSet();
      MaskElement sourceMaskElement = MaskManager.getSourceMask();
      MaskContext maskContext = new MaskContext(this.chunkProvider);
      int effectiveMode = this.includeMode;
      if (effectiveMode == 0 && this.initialBlockState.method_26204().method_9595().method_11662().size() == 1) {
         effectiveMode = 1;
      }

      class_2248 initialBlock = this.initialBlockState.method_26204();
      class_2338 offset = this.initialPosition.method_10093(this.direction);
      class_2680 offsetBlock = this.chunkProvider.getBlockState(offset);
      maskContext.setPosition(this.initialPosition.method_10263(), this.initialPosition.method_10264(), this.initialPosition.method_10260());
      if (!BlockHelper.hasCollision(offsetBlock) && sourceMaskElement.test(maskContext)) {
         int xo = this.initialPosition.method_10263();
         int yo = this.initialPosition.method_10264();
         int zo = this.initialPosition.method_10260();
         if (this.useChunkedBlockRegion) {
            this.chunkedBlockRegion.addBlock(xo, yo, zo, class_2246.field_10124.method_9564());
            if (this.displace) {
               int xn = xo - hoverDirX;
               int yn = yo - hoverDirY;
               int zn = zo - hoverDirZ;
               class_2680 negativeBlock = this.chunkProvider.get(xn, yn, zn);
               if (!BlockHelper.hasCollision(negativeBlock)) {
                  class_2680 block = this.chunkProvider.get(xo, yo, zo);
                  this.chunkedBlockRegion.addBlock(xn, yn, zn, block);
               }
            } else {
               for (int i = 1; i < this.count; i++) {
                  int xn = xo - hoverDirX * i;
                  int yn = yo - hoverDirY * i;
                  int zn = zo - hoverDirZ * i;
                  maskContext.setPosition(xn, yn, zn);
                  if (!this.matches(effectiveMode, maskContext.getBlockState(), initialBlock) || !sourceMaskElement.test(maskContext)) {
                     break;
                  }

                  this.chunkedBlockRegion.addBlock(xn, yn, zn, class_2246.field_10124.method_9564());
               }
            }
         } else {
            this.shrinkBlocks.add(xo, yo, zo);

            for (int i = 1; i < this.count; i++) {
               int xn = xo - hoverDirX * i;
               int yn = yo - hoverDirY * i;
               int zn = zo - hoverDirZ * i;
               maskContext.setPosition(xn, yn, zn);
               if (!this.matches(effectiveMode, maskContext.getBlockState(), initialBlock) || !sourceMaskElement.test(maskContext)) {
                  break;
               }

               this.shrinkBlocks.add(xn, yn, zn);
            }
         }

         checked.add(xo, yo, zo);
         xo = 1;
         LongArrayFIFOQueue checkQueue = new LongArrayFIFOQueue();
         checkQueue.enqueue(this.initialPosition.method_10063());

         while (!checkQueue.isEmpty() && xo < until) {
            long pos = checkQueue.dequeueLong();
            int x = class_2338.method_10061(pos);
            int y = class_2338.method_10071(pos);
            int z = class_2338.method_10083(pos);

            for (int index = 0; index < 12; index += 3) {
               int xox = x + perpendicular[index];
               int yox = y + perpendicular[index + 1];
               int zox = z + perpendicular[index + 2];
               if (checked.add(xox, yox, zox)) {
                  maskContext.setPosition(xox, yox, zox);
                  class_2680 block = maskContext.getBlockState();
                  if (this.matches(effectiveMode, block, initialBlock) && sourceMaskElement.test(maskContext)) {
                     int xr = xox + hoverDirX;
                     int yr = yox + hoverDirY;
                     int zr = zox + hoverDirZ;
                     offsetBlock = this.chunkProvider.get(xr, yr, zr);
                     if (!BlockHelper.hasCollision(offsetBlock)) {
                        if (this.useChunkedBlockRegion) {
                           this.chunkedBlockRegion.addBlock(xox, yox, zox, class_2246.field_10124.method_9564());
                           if (this.displace) {
                              int xn = xox - hoverDirX;
                              int yn = yox - hoverDirY;
                              int zn = zox - hoverDirZ;
                              class_2680 negativeBlock = this.chunkProvider.get(xn, yn, zn);
                              if (!BlockHelper.hasCollision(negativeBlock)) {
                                 this.chunkedBlockRegion.addBlock(xn, yn, zn, block);
                              }
                           } else {
                              for (int i = 1; i < this.count; i++) {
                                 int xn = xox - hoverDirX * i;
                                 int yn = yox - hoverDirY * i;
                                 int zn = zox - hoverDirZ * i;
                                 maskContext.setPosition(xn, yn, zn);
                                 if (!this.matches(effectiveMode, maskContext.getBlockState(), initialBlock) || !sourceMaskElement.test(maskContext)) {
                                    break;
                                 }

                                 this.chunkedBlockRegion.addBlock(xn, yn, zn, class_2246.field_10124.method_9564());
                              }
                           }
                        } else {
                           this.shrinkBlocks.add(xox, yox, zox);

                           for (int i = 1; i < this.count; i++) {
                              int xn = xox - hoverDirX * i;
                              int yn = yox - hoverDirY * i;
                              int zn = zox - hoverDirZ * i;
                              maskContext.setPosition(xn, yn, zn);
                              if (!this.matches(effectiveMode, maskContext.getBlockState(), initialBlock) || !sourceMaskElement.test(maskContext)) {
                                 break;
                              }

                              this.shrinkBlocks.add(xn, yn, zn);
                           }
                        }

                        checkQueue.enqueue(class_2338.method_10064(xox, yox, zox));
                        xo++;
                     }
                  }
               }
            }
         }
      }
   }

   private boolean matches(int effectiveMode, class_2680 block, class_2248 initialBlock) {
      return switch (effectiveMode) {
         case 1 -> block == this.initialBlockState;
         case 2 -> BlockHelper.hasCollision(block);
         case 3 -> !block.method_26215();
         default -> block.method_26204() == initialBlock;
      };
   }
}
