package frontline.combat.fcp.init;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import frontline.combat.fcp.entity.vehicle.Trailers.TrailerDriverData;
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
public class TrailerDriverConfigs {
   private static final String FOLDER = "trailer_driver";
   private static final Logger LOGGER = LogManager.getLogger();
   private static final Map<ResourceLocation, TrailerDriverData> CONFIGS = new HashMap<>();

   public static TrailerDriverData get(ResourceLocation entityId) {
      return CONFIGS.get(entityId);
   }

   public static boolean has(ResourceLocation entityId) {
      return CONFIGS.containsKey(entityId);
   }

   @SubscribeEvent
   public static void onAddReloadListeners(AddReloadListenerEvent event) {
      event.addListener(
         new SimplePreparableReloadListener<Map<ResourceLocation, TrailerDriverData>>() {
            protected Map<ResourceLocation, TrailerDriverData> prepare(ResourceManager manager, ProfilerFiller profiler) {
               Map<ResourceLocation, TrailerDriverData> loaded = new HashMap<>();

               for (Entry<ResourceLocation, Resource> entry : manager.listResources("trailer_driver", path -> path != null && path.getPath().endsWith(".json"))
                  .entrySet()) {
                  ResourceLocation location = entry.getKey();
                  Resource resource = entry.getValue();
                  if (location != null && resource != null) {
                     String rawPath = location.getPath();
                     if (rawPath != null) {
                        try (InputStreamReader reader = new InputStreamReader(resource.open())) {
                           JsonElement json = JsonParser.parseReader(reader);
                           TrailerDriverData config = (TrailerDriverData)TrailerDriverData.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(err -> {
                              TrailerDriverConfigs.LOGGER.error("[FCP] Bad trailer_driver config {}: {}", location, err);
                              return new IllegalStateException(err);
                           });
                           String stripped = rawPath.replace("trailer_driver/", "").replace(".json", "");
                           ResourceLocation key = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), stripped);
                           loaded.put(key, config);
                           TrailerDriverConfigs.LOGGER.debug("[FCP] Loaded trailer_driver config: {}", key);
                        } catch (Exception e) {
                           TrailerDriverConfigs.LOGGER.error("[FCP] Failed to load trailer_driver config {}: {}", location, e.getMessage());
                        }
                     }
                  }
               }

               return loaded;
            }

            protected void apply(Map<ResourceLocation, TrailerDriverData> loaded, ResourceManager manager, ProfilerFiller profiler) {
               TrailerDriverConfigs.CONFIGS.clear();
               TrailerDriverConfigs.CONFIGS.putAll(loaded);
               TrailerDriverConfigs.LOGGER.info("[FCP] Loaded {} trailer_driver config(s)", TrailerDriverConfigs.CONFIGS.size());
            }
         }
      );
   }
}
