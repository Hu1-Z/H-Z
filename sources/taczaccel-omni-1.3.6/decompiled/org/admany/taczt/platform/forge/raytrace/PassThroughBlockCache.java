package org.admany.taczt.platform.forge.raytrace;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.resources.ResourceLocation;
import org.admany.quantified.api.compute.QuantifiedCompute;
import org.admany.quantified.api.compute.QuantifiedCompute.Complexity;
import org.admany.quantified.api.compute.QuantifiedCompute.WorkloadKind;

public final class PassThroughBlockCache {
   private static final String REDIRECT_PLACEHOLDER = "";
   private static final ThreadLocal<ResourceLocation> CURRENT_BLOCK = new ThreadLocal<>();
   private static final AtomicLong PREPARATION_GENERATION = new AtomicLong();
   private static volatile PassThroughBlockCache.Snapshot snapshot = PassThroughBlockCache.Snapshot.empty();

   private PassThroughBlockCache() {
   }

   public static String capture(ResourceLocation id) {
      if (id == null) {
         CURRENT_BLOCK.remove();
      } else {
         CURRENT_BLOCK.set(id);
      }

      return "";
   }

   public static boolean contains(List<? extends String> configuredIds, Object originalArgument) {
      ResourceLocation blockId = CURRENT_BLOCK.get();
      CURRENT_BLOCK.remove();
      if (blockId == null) {
         return configuredIds.contains(originalArgument);
      }

      PassThroughBlockCache.Snapshot current = snapshot;
      return current.source == configuredIds ? current.ids.contains(blockId) : configuredIds.contains(blockId.toString());
   }

   public static void prepare(List<? extends String> configuredIds) {
      long generation = PREPARATION_GENERATION.incrementAndGet();
      snapshot = PassThroughBlockCache.Snapshot.empty();
      CURRENT_BLOCK.remove();
      List<String> detachedIds = new ArrayList<>(configuredIds);
      long dataSizeBytes = Math.max(1024L, detachedIds.size() * 64L);
      QuantifiedCompute.builder("taczaccelerated", "tacz-pass-through-config", generation)
         .cpuFallback(() -> buildIds(detachedIds))
         .dataSizeBytes(dataSizeBytes)
         .parallelUnits(1)
         .complexity(Complexity.SIMPLE)
         .kind(WorkloadKind.GENERAL)
         .cpuOnly()
         .allowMainThreadRerouting(false)
         .submit()
         .whenComplete((parsed, failure) -> {
            if (failure == null && PREPARATION_GENERATION.get() == generation) {
               snapshot = new PassThroughBlockCache.Snapshot(configuredIds, (Set<ResourceLocation>)parsed);
            }
         });
   }

   public static void invalidate() {
      PREPARATION_GENERATION.incrementAndGet();
      snapshot = PassThroughBlockCache.Snapshot.empty();
      CURRENT_BLOCK.remove();
   }

   static void installForTest(List<? extends String> configuredIds) {
      snapshot = new PassThroughBlockCache.Snapshot(configuredIds, buildIds(configuredIds));
   }

   private static Set<ResourceLocation> buildIds(List<? extends String> configuredIds) {
      Set<ResourceLocation> parsed = new HashSet<>(Math.max(4, configuredIds.size() * 2));

      for (String configuredId : configuredIds) {
         ResourceLocation parsedId = configuredId == null ? null : ResourceLocation.m_135820_(configuredId);
         if (parsedId != null && parsedId.toString().equals(configuredId)) {
            parsed.add(parsedId);
         }
      }

      return Set.copyOf(parsed);
   }

   private record Snapshot(List<? extends String> source, Set<ResourceLocation> ids) {
      private static PassThroughBlockCache.Snapshot empty() {
         return new PassThroughBlockCache.Snapshot(null, Set.of());
      }
   }
}
