package com.moulberry.axiom.tools.extrude;

import com.moulberry.axiom.AsyncChunkProvider;
import com.moulberry.axiom.collections.Position2ObjectMap;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.utils.BlockHelper;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;

public class ExtrudeExpandTask {
   public Position2ObjectMap<class_2680> expandBlocks = new Position2ObjectMap<>(k -> new class_2680[4096]);
   public final class_2338 initialPosition;
   public final class_2350 direction;
   public final AsyncChunkProvider chunkProvider;
   public final class_2680 initialBlockState;
   public final int includeMode;
   private final boolean displace;
   private final int count;
   private final boolean corners;

   public ExtrudeExpandTask(class_1937 world, class_2338 initialPosition, class_2350 direction, int includeMode, boolean displace, int count, boolean corners) {
      this.chunkProvider = new AsyncChunkProvider(world);
      this.initialPosition = initialPosition;
      this.initialBlockState = this.chunkProvider.getBlockState(initialPosition);
      this.direction = direction;
      this.includeMode = includeMode;
      this.displace = displace;
      this.count = Math.max(1, count);
      this.corners = corners;
   }

   public static int[] calculatePerpendicularFaces(class_2350 direction, boolean corners) {
      int[] perpendicular = corners ? new int[24] : new int[12];
      int perpendicularIndex = 0;

      for (class_2350 face : class_2350.values()) {
         if (face.method_10166() != direction.method_10166()) {
            perpendicular[perpendicularIndex++] = face.method_10148();
            perpendicular[perpendicularIndex++] = face.method_10164();
            perpendicular[perpendicularIndex++] = face.method_10165();
            if (corners) {
               for (class_2350 corner : class_2350.values()) {
                  if (corner.ordinal() > face.ordinal() && corner.method_10166() != direction.method_10166() && corner.method_10166() != face.method_10166()) {
                     perpendicular[perpendicularIndex++] = face.method_10148() + corner.method_10148();
                     perpendicular[perpendicularIndex++] = face.method_10164() + corner.method_10164();
                     perpendicular[perpendicularIndex++] = face.method_10165() + corner.method_10165();
                  }
               }
            }
         }
      }

      return perpendicular;
   }

   public void perform(int until) {
      int[] perpendicular = calculatePerpendicularFaces(this.direction, this.corners);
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
      maskContext.setPosition(this.initialPosition.method_10263(), this.initialPosition.method_10264(), this.initialPosition.method_10260());
      if (sourceMaskElement.test(maskContext)) {
         class_2338 offset = this.initialPosition.method_10093(this.direction);
         class_2680 offsetBlock = this.chunkProvider.getBlockState(offset);
         if (!BlockHelper.hasCollision(offsetBlock)) {
            int xo = offset.method_10263();
            int yo = offset.method_10264();
            int zo = offset.method_10260();
            this.expandBlocks.put(xo, yo, zo, this.initialBlockState);
            if (this.displace) {
               int xn = xo - hoverDirX;
               int yn = yo - hoverDirY;
               int zn = zo - hoverDirZ;
               class_2680 negativeBlock = this.chunkProvider.get(xn, yn, zn);
               if (!BlockHelper.hasCollision(negativeBlock)) {
                  this.expandBlocks.put(xo, yo, zo, negativeBlock);
               }
            } else {
               for (int i = 1; i < this.count; i++) {
                  int xn = xo + hoverDirX * i;
                  int yn = yo + hoverDirY * i;
                  int zn = zo + hoverDirZ * i;
                  class_2680 blockState = this.chunkProvider.get(xn, yn, zn);
                  if (BlockHelper.hasCollision(blockState)) {
                     break;
                  }

                  this.expandBlocks.put(xn, yn, zn, this.initialBlockState);
               }
            }

            checked.add(xo, yo, zo);
            xo = 1;
            LongArrayFIFOQueue checkQueue = new LongArrayFIFOQueue();
            checkQueue.enqueue(this.initialPosition.method_10063());
            zo = this.includeMode;
            if (zo == 0 && this.initialBlockState.method_26204().method_9595().method_11662().size() == 1) {
               zo = 1;
            }

            class_2248 initialBlock = this.initialBlockState.method_26204();

            while (!checkQueue.isEmpty() && xo < until) {
               long pos = checkQueue.dequeueLong();
               int x = class_2338.method_10061(pos);
               int y = class_2338.method_10071(pos);
               int z = class_2338.method_10083(pos);

               for (int index = 0; index < perpendicular.length; index += 3) {
                  int xox = x + perpendicular[index];
                  int yox = y + perpendicular[index + 1];
                  int zox = z + perpendicular[index + 2];
                  if (checked.add(xox, yox, zox)) {
                     class_2680 block = this.chunkProvider.get(xox, yox, zox);
                     maskContext.setPosition(xox, yox, zox);

                     boolean matches = switch (zo) {
                        case 1 -> block == this.initialBlockState;
                        case 2 -> BlockHelper.hasCollision(block);
                        case 3 -> !block.method_26215();
                        default -> block.method_26204() == initialBlock;
                     };
                     if (matches && sourceMaskElement.test(maskContext)) {
                        int xr = xox + hoverDirX;
                        int yr = yox + hoverDirY;
                        int zr = zox + hoverDirZ;
                        offsetBlock = this.chunkProvider.get(xr, yr, zr);
                        if (!BlockHelper.hasCollision(offsetBlock)) {
                           this.expandBlocks.put(xr, yr, zr, block);
                           if (this.displace) {
                              int xn = xox - hoverDirX;
                              int yn = yox - hoverDirY;
                              int zn = zox - hoverDirZ;
                              class_2680 negativeBlock = this.chunkProvider.get(xn, yn, zn);
                              if (!BlockHelper.hasCollision(negativeBlock)) {
                                 this.expandBlocks.put(xox, yox, zox, negativeBlock);
                              }
                           } else {
                              for (int i = 1; i < this.count; i++) {
                                 int xn = xr + hoverDirX * i;
                                 int yn = yr + hoverDirY * i;
                                 int zn = zr + hoverDirZ * i;
                                 class_2680 blockState = this.chunkProvider.get(xn, yn, zn);
                                 if (BlockHelper.hasCollision(blockState)) {
                                    break;
                                 }

                                 this.expandBlocks.put(xn, yn, zn, block);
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
   }
}
