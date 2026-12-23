package com.atsuishio.superbwarfare.mobeffect

import com.atsuishio.superbwarfare.init.ModMobEffects
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.LivingHealEvent
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent

@EventBusSubscriber
public object TraumaMobEffect : MobEffect(MobEffectCategory.HARMFUL, 16035252) {
   @SubscribeEvent
   public fun onLivingHeal(event: LivingHealEvent) {
      val var10000: MobEffectInstance = event.getEntity().getEffect(ModMobEffects.TRAUMA)
      if (var10000 != null) {
         val amp: Int = var10000.getAmplifier() + 1
         if (amp >= 10) {
            event.setCanceled(true)
         } else {
            event.setAmount(event.getAmount() * ((float)1 - (float)amp * 0.1F))
         }
      }
   }

   @SubscribeEvent
   public fun onLivingHurt(event: LivingIncomingDamageEvent) {
      val var10000: MobEffectInstance = event.getEntity().getEffect(ModMobEffects.TRAUMA)
      if (var10000 != null) {
         event.setAmount(event.getAmount() * ((float)1 + (float)(var10000.getAmplifier() + 1) * 0.15F))
      }
   }
}
