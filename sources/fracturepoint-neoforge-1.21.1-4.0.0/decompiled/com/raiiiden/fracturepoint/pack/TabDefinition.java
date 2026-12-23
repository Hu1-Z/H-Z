package com.raiiiden.fracturepoint.pack;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public record TabDefinition(
   String namespace, String id, ResourceLocation registryName, String title, String translationKey, ResourceLocation icon, List<ResourceLocation> extraItems
) {
   public Component name() {
      return this.translationKey.isBlank() ? Component.literal(this.title) : Component.translatable(this.translationKey);
   }
}
