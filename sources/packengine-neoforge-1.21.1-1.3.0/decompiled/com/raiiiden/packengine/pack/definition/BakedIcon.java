package com.raiiiden.packengine.pack.definition;

import java.util.List;

public record BakedIcon(float yaw, float pitch, boolean hideArms, List<String> hiddenBones) {
   public static final float DEFAULT_YAW = 30.0F;
   public static final float DEFAULT_PITCH = 12.0F;
   public static final BakedIcon DEFAULT = new BakedIcon(30.0F, 12.0F, false, List.of());
}
