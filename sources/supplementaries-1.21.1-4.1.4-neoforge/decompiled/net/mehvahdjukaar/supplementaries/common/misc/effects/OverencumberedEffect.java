package net.mehvahdjukaar.supplementaries.common.misc.effects;

import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import org.jetbrains.annotations.Nullable;

public class OverencumberedEffect extends MobEffect {
   public OverencumberedEffect() {
      super(MobEffectCategory.HARMFUL, 7095583);
      this.addAttributeModifier(Attributes.MOVEMENT_SPEED, Supplementaries.res("overencumbered_speed_debuff"), -0.15F, Operation.ADD_MULTIPLIED_TOTAL);
   }

   public boolean isInstantenous() {
      return false;
   }

   public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
      return false;
   }

   public void applyInstantenousEffect(@Nullable Entity pSource, @Nullable Entity pIndirectSource, LivingEntity pLivingEntity, int pAmplifier, double pHealth) {
   }

   public void addAttributeModifiers(AttributeMap attributeMap, int amplifier) {
      if (amplifier > 1) {
         super.addAttributeModifiers(attributeMap, amplifier - 2);
      }
   }
}
