package me.xjqsh.lrtactical.effect;

import java.util.Set;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.EffectCure;

public class BurnedEffect extends MobEffect {
   public BurnedEffect(int pColor) {
      super(MobEffectCategory.HARMFUL, pColor);
   }

   public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance instance) {
      cures.clear();
   }

   public boolean applyEffectTick(LivingEntity pLivingEntity, int pAmplifier) {
      if (pLivingEntity.isOnFire()) {
         int r = pLivingEntity.getRemainingFireTicks();
         if (r < 40) {
            pLivingEntity.setRemainingFireTicks(r + 40);
         }
      }

      return true;
   }

   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return duration % 20 == 0;
   }
}
