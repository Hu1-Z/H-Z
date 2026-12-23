package com.yuushya.registries;

import com.yuushya.utils.GsonTools;
import dev.architectury.platform.Platform;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class YuushyaConfig {
   public static YuushyaConfig.Config CONFIG = new YuushyaConfig.Config();
   public static YuushyaConfig.ClientConfig CLIENT_CONFIG = new YuushyaConfig.ClientConfig();

   public static class ClientConfig implements YuushyaConfig.CommonConfig<YuushyaConfig.ClientConfig> {
      public boolean check = true;
      public static final Path CLIENT_CONFIG_FILE = Platform.getConfigFolder().resolve("com.yuushya/client_config.json");

      @Override
      public Path configPath() {
         return CLIENT_CONFIG_FILE;
      }

      @Override
      public Class<YuushyaConfig.ClientConfig> getSerializedClass() {
         return YuushyaConfig.ClientConfig.class;
      }

      public void setConfig(YuushyaConfig.ClientConfig instance) {
         YuushyaConfig.CLIENT_CONFIG = instance;
      }

      public YuushyaConfig.ClientConfig getConfig() {
         return this;
      }
   }

   interface CommonConfig<T extends YuushyaConfig.CommonConfig<T>> {
      Path configPath();

      Class<T> getSerializedClass();

      void setConfig(T var1);

      T getConfig();

      default void read() {
         if (Files.exists(this.configPath())) {
            try (BufferedReader reader = Files.newBufferedReader(this.configPath())) {
               this.setConfig((T)GsonTools.NormalGSON.fromJson(reader, this.getSerializedClass()));
            } catch (IOException e) {
               e.printStackTrace();
            }
         }
      }

      default void update() {
         if (!Files.exists(this.configPath())) {
            try {
               Files.createDirectories(this.configPath().getParent());
               Files.createFile(this.configPath());
            } catch (IOException e) {
               e.printStackTrace();
            }
         }

         if (Files.exists(this.configPath())) {
            try (BufferedWriter writer = Files.newBufferedWriter(this.configPath())) {
               String json = GsonTools.NormalGSON.toJson(this.getConfig(), this.getSerializedClass());
               writer.write(json);
            } catch (IOException e) {
               e.printStackTrace();
            }
         }
      }
   }

   public static class Config implements YuushyaConfig.CommonConfig<YuushyaConfig.Config> {
      public boolean self = true;
      public static final Path CONFIG_FILE = Platform.getConfigFolder().resolve("com.yuushya/config.json");

      @Override
      public Path configPath() {
         return CONFIG_FILE;
      }

      @Override
      public Class<YuushyaConfig.Config> getSerializedClass() {
         return YuushyaConfig.Config.class;
      }

      public void setConfig(YuushyaConfig.Config instance) {
         YuushyaConfig.CONFIG = instance;
      }

      public YuushyaConfig.Config getConfig() {
         return this;
      }
   }
}
