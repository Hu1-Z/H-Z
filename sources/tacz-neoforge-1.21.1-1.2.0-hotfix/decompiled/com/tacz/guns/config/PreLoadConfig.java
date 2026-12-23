package com.tacz.guns.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;

public class PreLoadConfig {
   public static ModConfigSpec spec;
   public static BooleanValue override;

   public static void save() {
      spec.save();
   }

   static {
      Builder builder = new Builder();
      builder.push("gunpack");
      builder.comment(
         "When enabled, the mod will not try to overwrite the default pack under .minecraft/tacz\nSince 1.0.4, the overwriting will only run when you start client or a dedicated server"
      );
      override = builder.define("DefaultPackDebug", false);
      builder.pop();
      spec = builder.build();
   }
}
