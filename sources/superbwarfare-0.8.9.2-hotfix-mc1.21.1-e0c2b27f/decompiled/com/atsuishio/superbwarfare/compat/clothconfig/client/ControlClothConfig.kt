package com.atsuishio.superbwarfare.compat.clothconfig.client

import com.atsuishio.superbwarfare.compat.clothconfig.ClothConfigHelper
import com.atsuishio.superbwarfare.config.client.ControlConfig
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry
import me.shedaniel.clothconfig2.api.ConfigBuilder
import me.shedaniel.clothconfig2.api.ConfigCategory
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder
import net.minecraft.network.chat.Component
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue

public object ControlClothConfig {
   public fun init(root: ConfigBuilder, entryBuilder: ConfigEntryBuilder) {
      val category: ConfigCategory = root.getOrCreateCategory(Component.translatable("config.superbwarfare.client.control") as Component)
      var var10002: Component = Component.translatable("config.superbwarfare.client.control.invert_aircraft_control") as Component
      var var10003: Any = ControlConfig.INVERT_AIRCRAFT_CONTROL.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(ControlConfig.INVERT_AIRCRAFT_CONTROL as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.control.invert_aircraft_control.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.control.mouse_sensitivity") as Component
      var10003 = ControlConfig.MOUSE_SENSITIVITY.get()
      category.addEntry(
         entryBuilder.startIntSlider(var10002, (var10003 as java.lang.Number).intValue(), 10, 200)
            .setDefaultValue(100)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(ControlConfig.MOUSE_SENSITIVITY as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.control.mouse_sensitivity.des")))
            .build() as AbstractConfigListEntry
      )
   }
}
