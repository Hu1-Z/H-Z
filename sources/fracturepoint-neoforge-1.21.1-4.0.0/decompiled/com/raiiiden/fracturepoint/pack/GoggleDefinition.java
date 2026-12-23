package com.raiiiden.fracturepoint.pack;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public record GoggleDefinition(
   ItemInfo info,
   ResourceLocation vision,
   ResourceLocation model,
   ResourceLocation texture,
   String mountBone,
   int batteryDrain,
   boolean requiresBattery,
   boolean preferBuiltin,
   TubeGlow tubeGlow,
   @Nullable GoggleDefinition.Lowered lowered,
   @Nullable ResourceLocation handItem,
   @Nullable GoggleDefinition.WornRig wornRig
) {
   public ResourceLocation registryName() {
      return this.info.registryName();
   }

   public record Lowered(float[] pivot, float[] rotation, float[] offset, float[] arc, float seconds) {
   }

   public record WornRig(float[] eye, float scale, @Nullable TubeGlow glow) {
   }
}
