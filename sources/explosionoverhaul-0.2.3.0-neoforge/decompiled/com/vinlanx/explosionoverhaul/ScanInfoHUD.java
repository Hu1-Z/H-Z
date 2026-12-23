package com.vinlanx.explosionoverhaul;

import com.vinlanx.explosionoverhaul.client.ModKeyMappings;
import com.vinlanx.explosionoverhaul.client.compat.RenderGuiOverlayEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(Dist.CLIENT)
public class ScanInfoHUD {
   private static boolean isVisible = false;

   public static boolean isVisible() {
      return isVisible;
   }

   public static void setVisible(boolean visible) {
      isVisible = visible;
   }

   @SubscribeEvent
   public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Post event) {
      if (isVisible) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            if (mc.player.hasPermissions(2) || mc.hasSingleplayerServer()) {
               GuiGraphics guiGraphics = event.getGuiGraphics();
               String[] infoLines = new String[]{
                  "§6§lChunk Scanning Information",
                  "",
                  "§eWhat is chunk scanning?",
                  "§7Chunk scanning analyzes your world to find",
                  "§7and index specific blocks for explosion effects:",
                  "",
                  "§a• §7Redstone Lamps §7- for lamp flickering effects",
                  "§a• §7Pointed Dripstone §7- for dripstone collapse in caves",
                  "§a• §7Glass Blocks §7- for realistic glass breaking",
                  "",
                  "§eWhy scan chunks?",
                  "§7This allows the mod to create more realistic",
                  "§7explosion effects by knowing where these",
                  "§7blocks are located in your world.",
                  "",
                  "§ePerformance:",
                  "§7Scanning happens in background and won't",
                  "§7affect your gameplay. You can adjust speed",
                  "§7in mod settings if needed.",
                  "",
                  "§cPress [" + ModKeyMappings.INFO_SCAN.getTranslatedKeyMessage().getString() + "] again to close this info"
               };
               int maxWidth = 0;

               for (String line : infoLines) {
                  int lineWidth = mc.font.width(line);
                  if (lineWidth > maxWidth) {
                     maxWidth = lineWidth;
                  }
               }

               int windowWidth = maxWidth + 20;
               int windowHeight = infoLines.length * 12 + 20;
               int screenWidth = mc.getWindow().getGuiScaledWidth();
               int screenHeight = mc.getWindow().getGuiScaledHeight();
               int x = (screenWidth - windowWidth) / 2;
               int y = (screenHeight - windowHeight) / 2;
               guiGraphics.fill(x - 5, y - 5, x + windowWidth, y + windowHeight, -536870912);
               guiGraphics.fill(x - 6, y - 6, x + windowWidth + 1, y - 5, -12303292);
               guiGraphics.fill(x - 6, y + windowHeight, x + windowWidth + 1, y + windowHeight + 1, -12303292);
               guiGraphics.fill(x - 6, y - 5, x - 5, y + windowHeight, -12303292);
               guiGraphics.fill(x + windowWidth, y - 5, x + windowWidth + 1, y + windowHeight, -12303292);

               for (int i = 0; i < infoLines.length; i++) {
                  String line = infoLines[i];
                  if (!line.isEmpty()) {
                     guiGraphics.drawString(mc.font, line, x + 10, y + 10 + i * 12, 16777215);
                  }
               }
            }
         }
      }
   }
}
