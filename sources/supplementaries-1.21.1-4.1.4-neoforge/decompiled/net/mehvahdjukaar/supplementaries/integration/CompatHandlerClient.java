package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.integration.platform.CompatHandlerClientImpl;

public class CompatHandlerClient {
   public static void setup() {
      doSetup();
      if (CompatHandler.DECO_BLOCKS) {
         DecoBlocksCompat.setupClient();
      }

      if (CompatHandler.FARMERS_DELIGHT) {
         FarmersDelightCompat.setupClient();
      }

      if (CompatHandler.CAVE_ENHANCEMENTS) {
         CaveEnhancementsCompat.setupClient();
      }

      if (CompatHandler.BUZZIER_BEES) {
         BuzzierBeesCompat.setupClient();
      }

      if (CompatHandler.INFERNALEXP) {
         InfernalExpCompat.setupClient();
      }

      if (CompatHandler.ARCHITECTS_PALETTE) {
         ArchitectsPalCompat.setupClient();
      }

      if (CompatHandler.ENDERGETIC) {
         EndergeticCompat.setupClient();
      }

      if (CompatHandler.VANILLA_BACKPORT) {
         VanillaBackportCompat.setupClient();
      }

      if (CompatHandler.QUARK) {
         QuarkClientCompat.setupClient();
      }

      if (CompatHandler.FLYWHEEL) {
         FlywheelCompat.setupClient();
      }

      if (CompatHandler.POLYTONE) {
         PolytoneCompat.setupClient();
      }
   }

   public static void init() {
      doInit();
      if (CompatHandler.QUARK) {
         QuarkClientCompat.initClient();
      }
   }

   public static void doSetup() {
      CompatHandlerClientImpl.doSetup();
   }

   public static void doInit() {
      CompatHandlerClientImpl.doInit();
   }
}
