package pigcart.particlerain.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import pigcart.particlerain.ParticleRain;
import pigcart.particlerain.config.gui.MainConfigScreen;

public class ConfigManager {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final String CONFIG_PATH = "config/particlerain/config.json";
   private static ConfigData config;

   public static Screen screenPlease(Screen lastScreen) {
      return new MainConfigScreen(lastScreen, getConfig(), getDefaultConfig(), Component.translatable("particlerain.title"));
   }

   public static ConfigData getConfig() {
      if (config == null) {
         load();
      }

      return config;
   }

   public static ConfigData getDefaultConfig() {
      return new ConfigData();
   }

   public static void load() {
      ParticleRain.LOGGER.info("Loading config");
      File file = new File("config/particlerain/config.json");
      if (file.exists()) {
         try (FileReader reader = new FileReader(file)) {
            config = (ConfigData)GSON.fromJson(reader, ConfigData.class);
         } catch (Exception e) {
            ParticleRain.LOGGER.error("Error loading config: {}", e.getMessage());
            config = getDefaultConfig();
            save();
         }
      } else {
         ParticleRain.LOGGER.info("Creating config file at config/particlerain/config.json");
         config = getDefaultConfig();
         save();
      }

      if (getConfig().configVersion < getDefaultConfig().configVersion) {
         ParticleRain.LOGGER.info("Overwriting old config file");
         config = getDefaultConfig();
         save();
      }

      getConfig().updateTransientVariables();
   }

   public static void save() {
      try {
         Files.createDirectories(Path.of("config", "particlerain"));
      } catch (IOException e) {
         ParticleRain.LOGGER.error("Couldn't create directory 'config/particlerain/'", e);
      }

      try (FileWriter writer = new FileWriter("config/particlerain/config.json")) {
         getConfig().updateTransientVariables();
         GSON.toJson(getConfig(), writer);
      } catch (IOException e) {
         ParticleRain.LOGGER.error("Couldn't save config", e);
      }
   }
}
