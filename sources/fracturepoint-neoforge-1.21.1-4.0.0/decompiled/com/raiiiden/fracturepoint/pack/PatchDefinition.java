package com.raiiiden.fracturepoint.pack;

import net.minecraft.resources.ResourceLocation;

public record PatchDefinition(ItemInfo info, ResourceLocation texture, boolean glow, boolean infrared, boolean custom) {
   public ResourceLocation registryName() {
      return this.info.registryName();
   }
}
