package com.vinlanx.explosionoverhaul.client;

import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ScreenEvent.Render.Post;

public final class TestWatermarkOverlay {
   public static final boolean ENABLED = false;
   private static final String TEXT = "1.21.1 NEOFORGE TEST";
   private static final int COLOR = 452984831;
   private static final int STEP_X = 180;
   private static final int STEP_Y = 48;

   private TestWatermarkOverlay() {
   }

   @SubscribeEvent
   public static void onScreenRender(Post event) {
      render(event.getGuiGraphics());
   }

   public static void render(GuiGraphics graphics) {
   }
}
