package com.concorddeco.init;

import com.concorddeco.platform.Ids;
import com.concorddeco.platform.Reg;
import com.concorddeco.platform.Registrar;
import com.concorddeco.wire.Wire;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public final class ModEffects {
   public static final Registrar<MobEffect> EFFECTS = Registrar.of(Registries.MOB_EFFECT);
   public static final Reg<MobEffect> ENTANGLED = EFFECTS.register(
      "entangled",
      () -> new ModEffects.Entangled()
         .addAttributeModifier(Attributes.MOVEMENT_SPEED, Ids.of("concord_deco", "entangled"), -0.85, Operation.ADD_MULTIPLIED_TOTAL)
   );

   private ModEffects() {
   }

   private static final class Entangled extends MobEffect {
      Entangled() {
         super(MobEffectCategory.HARMFUL, 8028038);
      }

      public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
         return duration % 20 == 0;
      }

      public boolean applyEffectTick(LivingEntity entity, int amplifier) {
         if (Wire.catches(entity)) {
            entity.hurt(Wire.damage(entity.level()), 1.0F);
         }

         return true;
      }
   }
}
