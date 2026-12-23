package dev.rilith.swinginglanterns.client.debug;

import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.physics.LanternPhysicsDebug;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class LanternDebugTracker {
   private static final Minecraft CLIENT = Minecraft.getInstance();
   private static boolean overlayEnabled = false;
   @Nullable
   private static LanternDebugTracker.DebugSample latestSample = null;
   private static LanternDebugTracker.DebugSample lastAnySample = null;

   private LanternDebugTracker() {
   }

   public static boolean shouldRenderRaycasts(Level world, BlockPos pos) {
      if (!overlayEnabled) {
         return false;
      }

      String dimension = world.dimension().location().toString();
      return latestSample != null && latestSample.pos().equals(pos) && latestSample.dimension().equals(dimension)
         ? true
         : lastAnySample != null && lastAnySample.pos().equals(pos) && lastAnySample.dimension().equals(dimension);
   }

   public static boolean isOverlayEnabled() {
      return overlayEnabled;
   }

   @Nullable
   public static BlockPos getRaycastTarget(Level world) {
      if (!overlayEnabled) {
         return null;
      } else {
         String dimension = world.dimension().location().toString();
         if (latestSample != null && latestSample.dimension().equals(dimension)) {
            return latestSample.pos();
         } else {
            return lastAnySample != null && lastAnySample.dimension().equals(dimension) ? lastAnySample.pos() : null;
         }
      }
   }

   public static void clearSamples(Level world, BlockPos pos) {
      String dimension = world.dimension().location().toString();
      if (latestSample != null && latestSample.pos().equals(pos) && latestSample.dimension().equals(dimension)) {
         latestSample = null;
      }

      if (lastAnySample != null && lastAnySample.pos().equals(pos) && lastAnySample.dimension().equals(dimension)) {
         lastAnySample = null;
      }
   }

   public static void toggle() {
      overlayEnabled = !overlayEnabled;
      if (overlayEnabled) {
         LanternPhysicsDebug.armCapture();
      }

      if (CLIENT.player != null) {
         CLIENT.player
            .displayClientMessage(
               Component.translatable(overlayEnabled ? "message.swinginglanterns.debug_overlay.enabled" : "message.swinginglanterns.debug_overlay.disabled"),
               true
            );
      }
   }

   public static void pushSample(
      Level world,
      BlockPos pos,
      double ticks,
      float tiltX,
      float tiltZ,
      float yaw,
      float spin,
      float windExposure,
      float targetWindExposure,
      float openness,
      float weatherBoost,
      float windDirX,
      float windDirZ,
      float leanFactor,
      float directionalLean,
      float baseSpeed,
      float speedMultiplier,
      float targetSpeedMultiplier,
      float effectiveSpeed,
      int originClearCount,
      int floorClearCount,
      boolean hasFloor,
      boolean usedFloorRays,
      float raycastLength,
      double downRayLength,
      double floorHitY,
      boolean hasSkyLight,
      boolean skylightBlocked,
      boolean thunderActive,
      boolean rainActive,
      boolean snowActive,
      LanternConfig.WeatherEffectMode weatherMode,
      boolean moveIndoors,
      boolean outdoors,
      boolean applyIndoorSettings,
      float indoorIntensity,
      float indoorSpeed,
      boolean weatherBoostIndoors,
      int skylightLevel,
      boolean skylightCheckEnabled,
      boolean skylightIndoors,
      boolean targeted,
      boolean hasCrumblingOverlay,
      int crumbleStage,
      boolean breakingState,
      boolean crumbleFromOverlay
   ) {
      if (overlayEnabled) {
         String dimension = world.dimension().location().toString();
         long currentTick = world.getGameTime();
         LanternDebugTracker.DebugSample sample = new LanternDebugTracker.DebugSample(
            dimension,
            pos,
            ticks,
            currentTick,
            tiltX,
            tiltZ,
            yaw,
            spin,
            windExposure,
            targetWindExposure,
            openness,
            weatherBoost,
            windDirX,
            windDirZ,
            leanFactor,
            directionalLean,
            baseSpeed,
            speedMultiplier,
            targetSpeedMultiplier,
            effectiveSpeed,
            originClearCount,
            floorClearCount,
            hasFloor,
            usedFloorRays,
            raycastLength,
            downRayLength,
            floorHitY,
            hasSkyLight,
            skylightBlocked,
            thunderActive,
            rainActive,
            snowActive,
            weatherMode,
            moveIndoors,
            outdoors,
            applyIndoorSettings,
            indoorIntensity,
            indoorSpeed,
            weatherBoostIndoors,
            skylightLevel,
            skylightCheckEnabled,
            skylightIndoors,
            targeted,
            hasCrumblingOverlay,
            crumbleStage,
            breakingState,
            crumbleFromOverlay
         );
         if (targeted || latestSample == null) {
            latestSample = sample;
         }

         lastAnySample = sample;
      }
   }

   public static void render(GuiGraphics context) {
      if (overlayEnabled && CLIENT.options != null) {
         Font renderer = CLIENT.font;
         if (renderer != null) {
            LanternDebugTracker.DebugSample sample = latestSample != null ? latestSample : lastAnySample;
            List<Component> leftLines = new ArrayList<>();
            List<Component> rightLines = new ArrayList<>();
            if (sample == null) {
               leftLines.add(Component.literal("Lantern Debug: no data (get closer / look at a lantern)"));
            } else {
               BlockPos pos = sample.pos();
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Lantern Debug (target: %s)", sample.targeted() ? "looking" : "last seen")));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Dimension: %s", sample.dimension())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Position: %d %d %d", pos.getX(), pos.getY(), pos.getZ())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Swing phase: %.2f", sample.ticks())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Tilt angle X axis: %.3f", sample.tiltX())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Tilt angle Z axis: %.3f", sample.tiltZ())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Yaw angle: %.3f", sample.yaw())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Spin angle: %.3f", sample.spin())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Wind direction X axis: %.2f", sample.windDirX())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Wind direction Z axis: %.2f", sample.windDirZ())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Base swing speed: %.2f", sample.baseSpeed())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Speed multiplier: %.2f", sample.speedMultiplier())));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Effective swing speed: %.2f", sample.effectiveSpeed())));
               double spin = Math.sqrt(
                  LanternPhysicsDebug.spinX * LanternPhysicsDebug.spinX
                     + LanternPhysicsDebug.spinY * LanternPhysicsDebug.spinY
                     + LanternPhysicsDebug.spinZ * LanternPhysicsDebug.spinZ
               );
               leftLines.add(Component.literal(""));
               leftLines.add(Component.literal("-- physics (" + LanternPhysicsDebug.subjectDescription() + ") --"));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Frame spin: %.5f rad/tick (%.1f RPM)", spin, spin * 60.0 * 20.0 / (Math.PI * 2))));
               leftLines.add(
                  Component.literal(
                     String.format(
                        Locale.ROOT, "Frame spin axis: %.3f %.3f %.3f", LanternPhysicsDebug.spinX, LanternPhysicsDebug.spinY, LanternPhysicsDebug.spinZ
                     )
                  )
               );
               leftLines.add(
                  Component.literal(
                     String.format(Locale.ROOT, "Frame speed: %.4f  force: %.5f", LanternPhysicsDebug.frameSpeed, LanternPhysicsDebug.frameForce)
                  )
               );
               leftLines.add(
                  Component.literal(
                     String.format(
                        Locale.ROOT, "Centrifugal peak: %.5f%s", LanternPhysicsDebug.peakCentrifugal, LanternPhysicsDebug.centrifugalClamped ? " CLAMPED" : ""
                     )
                  )
               );
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Chain stretch: %+.2f%%", LanternPhysicsDebug.stretch * 100.0)));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Constraint error: %.5f", LanternPhysicsDebug.constraintError)));
               leftLines.add(
                  Component.literal(
                     String.format(Locale.ROOT, "Substeps: %d  collider stride: %d", LanternPhysicsDebug.substeps, LanternPhysicsDebug.colliderStride)
                  )
               );
               leftLines.add(
                  Component.literal(
                     String.format(
                        Locale.ROOT,
                        "Contacts  env: %d  neighbour: %d  entity: %d",
                        LanternPhysicsDebug.environmentContacts,
                        LanternPhysicsDebug.neighbourContacts,
                        LanternPhysicsDebug.entityImpulses
                     )
                  )
               );
               leftLines.add(
                  Component.literal(
                     String.format(
                        Locale.ROOT,
                        "Last entity hit: forza %.5f  segmento %d  giocatore %b",
                        LanternPhysicsDebug.lastEntityImpulse,
                        LanternPhysicsDebug.lastEntitySegment,
                        LanternPhysicsDebug.lastEntityFromPlayer
                     )
                  )
               );
               leftLines.add(
                  Component.literal(
                     String.format(
                        Locale.ROOT,
                        "Gravity (corpo): %.3f %.3f %.3f",
                        LanternPhysicsDebug.gravityX,
                        LanternPhysicsDebug.gravityY,
                        LanternPhysicsDebug.gravityZ
                     )
                  )
               );
               leftLines.add(Component.literal("Candidati: " + String.join(", ", LanternPhysicsDebug.CANDIDATES)));
               leftLines.add(Component.literal(String.format(Locale.ROOT, "Capture: %s", LanternPhysicsDebug.captureStatus())));
               String exposureMode = sample.outdoors() ? "outdoor" : "indoor";
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Exposure current: %.3f", sample.windExposure())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Exposure target: %.3f", sample.targetWindExposure())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Raw openness: %.2f", sample.openness())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Exposure mode: %s", exposureMode)));
               boolean precipitation = sample.rainActive() || sample.thunderActive() || sample.snowActive();
               boolean weatherBoostActive = sample.weatherMode() != LanternConfig.WeatherEffectMode.OFF
                  && precipitation
                  && (sample.outdoors() || sample.applyIndoorSettings() && sample.weatherBoostIndoors());
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Weather effect mode: %s", sample.weatherMode())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Weather boost active: %s", weatherBoostActive)));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Weather boost multiplier: %.2f", sample.weatherBoost())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Raycast length: %.2f", sample.raycastLength())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Down ray length: %.2f", sample.downRayLength())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Origin rays clear: %d/4", sample.originClearCount())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Floor rays clear: %d/4", sample.floorClearCount())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Floor hit Y: %.2f", sample.floorHitY())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Floor found: %s", sample.hasFloor())));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Floor rays used: %s", sample.usedFloorRays())));
               String skylightText;
               if (sample.skylightLevel() < 0) {
                  skylightText = "Skylight level: not available";
               } else {
                  skylightText = String.format(Locale.ROOT, "Skylight level: %d", sample.skylightLevel());
               }

               rightLines.add(Component.literal(skylightText));
               rightLines.add(Component.literal(String.format(Locale.ROOT, "Skylight blocked: %s", sample.skylightBlocked())));
            }

            int leftX = 6;
            int topY = 6;
            int lineHeight = 9 + 2;
            int leftWidth = getMaxWidth(renderer, leftLines);
            drawColumn(context, renderer, leftLines, leftX, topY, leftWidth, lineHeight);
            if (!rightLines.isEmpty()) {
               int rightWidth = getMaxWidth(renderer, rightLines);
               int screenWidth = CLIENT.getWindow().getGuiScaledWidth();
               int rightX = screenWidth - rightWidth - 6;
               int minRightX = leftX + leftWidth + 8;
               if (rightX < minRightX) {
                  rightX = minRightX;
               }

               drawColumn(context, renderer, rightLines, rightX, topY, rightWidth, lineHeight);
            }
         }
      }
   }

   private static int getMaxWidth(Font renderer, List<Component> lines) {
      int maxWidth = 0;

      for (Component line : lines) {
         maxWidth = Math.max(maxWidth, renderer.width(line));
      }

      return maxWidth;
   }

   private static void drawColumn(GuiGraphics context, Font renderer, List<Component> lines, int x, int y, int width, int lineHeight) {
      if (!lines.isEmpty()) {
         int padding = 2;
         context.fill(x - padding, y - padding, x + width + padding, y + lines.size() * lineHeight + padding, -1879048192);

         for (int i = 0; i < lines.size(); i++) {
            context.drawString(renderer, lines.get(i), x, y + i * lineHeight, -2039584, true);
         }
      }
   }

   private record DebugSample(
      String dimension,
      BlockPos pos,
      double ticks,
      long worldTick,
      float tiltX,
      float tiltZ,
      float yaw,
      float spin,
      float windExposure,
      float targetWindExposure,
      float openness,
      float weatherBoost,
      float windDirX,
      float windDirZ,
      float leanFactor,
      float directionalLean,
      float baseSpeed,
      float speedMultiplier,
      float targetSpeedMultiplier,
      float effectiveSpeed,
      int originClearCount,
      int floorClearCount,
      boolean hasFloor,
      boolean usedFloorRays,
      float raycastLength,
      double downRayLength,
      double floorHitY,
      boolean hasSkyLight,
      boolean skylightBlocked,
      boolean thunderActive,
      boolean rainActive,
      boolean snowActive,
      LanternConfig.WeatherEffectMode weatherMode,
      boolean moveIndoors,
      boolean outdoors,
      boolean applyIndoorSettings,
      float indoorIntensity,
      float indoorSpeed,
      boolean weatherBoostIndoors,
      int skylightLevel,
      boolean skylightCheckEnabled,
      boolean skylightIndoors,
      boolean targeted,
      boolean hasCrumblingOverlay,
      int crumbleStage,
      boolean breakingState,
      boolean crumbleFromOverlay
   ) {
   }
}
