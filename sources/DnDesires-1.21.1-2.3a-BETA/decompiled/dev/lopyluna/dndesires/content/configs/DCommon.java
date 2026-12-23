package dev.lopyluna.dndesires.content.configs;

import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigGroup;
import org.jetbrains.annotations.NotNull;

public class DCommon extends ConfigBase {
   public final ConfigGroup common = this.group(0, "common", new String[]{"Configs for the General Game"});

   @NotNull
   public String getName() {
      return "common";
   }
}
