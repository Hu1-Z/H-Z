package com.tacz.guns.event;

import com.tacz.guns.util.CycleTaskHelper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Pre;

@EventBusSubscriber
public class ServerTickEvent {
   @SubscribeEvent
   public static void onServerTick(Pre event) {
      CycleTaskHelper.tick();
   }
}
