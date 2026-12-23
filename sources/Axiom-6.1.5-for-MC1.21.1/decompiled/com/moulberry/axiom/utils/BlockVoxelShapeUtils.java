package com.moulberry.axiom.utils;

import net.minecraft.class_247;
import net.minecraft.class_259;
import net.minecraft.class_265;

public class BlockVoxelShapeUtils {
   public static boolean firstCompletelyOverlapsSecond(class_265 a, class_265 b) {
      return a == b ? true : !class_259.method_1074(a, b, class_247.field_16893);
   }
}
