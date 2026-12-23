package com.atsuishio.superbwarfare.config

import com.atsuishio.superbwarfare.config.client.ControlConfig
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.config.client.EnvironmentChecksumConfig
import com.atsuishio.superbwarfare.config.client.KillMessageConfig
import com.atsuishio.superbwarfare.config.client.ReloadConfig
import net.neoforged.neoforge.common.ModConfigSpec
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue

public final val CLIENT_CONFIG_BUILDER: Builder = Builder()
public final val CLIENT_CONFIG: ModConfigSpec =
   ConfigKt.buildConfig(
      CLIENT_CONFIG_BUILDER,
      ReloadConfig.INSTANCE,
      KillMessageConfig.INSTANCE,
      DisplayConfig.INSTANCE,
      ControlConfig.INSTANCE,
      EnvironmentChecksumConfig.INSTANCE
   )

public inline fun <T : ConfigValue<*>?> buildClientConfig(block: (Builder) -> T): T {
   val var10000: Any = block(CLIENT_CONFIG_BUILDER)
   return (T)(var10000 as ConfigValue)
}
