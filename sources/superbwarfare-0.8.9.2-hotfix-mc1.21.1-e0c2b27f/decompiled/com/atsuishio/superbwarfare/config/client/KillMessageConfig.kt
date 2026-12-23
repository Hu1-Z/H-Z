package com.atsuishio.superbwarfare.config.client

import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import net.neoforged.neoforge.common.ModConfigSpec.EnumValue
import net.neoforged.neoforge.common.ModConfigSpec.IntValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nKillMessageConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 KillMessageConfig.kt\ncom/atsuishio/superbwarfare/config/client/KillMessageConfig\n+ 2 ClientConfig.kt\ncom/atsuishio/superbwarfare/config/ClientConfigKt\n*L\n1#1,48:1\n8#2:49\n8#2:50\n8#2:51\n8#2:52\n8#2:53\n*S KotlinDebug\n*F\n+ 1 KillMessageConfig.kt\ncom/atsuishio/superbwarfare/config/client/KillMessageConfig\n*L\n8#1:49\n17#1:50\n24#1:51\n31#1:52\n38#1:53\n*E\n"])
public object KillMessageConfig {
   @JvmField
   @NotNull
   public final val SHOW_KILL_MESSAGE: BooleanValue

   @JvmField
   @NotNull
   public final val KILL_MESSAGE_POSITION: EnumValue<com.atsuishio.superbwarfare.config.client.KillMessageConfig.KillMessagePosition>

   @JvmField
   @NotNull
   public final val KILL_MESSAGE_COUNT: IntValue

   @JvmField
   @NotNull
   public final val KILL_MESSAGE_MARGIN_X: IntValue

   @JvmField
   @NotNull
   public final val KILL_MESSAGE_MARGIN_Y: IntValue

   @JvmStatic
   fun {
      var `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`: Builder = CLIENT_CONFIG_BUILDER
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.push("kill_message")
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.comment("Set true if you want to show kill message")
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.comment("是否显示击杀提示")
      val var10000: BooleanValue = `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.define("show_kill_message", true)
      SHOW_KILL_MESSAGE = (var10000 as ConfigValue) as BooleanValue
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244` = CLIENT_CONFIG_BUILDER
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.comment("The position of kill message")
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.comment("击杀提示的位置")
      val var15: EnumValue = `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.defineEnum("kill_message_position", KillMessageConfig.KillMessagePosition.RIGHT_TOP)
      KILL_MESSAGE_POSITION = var15
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244` = CLIENT_CONFIG_BUILDER
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.comment("The max count of kill messages to show concurrently")
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.comment("击杀提示的最大同屏显示数量")
      val var16: IntValue = `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.defineInRange("kill_message_count", 10, 1, 100)
      KILL_MESSAGE_COUNT = (var16 as ConfigValue) as IntValue
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244` = CLIENT_CONFIG_BUILDER
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.comment("The x margin of kill message")
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.comment("击杀提示的水平方向偏移量")
      val var17: IntValue = `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.defineInRange("kill_message_margin_x", 0, -1000, 1000)
      KILL_MESSAGE_MARGIN_X = (var17 as ConfigValue) as IntValue
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244` = CLIENT_CONFIG_BUILDER
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.comment("The y margin of kill message")
      `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.comment("击杀提示的竖直方向偏移量")
      val var18: IntValue = `$this$KILL_MESSAGE_MARGIN_Y_u24lambda_u244`.defineInRange("kill_message_margin_y", 5, -1000, 1000)
      KILL_MESSAGE_MARGIN_Y = (var18 as ConfigValue) as IntValue
   }

   public enum class KillMessagePosition {
      LEFT_TOP,
      LEFT_BOTTOM,
      RIGHT_TOP,
      RIGHT_BOTTOM;

      @JvmStatic
      fun getEntries(): EnumEntries<KillMessageConfig.KillMessagePosition> {
         $ENTRIES
      }
   }
}
