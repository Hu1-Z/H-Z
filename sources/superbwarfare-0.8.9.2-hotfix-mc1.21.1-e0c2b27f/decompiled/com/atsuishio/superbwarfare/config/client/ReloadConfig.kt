package com.atsuishio.superbwarfare.config.client

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nReloadConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ReloadConfig.kt\ncom/atsuishio/superbwarfare/config/client/ReloadConfig\n+ 2 ClientConfig.kt\ncom/atsuishio/superbwarfare/config/ClientConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,17:1\n8#2:18\n1#3:19\n*S KotlinDebug\n*F\n+ 1 ReloadConfig.kt\ncom/atsuishio/superbwarfare/config/client/ReloadConfig\n*L\n8#1:18\n*E\n"])
public object ReloadConfig {
   @JvmField
   @NotNull
   public final val LEFT_CLICK_RELOAD: BooleanValue

   @JvmStatic
   fun {
      val `$this$LEFT_CLICK_RELOAD_u24lambda_u241`: Builder = CLIENT_CONFIG_BUILDER
      `$this$LEFT_CLICK_RELOAD_u24lambda_u241`.push("reload")
      `$this$LEFT_CLICK_RELOAD_u24lambda_u241`.comment("Set true if you want to reload guns when ammo is empty by clicking left button")
      `$this$LEFT_CLICK_RELOAD_u24lambda_u241`.comment("是否启用快捷换弹（点击左键触发换弹）")
      val var3: BooleanValue = `$this$LEFT_CLICK_RELOAD_u24lambda_u241`.define("left_click_reload", true)
      `$this$LEFT_CLICK_RELOAD_u24lambda_u241`.pop()
      LEFT_CLICK_RELOAD = (var3 as ConfigValue) as BooleanValue
   }
}
