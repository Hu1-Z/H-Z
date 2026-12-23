package com.atsuishio.superbwarfare.config

import com.atsuishio.superbwarfare.config.common.GameplayConfig
import net.neoforged.neoforge.common.ModConfigSpec
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue

public final val COMMON_CONFIG_BUILDER: Builder = Builder()
public final val COMMON_CONFIG: ModConfigSpec = ConfigKt.buildConfig(COMMON_CONFIG_BUILDER, GameplayConfig.INSTANCE)

public inline fun <T : ConfigValue<*>?> buildCommonConfig(block: (Builder) -> T): T {
   val var10000: Any = block(COMMON_CONFIG_BUILDER)
   return (T)(var10000 as ConfigValue)
}
