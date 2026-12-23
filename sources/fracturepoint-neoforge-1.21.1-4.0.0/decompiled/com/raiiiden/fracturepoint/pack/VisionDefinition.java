package com.raiiiden.fracturepoint.pack;

import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public record VisionDefinition(
   ResourceLocation id,
   String displayName,
   String translationKey,
   VisionDefinition.Kind kind,
   ResourceLocation postEffect,
   Map<String, float[]> uniforms,
   boolean amplifyLight,
   VisionDefinition.EntityRendering entityRendering,
   int color,
   ResourceLocation toggleSound
) {
   public Component name() {
      return this.translationKey.isBlank() ? Component.literal(this.displayName) : Component.translatable(this.translationKey);
   }

   public enum EntityRendering {
      NONE,
      FULLBRIGHT,
      THERMAL;
   }

   public enum Kind {
      NIGHT_VISION,
      THERMAL,
      DIGITAL,
      CUSTOM;
   }
}
