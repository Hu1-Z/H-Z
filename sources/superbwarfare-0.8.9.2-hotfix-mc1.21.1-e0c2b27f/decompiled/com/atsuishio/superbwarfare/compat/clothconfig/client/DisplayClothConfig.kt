package com.atsuishio.superbwarfare.compat.clothconfig.client

import com.atsuishio.superbwarfare.compat.clothconfig.ClothConfigHelper
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry
import me.shedaniel.clothconfig2.api.ConfigBuilder
import me.shedaniel.clothconfig2.api.ConfigCategory
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder
import net.minecraft.network.chat.Component
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue

public object DisplayClothConfig {
   public fun init(root: ConfigBuilder, entryBuilder: ConfigEntryBuilder) {
      val category: ConfigCategory = root.getOrCreateCategory(Component.translatable("config.superbwarfare.client.display") as Component)
      var var10002: Component = Component.translatable("config.superbwarfare.client.display.enable_gun_lod") as Component
      var var10003: Any = DisplayConfig.ENABLE_GUN_LOD.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(false)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.ENABLE_GUN_LOD as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.enable_gun_lod.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.vehicle_lod_distance") as Component
      var10003 = DisplayConfig.VEHICLE_LOD_DISTANCE.get()
      category.addEntry(
         entryBuilder.startIntSlider(var10002, (var10003 as java.lang.Number).intValue(), -1, 512).setDefaultValue(64).setSaveConsumer({ it: Int ->
            DisplayConfig.VEHICLE_LOD_DISTANCE.set(it)
         }).setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.vehicle_lod_distance.des"))).build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.weapon_hud_x_offset") as Component
      var10003 = DisplayConfig.WEAPON_HUD_X_OFFSET.get()
      category.addEntry(
         entryBuilder.startIntSlider(var10002, (var10003 as java.lang.Number).intValue(), -1000, 1000)
            .setDefaultValue(0)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.WEAPON_HUD_X_OFFSET as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.weapon_hud_x_offset.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.weapon_hud_y_offset") as Component
      var10003 = DisplayConfig.WEAPON_HUD_Y_OFFSET.get()
      category.addEntry(
         entryBuilder.startIntSlider(var10002, (var10003 as java.lang.Number).intValue(), -1000, 1000)
            .setDefaultValue(0)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.WEAPON_HUD_Y_OFFSET as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.weapon_hud_y_offset.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.enable_heat_bar_hud") as Component
      var10003 = DisplayConfig.ENABLE_HEAT_BAR_HUD.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.ENABLE_HEAT_BAR_HUD as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.enable_heat_bar_hud.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.heat_bar_hud_x_offset") as Component
      var10003 = DisplayConfig.HEAT_BAR_HUD_X_OFFSET.get()
      category.addEntry(
         entryBuilder.startIntSlider(var10002, (var10003 as java.lang.Number).intValue(), -1000, 1000)
            .setDefaultValue(0)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.HEAT_BAR_HUD_X_OFFSET as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.heat_bar_hud_x_offset.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.heat_bar_hud_y_offset") as Component
      var10003 = DisplayConfig.HEAT_BAR_HUD_Y_OFFSET.get()
      category.addEntry(
         entryBuilder.startIntSlider(var10002, (var10003 as java.lang.Number).intValue(), -1000, 1000)
            .setDefaultValue(0)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.HEAT_BAR_HUD_Y_OFFSET as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.heat_bar_hud_y_offset.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.kill_indication") as Component
      var10003 = DisplayConfig.KILL_INDICATION.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.KILL_INDICATION as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.kill_indication.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.ammo_hud") as Component
      var10003 = DisplayConfig.AMMO_HUD.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.AMMO_HUD as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.ammo_hud.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.advanced_ammo_hud") as Component
      var10003 = DisplayConfig.ADVANCED_AMMO_HUD.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.ADVANCED_AMMO_HUD as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.advanced_ammo_hud.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.vehicle_info") as Component
      var10003 = DisplayConfig.VEHICLE_INFO.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.VEHICLE_INFO as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.vehicle_info.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.iff_hud") as Component
      var10003 = DisplayConfig.IFF_HUD.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean).setDefaultValue(true).setSaveConsumer({ it: java.lang.Boolean ->
            DisplayConfig.IFF_HUD.set(it)
         }).setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.iff_hud.des"))).build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.float_cross_hair") as Component
      var10003 = DisplayConfig.FLOAT_CROSS_HAIR.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.FLOAT_CROSS_HAIR as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.float_cross_hair.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.camera_rotate") as Component
      var10003 = DisplayConfig.CAMERA_ROTATE.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.CAMERA_ROTATE as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.camera_rotate.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.armor_plate_hud") as Component
      var10003 = DisplayConfig.ARMOR_PLATE_HUD.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.ARMOR_PLATE_HUD as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.armor_plate_hud.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.stamina_hud") as Component
      var10003 = DisplayConfig.STAMINA_HUD.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.STAMINA_HUD as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.stamina_hud.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.dog_tag_name_visible") as Component
      var10003 = DisplayConfig.DOG_TAG_NAME_VISIBLE.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(true)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.DOG_TAG_NAME_VISIBLE as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.dog_tag_name_visible.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.dog_tag_icon_visible") as Component
      var10003 = DisplayConfig.DOG_TAG_ICON_VISIBLE.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean)
            .setDefaultValue(false)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.DOG_TAG_ICON_VISIBLE as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.dog_tag_icon_visible.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.weapon_screen_shake") as Component
      var10003 = DisplayConfig.WEAPON_SCREEN_SHAKE.get()
      category.addEntry(
         entryBuilder.startIntSlider(var10002, (var10003 as java.lang.Number).intValue(), 0, 100)
            .setDefaultValue(100)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.WEAPON_SCREEN_SHAKE as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.weapon_screen_shake.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.explosion_screen_shake") as Component
      var10003 = DisplayConfig.EXPLOSION_SCREEN_SHAKE.get()
      category.addEntry(
         entryBuilder.startIntSlider(var10002, (var10003 as java.lang.Number).intValue(), 0, 100)
            .setDefaultValue(100)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.EXPLOSION_SCREEN_SHAKE as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.explosion_screen_shake.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.shock_screen_shake") as Component
      var10003 = DisplayConfig.SHOCK_SCREEN_SHAKE.get()
      category.addEntry(
         entryBuilder.startIntSlider(var10002, (var10003 as java.lang.Number).intValue(), 0, 100)
            .setDefaultValue(100)
            .setSaveConsumer(ClothConfigHelper.INSTANCE.save(DisplayConfig.SHOCK_SCREEN_SHAKE as ConfigValue))
            .setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.shock_screen_shake.des")))
            .build() as AbstractConfigListEntry
      )
      var10002 = Component.translatable("config.superbwarfare.client.display.enable_fire_flash_light") as Component
      var10003 = DisplayConfig.ENABLE_FIRE_FLASH_LIGHT.get()
      category.addEntry(
         entryBuilder.startBooleanToggle(var10002, var10003 as java.lang.Boolean).setDefaultValue(true).setSaveConsumer({ it: java.lang.Boolean ->
            DisplayConfig.ENABLE_FIRE_FLASH_LIGHT.set(it)
         }).setTooltip(arrayOf(Component.translatable("config.superbwarfare.client.display.enable_fire_flash_light.des"))).build() as AbstractConfigListEntry
      )
   }
}
