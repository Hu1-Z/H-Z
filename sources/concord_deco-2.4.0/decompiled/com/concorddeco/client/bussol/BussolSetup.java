package com.concorddeco.client.bussol;

import com.concorddeco.platform.Hud;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber(modid = "concord_deco", bus = Bus.MOD, value = Dist.CLIENT)
public final class BussolSetup {
   private BussolSetup() {
   }

   @SubscribeEvent
   public static void onRegisterOverlays(RegisterGuiLayersEvent event) {
      event.registerBelowAll(Hud.id("bussol"), Hud.overlay(BussolOverlay.INSTANCE));
   }
}
