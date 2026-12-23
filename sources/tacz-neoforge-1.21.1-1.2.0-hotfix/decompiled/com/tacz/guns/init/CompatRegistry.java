package com.tacz.guns.init;

import com.tacz.guns.client.gui.compat.ClothConfigScreen;
import com.tacz.guns.compat.carryon.BlackList;
import com.tacz.guns.compat.cloth.MenuIntegration;
import com.tacz.guns.compat.iris.IrisCompat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@EventBusSubscriber(bus = Bus.MOD)
public class CompatRegistry {
   public static final String CLOTH_CONFIG = "cloth_config";
   public static final String IRIS = "iris";
   public static final String CARRY_ON_ID = "carryon";

   @SubscribeEvent
   public static void onEnqueue(InterModEnqueueEvent event) {
      event.enqueueWork(() -> checkModLoad("cloth_config", () -> {
         if (FMLEnvironment.dist == Dist.CLIENT) {
            MenuIntegration.registerModsPage();
         }
      }));
      event.enqueueWork(() -> {
         if (FMLEnvironment.dist == Dist.CLIENT) {
            ClothConfigScreen.registerNoClothConfigPage();
         }
      });
      event.enqueueWork(() -> checkModLoad("iris", IrisCompat::initCompat));
      event.enqueueWork(() -> checkModLoad("carryon", BlackList::addBlackList));
   }

   public static void checkModLoad(String modId, Runnable runnable) {
      if (ModList.get().isLoaded(modId)) {
         runnable.run();
      }
   }
}
