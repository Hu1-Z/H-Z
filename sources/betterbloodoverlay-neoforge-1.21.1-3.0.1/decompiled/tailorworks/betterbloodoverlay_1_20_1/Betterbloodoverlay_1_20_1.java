package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("betterbloodoverlay_1_20_1")
public class Betterbloodoverlay_1_20_1 {
   public static final String MODID = "betterbloodoverlay_1_20_1";

   public Betterbloodoverlay_1_20_1(IEventBus modBus, ModContainer container) {
      modBus.addListener(this::commonSetup);
      modBus.addListener(BloodNetworking::register);
      modBus.addListener(e -> BloodConfig.refreshCache());
      modBus.addListener(e -> BloodConfig.refreshCache());
      container.registerConfig(Type.CLIENT, BloodConfig.CLIENT_SPEC);
      container.registerConfig(Type.SERVER, BloodConfig.SERVER_SPEC);
      if (FMLEnvironment.dist.isClient() && ModList.get().isLoaded("epicfight")) {
         EpicFightCompat.register(modBus);
      }

      if (ModList.get().isLoaded("tacz")) {
         try {
            TaczCompat.register();
         } catch (LinkageError e) {
            LogUtils.getLogger().warn("[BetterBloodOverlay] TACZ compat could not load, disabled: {}", e.toString());
         }
      }
   }

   private void commonSetup(FMLCommonSetupEvent event) {
   }
}
