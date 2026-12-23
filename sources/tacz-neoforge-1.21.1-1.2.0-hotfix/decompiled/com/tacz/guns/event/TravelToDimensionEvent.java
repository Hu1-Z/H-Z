package com.tacz.guns.event;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;

@EventBusSubscriber
public class TravelToDimensionEvent {
   @SubscribeEvent
   public static void onTravelToDimension(EntityTravelToDimensionEvent event) {
      if (event.getEntity() instanceof LivingEntity livingEntity && livingEntity.getMainHandItem().getItem() instanceof IGun) {
         IGunOperator.fromLivingEntity(livingEntity).initialData();
      }
   }
}
