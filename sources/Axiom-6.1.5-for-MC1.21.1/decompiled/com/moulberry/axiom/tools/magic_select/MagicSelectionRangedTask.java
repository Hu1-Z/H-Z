package com.moulberry.axiom.tools.magic_select;

import com.moulberry.axiom.collections.Position2ByteMap;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.utils.IntWrapper;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.class_1937;
import net.minecraft.class_2338;

public class MagicSelectionRangedTask extends MagicSelectionTask {
   private final Position2ByteMap distanceMap = new Position2ByteMap();
   private final byte baseDistance;

   public MagicSelectionRangedTask(
      PositionSet positionSet, class_1937 world, class_2338 position, int compareMode, MaskElement maskElement, int distance, int propagationFlags
   ) {
      super(positionSet, world, position, compareMode, maskElement, propagationFlags);
      if (distance > 5) {
         distance = 5;
      }

      this.baseDistance = (byte)(distance + 1);
      this.distanceMap.put(position.method_10263(), position.method_10264(), position.method_10260(), this.baseDistance);
   }

   @Override
   public void fill(int until) {
      if (until < 0) {
         throw new IllegalArgumentException();
      }

      this.until = until;
      IntWrapper count = this.fillCount;
      LongArrayFIFOQueue toCheck = this.toCheck;
      boolean checkUp = (this.propagationFlags & PROPAGATION_FLAG_UP) != 0;
      boolean checkDown = (this.propagationFlags & PROPAGATION_FLAG_DOWN) != 0;
      boolean checkHorz = (this.propagationFlags & PROPAGATION_FLAG_HORIZONTAL) != 0;
      if (!checkHorz) {
         while (!toCheck.isEmpty() && count.value < until) {
            long pos = toCheck.dequeueLong();
            int x = class_2338.method_10061(pos);
            int y = class_2338.method_10071(pos);
            int z = class_2338.method_10083(pos);
            byte distance = this.distanceMap.get(x, y, z);
            byte neighborDistance = (byte)(distance - 1);
            if (checkDown) {
               this.tryQueue(x, y - 1, z, neighborDistance);
            }

            if (checkUp) {
               this.tryQueue(x, y + 1, z, neighborDistance);
            }
         }
      } else {
         while (!toCheck.isEmpty() && count.value < until) {
            long pos = toCheck.dequeueLong();
            int x = class_2338.method_10061(pos);
            int y = class_2338.method_10071(pos);
            int z = class_2338.method_10083(pos);
            byte distance = this.distanceMap.get(x, y, z);
            byte neighborDistance = (byte)(distance - 1);
            this.tryQueue(x - 1, y, z, neighborDistance);
            this.tryQueue(x + 1, y, z, neighborDistance);
            this.tryQueue(x, y, z - 1, neighborDistance);
            this.tryQueue(x, y, z + 1, neighborDistance);
            if (checkDown) {
               this.tryQueue(x, y - 1, z, neighborDistance);
            }

            if (checkUp) {
               this.tryQueue(x, y + 1, z, neighborDistance);
            }
         }
      }
   }

   private void tryQueue(int x1, int y1, int z1, byte distance) {
      byte previousDistance = this.distanceMap.get(x1, y1, z1);
      if (distance > previousDistance) {
         if (previousDistance == 0) {
            this.maskContext.setPosition(x1, y1, z1);
            if (this.matches(this.maskContext.getBlockState()) && this.maskElement.test(this.maskContext)) {
               if (this.fillCount.value >= this.until) {
                  return;
               }

               this.distanceMap.put(x1, y1, z1, this.baseDistance);
               this.toCheck.enqueue(class_2338.method_10064(x1, y1, z1));
               this.positionSet.add(x1, y1, z1);
               this.fillCount.value++;
               return;
            }
         }

         if (distance > 1) {
            this.distanceMap.put(x1, y1, z1, distance);
            this.toCheck.enqueue(class_2338.method_10064(x1, y1, z1));
         }
      }
   }
}
