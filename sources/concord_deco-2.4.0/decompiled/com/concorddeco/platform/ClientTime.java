package com.concorddeco.platform;

import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public final class ClientTime {
   private ClientTime() {
   }

   public static float partialTick(RenderLevelStageEvent event) {
      return event.getPartialTick().getGameTimeDeltaPartialTick(false);
   }

   public static float partialTick(RenderGuiLayerEvent event) {
      return event.getPartialTick().getGameTimeDeltaPartialTick(false);
   }
}
