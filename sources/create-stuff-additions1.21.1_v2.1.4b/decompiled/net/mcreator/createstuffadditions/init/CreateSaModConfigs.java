package net.mcreator.createstuffadditions.init;

import net.mcreator.createstuffadditions.configuration.CreateSaConfigConfiguration;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;

@EventBusSubscriber(modid = "create_sa", bus = Bus.MOD)
public class CreateSaModConfigs {
   @SubscribeEvent
   public static void register(FMLConstructModEvent event) {
      event.enqueueWork(
         () -> ((ModContainer)ModList.get().getModContainerById("create_sa").get())
            .registerConfig(Type.COMMON, CreateSaConfigConfiguration.SPEC, "create-stuff-additions.toml")
      );
   }
}
