package com.tacz.guns.config;

import com.tacz.guns.config.sync.SyncConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;

public class ServerConfig {
   public static ModConfigSpec spec;

   static {
      Builder builder = new Builder();
      SyncConfig.init(builder);
      spec = builder.build();
   }
}
