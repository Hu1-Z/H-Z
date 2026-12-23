package fr.madu59.fwa;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod("fwa")
public class FancyWorldAnimations {
   public static final String MOD_ID = "fwa";
   public static final Logger LOGGER = LogUtils.getLogger();

   public FancyWorldAnimations(IEventBus modEventBus, ModContainer modContainer) {
      LOGGER.info("[FWA] Fancy World Animations initialized!");
   }
}
