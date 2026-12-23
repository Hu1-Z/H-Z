package com.moulberry.axiom.operations;

import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.render.regions.ChunkedBooleanRegion;
import com.moulberry.axiom.utils.BlockCondition;
import com.moulberry.axiom.utils.BooleanWrapper;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_2338.class_2339;

public class MaskSelection {
   public static void mask(BlockCondition blockCondition) {
      if (!Selection.getSelectionBuffer().isEmpty()) {
         class_1937 level = class_310.method_1551().field_1687;
         if (level != null) {
            Selection.modify(region -> {
               ChunkedBooleanRegion chunkedBooleanRegion = new ChunkedBooleanRegion();
               class_2339 mutableBlockPos = new class_2339();
               BooleanWrapper allMatch = new BooleanWrapper(true);
               region.forEach((x, y, z) -> {
                  class_2680 blockState = level.method_8320(mutableBlockPos.method_10103(x, y, z));
                  if (blockCondition.matches(blockState) && blockState.method_26204() != class_2246.field_10243) {
                     chunkedBooleanRegion.add(x, y, z);
                  } else {
                     allMatch.value = false;
                  }
               });
               if (allMatch.value) {
                  chunkedBooleanRegion.close();
                  return region;
               } else {
                  return chunkedBooleanRegion;
               }
            });
         }
      }
   }
}
