package com.tacz.guns.compat.cloth.client;

import com.tacz.guns.compat.cloth.widget.OpenGunPackDirEntry;
import com.tacz.guns.config.client.KeyConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

public class KeyClothConfig {
   public static void init(ConfigBuilder root, ConfigEntryBuilder entryBuilder) {
      ConfigCategory key = root.getOrCreateCategory(Component.translatable("config.tacz.client.key"));
      key.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.client.key.hold_to_aim"), (Boolean)KeyConfig.HOLD_TO_AIM.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.key.hold_to_aim.desc")})
            .setSaveConsumer(KeyConfig.HOLD_TO_AIM::set)
            .build()
      );
      key.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.client.key.hold_to_crawl"), (Boolean)KeyConfig.HOLD_TO_CRAWL.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.key.hold_to_crawl.desc")})
            .setSaveConsumer(KeyConfig.HOLD_TO_CRAWL::set)
            .build()
      );
      key.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.client.key.auto_reload"), (Boolean)KeyConfig.AUTO_RELOAD.get())
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.key.auto_reload.desc")})
            .setSaveConsumer(KeyConfig.AUTO_RELOAD::set)
            .build()
      );
      key.addEntry(new OpenGunPackDirEntry(Component.literal("test")));
   }
}
