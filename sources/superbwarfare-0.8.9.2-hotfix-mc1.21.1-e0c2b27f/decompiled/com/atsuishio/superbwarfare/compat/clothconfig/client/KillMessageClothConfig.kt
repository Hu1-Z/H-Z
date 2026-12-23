package com.atsuishio.superbwarfare.compat.clothconfig.client

import com.atsuishio.superbwarfare.compat.clothconfig.ClothConfigHelper
import com.atsuishio.superbwarfare.config.client.KillMessageConfig
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry
import me.shedaniel.clothconfig2.api.ConfigBuilder
import me.shedaniel.clothconfig2.api.ConfigCategory
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder
import net.minecraft.network.chat.Component
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue

public object KillMessageClothConfig {
   public fun init(root: ConfigBuilder, entryBuilder: ConfigEntryBuilder) {
      val category: ConfigCategory = root.getOrCreateCategory(Component.translatable("config.superbwarfare.client.kill_message") as Component)
      var var10002: Component = Component.translatable("config.superbwarfare.client.kill_message.show_kill_message") as Component
      var var10003: Any = KillMessageConfig.SHOW_KILL_MESSAGE.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(false)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(KillMessageConfig.SHOW_KILL_MESSAGE as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.kill_message.show_kill_message.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.kill_message.kill_message_count") as Component
      var10003 = KillMessageConfig.KILL_MESSAGE_COUNT.get()
      category.addEntry(
         entryBuilder.startIntField(var10002, (var10003 as java.lang.Number).intValue())
            .setDefaultValue(10)
            .setMin(1)
            .setMax(20)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(KillMessageConfig.KILL_MESSAGE_COUNT as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.kill_message.kill_message_count.des")))
            .build() as AbstractConfigListEntry
      )
      category.addEntry(
         entryBuilder.startEnumSelector(
               Component.translatable("config.superbwarfare.client.kill_message.kill_message_position") as Component,
               KillMessageConfig.KillMessagePosition.class,
               KillMessageConfig.KILL_MESSAGE_POSITION.get() as java.lang.Enum
            )
            .setDefaultValue(KillMessageConfig.KillMessagePosition.RIGHT_TOP)
            .setEnumNameProvider(
               { pos: java.lang.Enum ->
                  if (pos === KillMessageConfig.KillMessagePosition.LEFT_BOTTOM)
                     Component.translatable("config.superbwarfare.client.kill_message.kill_message_position.left_bottom") as Component
                     else
                     (
                        if (pos === KillMessageConfig.KillMessagePosition.RIGHT_TOP)
                           Component.translatable("config.superbwarfare.client.kill_message.kill_message_position.right_top") as Component
                           else
                           (
                              if (pos === KillMessageConfig.KillMessagePosition.RIGHT_BOTTOM)
                                 Component.translatable("config.superbwarfare.client.kill_message.kill_message_position.right_bottom") as Component
                                 else
                                 Component.translatable("config.superbwarfare.client.kill_message.kill_message_position.left_top") as Component
                           )
                     )
                  }
            )
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(KillMessageConfig.KILL_MESSAGE_POSITION as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.kill_message.kill_message_position.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.kill_message.kill_message_margin_x") as Component
      var10003 = KillMessageConfig.KILL_MESSAGE_MARGIN_X.get()
      category.addEntry(
         entryBuilder.startIntField(var10002, (var10003 as java.lang.Number).intValue())
            .setDefaultValue(0)
            .setMin(-1000)
            .setMax(1000)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(KillMessageConfig.KILL_MESSAGE_MARGIN_X as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.kill_message.kill_message_margin_x.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.kill_message.kill_message_margin_y") as Component
      var10003 = KillMessageConfig.KILL_MESSAGE_MARGIN_Y.get()
      category.addEntry(
         entryBuilder.startIntField(var10002, (var10003 as java.lang.Number).intValue())
            .setDefaultValue(5)
            .setMin(-1000)
            .setMax(1000)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(KillMessageConfig.KILL_MESSAGE_MARGIN_Y as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.kill_message.kill_message_margin_y.des")))
            .build() as AbstractConfigListEntry
      )
   }
}
