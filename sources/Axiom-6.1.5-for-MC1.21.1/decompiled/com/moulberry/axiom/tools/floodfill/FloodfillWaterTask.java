package com.moulberry.axiom.tools.floodfill;

import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.utils.BlockHelper;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2741;

public class FloodfillWaterTask extends FloodfillTask {
   private static final class_2680 FULL_WATER_STATE = class_2246.field_10382.method_9564();

   public FloodfillWaterTask(PositionSet positionSet, class_1937 world, class_2338 position, int propagationFlags) {
      super(positionSet, world, position, propagationFlags);
   }

   @Override
   protected void tryQueue(int x1, int y1, int z1) {
      if (this.alreadyChecked.add(x1, y1, z1)) {
         this.maskContext.setPosition(x1, y1, z1);
         class_2680 blockState = this.maskContext.getBlockState();
         if (blockState.method_26204() == class_2246.field_10243) {
            return;
         }

         if (blockState == FULL_WATER_STATE) {
            return;
         }

         if (blockState.method_28498(class_2741.field_12508)) {
            if (!(Boolean)blockState.method_11654(class_2741.field_12508)) {
               if (!this.maskElement.test(this.maskContext)) {
                  return;
               }

               this.toCheck.enqueue(class_2338.method_10064(x1, y1, z1));
               this.positionSet.add(x1, y1, z1);
               this.fillCount.value++;
            }
         } else if (!BlockHelper.hasCollision(blockState)) {
            if (!this.maskElement.test(this.maskContext)) {
               return;
            }

            this.toCheck.enqueue(class_2338.method_10064(x1, y1, z1));
            this.positionSet.add(x1, y1, z1);
            this.fillCount.value++;
         }
      }
   }
}
