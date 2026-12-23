package com.atsuishio.superbwarfare.config

import com.atsuishio.superbwarfare.config.server.AmmoConfig
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.config.server.MapConfig
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.config.server.ProjectileConfig
import com.atsuishio.superbwarfare.config.server.SpawnConfig
import com.atsuishio.superbwarfare.config.server.SyncConfig
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import net.neoforged.neoforge.common.ModConfigSpec
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue

public final val SERVER_CONFIG_BUILDER: Builder = Builder()
public final val SERVER_CONFIG: ModConfigSpec =
   ConfigKt.buildConfig(
      SERVER_CONFIG_BUILDER,
      SpawnConfig.INSTANCE,
      ProjectileConfig.INSTANCE,
      ExplosionConfig.INSTANCE,
      VehicleConfig.INSTANCE,
      MiscConfig.INSTANCE,
      AmmoConfig.INSTANCE,
      MapConfig.INSTANCE,
      SyncConfig.INSTANCE
   )

public inline fun <T : ConfigValue<*>?> buildServerConfig(block: (Builder) -> T): T {
   val var10000: Any = block(SERVER_CONFIG_BUILDER)
   return (T)(var10000 as ConfigValue)
}
