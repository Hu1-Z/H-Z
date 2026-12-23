package dev.rilith.swinginglanterns.util;

import dev.rilith.swinginglanterns.SwingingLanterns;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class LanternSuppressionAudit {
   private static final int REPORT_DELAY_TICKS = 200;
   private static final Set<String> APPLIED = ConcurrentHashMap.newKeySet();
   private static final AtomicBoolean REPORTED = new AtomicBoolean();
   private static final AtomicInteger COUNTDOWN = new AtomicInteger(-1);
   private static final List<LanternSuppressionAudit.Backend> BACKENDS = new CopyOnWriteArrayList<>(
      List.of(
         new LanternSuppressionAudit.Backend(
            "Sodium 0.6 or newer (net.caffeinemc.mods)",
            List.of("net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer"),
            List.of("SodiumBlockRendererMixin", "SodiumChunkBuilderMeshingTaskMixin"),
            true,
            false
         ),
         new LanternSuppressionAudit.Backend(
            "Sodium (net.caffeinemc, no .mods segment)",
            List.of("net.caffeinemc.sodium.client.render.chunk.compile.pipeline.BlockRenderer"),
            List.of("SodiumModernBlockRendererMixin", "SodiumChunkBuilderMeshingTaskMixin"),
            true,
            false
         ),
         new LanternSuppressionAudit.Backend(
            "Sodium 0.5 / Rubidium / Embeddium 0.3 (me.jellysquid)",
            List.of("me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer"),
            List.of("SodiumLegacyBlockRendererMixin", "SodiumLegacyBlockRenderContextMixin", "ForgeSodiumBlockRenderContextMixin"),
            true,
            true
         ),
         new LanternSuppressionAudit.Backend(
            "Embeddium 1.0.x (org.embeddedt, NeoForge 1.21/1.21.1)",
            List.of("org.embeddedt.embeddium.api.render.chunk.BlockRenderContext", "org.embeddedt.embeddium.impl.render.chunk.compile.pipeline.BlockRenderer"),
            List.of("EmbeddiumBlockRenderContextMixin"),
            true,
            false
         ),
         new LanternSuppressionAudit.Backend(
            "Sable",
            List.of(
               "dev.ryanhcode.sable.fabric.platform.SableSubLevelRenderPlatformImpl", "dev.ryanhcode.sable.neoforge.platform.SableSubLevelRenderPlatformImpl"
            ),
            List.of("SableSubLevelRenderPlatformImplMixin"),
            false,
            false
         )
      )
   );

   private LanternSuppressionAudit() {
   }

   public static void registerBackend(String label, List<String> probeClasses, List<String> hooks, boolean warnIfUncovered) {
      BACKENDS.add(new LanternSuppressionAudit.Backend(label, List.copyOf(probeClasses), List.copyOf(hooks), warnIfUncovered, false));
   }

   public static void markApplied(String mixinClassName) {
      if (mixinClassName != null) {
         int lastDot = mixinClassName.lastIndexOf(46);
         APPLIED.add(lastDot < 0 ? mixinClassName : mixinClassName.substring(lastDot + 1));
      }
   }

   public static void arm() {
      if (!REPORTED.get()) {
         COUNTDOWN.compareAndSet(-1, 200);
      }
   }

   public static void tick() {
      if (!REPORTED.get()) {
         int remaining = COUNTDOWN.get();
         if (remaining >= 0) {
            if (remaining > 0) {
               COUNTDOWN.decrementAndGet();
            } else {
               report();
            }
         }
      }
   }

   private static void report() {
      if (REPORTED.compareAndSet(false, true)) {
         List<String> applied = new ArrayList<>(APPLIED);
         applied.sort(String::compareTo);
         SwingingLanterns.LOGGER
            .info("Static-lantern suppression hooks applied ({}): {}", applied.size(), applied.isEmpty() ? "none" : String.join(", ", applied));

         for (LanternSuppressionAudit.Backend backend : BACKENDS) {
            if (isAnyClassPresent(backend.probeClasses())) {
               List<String> missing = new ArrayList<>();

               for (String hook : backend.hooks()) {
                  if (!APPLIED.contains(hook)) {
                     missing.add(hook);
                  }
               }

               boolean anyApplied = missing.size() < backend.hooks().size();
               if (!anyApplied || !missing.isEmpty() && !backend.hooksAreAlternatives()) {
                  if (anyApplied) {
                     SwingingLanterns.LOGGER
                        .warn(
                           "Terrain backend {} is installed but only partly covered: {} did not apply. Part of the assembly (typically the chains) will render twice. Please report this line at https://github.com/Rilith/SwingingLanterns-Issues/issues",
                           backend.label(),
                           String.join(", ", missing)
                        );
                  } else if (backend.warnIfUncovered()) {
                     SwingingLanterns.LOGGER
                        .warn(
                           "Terrain backend {} is installed but no Swinging Lanterns suppression hook applied for it. Hanging lanterns will render twice (a still one under the animated one). Workaround: set \"staticLanternMode\": \"INVISIBLE\" in config/swinginglanterns/lantern_overrides.json and restart. Please report this line at https://github.com/Rilith/SwingingLanterns-Issues/issues",
                           backend.label()
                        );
                  } else {
                     SwingingLanterns.LOGGER
                        .info(
                           "Terrain backend {} is present but no hook applied; it is most likely not the active renderer. Only a concern if you actually see two lanterns.",
                           backend.label()
                        );
                  }
               } else {
                  SwingingLanterns.LOGGER.info("Terrain backend {} is installed and covered.", backend.label());
               }
            }
         }
      }
   }

   private static boolean isAnyClassPresent(List<String> classNames) {
      for (String className : classNames) {
         if (isClassPresent(className)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isClassPresent(String className) {
      String resourceName = className.replace('.', '/') + ".class";
      ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
      if (contextLoader != null && contextLoader.getResource(resourceName) != null) {
         return true;
      }

      ClassLoader fallbackLoader = LanternSuppressionAudit.class.getClassLoader();
      return fallbackLoader != null && fallbackLoader != contextLoader && fallbackLoader.getResource(resourceName) != null;
   }

   private record Backend(String label, List<String> probeClasses, List<String> hooks, boolean warnIfUncovered, boolean hooksAreAlternatives) {
   }
}
