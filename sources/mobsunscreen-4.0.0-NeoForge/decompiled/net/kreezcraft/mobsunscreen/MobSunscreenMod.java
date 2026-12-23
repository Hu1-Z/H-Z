package net.kreezcraft.mobsunscreen;

import net.kreezcraft.mobsunscreen.config.NFConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("mobsunscreen")
public class MobSunscreenMod {
   public static final String MOD_ID = "mobsunscreen";
   public static final String MOD_NAME = "Mob Sunscreen";
   public static final Logger LOGGER = LoggerFactory.getLogger("Mob Sunscreen");

   public MobSunscreenMod(IEventBus modEventBus, ModContainer container) {
      LOGGER.info("Attempting to register config for Mob Sunscreen Mod.");
      container.registerConfig(Type.COMMON, NFConfig.spec);
      LOGGER.info("Config registration successful.");
      modEventBus.addListener(this::commonSetup);
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      LOGGER.info("Mob Sunscreen Mod common setup initialized.");
   }
}
