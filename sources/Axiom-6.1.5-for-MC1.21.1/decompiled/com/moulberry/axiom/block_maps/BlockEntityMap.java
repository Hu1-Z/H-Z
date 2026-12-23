package com.moulberry.axiom.block_maps;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_2591;
import net.minecraft.class_2680;
import net.minecraft.class_7923;

public class BlockEntityMap {
   private static final Map<class_2680, class_2591<?>> blockBlockEntityTypeMap = new HashMap<>();

   public static class_2591<?> get(class_2680 blockState) {
      return blockBlockEntityTypeMap.computeIfAbsent(blockState, state -> {
         for (class_2591<?> blockEntityType : class_7923.field_41181) {
            if (blockEntityType.method_20526(state)) {
               return blockEntityType;
            }
         }

         return null;
      });
   }
}
