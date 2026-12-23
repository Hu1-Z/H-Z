package com.railwayteam.railways.config;

import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigBool;
import net.createmod.catnip.config.ConfigBase.ConfigInt;

public class CConductors extends ConfigBase {
   public final ConfigBool whistleRequiresOwning = this.b(false, "mustOwnBoundTrain", new String[]{CConductors.Comments.whistleRequiresOwning});
   public final ConfigInt maxVentLength = this.i(64, 1, Integer.MAX_VALUE, "maxConductorVentLength", new String[]{CConductors.Comments.maxVentLength});
   public final ConfigInt whistleRebindRate = this.i(10, 1, 600, "whistleRebindRate", new String[]{CConductors.Comments.whistleRebindRate});
   public final ConfigInt activationDistance = this.i(16, 1, 64, "activationDistance", new String[]{CConductors.Comments.activationDistance});

   public String getName() {
      return "conductors";
   }

   private static class Comments {
      static String whistleRequiresOwning = "Conductor whistle is limited to the owner of a train";
      static String maxVentLength = "Maximum length of conductor vents";
      static String whistleRebindRate = "How often a conductor whistle updates the train of the bound conductor";
      static String activationDistance = "Maximum distance (in blocks) at which a conductor can be activated by looking at them";
   }
}
