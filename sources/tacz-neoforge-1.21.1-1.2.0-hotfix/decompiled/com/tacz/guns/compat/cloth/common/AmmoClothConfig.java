package com.tacz.guns.compat.cloth.common;

import com.google.common.collect.Lists;
import com.tacz.guns.config.common.AmmoConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

public class AmmoClothConfig {
   public static void init(ConfigBuilder root, ConfigEntryBuilder entryBuilder) {
      ConfigCategory ammo = root.getOrCreateCategory(Component.translatable("config.tacz.common.ammo"));
      ammo.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.common.ammo.sable_compat"), (Boolean)AmmoConfig.SABLE_COMPAT.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.sable_compat.desc")})
            .setSaveConsumer(AmmoConfig.SABLE_COMPAT::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.common.ammo.explosive_ammo_destroys_blocks"), (Boolean)AmmoConfig.EXPLOSIVE_AMMO_DESTROYS_BLOCK.get()
            )
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.explosive_ammo_destroys_blocks.desc")})
            .setSaveConsumer(AmmoConfig.EXPLOSIVE_AMMO_DESTROYS_BLOCK::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.common.ammo.explosive_ammo_fire"), (Boolean)AmmoConfig.EXPLOSIVE_AMMO_FIRE.get())
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.explosive_ammo_fire.desc")})
            .setSaveConsumer(AmmoConfig.EXPLOSIVE_AMMO_FIRE::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.common.ammo.explosive_ammo_knock_back"), (Boolean)AmmoConfig.EXPLOSIVE_AMMO_KNOCK_BACK.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.explosive_ammo_knock_back.desc")})
            .setSaveConsumer(AmmoConfig.EXPLOSIVE_AMMO_KNOCK_BACK::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.common.ammo.explosive_ammo_visible_distance"), (Integer)AmmoConfig.EXPLOSIVE_AMMO_VISIBLE_DISTANCE.get()
            )
            .setMin(0)
            .setMax(Integer.MAX_VALUE)
            .setDefaultValue(192)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.explosive_ammo_visible_distance.desc")})
            .setSaveConsumer(AmmoConfig.EXPLOSIVE_AMMO_VISIBLE_DISTANCE::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startStrList(
               Component.translatable("config.tacz.common.ammo.pass_through_blocks"), Lists.newArrayList((Iterable)AmmoConfig.PASS_THROUGH_BLOCKS.get())
            )
            .setDefaultValue(Lists.newArrayList())
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.pass_through_blocks.desc")})
            .setSaveConsumer(AmmoConfig.PASS_THROUGH_BLOCKS::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.common.ammo.destroy_glass"), (Boolean)AmmoConfig.DESTROY_GLASS.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.destroy_glass.desc")})
            .setSaveConsumer(AmmoConfig.DESTROY_GLASS::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startStrList(
               Component.translatable("config.tacz.common.ammo.destroy_blocks"), Lists.newArrayList((Iterable)AmmoConfig.DESTROY_BLOCKS.get())
            )
            .setDefaultValue(Lists.newArrayList(AmmoConfig.DEFAULT_DESTROY_BLOCKS))
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.destroy_blocks.desc")})
            .setSaveConsumer(AmmoConfig.DESTROY_BLOCKS::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startDoubleField(
               Component.translatable("config.tacz.common.ammo.destroy_block_hardness_threshold"), (Double)AmmoConfig.DESTROY_BLOCK_HARDNESS_THRESHOLD.get()
            )
            .setMin(0.0)
            .setMax(Double.MAX_VALUE)
            .setDefaultValue(4.0)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.destroy_block_hardness_threshold.desc")})
            .setSaveConsumer(AmmoConfig.DESTROY_BLOCK_HARDNESS_THRESHOLD::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.common.ammo.ignite_block"), (Boolean)AmmoConfig.IGNITE_BLOCK.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.ignite_block.desc")})
            .setSaveConsumer(AmmoConfig.IGNITE_BLOCK::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.common.ammo.ignite_entity"), (Boolean)AmmoConfig.IGNITE_ENTITY.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.ignite_entity.desc")})
            .setSaveConsumer(AmmoConfig.IGNITE_ENTITY::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.common.ammo.ignore_team_friendly_fire"), (Boolean)AmmoConfig.IGNORE_TEAM_FRIENDLY_FIRE.get()
            )
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.ignore_team_friendly_fire.desc")})
            .setSaveConsumer(AmmoConfig.IGNORE_TEAM_FRIENDLY_FIRE::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.common.ammo.enable_bullet_damage_ignore_list"), (Boolean)AmmoConfig.ENABLE_BULLET_DAMAGE_IGNORE_LIST.get()
            )
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.enable_bullet_damage_ignore_list.desc")})
            .setSaveConsumer(AmmoConfig.ENABLE_BULLET_DAMAGE_IGNORE_LIST::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startStrList(
               Component.translatable("config.tacz.common.ammo.bullet_damage_ignore_list"),
               Lists.newArrayList((Iterable)AmmoConfig.BULLET_DAMAGE_IGNORE_LIST.get())
            )
            .setDefaultValue(Lists.newArrayList(AmmoConfig.DEFAULT_BULLET_DAMAGE_IGNORE_LIST))
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.bullet_damage_ignore_list.desc")})
            .setSaveConsumer(AmmoConfig.BULLET_DAMAGE_IGNORE_LIST::set)
            .build()
      );
      ammo.addEntry(
         entryBuilder.startDoubleField(
               Component.translatable("config.tacz.common.ammo.global_speed_modifier"), (Double)AmmoConfig.GLOBAL_BULLET_SPEED_MODIFIER.get()
            )
            .setDefaultValue(2.0)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.ammo.global_speed_modifier.desc")})
            .setSaveConsumer(AmmoConfig.GLOBAL_BULLET_SPEED_MODIFIER::set)
            .build()
      );
   }
}
