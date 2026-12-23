package com.moulberry.axiom;

import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_2741;

public class DefaultBlocks {
   public static class_2680 forBlock(class_2248 block) {
      return applyDefaultProperties(block.method_9564());
   }

   public static class_2680 applyDefaultProperties(class_2680 blockState) {
      if (blockState.method_28498(class_2741.field_12514)) {
         blockState = (class_2680)blockState.method_11657(class_2741.field_12514, true);
      }

      return blockState;
   }
}
