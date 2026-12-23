package com.raiiiden.packengine.event;

import java.util.ArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record ClearEffectsEvent(ClearEffectsEvent.Category category) implements UseAction {
   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      if (this.category == ClearEffectsEvent.Category.ALL) {
         target.removeAllEffects();
      } else {
         for (MobEffectInstance instance : new ArrayList(target.getActiveEffects())) {
            Holder<MobEffect> effect = instance.getEffect();
            MobEffectCategory actual = ((MobEffect)effect.value()).getCategory();
            if (this.category == ClearEffectsEvent.Category.BENEFICIAL && actual == MobEffectCategory.BENEFICIAL
               || this.category == ClearEffectsEvent.Category.HARMFUL && actual == MobEffectCategory.HARMFUL) {
               target.removeEffect(effect);
            }
         }
      }
   }

   public enum Category {
      ALL,
      BENEFICIAL,
      HARMFUL;
   }
}
