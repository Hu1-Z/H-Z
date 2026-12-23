package com.vinlanx.explosionoverhaul.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent.Post;

@EventBusSubscriber(modid = "explosionoverhaul", value = Dist.CLIENT)
public final class BlurEventHandler {
   private BlurEventHandler() {
   }

   @SubscribeEvent
   public static void onRenderFramePost(Post event) {
      Blur.render(Blur.RenderStage.WORLD);
   }

   @SubscribeEvent
   public static void onRenderHand(RenderHandEvent event) {
      Blur.render(Blur.RenderStage.HAND);
   }

   @SubscribeEvent
   public static void onRenderGuiPost(net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) {
      Blur.render(Blur.RenderStage.HUD);
   }
}
