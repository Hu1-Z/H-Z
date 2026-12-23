package com.euphoriapatches.euphoria_patcher.integration.uniforms;

import com.euphoriapatches.euphoria_patcher.integration.FrozenTimeTracker;
import com.euphoriapatches.euphoria_patcher.integration.clouds.CloudTracker;
import com.euphoriapatches.euphoria_patcher.integration.mace.MaceTracker;
import com.euphoriapatches.euphoria_patcher.integration.seasons.SeasonsProvider;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;

public final class EuphoriaUniforms {
   private EuphoriaUniforms() {
   }

   public static void declareAll(UniformDeclarer declarer) {
      register(declarer);

      for (String name : uniformNames()) {
         debugLog("Declared uniform '" + name + "'");
      }
   }

   public static List<String> uniformNames() {
      EuphoriaUniforms.NameCollector collector = new EuphoriaUniforms.NameCollector();
      register(collector);
      return collector.names;
   }

   private static void register(UniformDeclarer declarer) {
      declarer.uniform1b("euphoriaPatchesIsDayAdvancing", ModLoaderSpecifics::isTimeAdvancingStatic);
      declarer.uniform1f("euphoriaPatchesFrozenTimeOffset", FrozenTimeTracker::getOffsetSeconds);
      declarer.uniform1b("euphoriaPatchesIsCurrentBiomeModded", ModLoaderSpecifics::isCurrentBiomeModdedStatic, UniformDeclarer.Frequency.PER_TICK);
      declarer.uniform1i("euphoriaPatchesCurrentDayMillis", () -> (int)(System.currentTimeMillis() % 86400000L));
      declarer.uniform1i("euphoriaPatchesCurrentDayMillisLocal", EuphoriaUniforms::msSinceMidnightLocal);
      declarer.uniform3i("euphoriaPatchesMaceWavePos0", () -> MaceTracker.getWaveX(0), () -> MaceTracker.getWaveY(0), () -> MaceTracker.getWaveZ(0));
      declarer.uniform3i("euphoriaPatchesMaceWavePos1", () -> MaceTracker.getWaveX(1), () -> MaceTracker.getWaveY(1), () -> MaceTracker.getWaveZ(1));
      declarer.uniform4f(
         "euphoriaPatchesMaceWaveState",
         () -> MaceTracker.getWaveProgress(0),
         () -> MaceTracker.getWaveStrength(0),
         () -> MaceTracker.getWaveProgress(1),
         () -> MaceTracker.getWaveStrength(1)
      );
      declarer.uniform1f("euphoriaPatchesCloudAlpha", CloudTracker::getAlpha);
      declarer.uniform1i("euphoriaPatchesCurrentSeasonTick", SeasonsProvider::getSeasonCycleTicks);
      declarer.uniform1i("euphoriaPatchesSeasonDuration", SeasonsProvider::getSeasonDuration);
      declarer.uniform1i("euphoriaPatchesTotalSeasonDuration", SeasonsProvider::getTotalSeasonDuration);
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[EuphoriaUniforms] " + message);
   }

   private static int msSinceMidnightLocal() {
      LocalDateTime now = LocalDateTime.now();
      return now.getHour() * 3600000 + now.getMinute() * 60000 + now.getSecond() * 1000 + now.getNano() / 1000000;
   }

   private static final class NameCollector implements UniformDeclarer {
      private final List<String> names = new ArrayList<>();

      private NameCollector() {
      }

      @Override
      public void uniform1b(String name, BooleanSupplier value) {
         this.names.add(name);
      }

      @Override
      public void uniform1i(String name, IntSupplier value) {
         this.names.add(name);
      }

      @Override
      public void uniform1f(String name, DoubleSupplier value) {
         this.names.add(name);
      }

      @Override
      public void uniform2f(String name, DoubleSupplier x, DoubleSupplier y) {
         this.names.add(name);
      }

      @Override
      public void uniform2i(String name, IntSupplier x, IntSupplier y) {
         this.names.add(name);
      }

      @Override
      public void uniform3f(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z) {
         this.names.add(name);
      }

      @Override
      public void uniform3i(String name, IntSupplier x, IntSupplier y, IntSupplier z) {
         this.names.add(name);
      }

      @Override
      public void uniform3d(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z) {
         this.names.add(name);
      }

      @Override
      public void uniform4f(String name, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z, DoubleSupplier w) {
         this.names.add(name);
      }
   }
}
