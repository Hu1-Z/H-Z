package com.tacz.guns.event;

import com.tacz.guns.init.ModAttributes;
import com.tacz.guns.init.ModDamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre;

@EventBusSubscriber
public class EntityDamageEvent {
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onLivingHurt(Pre event) {
      if (event.getSource().is(ModDamageTypes.BULLETS_TAG)) {
         LivingEntity living = event.getEntity();
         AttributeInstance resistance = living.getAttribute(ModAttributes.BULLET_RESISTANCE.getDelegate());
         if (resistance != null) {
            float modifiedDamage = event.getNewDamage() * (float)(1.0 - resistance.getValue());
            event.setNewDamage(modifiedDamage);
         }
      }
   }
}
