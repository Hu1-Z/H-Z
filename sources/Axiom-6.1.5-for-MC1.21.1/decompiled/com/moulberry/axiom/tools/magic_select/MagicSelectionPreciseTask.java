package com.moulberry.axiom.tools.magic_select;

import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.utils.BlockHelper;
import com.moulberry.axiom.utils.IntWrapper;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2338.class_2339;

public class MagicSelectionPreciseTask {
   protected final PositionSet alreadyChecked = new PositionSet();
   protected final LongArrayFIFOQueue toCheck = new LongArrayFIFOQueue();
   protected final class_1937 world;
   public PositionSet positionSet;
   public final int compareMode;
   public class_2248 originalBlock;
   public class_2680 originalBlockState;
   public final IntWrapper fillCount = new IntWrapper();
   protected int until = 0;

   public MagicSelectionPreciseTask(PositionSet positionSet, class_1937 world, class_2338 position, int compareMode) {
      this.originalBlockState = world.method_8320(position);
      this.originalBlock = this.originalBlockState.method_26204();
      this.positionSet = positionSet;
      this.world = world;
      this.compareMode = compareMode;
      if (this.compareMode != 2 || BlockHelper.hasCollision(this.originalBlockState)) {
         this.positionSet.add(position.method_10263(), position.method_10264(), position.method_10260());
         this.fillCount.value++;
         this.toCheck.enqueue(class_2338.method_10064(position.method_10263(), position.method_10264(), position.method_10260()));
         this.alreadyChecked.add(position.method_10263(), position.method_10264(), position.method_10260());
      }
   }

   public void fill(int until) {
      if (until < 0) {
         throw new IllegalArgumentException();
      }

      this.until = until;
      class_2339 mutableBlockPos = new class_2339();
      IntWrapper count = this.fillCount;
      LongArrayFIFOQueue toCheck = this.toCheck;

      while (!toCheck.isEmpty() && count.value < until) {
         long pos = toCheck.dequeueLong();
         int x = class_2338.method_10061(pos);
         int y = class_2338.method_10071(pos);
         int z = class_2338.method_10083(pos);
         this.tryQueue(mutableBlockPos, x - 1, y, z);
         this.tryQueue(mutableBlockPos, x + 1, y, z);
         this.tryQueue(mutableBlockPos, x, y, z - 1);
         this.tryQueue(mutableBlockPos, x, y, z + 1);
         this.tryQueue(mutableBlockPos, x, y - 1, z);
         this.tryQueue(mutableBlockPos, x, y + 1, z);
         this.tryQueue(mutableBlockPos, x - 1, y, z - 1);
         this.tryQueue(mutableBlockPos, x - 1, y, z + 1);
         this.tryQueue(mutableBlockPos, x - 1, y - 1, z);
         this.tryQueue(mutableBlockPos, x - 1, y + 1, z);
         this.tryQueue(mutableBlockPos, x + 1, y, z - 1);
         this.tryQueue(mutableBlockPos, x + 1, y, z + 1);
         this.tryQueue(mutableBlockPos, x + 1, y - 1, z);
         this.tryQueue(mutableBlockPos, x + 1, y + 1, z);
         this.tryQueue(mutableBlockPos, x, y - 1, z - 1);
         this.tryQueue(mutableBlockPos, x, y + 1, z - 1);
         this.tryQueue(mutableBlockPos, x, y - 1, z + 1);
         this.tryQueue(mutableBlockPos, x, y + 1, z + 1);
         this.tryQueue(mutableBlockPos, x - 1, y - 1, z - 1);
         this.tryQueue(mutableBlockPos, x - 1, y + 1, z - 1);
         this.tryQueue(mutableBlockPos, x - 1, y - 1, z + 1);
         this.tryQueue(mutableBlockPos, x - 1, y + 1, z + 1);
         this.tryQueue(mutableBlockPos, x + 1, y - 1, z - 1);
         this.tryQueue(mutableBlockPos, x + 1, y + 1, z - 1);
         this.tryQueue(mutableBlockPos, x + 1, y - 1, z + 1);
         this.tryQueue(mutableBlockPos, x + 1, y + 1, z + 1);
      }
   }

   private void tryQueue(class_2339 mutableBlockPos, int x1, int y1, int z1) {
      if (this.fillCount.value < this.until) {
         if (this.alreadyChecked.add(x1, y1, z1)) {
            class_2680 blockState = this.world.method_8320(mutableBlockPos.method_10103(x1, y1, z1));
            switch (this.compareMode) {
               case 1:
                  if (blockState != this.originalBlockState) {
                     return;
                  }
                  break;
               case 2:
                  if (!BlockHelper.hasCollision(blockState)) {
                     return;
                  }
                  break;
               default:
                  if (blockState.method_26204() != this.originalBlock) {
                     return;
                  }
            }

            this.toCheck.enqueue(class_2338.method_10064(x1, y1, z1));
            this.positionSet.add(x1, y1, z1);
            this.fillCount.value++;
         }
      }
   }
}
