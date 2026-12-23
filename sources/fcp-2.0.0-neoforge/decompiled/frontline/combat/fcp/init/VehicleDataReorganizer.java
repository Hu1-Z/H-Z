package frontline.combat.fcp.init;

import com.atsuishio.superbwarfare.data.DataLoader;
import com.atsuishio.superbwarfare.data.IDBasedData;
import com.atsuishio.superbwarfare.data.DataLoader.GeneralData;
import com.atsuishio.superbwarfare.data.vehicle.VehicleData;
import com.mojang.logging.LogUtils;
import frontline.combat.fcp.FCPConfig;
import frontline.combat.fcp.network.SetMulticrewPacket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "fcp")
public class VehicleDataReorganizer {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String DIRECTORY = "sbw/vehicles";
   private static final String SINGLE_CREW = "single_crew";
   private static final String MULTICREW = "multicrew";
   private static final String SHARED = "shared";
   private static Boolean lastAppliedMode = null;
   private static final Object MARKER = new Object();

   @SubscribeEvent
   public static void onAddReloadListeners(AddReloadListenerEvent event) {
      event.addListener(new SimplePreparableReloadListener<Object>() {
         protected Object prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
            return VehicleDataReorganizer.MARKER;
         }

         protected void apply(Object prepared, ResourceManager resourceManager, ProfilerFiller profiler) {
            VehicleDataReorganizer.reorganize();
         }
      });
   }

   private static void reorganize() {
      GeneralData<?> general = (GeneralData<?>)DataLoader.INSTANCE.getLOADED_DATA().get("sbw/vehicles");
      if (general != null) {
         HashMap<String, Object> map = general.getDataMap();
         boolean multicrew = FCPConfig.multicrewEnabled();
         if (lastAppliedMode != null && lastAppliedMode != multicrew) {
            ejectVehicleRiders();
         }

         lastAppliedMode = multicrew;
         String selected = multicrew ? "multicrew" : "single_crew";
         String rejected = multicrew ? "single_crew" : "multicrew";
         Map<String, Object> shared = new HashMap<>();
         Map<String, Object> crew = new HashMap<>();
         List<String> pathedKeys = new ArrayList<>();
         int dropped = 0;

         for (Entry<String, Object> entry : map.entrySet()) {
            String key = entry.getKey();
            int colon = key.indexOf(58);
            String namespace = colon < 0 ? "minecraft" : key.substring(0, colon);
            String path = colon < 0 ? key : key.substring(colon + 1);
            int firstSlash = path.indexOf(47);
            if (firstSlash >= 0) {
               pathedKeys.add(key);
               String firstFolder = path.substring(0, firstSlash);
               String finalKey = namespace + ":" + path.substring(path.lastIndexOf(47) + 1);
               if (firstFolder.equals(selected)) {
                  crew.put(finalKey, entry.getValue());
               } else if (firstFolder.equals(rejected)) {
                  dropped++;
               } else {
                  shared.put(finalKey, entry.getValue());
               }
            }
         }

         if (!pathedKeys.isEmpty()) {
            pathedKeys.forEach(map::remove);
            map.putAll(shared);
            map.putAll(crew);
            map.forEach((keyx, value) -> {
               if (value instanceof IDBasedData<?> idData && !keyx.equals(idData.getId())) {
                  idData.setId(keyx);
               }
            });
            VehicleData.dataCache.invalidateAll();
            LOGGER.info(
               "[FCP] vehicle data reorganized: mode={}, {} crew-specific, {} shared/categorized, {} dropped ({})",
               new Object[]{selected, crew.size(), shared.size(), dropped, rejected}
            );
         }
      }
   }

   private static void ejectVehicleRiders() {
      SetMulticrewPacket.ejectAllVehicleOccupants(ServerLifecycleHooks.getCurrentServer());
   }
}
