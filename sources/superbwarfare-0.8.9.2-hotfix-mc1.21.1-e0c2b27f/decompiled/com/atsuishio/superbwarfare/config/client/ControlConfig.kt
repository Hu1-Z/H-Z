package com.atsuishio.superbwarfare.config.client

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import net.neoforged.neoforge.common.ModConfigSpec.IntValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nControlConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ControlConfig.kt\ncom/atsuishio/superbwarfare/config/client/ControlConfig\n+ 2 ClientConfig.kt\ncom/atsuishio/superbwarfare/config/ClientConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,23:1\n8#2:24\n8#2:25\n1#3:26\n*S KotlinDebug\n*F\n+ 1 ControlConfig.kt\ncom/atsuishio/superbwarfare/config/client/ControlConfig\n*L\n8#1:24\n17#1:25\n*E\n"])
public object ControlConfig {
   @JvmField
   @NotNull
   public final val INVERT_AIRCRAFT_CONTROL: BooleanValue

   @JvmField
   @NotNull
   public final val MOUSE_SENSITIVITY: IntValue

   @JvmStatic
   fun {
      var `$this$MOUSE_SENSITIVITY_u24lambda_u242`: Builder = CLIENT_CONFIG_BUILDER
      `$this$MOUSE_SENSITIVITY_u24lambda_u242`.push("control")
      `$this$MOUSE_SENSITIVITY_u24lambda_u242`.comment("Set true to invert aircraft control")
      `$this$MOUSE_SENSITIVITY_u24lambda_u242`.comment("是否反转飞行器鼠标操控")
      val var10000: BooleanValue = `$this$MOUSE_SENSITIVITY_u24lambda_u242`.define("invert_aircraft_control", false)
      INVERT_AIRCRAFT_CONTROL = (var10000 as ConfigValue) as BooleanValue
      `$this$MOUSE_SENSITIVITY_u24lambda_u242` = CLIENT_CONFIG_BUILDER
      `$this$MOUSE_SENSITIVITY_u24lambda_u242`.comment("Sensitivity of mouse")
      `$this$MOUSE_SENSITIVITY_u24lambda_u242`.comment("鼠标灵敏度")
      val var3: IntValue = `$this$MOUSE_SENSITIVITY_u24lambda_u242`.defineInRange("mouse_sensitivity", 100, 10, 200)
      `$this$MOUSE_SENSITIVITY_u24lambda_u242`.pop()
      MOUSE_SENSITIVITY = (var3 as ConfigValue) as IntValue
   }
}
