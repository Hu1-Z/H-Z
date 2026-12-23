package com.raiiiden.fracturepoint.effect;

import com.raiiiden.fracturepoint.config.FPConfig;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class CureEffect extends MobEffect {
   public CureEffect() {
      super(MobEffectCategory.BENEFICIAL, 16777215);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      for (String id : (List)FPConfig.CURE_CANCELED_EFFECTS.get()) {
         ResourceLocation location = ResourceLocation.tryParse(id);
         if (location != null) {
            BuiltInRegistries.MOB_EFFECT.getHolder(location).ifPresent(effect -> {
               if (entity.hasEffect(effect)) {
                  entity.removeEffect(effect);
               }
            });
         }
      }

      return true;
   }

   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return true;
   }
}
