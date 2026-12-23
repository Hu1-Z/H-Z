package com.raiiiden.packengine.pack.definition;

import java.util.List;

public record AutoThirdPerson(
   boolean leftHand,
   float maxOffset,
   float followPitch,
   float itemScale,
   float maxItemLength,
   Boolean twoHanded,
   List<String> hiddenBones,
   float itemScaleFactor,
   float[] itemOffset
) {
   public static final float DEFAULT_MAX_OFFSET = 1.5F;
   public static final float DEFAULT_FOLLOW_PITCH = 1.0F;
   public static final float DEFAULT_MAX_ITEM_LENGTH = 36.0F;
   public static final AutoThirdPerson DEFAULT = new AutoThirdPerson(false, 1.5F, 1.0F, Float.NaN, 36.0F, null, List.of());

   public AutoThirdPerson(
      boolean leftHand, float maxOffset, float followPitch, float itemScale, float maxItemLength, Boolean twoHanded, List<String> hiddenBones
   ) {
      this(leftHand, maxOffset, followPitch, itemScale, maxItemLength, twoHanded, hiddenBones, 1.0F, new float[3]);
   }

   public boolean autoScale() {
      return Float.isNaN(this.itemScale);
   }
}
