package com.atsuishio.superbwarfare.config.server

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nSpawnConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SpawnConfig.kt\ncom/atsuishio/superbwarfare/config/server/SpawnConfig\n+ 2 ServerConfig.kt\ncom/atsuishio/superbwarfare/config/ServerConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,30:1\n8#2:31\n8#2:32\n8#2:33\n1#3:34\n*S KotlinDebug\n*F\n+ 1 SpawnConfig.kt\ncom/atsuishio/superbwarfare/config/server/SpawnConfig\n*L\n8#1:31\n17#1:32\n24#1:33\n*E\n"])
public object SpawnConfig {
   @JvmField
   @NotNull
   public final val SPAWN_SENPAI: BooleanValue

   @JvmField
   @NotNull
   public final val SPAWN_STEEL_COIL: BooleanValue

   @JvmField
   @NotNull
   public final val SPAWN_MOB_WITH_GUNS: BooleanValue

   @JvmStatic
   fun {
      var `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`: Builder = SERVER_CONFIG_BUILDER
      `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.push("spawn")
      `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.comment("Set true to allow Senpai to spawn naturally")
      `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.comment("是否允许野兽先辈自然生成（喜）")
      var var10000: BooleanValue = `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.define("spawn_senpai", false)
      SPAWN_SENPAI = (var10000 as ConfigValue) as BooleanValue
      `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243` = SERVER_CONFIG_BUILDER
      `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.comment("Set true to allow Steel Coil to spawn naturally")
      `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.comment("是否允许钢卷自然生成")
      var10000 = `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.define("spawn_steel_coil", false)
      SPAWN_STEEL_COIL = (var10000 as ConfigValue) as BooleanValue
      `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243` = SERVER_CONFIG_BUILDER
      `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.comment("this feature is under development, DO NOT TURN THIS ON!")
      `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.comment("是否允许生成持枪生物，测试功能，不要开启")
      val var3: BooleanValue = `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.define("spawn_mob_with_guns", false)
      `$this$SPAWN_MOB_WITH_GUNS_u24lambda_u243`.pop()
      SPAWN_MOB_WITH_GUNS = (var3 as ConfigValue) as BooleanValue
   }
}
