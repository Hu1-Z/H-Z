package me.xjqsh.lrtactical.handler;

import me.xjqsh.lrtactical.init.ModEffects;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre;

@EventBusSubscriber(modid = "lrtactical", bus = Bus.GAME)
public class EntityHurtEventHandler {
   @SubscribeEvent
   public static void onEntityHurt(Pre event) {
      if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
         MobEffectInstance effect = event.getEntity().getEffect(ModEffects.FLAMMABLE);
         if (effect != null) {
            float additionalDamage = 2.0F + effect.getAmplifier() * 0.5F;
            event.setNewDamage(event.getNewDamage() * additionalDamage);
         }
      }
   }
}
