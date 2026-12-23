package com.concorddeco.platform;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class Hud {
   private Hud() {
   }

   public static net.minecraft.client.gui.LayeredDraw.Layer overlay(Hud.Layer layer) {
      return (graphics, delta) -> layer.render(graphics, delta.getGameTimeDeltaPartialTick(false), graphics.guiWidth(), graphics.guiHeight());
   }

   public static ResourceLocation id(String name) {
      return Ids.of("concord_deco", name);
   }

   @FunctionalInterface
   public interface Layer {
      void render(GuiGraphics var1, float var2, int var3, int var4);
   }
}
