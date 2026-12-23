package me.xjqsh.lrtactical.capability;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre;

@EventBusSubscriber(modid = "lrtactical")
public class TickHandler {
   @SubscribeEvent
   public static void onPlayerTick(Pre event) {
      CustomItemCoolDowns.get(event.getEntity()).ifPresent(CustomItemCoolDowns::tick);
      CombatProperties.get(event.getEntity()).ifPresent(CombatProperties::tick);
   }
}
