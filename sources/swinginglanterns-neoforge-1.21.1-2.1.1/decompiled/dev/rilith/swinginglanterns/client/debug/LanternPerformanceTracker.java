package dev.rilith.swinginglanterns.client.debug;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class LanternPerformanceTracker {
   private static final Minecraft CLIENT = Minecraft.getInstance();
   private static final int HISTORY_SIZE = 120;
   private static final LanternPerformanceTracker.FrameMetrics CURRENT = new LanternPerformanceTracker.FrameMetrics();
   private static final LanternPerformanceTracker.FrameSnapshot[] HISTORY = new LanternPerformanceTracker.FrameSnapshot[120];
   private static int historyIndex = 0;
   private static int historyCount = 0;
   private static boolean overlayEnabled = false;

   private LanternPerformanceTracker() {
   }

   public static boolean isEnabled() {
      return overlayEnabled;
   }

   public static void toggle() {
      overlayEnabled = !overlayEnabled;
      clearHistory();
      if (CLIENT.player != null) {
         Component message = Component.translatable(
            overlayEnabled ? "message.swinginglanterns.performance_overlay.enabled" : "message.swinginglanterns.performance_overlay.disabled"
         );
         CLIENT.player.displayClientMessage(message, true);
      }
   }

   public static void recordWindRaycast() {
      if (overlayEnabled) {
         CURRENT.windRaycasts++;
      }
   }

   public static void recordLanternUpdate(
      long durationNs, boolean chainLantern, LanternPerformanceTracker.WindMetrics wind, LanternPerformanceTracker.PhysicsMetrics physics
   ) {
      if (overlayEnabled) {
         CURRENT.lanternUpdates++;
         CURRENT.updateNs += durationNs;
         CURRENT.updateMaxNs = Math.max(CURRENT.updateMaxNs, durationNs);
         if (chainLantern) {
            CURRENT.chainLanternUpdates++;
         }

         CURRENT.windNs = CURRENT.windNs + wind.durationNs();
         if (wind.sampled()) {
            CURRENT.windSamples++;
         } else {
            CURRENT.windCachedFrames++;
         }

         CURRENT.exposureCacheSize = Math.max(CURRENT.exposureCacheSize, wind.cacheSize());
         if (!physics.enabled()) {
            CURRENT.physicsDisabledLanterns++;
         } else {
            CURRENT.physicsEnabledLanterns++;
            CURRENT.physicsNs = CURRENT.physicsNs + physics.durationNs();
            if (physics.skippedSleep()) {
               CURRENT.physicsSleepSkips++;
            }

            if (physics.skippedCull()) {
               CURRENT.physicsCullSkips++;
            }

            if (physics.collisionSampled()) {
               CURRENT.physicsCollisionSamples++;
            }

            CURRENT.physicsCollisionIntervalTotal = CURRENT.physicsCollisionIntervalTotal + physics.collisionSampleInterval();
            CURRENT.physicsSubsteps = CURRENT.physicsSubsteps + physics.substeps();
            CURRENT.physicsColliderChecks = CURRENT.physicsColliderChecks + physics.colliderChecks();
         }
      }
   }

   public static void recordLanternRender(long durationNs, boolean chainRender) {
      if (overlayEnabled) {
         CURRENT.lanternRenders++;
         CURRENT.renderNs += durationNs;
         CURRENT.renderMaxNs = Math.max(CURRENT.renderMaxNs, durationNs);
         if (chainRender) {
            CURRENT.chainLanternRenders++;
         }
      }
   }

   public static void render(GuiGraphics context) {
      if (overlayEnabled || CURRENT.hasData()) {
         finishFrame();
      }

      if (overlayEnabled) {
         Font renderer = CLIENT.font;
         if (renderer != null) {
            LanternPerformanceTracker.FrameSnapshot last = historyCount > 0
               ? HISTORY[(historyIndex - 1 + 120) % 120]
               : LanternPerformanceTracker.FrameSnapshot.EMPTY;
            LanternPerformanceTracker.FrameAverages avg = computeAverages();
            List<Component> lines = new ArrayList<>();
            lines.add(Component.literal(String.format(Locale.ROOT, "Lantern Perf (last / avg %df)", Math.max(1, historyCount))));
            lines.add(
               Component.literal(
                  String.format(
                     Locale.ROOT,
                     "Update: %.3f / %.3f ms | lanterns %.0f / %.1f | max %.3f ms",
                     nsToMs(last.updateNs()),
                     nsToMs(avg.updateNs()),
                     (double)last.lanternUpdates(),
                     avg.lanternUpdates(),
                     nsToMs(last.updateMaxNs())
                  )
               )
            );
            lines.add(
               Component.literal(
                  String.format(
                     Locale.ROOT,
                     "Submit: %.3f / %.3f ms | renders %.0f / %.1f | chain %.0f / %.1f",
                     nsToMs(last.renderNs()),
                     nsToMs(avg.renderNs()),
                     (double)last.lanternRenders(),
                     avg.lanternRenders(),
                     (double)last.chainLanternRenders(),
                     avg.chainLanternRenders()
                  )
               )
            );
            lines.add(
               Component.literal(
                  String.format(
                     Locale.ROOT,
                     "Wind: %.3f / %.3f ms | sampled %.0f / %.1f | cached %.0f / %.1f",
                     nsToMs(last.windNs()),
                     nsToMs(avg.windNs()),
                     (double)last.windSamples(),
                     avg.windSamples(),
                     (double)last.windCachedFrames(),
                     avg.windCachedFrames()
                  )
               )
            );
            lines.add(
               Component.literal(
                  String.format(
                     Locale.ROOT,
                     "Raycasts: %.0f / %.1f | cache size %.0f / %.1f",
                     (double)last.windRaycasts(),
                     avg.windRaycasts(),
                     (double)last.exposureCacheSize(),
                     avg.exposureCacheSize()
                  )
               )
            );
            lines.add(
               Component.literal(
                  String.format(
                     Locale.ROOT,
                     "Physics: %.3f / %.3f ms | enabled %.0f / %.1f | disabled %.0f / %.1f",
                     nsToMs(last.physicsNs()),
                     nsToMs(avg.physicsNs()),
                     (double)last.physicsEnabledLanterns(),
                     avg.physicsEnabledLanterns(),
                     (double)last.physicsDisabledLanterns(),
                     avg.physicsDisabledLanterns()
                  )
               )
            );
            lines.add(
               Component.literal(
                  String.format(
                     Locale.ROOT,
                     "Sleep skips: %.0f / %.1f | cull skips %.0f / %.1f",
                     (double)last.physicsSleepSkips(),
                     avg.physicsSleepSkips(),
                     (double)last.physicsCullSkips(),
                     avg.physicsCullSkips()
                  )
               )
            );
            lines.add(
               Component.literal(
                  String.format(
                     Locale.ROOT,
                     "Collision samples: %.0f / %.1f | avg interval %.2f / %.2f",
                     (double)last.physicsCollisionSamples(),
                     avg.physicsCollisionSamples(),
                     computeAverageInterval(last.physicsCollisionIntervalTotal(), last.physicsEnabledLanterns()),
                     computeAverageInterval(avg.physicsCollisionIntervalTotal(), avg.physicsEnabledLanterns())
                  )
               )
            );
            lines.add(
               Component.literal(
                  String.format(
                     Locale.ROOT,
                     "Substeps: %.0f / %.1f | collider checks %.0f / %.1f",
                     (double)last.physicsSubsteps(),
                     avg.physicsSubsteps(),
                     (double)last.physicsColliderChecks(),
                     avg.physicsColliderChecks()
                  )
               )
            );
            drawBottomLeft(context, renderer, lines);
         }
      }
   }

   private static void clearHistory() {
      historyIndex = 0;
      historyCount = 0;

      for (int i = 0; i < HISTORY.length; i++) {
         HISTORY[i] = null;
      }

      CURRENT.reset();
   }

   private static void finishFrame() {
      LanternPerformanceTracker.FrameSnapshot snapshot = CURRENT.snapshot();
      HISTORY[historyIndex] = snapshot;
      historyIndex = (historyIndex + 1) % 120;
      if (historyCount < 120) {
         historyCount++;
      }

      CURRENT.reset();
   }

   private static LanternPerformanceTracker.FrameAverages computeAverages() {
      if (historyCount <= 0) {
         return LanternPerformanceTracker.FrameAverages.ZERO;
      }

      long updateNs = 0L;
      long renderNs = 0L;
      long windNs = 0L;
      long physicsNs = 0L;
      int lanternUpdates = 0;
      int chainLanternUpdates = 0;
      int lanternRenders = 0;
      int chainLanternRenders = 0;
      int windSamples = 0;
      int windCachedFrames = 0;
      int windRaycasts = 0;
      int exposureCacheSize = 0;
      int physicsEnabledLanterns = 0;
      int physicsDisabledLanterns = 0;
      int physicsSleepSkips = 0;
      int physicsCullSkips = 0;
      int physicsCollisionSamples = 0;
      int physicsCollisionIntervalTotal = 0;
      int physicsSubsteps = 0;
      int physicsColliderChecks = 0;

      for (int i = 0; i < historyCount; i++) {
         LanternPerformanceTracker.FrameSnapshot snapshot = HISTORY[i];
         if (snapshot != null) {
            updateNs += snapshot.updateNs();
            renderNs += snapshot.renderNs();
            windNs += snapshot.windNs();
            physicsNs += snapshot.physicsNs();
            lanternUpdates += snapshot.lanternUpdates();
            chainLanternUpdates += snapshot.chainLanternUpdates();
            lanternRenders += snapshot.lanternRenders();
            chainLanternRenders += snapshot.chainLanternRenders();
            windSamples += snapshot.windSamples();
            windCachedFrames += snapshot.windCachedFrames();
            windRaycasts += snapshot.windRaycasts();
            exposureCacheSize += snapshot.exposureCacheSize();
            physicsEnabledLanterns += snapshot.physicsEnabledLanterns();
            physicsDisabledLanterns += snapshot.physicsDisabledLanterns();
            physicsSleepSkips += snapshot.physicsSleepSkips();
            physicsCullSkips += snapshot.physicsCullSkips();
            physicsCollisionSamples += snapshot.physicsCollisionSamples();
            physicsCollisionIntervalTotal += snapshot.physicsCollisionIntervalTotal();
            physicsSubsteps += snapshot.physicsSubsteps();
            physicsColliderChecks += snapshot.physicsColliderChecks();
         }
      }

      double frames = historyCount;
      return new LanternPerformanceTracker.FrameAverages(
         updateNs / frames,
         renderNs / frames,
         windNs / frames,
         physicsNs / frames,
         lanternUpdates / frames,
         chainLanternUpdates / frames,
         lanternRenders / frames,
         chainLanternRenders / frames,
         windSamples / frames,
         windCachedFrames / frames,
         windRaycasts / frames,
         exposureCacheSize / frames,
         physicsEnabledLanterns / frames,
         physicsDisabledLanterns / frames,
         physicsSleepSkips / frames,
         physicsCullSkips / frames,
         physicsCollisionSamples / frames,
         physicsCollisionIntervalTotal / frames,
         physicsSubsteps / frames,
         physicsColliderChecks / frames
      );
   }

   private static double computeAverageInterval(double intervalTotal, double enabledLanterns) {
      return enabledLanterns <= 0.0 ? 0.0 : intervalTotal / enabledLanterns;
   }

   private static double nsToMs(double nanos) {
      return nanos / 1000000.0;
   }

   private static void drawBottomLeft(GuiGraphics context, Font renderer, List<Component> lines) {
      if (!lines.isEmpty()) {
         int maxWidth = 0;

         for (Component line : lines) {
            maxWidth = Math.max(maxWidth, renderer.width(line));
         }

         int padding = 2;
         int lineHeight = 9 + 2;
         int totalHeight = lines.size() * lineHeight;
         int x = 6;
         int y = CLIENT.getWindow().getGuiScaledHeight() - totalHeight - padding * 2 - 6;
         context.fill(x - padding, y - padding, x + maxWidth + padding, y + totalHeight + padding, -1879048192);

         for (int i = 0; i < lines.size(); i++) {
            context.drawString(renderer, lines.get(i), x, y + i * lineHeight, -2039584, true);
         }
      }
   }

   private record FrameAverages(
      double updateNs,
      double renderNs,
      double windNs,
      double physicsNs,
      double lanternUpdates,
      double chainLanternUpdates,
      double lanternRenders,
      double chainLanternRenders,
      double windSamples,
      double windCachedFrames,
      double windRaycasts,
      double exposureCacheSize,
      double physicsEnabledLanterns,
      double physicsDisabledLanterns,
      double physicsSleepSkips,
      double physicsCullSkips,
      double physicsCollisionSamples,
      double physicsCollisionIntervalTotal,
      double physicsSubsteps,
      double physicsColliderChecks
   ) {
      private static final LanternPerformanceTracker.FrameAverages ZERO = new LanternPerformanceTracker.FrameAverages(
         0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0
      );
   }

   private static final class FrameMetrics {
      private long updateNs = 0L;
      private long updateMaxNs = 0L;
      private long renderNs = 0L;
      private long renderMaxNs = 0L;
      private long windNs = 0L;
      private long physicsNs = 0L;
      private int lanternUpdates = 0;
      private int chainLanternUpdates = 0;
      private int lanternRenders = 0;
      private int chainLanternRenders = 0;
      private int windSamples = 0;
      private int windCachedFrames = 0;
      private int windRaycasts = 0;
      private int exposureCacheSize = 0;
      private int physicsEnabledLanterns = 0;
      private int physicsDisabledLanterns = 0;
      private int physicsSleepSkips = 0;
      private int physicsCullSkips = 0;
      private int physicsCollisionSamples = 0;
      private int physicsCollisionIntervalTotal = 0;
      private int physicsSubsteps = 0;
      private int physicsColliderChecks = 0;

      private boolean hasData() {
         return this.lanternUpdates > 0 || this.lanternRenders > 0 || this.windRaycasts > 0;
      }

      private LanternPerformanceTracker.FrameSnapshot snapshot() {
         return new LanternPerformanceTracker.FrameSnapshot(
            this.updateNs,
            this.updateMaxNs,
            this.renderNs,
            this.renderMaxNs,
            this.windNs,
            this.physicsNs,
            this.lanternUpdates,
            this.chainLanternUpdates,
            this.lanternRenders,
            this.chainLanternRenders,
            this.windSamples,
            this.windCachedFrames,
            this.windRaycasts,
            this.exposureCacheSize,
            this.physicsEnabledLanterns,
            this.physicsDisabledLanterns,
            this.physicsSleepSkips,
            this.physicsCullSkips,
            this.physicsCollisionSamples,
            this.physicsCollisionIntervalTotal,
            this.physicsSubsteps,
            this.physicsColliderChecks
         );
      }

      private void reset() {
         this.updateNs = 0L;
         this.updateMaxNs = 0L;
         this.renderNs = 0L;
         this.renderMaxNs = 0L;
         this.windNs = 0L;
         this.physicsNs = 0L;
         this.lanternUpdates = 0;
         this.chainLanternUpdates = 0;
         this.lanternRenders = 0;
         this.chainLanternRenders = 0;
         this.windSamples = 0;
         this.windCachedFrames = 0;
         this.windRaycasts = 0;
         this.exposureCacheSize = 0;
         this.physicsEnabledLanterns = 0;
         this.physicsDisabledLanterns = 0;
         this.physicsSleepSkips = 0;
         this.physicsCullSkips = 0;
         this.physicsCollisionSamples = 0;
         this.physicsCollisionIntervalTotal = 0;
         this.physicsSubsteps = 0;
         this.physicsColliderChecks = 0;
      }
   }

   private record FrameSnapshot(
      long updateNs,
      long updateMaxNs,
      long renderNs,
      long renderMaxNs,
      long windNs,
      long physicsNs,
      int lanternUpdates,
      int chainLanternUpdates,
      int lanternRenders,
      int chainLanternRenders,
      int windSamples,
      int windCachedFrames,
      int windRaycasts,
      int exposureCacheSize,
      int physicsEnabledLanterns,
      int physicsDisabledLanterns,
      int physicsSleepSkips,
      int physicsCullSkips,
      int physicsCollisionSamples,
      int physicsCollisionIntervalTotal,
      int physicsSubsteps,
      int physicsColliderChecks
   ) {
      private static final LanternPerformanceTracker.FrameSnapshot EMPTY = new LanternPerformanceTracker.FrameSnapshot(
         0L, 0L, 0L, 0L, 0L, 0L, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
      );
   }

   public record PhysicsMetrics(
      long durationNs,
      boolean enabled,
      boolean skippedSleep,
      boolean skippedCull,
      boolean collisionSampled,
      int collisionSampleInterval,
      int substeps,
      int colliderChecks
   ) {
      public static final LanternPerformanceTracker.PhysicsMetrics DISABLED = new LanternPerformanceTracker.PhysicsMetrics(
         0L, false, false, false, false, 0, 0, 0
      );
   }

   public record WindMetrics(long durationNs, boolean sampled, int cacheSize) {
      public static final LanternPerformanceTracker.WindMetrics NONE = new LanternPerformanceTracker.WindMetrics(0L, false, 0);
   }
}
