package com.vinlanx.explosionoverhaul;

import com.vinlanx.explosionoverhaul.client.ModKeyMappings;
import com.vinlanx.explosionoverhaul.client.compat.RenderGuiOverlayEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(Dist.CLIENT)
public class ScanLoadInfoHUD {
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
                  "§6§lExisting Scan Data Found",
                  "",
                  "§eThis world has previously scanned block data.",
                  "§eYou have two options:",
                  "",
                  "§a§l[" + ModKeyMappings.ACCEPT_SCAN.getTranslatedKeyMessage().getString() + "] Load Data §r§7- Load existing scan results",
                  "§7• Instant setup - no waiting time",
                  "§7• Uses previously found block positions",
                  "§7• May miss blocks placed after last scan",
                  "§7• Recommended for established worlds",
                  "",
                  "§c§l[" + ModKeyMappings.DECLINE_SCAN.getTranslatedKeyMessage().getString() + "] New Scan §r§7- Perform fresh scan",
                  "§7• Scans all chunks for current blocks",
                  "§7• Takes time but finds all blocks",
                  "§7• Replaces old data with new results",
                  "§7• Recommended if world changed significantly",
                  "",
                  "§eNote: §7Block changes are tracked automatically",
                  "§7after loading, so both options work well for",
                  "§7ongoing gameplay.",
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
