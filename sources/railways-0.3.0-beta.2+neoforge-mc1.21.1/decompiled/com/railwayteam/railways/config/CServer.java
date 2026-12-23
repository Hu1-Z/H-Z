package com.railwayteam.railways.config;

import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigBool;
import net.createmod.catnip.config.ConfigBase.ConfigFloat;
import net.createmod.catnip.config.ConfigBase.ConfigGroup;
import net.createmod.catnip.config.ConfigBase.ConfigInt;

public class CServer extends ConfigBase {
   public final ConfigGroup misc = this.group(0, "misc", new String[]{CServer.Comments.misc});
   public final ConfigBool strictCoupler = this.b(false, "strictCoupler", new String[]{CServer.Comments.strictCoupler});
   public final ConfigBool flipDistantSwitches = this.b(true, "flipDistantSwitches", new String[]{CServer.Comments.flipDistantSwitches});
   public final ConfigInt switchPlacementRange = this.i(64, 16, 128, "switchPlacementRange", new String[]{CServer.Comments.switchPlacementRange});
   public final ConfigBool explosiveTrackDamage = this.b(false, "creeperTrackDamage", new String[]{CServer.Comments.explosiveTrackDamage});
   public final ConfigFloat handcarHungerMultiplier = this.f(
      0.01F, 0.0F, 1.0F, "handcarHungerMultiplier", new String[]{CServer.Comments.handcarHungerMultiplier}
   );
   public final ConfigBool unlimitedCreativeRelocation = this.b(
      false, "unlimitedCreativeRelocation", new String[]{CServer.Comments.unlimitedCreativeRelocation}
   );
   public final CSemaphores semaphores = (CSemaphores)this.nested(0, CSemaphores::new, new String[]{CServer.Comments.semaphores});
   public final CConductors conductors = (CConductors)this.nested(0, CConductors::new, new String[]{CServer.Comments.conductors});
   public final CRealism realism = (CRealism)this.nested(0, CRealism::new, new String[]{CServer.Comments.realism});

   public String getName() {
      return "server";
   }

   private static class Comments {
      static String misc = "Miscellaneous settings";
      static String strictCoupler = "Coupler will require points to be on the same or adjacent track edge, this will prevent the coupler from working if there is any form of junction in between the two points.";
      static String flipDistantSwitches = "Allow controlling Brass Switches remotely when approaching them on a train";
      static String switchPlacementRange = "Max distance between targeted track and placed switch stand";
      static String explosiveTrackDamage = "Allow creepers and ghast fireballs to damage tracks";
      static String handcarHungerMultiplier = "Multiplier used for calculating exhaustion from speed when a handcar is used.";
      static String unlimitedCreativeRelocation = "Allow creative mode players to relocate trains without distance restrictions.";
      static String semaphores = "Semaphore settings";
      static String conductors = "Conductor settings";
      static String realism = "Realism Settings";
   }
}
