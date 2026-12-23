package com.raiiiden.fracturepoint.pack;

import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public record ItemInfo(
   String namespace,
   String id,
   ResourceLocation registryName,
   String displayName,
   String translationKey,
   List<String> lore,
   List<String> loreTranslationKeys,
   ResourceLocation icon,
   String creativeTab,
   int stackSize,
   JsonObject recipe,
   List<ResourceLocation> tags
) {
   public Component name() {
      return this.translationKey.isBlank() ? Component.literal(this.displayName) : Component.translatable(this.translationKey);
   }

   public void appendLore(List<Component> tooltip) {
      for (String line : this.lore) {
         tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
      }

      for (String key : this.loreTranslationKeys) {
         tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
      }
   }
}
