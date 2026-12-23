package com.moulberry.axiom.tools.path;

import com.moulberry.axiom.custom_blocks.CustomBlockState;

public final class PointConfig {
   public boolean overrideBlock;
   public boolean overrideRadius;
   public CustomBlockState block;
   public int[] radius;
   public int[] easing;
   public int[] easingType;
   public float[] rollRotation;

   public PointConfig(PointConfig other) {
      this(other.overrideBlock, other.overrideRadius, other.block, other.radius[0], other.easing[0], other.easingType[0], other.rollRotation[0]);
   }

   public PointConfig(boolean overrideBlock, boolean overrideRadius, CustomBlockState block, int radius) {
      this(overrideBlock, overrideRadius, block, radius, 0, 0, 0.0F);
   }

   public PointConfig(boolean overrideBlock, boolean overrideRadius, CustomBlockState block, int radius, int easing, int easingType, float rollRotation) {
      this.overrideBlock = overrideBlock;
      this.overrideRadius = overrideRadius;
      this.block = block;
      this.radius = new int[]{radius};
      this.easing = new int[]{easing};
      this.easingType = new int[]{easingType};
      this.rollRotation = new float[]{rollRotation};
   }
}
