package com.euphoriapatches.euphoria_patcher.integration.seasons;

import com.euphoriapatches.euphoria_patcher.util.mod.ModChecker;

public final class SeasonsProvider {
   private static boolean initialized = false;
   private static SeasonsProvider.Backend backend = SeasonsProvider.Backend.NONE;

   private SeasonsProvider() {
   }

   private static void init() {
      if (!initialized) {
         initialized = true;
         if (ModChecker.isModPresent(ModChecker.ModNames.SERENE_SEASONS)) {
            backend = SeasonsProvider.Backend.SERENE_SEASONS;
         } else if (ModChecker.isModPresent(ModChecker.ModNames.FABRIC_SEASONS)) {
            backend = SeasonsProvider.Backend.FABRIC_SEASONS;
         } else if (ModChecker.isModPresent(ModChecker.ModNames.ECLIPTIC_SEASONS)) {
            backend = SeasonsProvider.Backend.ECLIPTIC_SEASONS;
         }
      }
   }

   public static int getSeasonOrdinal() {
      init();
      if (backend == SeasonsProvider.Backend.SERENE_SEASONS) {
         return SereneSeasonsHelper.getSeasonOrdinal();
      } else if (backend == SeasonsProvider.Backend.FABRIC_SEASONS) {
         return FabricSeasonsHelper.getSeasonOrdinal();
      } else {
         return backend == SeasonsProvider.Backend.ECLIPTIC_SEASONS ? EclipticSeasonsHelper.getSeasonOrdinal() : 0;
      }
   }

   public static int getSubSeasonOrdinal() {
      init();
      if (backend == SeasonsProvider.Backend.SERENE_SEASONS) {
         return SereneSeasonsHelper.getSubSeasonOrdinal();
      } else {
         return backend == SeasonsProvider.Backend.ECLIPTIC_SEASONS ? EclipticSeasonsHelper.getSubSeasonOrdinal() : 0;
      }
   }

   public static int getSeasonCycleTicks() {
      init();
      if (backend == SeasonsProvider.Backend.SERENE_SEASONS) {
         return SereneSeasonsHelper.getSeasonCycleTicks();
      } else if (backend == SeasonsProvider.Backend.FABRIC_SEASONS) {
         return FabricSeasonsHelper.getSeasonCycleTicks();
      } else {
         return backend == SeasonsProvider.Backend.ECLIPTIC_SEASONS ? EclipticSeasonsHelper.getSeasonCycleTicks() : 0;
      }
   }

   public static int getSeasonDuration() {
      init();
      if (backend == SeasonsProvider.Backend.SERENE_SEASONS) {
         return SereneSeasonsHelper.getSeasonDuration();
      } else if (backend == SeasonsProvider.Backend.FABRIC_SEASONS) {
         return FabricSeasonsHelper.getSeasonDuration();
      } else {
         return backend == SeasonsProvider.Backend.ECLIPTIC_SEASONS ? EclipticSeasonsHelper.getSeasonDuration() : 0;
      }
   }

   public static int getTotalSeasonDuration() {
      init();
      if (backend == SeasonsProvider.Backend.SERENE_SEASONS) {
         return SereneSeasonsHelper.getTotalSeasonDuration();
      } else if (backend == SeasonsProvider.Backend.FABRIC_SEASONS) {
         return FabricSeasonsHelper.getTotalSeasonDuration();
      } else {
         return backend == SeasonsProvider.Backend.ECLIPTIC_SEASONS ? EclipticSeasonsHelper.getTotalSeasonDuration() : 0;
      }
   }

   private enum Backend {
      NONE,
      SERENE_SEASONS,
      FABRIC_SEASONS,
      ECLIPTIC_SEASONS;
   }
}
