package com.atsuishio.superbwarfare.compat.clothconfig.common

import com.atsuishio.superbwarfare.compat.clothconfig.ClothConfigHelper
import com.atsuishio.superbwarfare.config.common.GameplayConfig
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry
import me.shedaniel.clothconfig2.api.ConfigBuilder
import me.shedaniel.clothconfig2.api.ConfigCategory
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder
import net.minecraft.network.chat.Component
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue

public object GameplayClothConfig {
   public fun init(root: ConfigBuilder, entryBuilder: ConfigEntryBuilder) {
      val category: ConfigCategory = root.getOrCreateCategory(Component.translatable("config.superbwarfare.common.gameplay") as Component)
      var var10002: Component = Component.translatable("config.superbwarfare.common.gameplay.respawn_reload") as Component
      var var10003: Any = GameplayConfig.RESPAWN_RELOAD.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(GameplayConfig.RESPAWN_RELOAD as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.common.gameplay.respawn_reload.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.common.gameplay.global_indication") as Component
      var10003 = GameplayConfig.GLOBAL_INDICATION.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(false)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(GameplayConfig.GLOBAL_INDICATION as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.common.gameplay.global_indication.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.common.gameplay.respawn_auto_armor") as Component
      var10003 = GameplayConfig.RESPAWN_AUTO_ARMOR.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(GameplayConfig.RESPAWN_AUTO_ARMOR as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.common.gameplay.respawn_auto_armor.des")))
            .build() as AbstractConfigListEntry
      )
   }
}
