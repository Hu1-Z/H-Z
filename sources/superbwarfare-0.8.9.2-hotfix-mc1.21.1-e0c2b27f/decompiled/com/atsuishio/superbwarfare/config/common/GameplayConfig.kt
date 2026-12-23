package com.atsuishio.superbwarfare.config.common

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nGameplayConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 GameplayConfig.kt\ncom/atsuishio/superbwarfare/config/common/GameplayConfig\n+ 2 CommonConfig.kt\ncom/atsuishio/superbwarfare/config/CommonConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,31:1\n8#2:32\n8#2:33\n8#2:34\n1#3:35\n*S KotlinDebug\n*F\n+ 1 GameplayConfig.kt\ncom/atsuishio/superbwarfare/config/common/GameplayConfig\n*L\n8#1:32\n17#1:33\n24#1:34\n*E\n"])
public object GameplayConfig {
   @JvmField
   @NotNull
   public final val RESPAWN_RELOAD: BooleanValue

   @JvmField
   @NotNull
   public final val GLOBAL_INDICATION: BooleanValue

   @JvmField
   @NotNull
   public final val RESPAWN_AUTO_ARMOR: BooleanValue

   @JvmStatic
   fun {
      var `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`: Builder = COMMON_CONFIG_BUILDER
      `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.push("gameplay")
      `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.comment("Set true if you want to reload all your guns when respawn")
      `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.comment("是否开启重生时自动装填弹药")
      var var10000: BooleanValue = `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.define("respawn_reload", true)
      RESPAWN_RELOAD = (var10000 as ConfigValue) as BooleanValue
      `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243` = COMMON_CONFIG_BUILDER
      `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.comment("Set false if you want to show kill indication ONLY while killing an entity with a gun")
      `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.comment("是否仅在使用枪械击杀生物时触发击杀提示特效")
      var10000 = `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.define("global_indication", true)
      GLOBAL_INDICATION = (var10000 as ConfigValue) as BooleanValue
      `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243` = COMMON_CONFIG_BUILDER
      `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.comment("Set true if you want to refill your armor plate when respawn")
      `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.comment("是否开启重生时自动使用防弹插板")
      val var3: BooleanValue = `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.define("respawn_auto_armor", true)
      `$this$RESPAWN_AUTO_ARMOR_u24lambda_u243`.pop()
      RESPAWN_AUTO_ARMOR = (var3 as ConfigValue) as BooleanValue
   }
}
