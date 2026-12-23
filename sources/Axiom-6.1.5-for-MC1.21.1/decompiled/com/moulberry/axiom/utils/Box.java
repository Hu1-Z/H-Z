package com.moulberry.axiom.utils;

import net.minecraft.class_2338;
import org.jetbrains.annotations.Nullable;

public record Box(class_2338 pos1, @Nullable class_2338 pos2) {
   public Box(int x1, int y1, int z1, int x2, int y2, int z2) {
      this(new class_2338(x1, y1, z1), new class_2338(x2, y2, z2));
   }
}
