package com.vinlanx.explosionoverhaul;

import com.vinlanx.explosionoverhaul.client.ModKeyMappings;
import com.vinlanx.explosionoverhaul.client.compat.RenderGuiOverlayEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(Dist.CLIENT)
public class ScanPromptHUD {
   private static boolean isVisible = false;

   public static boolean isVisible() {
      return isVisible;
   }

   public static void setVisible(boolean visible) {
      isVisible = visible;
      if (!visible) {
         ScanInfoHUD.setVisible(false);
      }
   }

   @SubscribeEvent
   public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Post event) {
      if (isVisible) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            if (mc.player.hasPermissions(2) || mc.hasSingleplayerServer()) {
               GuiGraphics guiGraphics = event.getGuiGraphics();
               String promptText = BlockIndexManager.isRescanMode() ? "Rescan all chunks?" : "Start chunk scanning?";
               int x = 10;
               int y = 10;
               String key1Text = "[" + ModKeyMappings.ACCEPT_SCAN.getTranslatedKeyMessage().getString() + "] = Yes";
               String key2Text = "[" + ModKeyMappings.DECLINE_SCAN.getTranslatedKeyMessage().getString() + "] = No";
               String key3Text = "[" + ModKeyMappings.INFO_SCAN.getTranslatedKeyMessage().getString() + "] = Info";
               int maxWidth = Math.max(mc.font.width(promptText), mc.font.width("Press " + key1Text + ", " + key2Text + ", " + key3Text));
               guiGraphics.fill(x - 5, y - 5, x + maxWidth + 10, y + 35, Integer.MIN_VALUE);
               guiGraphics.drawString(mc.font, promptText, x, y, 16777215);
               int currentX = x;
               int textY = y + 12;
               guiGraphics.drawString(mc.font, "Press ", currentX, textY, 16777215);
               currentX += mc.font.width("Press ");
               guiGraphics.drawString(mc.font, key1Text, currentX, textY, 65280);
               currentX += mc.font.width(key1Text);
               guiGraphics.drawString(mc.font, ", ", currentX, textY, 16777215);
               currentX += mc.font.width(", ");
               guiGraphics.drawString(mc.font, key2Text, currentX, textY, 16711680);
               currentX += mc.font.width(key2Text);
               guiGraphics.drawString(mc.font, ", ", currentX, textY, 16777215);
               currentX += mc.font.width(", ");
               guiGraphics.drawString(mc.font, key3Text, currentX, textY, 16776960);
            }
         }
      }
   }
}
