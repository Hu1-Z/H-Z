package com.railwayteam.railways.config;

import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigBool;

public class CRealism extends ConfigBase {
   public final ConfigBool realisticTrains = this.b(false, "realisticTrains", new String[]{CRealism.Comments.realisticTrains});
   public final ConfigBool realisticFuelTanks = this.b(true, "realisticFuelTanks", new String[]{CRealism.Comments.realisticFuelTanks});

   public String getName() {
      return "realism";
   }

   private static class Comments {
      static String realisticTrains = "Make trains require fuel to run (either from fuel tanks or solid fuels in chests/barrels)";
      static String realisticFuelTanks = "Make fuel tanks only accept proper liquid fuels (so water etc can't go into them)";
   }
}
