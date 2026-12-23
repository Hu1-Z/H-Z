package com.raiiiden.fracturepoint.pack;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;

public record PlateTier(
   ResourceLocation id,
   String displayName,
   String translationKey,
   int color,
   float lowerThreshold,
   float upperThreshold,
   float fullProtection,
   float partialProtection,
   float minimalProtection
) {
   public float protectionAgainst(float damage) {
      if (damage < this.lowerThreshold) {
         return this.fullProtection;
      } else {
         return damage < this.upperThreshold ? this.partialProtection : this.minimalProtection;
      }
   }

   public Component name() {
      Component base = this.translationKey.isBlank() ? Component.literal(this.displayName) : Component.translatable(this.translationKey);
      return base.copy().withStyle(style -> style.withColor(TextColor.fromRgb(this.color)));
   }
}
