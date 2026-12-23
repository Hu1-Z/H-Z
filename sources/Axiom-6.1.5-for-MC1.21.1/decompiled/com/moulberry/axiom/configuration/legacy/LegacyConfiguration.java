package com.moulberry.axiom.configuration.legacy;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.configuration.AxiomConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.hocon.HoconConfigurationLoader;

public class LegacyConfiguration {
   public static void tryLoadAndApplyLegacy(Path mainPath, Path internalPath, AxiomConfig newConfiguration) {
      boolean appliedMainConfig = false;

      try {
         if (Files.exists(mainPath) && Files.size(mainPath) > 1L) {
            HoconConfigurationLoader mainLoader = HoconConfigurationLoader.builder().path(mainPath).build();
            CommentedConfigurationNode mainRoot = mainLoader.load();
            CapabilitiesConfigurationLegacy capabilities = new CapabilitiesConfigurationLegacy(mainRoot.node("capabilities"));
            BlockAttributesConfigurationLegacy blockAttributes = new BlockAttributesConfigurationLegacy(mainRoot.node("blockAttributes"));
            RenderingConfigurationLegacy rendering = new RenderingConfigurationLegacy(mainRoot.node("rendering"));
            KeybindConfigurationLegacy keybind = new KeybindConfigurationLegacy(mainRoot.node("keybinds"));
            BlueprintConfigurationLegacy blueprint = new BlueprintConfigurationLegacy(mainRoot.node("blueprint"));
            capabilities.applyToNewConfiguration(newConfiguration);
            blockAttributes.applyToNewConfiguration(newConfiguration);
            rendering.applyToNewConfiguration(newConfiguration);
            keybind.applyToNewConfiguration(newConfiguration);
            blueprint.applyToNewConfiguration(newConfiguration);
            appliedMainConfig = true;
         }
      } catch (Exception e) {
         Axiom.LOGGER.error("Failed to load and apply legacy main config", e);
      }

      boolean appliedInternalConfig = false;

      try {
         if (Files.exists(internalPath) && Files.size(internalPath) > 1L) {
            HoconConfigurationLoader internalLoader = HoconConfigurationLoader.builder().path(internalPath).build();
            CommentedConfigurationNode internalRoot = internalLoader.load();
            InternalConfigurationLegacy internal = new InternalConfigurationLegacy(internalRoot);
            internal.applyToNewConfiguration(newConfiguration);
            appliedInternalConfig = true;
         }
      } catch (Exception e) {
         Axiom.LOGGER.error("Failed to load and apply legacy internal config", e);
      }

      if (appliedMainConfig || appliedInternalConfig) {
         newConfiguration.saveToDefaultFolder();
      }

      if (appliedMainConfig) {
         try {
            Files.deleteIfExists(mainPath);
         } catch (IOException e) {
            Axiom.LOGGER.error("Failed to delete legacy main config", e);
         }
      }

      if (appliedInternalConfig) {
         try {
            Files.deleteIfExists(internalPath);
         } catch (IOException e) {
            Axiom.LOGGER.error("Failed to delete legacy internal config", e);
         }
      }
   }

   private static void init() {
   }
}
