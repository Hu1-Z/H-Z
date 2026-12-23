package com.atsuishio.superbwarfare.config.server

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nMapConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MapConfig.kt\ncom/atsuishio/superbwarfare/config/server/MapConfig\n+ 2 ServerConfig.kt\ncom/atsuishio/superbwarfare/config/ServerConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,14:1\n8#2:15\n1#3:16\n*S KotlinDebug\n*F\n+ 1 MapConfig.kt\ncom/atsuishio/superbwarfare/config/server/MapConfig\n*L\n7#1:15\n*E\n"])
public object MapConfig {
   @JvmField
   @NotNull
   public final val ENABLE_TACTICAL_MAP: BooleanValue

   @JvmStatic
   fun {
      val `$this$ENABLE_TACTICAL_MAP_u24lambda_u241`: Builder = SERVER_CONFIG_BUILDER
      `$this$ENABLE_TACTICAL_MAP_u24lambda_u241`.push("map")
      `$this$ENABLE_TACTICAL_MAP_u24lambda_u241`.comment("Set true to enable tactical map (Experimental)")
      `$this$ENABLE_TACTICAL_MAP_u24lambda_u241`.comment("是否启用战术地图（测试功能，慎用）")
      val var3: BooleanValue = `$this$ENABLE_TACTICAL_MAP_u24lambda_u241`.define("enable_tactical_map", false)
      `$this$ENABLE_TACTICAL_MAP_u24lambda_u241`.pop()
      ENABLE_TACTICAL_MAP = (var3 as ConfigValue) as BooleanValue
   }
}
