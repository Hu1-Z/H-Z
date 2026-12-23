package com.atsuishio.superbwarfare.compat.clothconfig.client

import com.atsuishio.superbwarfare.compat.clothconfig.ClothConfigHelper
import com.atsuishio.superbwarfare.config.client.ReloadConfig
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry
import me.shedaniel.clothconfig2.api.ConfigBuilder
import me.shedaniel.clothconfig2.api.ConfigCategory
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder
import net.minecraft.network.chat.Component
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue

public object ReloadClothConfig {
   public fun init(root: ConfigBuilder, entryBuilder: ConfigEntryBuilder) {
      val category: ConfigCategory = root.getOrCreateCategory(Component.translatable("config.superbwarfare.client.reload") as Component)
      val var10002: Component = Component.translatable("config.superbwarfare.client.reload.left_click_reload") as Component
      val var10003: Any = ReloadConfig.LEFT_CLICK_RELOAD.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(ReloadConfig.LEFT_CLICK_RELOAD as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.reload.left_click_reload.des")))
            .build() as AbstractConfigListEntry
      )
   }
}
