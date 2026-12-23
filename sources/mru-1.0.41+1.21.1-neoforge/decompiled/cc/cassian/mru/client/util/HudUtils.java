package cc.cassian.mru.client.util;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class HudUtils {
   public static void drawString(GuiGraphics guiGraphics, Font font, Component text, int x, int y, Integer color) {
      guiGraphics.drawString(font, text, x, y, color);
   }

   public static void drawString(GuiGraphics guiGraphics, Font font, String text, int x, int y, Integer color) {
      guiGraphics.drawString(font, text, x, y, color);
   }

   public static void blit(
      GuiGraphics guiGraphics, ResourceLocation texture, int x, int y, int uOffset, int vOffset, int uWidth, int vHeight, int textureWidth, int textureHeight
   ) {
      guiGraphics.blit(texture, x, y, 0, uOffset, vOffset, uWidth, vHeight, textureWidth, textureHeight);
   }

   public static void blit(
      GuiGraphics guiGraphics,
      ResourceLocation id,
      int x,
      int y,
      float u,
      float v,
      int width,
      int height,
      int uWidth,
      int vHeight,
      int textureWidth,
      int textureHeight,
      int color
   ) {
      guiGraphics.blit(id, x, y, 0, u, v, uWidth, vHeight, textureWidth, textureHeight);
   }

   public static void blitSprite(GuiGraphics guiGraphics, ResourceLocation background, int x, int y, int width, int height) {
      guiGraphics.blitSprite(background, x, y, width, height);
   }

   public static void blitSprite(GuiGraphics guiGraphics, ResourceLocation texture, int x, int y) {
      blitSprite(guiGraphics, texture, x, y, 16);
   }

   public static void blitSprite(GuiGraphics guiGraphics, ResourceLocation texture, int x, int y, int size) {
      blit(guiGraphics, texture, x, y, 0, 0, size, size, size, size);
   }

   public static boolean shouldCancelRender(Minecraft mc, boolean enabled, boolean hideFromDebug) {
      if (mc.options.hideGui) {
         return true;
      } else if (!enabled) {
         return true;
      } else {
         return hideFromDebug ? mc.getDebugOverlay().showDebugScreen() : false;
      }
   }

   public static void setScreen(Function<Screen, Screen> screenConstructor) {
      Minecraft mc = Minecraft.getInstance();
      Screen parent = mc.screen;
      setScreen(screenConstructor.apply(parent));
   }

   public static void setScreen(Screen screen) {
      Minecraft mc = Minecraft.getInstance();
      mc.setScreen(screen);
   }

   public static void sendSystemMessage(Player player, MutableComponent mutableComponent) {
      player.displayClientMessage(mutableComponent, false);
   }

   public static void sendOverlayMessage(Player player, MutableComponent mutableComponent) {
      player.displayClientMessage(mutableComponent, true);
   }

   public static void blit(
      GuiGraphics graphics, ResourceLocation headerSeparator, int x, int y, float v, float v1, int width, int vHeight, int textureWidth, int textureHeight
   ) {
      graphics.blit(headerSeparator, x, y, v, v1, width, vHeight, textureWidth, textureHeight);
   }

   public static void blitSprite(
      GuiGraphics guiGraphics, ResourceLocation craftingShapeless, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight
   ) {
      guiGraphics.blit(craftingShapeless, x, y, u, v, width, height, textureWidth, textureHeight);
   }
}
