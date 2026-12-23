package com.raiiiden.fracturepoint.pack;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public record AccessoryDefinition(
   ItemInfo info,
   String kind,
   ResourceLocation model,
   ResourceLocation texture,
   String mountBone,
   float[] itemOffset,
   String tiltBone,
   float tiltLimit,
   @Nullable AccessoryDefinition.Lamp lamp
) {
   public ResourceLocation registryName() {
      return this.info.registryName();
   }

   public record Lamp(String bone, float[] at, float[] dir) {
   }
}
