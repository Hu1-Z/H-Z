package frontline.combat.fcp.init;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import frontline.combat.fcp.entity.vehicle.Trailers.TrailerTowedData;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@EventBusSubscriber(modid = "fcp")
public class TrailerTowedConfigs {
   private static final String FOLDER = "trailer_towed";
   private static final Logger LOGGER = LogManager.getLogger();
   private static final Map<ResourceLocation, TrailerTowedData> CONFIGS = new HashMap<>();

   public static TrailerTowedData get(ResourceLocation entityId) {
      return CONFIGS.get(entityId);
   }

   public static boolean has(ResourceLocation entityId) {
      return CONFIGS.containsKey(entityId);
   }

   @SubscribeEvent
   public static void onAddReloadListeners(AddReloadListenerEvent event) {
      event.addListener(
         new SimplePreparableReloadListener<Map<ResourceLocation, TrailerTowedData>>() {
            protected Map<ResourceLocation, TrailerTowedData> prepare(ResourceManager manager, ProfilerFiller profiler) {
               Map<ResourceLocation, TrailerTowedData> loaded = new HashMap<>();

               for (Entry<ResourceLocation, Resource> entry : manager.listResources("trailer_towed", path -> path != null && path.getPath().endsWith(".json"))
                  .entrySet()) {
                  ResourceLocation location = entry.getKey();
                  Resource resource = entry.getValue();
                  if (location != null && resource != null) {
                     String rawPath = location.getPath();
                     if (rawPath != null) {
                        try (InputStreamReader reader = new InputStreamReader(resource.open())) {
                           JsonElement json = JsonParser.parseReader(reader);
                           TrailerTowedData config = (TrailerTowedData)TrailerTowedData.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(err -> {
                              TrailerTowedConfigs.LOGGER.error("[FCP] Bad trailer_towed config {}: {}", location, err);
                              return new IllegalStateException(err);
                           });
                           String stripped = rawPath.replace("trailer_towed/", "").replace(".json", "");
                           ResourceLocation key = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), stripped);
                           loaded.put(key, config);
                           TrailerTowedConfigs.LOGGER.debug("[FCP] Loaded trailer_towed config: {}", key);
                        } catch (Exception e) {
                           TrailerTowedConfigs.LOGGER.error("[FCP] Failed to load trailer_towed config {}: {}", location, e.getMessage());
                        }
                     }
                  }
               }

               return loaded;
            }

            protected void apply(Map<ResourceLocation, TrailerTowedData> loaded, ResourceManager manager, ProfilerFiller profiler) {
               TrailerTowedConfigs.CONFIGS.clear();
               TrailerTowedConfigs.CONFIGS.putAll(loaded);
               TrailerTowedConfigs.LOGGER.info("[FCP] Loaded {} trailer_towed config(s)", TrailerTowedConfigs.CONFIGS.size());
            }
         }
      );
   }
}
