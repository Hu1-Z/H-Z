package frontline.combat.fcp.client.sound;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import frontline.combat.fcp.entity.vehicle.engine.EngineControl;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT, bus = Bus.MOD)
public final class SquadEngineProfiles extends SimpleJsonResourceReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static volatile Map<String, SquadEngineProfile> byVehicle = Map.of();

   private SquadEngineProfiles() {
      super(new Gson(), "squad_engines");
   }

   @SubscribeEvent
   public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener(new SquadEngineProfiles());
   }

   public static SquadEngineProfile get(String vehicleId) {
      return byVehicle.get(vehicleId);
   }

   protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
      Map<String, SquadEngineProfile> map = new HashMap<>();
      files.forEach((id, json) -> {
         try {
            SquadEngineProfile profile = new SquadEngineProfile(json.getAsJsonObject());

            for (String vehicle : profile.vehicles) {
               map.put(vehicle, profile);
            }
         } catch (RuntimeException e) {
            LOGGER.error("Bad squad engine profile {}", id, e);
         }
      });
      byVehicle = Map.copyOf(map);
      EngineControl.SQUAD_SOUND_VEHICLES.clear();
      EngineControl.SQUAD_SOUND_VEHICLES.addAll(map.keySet());
      SquadEngineSounds.stopAll();
   }
}
