package cc.cassian.mru.neoforge;

import cc.cassian.mru.events.CommonRegisterEvent;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = "mru")
public class NeoForgeEvents {
   public static final Logger LOGGER = LoggerFactory.getLogger("MRU");

   @SubscribeEvent
   public static void register(RegisterEvent event) {
      if (event.getRegistryKey().equals(Registries.BLOCK)) {
         LoadingModList.get().getMods().forEach(modInfo -> {
            Optional<String> optional = modInfo.getConfig().getConfigElement(new String[]{"mru"});
            if (optional.isPresent()) {
               LOGGER.debug("MRU: Registering content for : {}", modInfo.getModId());

               try {
                  Class<?> clazz = Class.forName(optional.get());
                  CommonRegisterEvent integration = (CommonRegisterEvent)clazz.getConstructor().newInstance();
                  integration.onInitialize();
                  LOGGER.debug("MRU: Registered content for mod: {}", modInfo.getModId());
                  return;
               } catch (Exception var4) {
                  LOGGER.error("MRU: Failed to load content: {}", optional.get());
               }
            }
         });
      }
   }
}
