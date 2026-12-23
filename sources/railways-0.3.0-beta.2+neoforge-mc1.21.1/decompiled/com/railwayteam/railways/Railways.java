package com.railwayteam.railways;

import com.railwayteam.railways.base.data.compat.emi.EmiExcludedTagGen;
import com.railwayteam.railways.base.data.compat.emi.EmiRecipeDefaultsGen;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.multiloader.Loader;
import com.railwayteam.railways.neoforge.RailwaysImpl;
import com.railwayteam.railways.registry.CRCommands;
import com.railwayteam.railways.registry.CRCreativeModeTabs;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.util.Utils;
import com.simibubi.create.CreateBuildInfo;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import com.simibubi.create.foundation.item.ItemDescription.Modifier;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;
import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator.PackGenerator;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class Railways {
   public static final String MOD_ID = "railways";
   public static final String ID_NAME = "Railways";
   public static final String NAME = "Steam 'n' Rails";
   public static final Logger LOGGER = LoggerFactory.getLogger("Railways");
   public static final int DATA_FIXER_VERSION = 2;
   private static final CreateRegistrate REGISTRATE = CreateRegistrate.create("railways");

   private static void migrateConfig(Path path, Function<String, String> converter) {
      try {
         String str = new String(Files.readAllBytes(path));
         if (str.contains("#General settings") || str.contains("[general]")) {
            String migrated;
            try {
               migrated = converter.apply(new String(Files.readAllBytes(path)));
            } catch (IOException e) {
               return;
            }

            try (FileWriter writer = new FileWriter(path.toFile())) {
               writer.write(migrated);
            }
         }
      } catch (IOException var10) {
      }
   }

   public static void init() {
      LOGGER.info(
         "{} v{} initializing! Commit hash: {} on Create version: {} on platform: {}",
         new Object[]{"Steam 'n' Rails", "1.6.13-alpha", "dev", CreateBuildInfo.VERSION, Loader.getFormatted()}
      );
      Path configDir = Utils.configDir();
      Path clientConfigDir = configDir.resolve("railways-client.toml");
      migrateConfig(clientConfigDir, CRConfigs::migrateClient);
      Path commonConfigDir = configDir.resolve("railways-common.toml");
      migrateConfig(commonConfigDir, CRConfigs::migrateCommon);
      ModSetup.register();
      RailwaysImpl.finalizeRegistrate();
      if (Utils.isDevEnv()) {
         try {
            int itemCount = registrate().getAll(Registries.ITEM).size();
            int blockCount = registrate().getAll(Registries.BLOCK).size();
            LOGGER.info("[Dev] Registrate entries -> items: {}, blocks: {}", itemCount, blockCount);
            CRCreativeModeTabs.devLogTabCounts();
         } catch (Throwable t) {
            LOGGER.debug("[Dev] Failed to count Registrate entries", t);
         }
      }

      RailwaysImpl.registerCommands(CRCommands::register);
      CRPackets.PACKETS.registerC2SListener();
      if (Utils.isDevEnv()
         && !Loader.FORGE.isCurrent()
         && !Loader.NEOFORGE.isCurrent()
         && !Mods.BYG.isLoaded
         && !Mods.SODIUM.isLoaded
         && !Utils.isEnvVarTrue("DATAGEN")) {
         MixinEnvironment.getCurrentEnvironment().audit();
      }
   }

   public static ResourceLocation asResource(String name) {
      return ResourceLocation.fromNamespaceAndPath("railways", name);
   }

   public static void gatherData(PackGenerator gen) {
      gen.addProvider(EmiExcludedTagGen::new);
      gen.addProvider(EmiRecipeDefaultsGen::new);
   }

   public static CreateRegistrate registrate() {
      return REGISTRATE;
   }

   static {
      REGISTRATE.setTooltipModifierFactory(item -> new Modifier(item, Palette.STANDARD_CREATE).andThen(TooltipModifier.mapNull(KineticStats.create(item))));
   }
}
