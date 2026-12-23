package com.railwayteam.railways.neoforge;

import com.railwayteam.railways.Railways;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack.Metadata;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforgespi.language.IModFileInfo;

public class RailwaysDataPackImpl {
   private static final String PACK_ID = "phantom_track_override";
   private static final String PACK_NAME = "Steam 'n' Rails Phantom Track Override";

   public static void onBuiltinPackRegistration(AddPackFindersEvent event) {
      if (event.getPackType() == PackType.SERVER_DATA) {
         IModFileInfo modFile = ModList.get().getModFileById("railways");
         if (modFile == null) {
            Railways.LOGGER.error("Could not find mod file for railways");
         } else {
            Path resourcePath = modFile.getFile().findResource(new String[]{"datapacks/phantom_track_override"});
            event.addRepositorySource(
               consumer -> {
                  PackLocationInfo packInfo = new PackLocationInfo(
                     Railways.asResource("phantom_track_override").toString(),
                     Component.literal("Steam 'n' Rails Phantom Track Override"),
                     PackSource.BUILT_IN,
                     Optional.empty()
                  );
                  PackSelectionConfig selectionConfig = new PackSelectionConfig(true, Position.TOP, false);
                  Pack newPack = Pack.readMetaAndCreate(packInfo, new ResourcesSupplier() {
                     public PathPackResources openPrimary(PackLocationInfo info) {
                        return new PathPackResources(info, resourcePath);
                     }

                     public PathPackResources openFull(PackLocationInfo info, Metadata metadata) {
                        return new PathPackResources(info, resourcePath);
                     }
                  }, PackType.SERVER_DATA, selectionConfig);
                  if (newPack != null) {
                     consumer.accept(newPack);
                  }
               }
            );
         }
      }
   }
}
