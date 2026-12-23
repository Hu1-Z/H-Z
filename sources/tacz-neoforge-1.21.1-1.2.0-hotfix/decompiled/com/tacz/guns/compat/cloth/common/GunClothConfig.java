package com.tacz.guns.compat.cloth.common;

import com.tacz.guns.config.common.GunConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

public class GunClothConfig {
   public static void init(ConfigBuilder root, ConfigEntryBuilder entryBuilder) {
      ConfigCategory gun = root.getOrCreateCategory(Component.translatable("config.tacz.common.gun"));
      gun.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.common.gun.default_gun_fire_sound_distance"), (Integer)GunConfig.DEFAULT_GUN_FIRE_SOUND_DISTANCE.get()
            )
            .setMin(0)
            .setMax(Integer.MAX_VALUE)
            .setDefaultValue(64)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.gun.default_gun_fire_sound_distance.desc")})
            .setSaveConsumer(GunConfig.DEFAULT_GUN_FIRE_SOUND_DISTANCE::set)
            .build()
      );
      gun.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.common.gun.default_gun_silence_sound_distance"), (Integer)GunConfig.DEFAULT_GUN_SILENCE_SOUND_DISTANCE.get()
            )
            .setMin(0)
            .setMax(Integer.MAX_VALUE)
            .setDefaultValue(16)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.gun.default_gun_silence_sound_distance.desc")})
            .setSaveConsumer(GunConfig.DEFAULT_GUN_SILENCE_SOUND_DISTANCE::set)
            .build()
      );
      gun.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.common.gun.default_gun_other_sound_distance"), (Integer)GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get()
            )
            .setMin(0)
            .setMax(Integer.MAX_VALUE)
            .setDefaultValue(16)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.gun.default_gun_other_sound_distance.desc")})
            .setSaveConsumer(GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE::set)
            .build()
      );
      gun.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.common.gun.enable_gun_sound_anger"), (Boolean)GunConfig.ENABLE_GUN_SOUND_ANGER.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.gun.enable_gun_sound_anger.desc")})
            .setSaveConsumer(GunConfig.ENABLE_GUN_SOUND_ANGER::set)
            .build()
      );
      gun.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.common.gun.default_gun_sound_neutral_mob_anger_distance"),
               (Integer)GunConfig.DEFAULT_GUN_SOUND_NEUTRAL_MOB_ANGER_DISTANCE.get()
            )
            .setMin(0)
            .setMax(64)
            .setDefaultValue(24)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.gun.default_gun_sound_neutral_mob_anger_distance.desc")})
            .setSaveConsumer(GunConfig.DEFAULT_GUN_SOUND_NEUTRAL_MOB_ANGER_DISTANCE::set)
            .build()
      );
      gun.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.common.gun.default_gun_sound_hostile_mob_anger_distance"),
               (Integer)GunConfig.DEFAULT_GUN_SOUND_HOSTILE_MOB_ANGER_DISTANCE.get()
            )
            .setMin(0)
            .setMax(64)
            .setDefaultValue(32)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.gun.default_gun_sound_hostile_mob_anger_distance.desc")})
            .setSaveConsumer(GunConfig.DEFAULT_GUN_SOUND_HOSTILE_MOB_ANGER_DISTANCE::set)
            .build()
      );
      gun.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.common.gun.creative_player_consume_ammo"), (Boolean)GunConfig.CREATIVE_PLAYER_CONSUME_AMMO.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.gun.creative_player_consume_ammo.desc")})
            .setSaveConsumer(GunConfig.CREATIVE_PLAYER_CONSUME_AMMO::set)
            .build()
      );
      gun.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.common.gun.auto_reload_when_respawn"), (Boolean)GunConfig.AUTO_RELOAD_WHEN_RESPAWN.get()
            )
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("config.tacz.common.gun.auto_reload_when_respawn.desc")})
            .setSaveConsumer(GunConfig.AUTO_RELOAD_WHEN_RESPAWN::set)
            .build()
      );
   }
}
