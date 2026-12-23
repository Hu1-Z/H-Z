package com.raiiiden.fracturepoint.pack;

import com.raiiiden.fracturepoint.config.FPConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;

public record PlateMaterial(
   ResourceLocation id, String displayName, String translationKey, int color, float durability, float weight, float speedOverride, float wear
) {
   public float speedModifier() {
      return !Float.isNaN(this.speedOverride) ? this.speedOverride : (float)(-this.weight * FPConfig.plateSpeedPerKg());
   }

   public Component name() {
      Component base = this.translationKey.isBlank() ? Component.literal(this.displayName) : Component.translatable(this.translationKey);
      return base.copy().withStyle(style -> style.withColor(TextColor.fromRgb(this.color)));
   }
}
