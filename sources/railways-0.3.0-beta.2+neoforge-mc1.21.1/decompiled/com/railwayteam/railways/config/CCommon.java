package com.railwayteam.railways.config;

import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigBool;
import net.createmod.catnip.config.ui.ConfigAnnotations.RequiresRestart;

public class CCommon extends ConfigBase {
   public final ConfigBool registerMissingTracks = this.b(
      false, "registerMissingTracks", new String[]{CCommon.Comments.registerMissingTracks, RequiresRestart.BOTH.asComment()}
   );
   public final ConfigBool disableDatafixer = this.b(
      false, "disableDatafixer", new String[]{CCommon.Comments.disableDatafixer, RequiresRestart.BOTH.asComment()}
   );

   public String getName() {
      return "common";
   }

   private static class Comments {
      static String registerMissingTracks = "Register integration tracks for mods that are not present";
      static String disableDatafixer = "Disable Steam 'n' Rails datafixers. Do not enable this config if your world contains pre-Create 0.5.1 monobogeys, because then they will be destroyed";
   }
}
