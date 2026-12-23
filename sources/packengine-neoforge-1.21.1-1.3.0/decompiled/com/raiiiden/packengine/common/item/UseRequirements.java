package com.raiiiden.packengine.common.item;

import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;

public record UseRequirements(
   float minMissingHealth,
   int minMissingFood,
   Set<ResourceLocation> requiredEffects,
   Set<ResourceLocation> forbiddenEffects,
   Boolean onFire,
   String failureMessage,
   String failureTranslationKey
) {
   public static final UseRequirements NONE = new UseRequirements(0.0F, 0, Set.of(), Set.of(), null, "", "");

   public boolean test(Player player) {
      if (player.getMaxHealth() - player.getHealth() < this.minMissingHealth) {
         return false;
      }

      if (20 - player.getFoodData().getFoodLevel() < this.minMissingFood) {
         return false;
      }

      if (this.onFire != null && player.isOnFire() != this.onFire) {
         return false;
      }

      for (ResourceLocation id : this.requiredEffects) {
         Holder<MobEffect> effect = (Holder<MobEffect>)BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
         if (effect == null || !player.hasEffect(effect)) {
            return false;
         }
      }

      for (ResourceLocation id : this.forbiddenEffects) {
         Holder<MobEffect> effect = (Holder<MobEffect>)BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
         if (effect != null && player.hasEffect(effect)) {
            return false;
         }
      }

      return true;
   }

   public Component failureComponent() {
      if (this.failureTranslationKey != null && !this.failureTranslationKey.isBlank()) {
         return Component.translatable(this.failureTranslationKey);
      } else {
         return this.failureMessage != null && !this.failureMessage.isBlank() ? Component.literal(this.failureMessage) : null;
      }
   }
}
