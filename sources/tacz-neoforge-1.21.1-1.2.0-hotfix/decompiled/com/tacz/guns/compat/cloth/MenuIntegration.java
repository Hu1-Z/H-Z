package com.tacz.guns.compat.cloth;

import com.tacz.guns.GunMod;
import com.tacz.guns.compat.cloth.client.KeyClothConfig;
import com.tacz.guns.compat.cloth.client.RenderClothConfig;
import com.tacz.guns.compat.cloth.client.ResourceClothConfig;
import com.tacz.guns.compat.cloth.client.SoundClothConfig;
import com.tacz.guns.compat.cloth.client.ZoomClothConfig;
import com.tacz.guns.compat.cloth.common.AmmoClothConfig;
import com.tacz.guns.compat.cloth.common.GunClothConfig;
import com.tacz.guns.compat.cloth.common.OtherClothConfig;
import com.tacz.guns.config.ClientConfig;
import com.tacz.guns.config.CommonConfig;
import com.tacz.guns.config.PreLoadConfig;
import javax.annotation.Nullable;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.IExtensionPoint;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public class MenuIntegration implements IExtensionPoint {
   public static ConfigBuilder getConfigBuilder() {
      ConfigBuilder root = ConfigBuilder.create().setTitle(Component.literal("Timeless and Classics Guns"));
      root.setSavingRunnable(() -> {
         CommonConfig.COMMON_CONFIG_SPEC.save();
         ClientConfig.CLIENT_CONFIG_SPEC.save();
      });
      root.setGlobalized(true);
      root.setGlobalizedExpanded(false);
      root.setSavingRunnable(() -> {
         if (ClientConfig.CLIENT_CONFIG_SPEC != null) {
            ClientConfig.CLIENT_CONFIG_SPEC.save();
         }

         if (CommonConfig.COMMON_CONFIG_SPEC != null) {
            CommonConfig.COMMON_CONFIG_SPEC.save();
         }

         PreLoadConfig.save();
      });
      ConfigEntryBuilder entryBuilder = root.entryBuilder();
      KeyClothConfig.init(root, entryBuilder);
      RenderClothConfig.init(root, entryBuilder);
      ResourceClothConfig.init(root, entryBuilder);
      SoundClothConfig.init(root, entryBuilder);
      ZoomClothConfig.init(root, entryBuilder);
      GunClothConfig.init(root, entryBuilder);
      AmmoClothConfig.init(root, entryBuilder);
      OtherClothConfig.init(root, entryBuilder);
      return root;
   }

   public static void registerModsPage() {
      GunMod.container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory)(container, screen) -> getConfigScreen(screen));
   }

   public static Screen getConfigScreen(@Nullable Screen parent) {
      return getConfigBuilder().setParentScreen(parent).build();
   }
}
