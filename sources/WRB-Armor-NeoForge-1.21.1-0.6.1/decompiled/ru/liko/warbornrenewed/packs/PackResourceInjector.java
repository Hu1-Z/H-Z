package ru.liko.warbornrenewed.packs;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources.PathResourcesSupplier;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import ru.liko.warbornrenewed.Warbornrenewed;

@EventBusSubscriber(modid = "warbornrenewed", bus = Bus.MOD, value = Dist.CLIENT)
public class PackResourceInjector {
   private static final Set<String> ALLOWED_ROOTS = Set.of("models", "textures", "animations", "lang", "sounds", "shaders", "geo");

   @SubscribeEvent
   public static void onAddPackFinders(AddPackFindersEvent event) {
      if (event.getPackType() == PackType.CLIENT_RESOURCES) {
         Path gameDir = FMLPaths.GAMEDIR.get();
         Path packsDir = gameDir.resolve("warbornrenewed/packs");
         if (!Files.isDirectory(packsDir)) {
            try {
               Files.createDirectories(packsDir);
            } catch (Exception e) {
               System.err.println("[WarbornPacks] Failed to create packs directory: " + packsDir);
               return;
            }
         }

         try (Stream<Path> stream = Files.list(packsDir)) {
            stream.filter(x$0 -> Files.isDirectory(x$0))
               .forEach(
                  packPath -> {
                     String packId = packPath.getFileName().toString();
                     if (!ResourceLocation.isValidNamespace(packId)) {
                        Warbornrenewed.LOGGER.warn("Skipping invalid pack directory name: {}", packId);
                     } else {
                        ResourcesSupplier resources = new PathResourcesSupplier(packPath);
                        Pack pack = Pack.readMetaAndCreate(
                           new PackLocationInfo("warborn_pack_" + packId, Component.literal("Warborn: " + packId), PackSource.BUILT_IN, Optional.empty()),
                           resources,
                           PackType.CLIENT_RESOURCES,
                           new PackSelectionConfig(true, Position.TOP, false)
                        );
                        if (pack != null) {
                           event.addRepositorySource(consumer -> consumer.accept(pack));
                        }
                     }
                  }
               );
         } catch (Exception e) {
            Warbornrenewed.LOGGER.error("Failed to list packs for resource injection", e);
         }
      }
   }
}
