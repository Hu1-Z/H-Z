package com.copycatsplus.copycats.config;

import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigBool;
import org.jetbrains.annotations.NotNull;

public class CClient extends ConfigBase {
   public final ConfigBool useEnhancedModels = this.b(true, "useEnhancedModels", new String[]{CClient.Comments.useEnhancedModels});
   public final ConfigBool disableGraphicsWarnings = this.b(false, "disableGraphicsWarnings", new String[]{CClient.Comments.disableGraphicsWarnings});
   public final ConfigBool colorizeMultiStates = this.b(false, "colorizeMultiStates", new String[]{CClient.Comments.colorizeMultiStates});

   @NotNull
   public String getName() {
      return "client";
   }

   private static class Comments {
      static String useEnhancedModels = "Use more complex copycat models to improve appearance with certain materials.";
      static String disableGraphicsWarnings = "Disable warnings about graphics settings that may cause issues with the mod.";
      static String colorizeMultiStates = "Colorize different parts of multi-state copycats to distinguish them visually.";
   }
}
