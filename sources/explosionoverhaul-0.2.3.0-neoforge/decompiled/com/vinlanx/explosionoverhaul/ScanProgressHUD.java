package com.vinlanx.explosionoverhaul;

import com.vinlanx.explosionoverhaul.client.compat.RenderGuiOverlayEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(Dist.CLIENT)
public class ScanProgressHUD {
   private static int totalChunks = 0;
   private static int scannedChunks = 0;
   private static boolean isComplete = false;
   private static boolean isVisible = false;
   private static long hideTime = 0L;
   private static final long HIDE_DELAY = 4000L;
   private static int lampsFound = 0;
   private static int dripstonesFound = 0;
   private static int glassBlocksFound = 0;
   private static long startTime = 0L;
   private static double chunksPerSecond = 0.0;

   public static void updateProgress(int total, int scanned, boolean complete) {
      updateProgress(total, scanned, complete, 0, 0, 0);
   }

   public static void updateProgress(int total, int scanned, boolean complete, int lamps, int dripstones, int glass) {
      if (!(Boolean)Config.COMMON.scan.enableBlockIndexing.get()) {
         reset();
      } else {
         totalChunks = total;
         scannedChunks = scanned;
         boolean wasComplete = isComplete;
         isComplete = complete;
         lampsFound = lamps;
         dripstonesFound = dripstones;
         glassBlocksFound = glass;
         if (scannedChunks == 0 && totalChunks > 0 && !isComplete) {
            startTime = System.currentTimeMillis();
            chunksPerSecond = 0.0;
         }

         if (scannedChunks > 0 && !isComplete && startTime > 0L) {
            long currentTime = System.currentTimeMillis();
            long elapsedTime = currentTime - startTime;
            if (elapsedTime > 1000L) {
               chunksPerSecond = scannedChunks / (elapsedTime / 1000.0);
            }
         }

         if (total > 0) {
            if (complete && !wasComplete) {
               hideTime = System.currentTimeMillis() + 4000L;
               isVisible = true;
            } else if (!complete) {
               isVisible = true;
               hideTime = 0L;
            }
         } else if (total == 0) {
            reset();
         }
      }
   }

   public static void reset() {
      totalChunks = 0;
      scannedChunks = 0;
      isComplete = false;
      isVisible = false;
      hideTime = 0L;
      lampsFound = 0;
      dripstonesFound = 0;
      glassBlocksFound = 0;
      startTime = 0L;
      chunksPerSecond = 0.0;
   }

   private static String getEstimatedTimeRemaining() {
      if (isComplete) {
         return "Complete!";
      }

      if (totalChunks > 0 && scannedChunks > 0 && !(chunksPerSecond <= 0.1)) {
         int remainingChunks = totalChunks - scannedChunks;
         double secondsRemaining = remainingChunks / chunksPerSecond;
         if (secondsRemaining < 0.0) {
            return "Calculating...";
         }

         int minutes = (int)(secondsRemaining / 60.0);
         int seconds = (int)(secondsRemaining % 60.0);
         return String.format("ETA: %02d:%02d", minutes, seconds);
      } else {
         return "Calculating...";
      }
   }

   @SubscribeEvent
   public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Post event) {
      if ((Boolean)Config.COMMON.scan.enableBlockIndexing.get()) {
         if ((Boolean)Config.COMMON.scan.showScanProgressHUD.get()) {
            if (isVisible) {
               if (totalChunks > 0) {
                  if (!ScanPromptHUD.isVisible() && !ScanInfoHUD.isVisible() && !ScanLoadPromptHUD.isVisible() && !ScanLoadInfoHUD.isVisible()) {
                     Minecraft mc = Minecraft.getInstance();
                     if (mc.player != null) {
                        if (mc.player.hasPermissions(2) || mc.hasSingleplayerServer()) {
                           if (isComplete && System.currentTimeMillis() > hideTime) {
                              isVisible = false;
                           } else {
                              GuiGraphics guiGraphics = event.getGuiGraphics();
                              Font font = mc.font;
                              float progress = totalChunks > 0 ? (float)scannedChunks / totalChunks : 0.0F;
                              int percentage = isComplete ? 100 : Math.round(progress * 100.0F);
                              String statusText;
                              if (isComplete) {
                                 statusText = "Scan Complete! (100%)";
                              } else {
                                 statusText = String.format("Scanning Chunks: %d%%", percentage);
                              }

                              String detailText = String.format("%d / %d chunks", scannedChunks, totalChunks);
                              String blockCountText = String.format("Lamps: %d; Dripstones: %d; Glass: %d", lampsFound, dripstonesFound, glassBlocksFound);
                              String timeText = getEstimatedTimeRemaining();
                              int x = 10;
                              int y = 10;
                              int textColor = isComplete ? 65280 : 16777215;
                              int shadowColor = 0;
                              int maxWidth = Math.max(
                                 Math.max(Math.max(font.width(statusText), font.width(detailText)), font.width(blockCountText)), font.width(timeText)
                              );
                              int bgWidth = Math.max(maxWidth, 100) + 10;
                              int bgHeight = 64;
                              guiGraphics.fill(x - 5, y - 2, x + bgWidth, y + bgHeight, Integer.MIN_VALUE);
                              guiGraphics.drawString(font, statusText, x, y, textColor);
                              guiGraphics.drawString(font, detailText, x, y + 12, 11184810);
                              guiGraphics.drawString(font, blockCountText, x, y + 24, 13421772);
                              int timeTextColor = isComplete ? 65280 : 16776960;
                              guiGraphics.drawString(font, timeText, x, y + 36, timeTextColor);
                              int barWidth = 100;
                              int barHeight = 4;
                              int barX = x;
                              int barY = y + 52;
                              guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, -13421773);
                              int progressWidth = isComplete ? barWidth : (int)(barWidth * progress);
                              int barColor = isComplete ? -16711936 : -16733696;
                              guiGraphics.fill(barX, barY, barX + progressWidth, barY + barHeight, barColor);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
