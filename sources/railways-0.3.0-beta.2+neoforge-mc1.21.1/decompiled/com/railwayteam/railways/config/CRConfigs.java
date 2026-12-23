package com.railwayteam.railways.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import com.railwayteam.railways.util.Utils;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.createmod.catnip.config.ConfigBase;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.ApiStatus.Internal;

public class CRConfigs {
   @Internal
   public static final Map<Type, ConfigBase> CONFIGS = new EnumMap<>(Type.class);
   private static CClient client;
   private static CCommon common;
   private static CServer server;
   private static Boolean cachedDisableDatafixer;
   private static Boolean cachedRegisterMissingTracks;

   public static CClient client() {
      return client;
   }

   public static CCommon common() {
      return common;
   }

   public static CServer server() {
      return server;
   }

   public static ConfigBase byType(Type type) {
      return CONFIGS.get(type);
   }

   private static <T extends ConfigBase> T register(Supplier<T> factory, Type side) {
      Pair<T, ModConfigSpec> specPair = new Builder().configure(builder -> {
         T configx = factory.get();
         configx.registerAll(builder);
         return configx;
      });
      T config = (T)specPair.getLeft();
      config.specification = (ModConfigSpec)specPair.getRight();
      CONFIGS.put(side, config);
      return config;
   }

   @Internal
   public static void registerCommon() {
      client = register(CClient::new, Type.CLIENT);
      common = register(CCommon::new, Type.COMMON);
      server = register(CServer::new, Type.SERVER);
   }

   public static void onLoad(ModConfig modConfig) {
      for (ConfigBase config : CONFIGS.values()) {
         if (config.specification == modConfig.getSpec()) {
            config.onLoad();
         }
      }
   }

   public static void onReload(ModConfig modConfig) {
      for (ConfigBase config : CONFIGS.values()) {
         if (config.specification == modConfig.getSpec()) {
            config.onReload();
         }
      }
   }

   public static String migrateClient(String contents) {
      Map<String, String> m = new HashMap<>();
      m.put("conductorSpyShader", "useConductorSpyShader");
      m.put("extendedCouplerDebug", "showExtendedCouplerDebug");
      m.put("trackOverlayOffset", "trackOverlayOffset");
      m.put("skipClientsideDerailing", "skipClientDerailing");
      m.put("trainSmokePercentage", "smoke.smokePercentage");
      m.put("trainSmokeLifetime", "smoke.smokeLifetime");
      m.put("smokeTextureQuality", "smoke.smokeQuality");
      Map<String, String> trueMap = new HashMap<>();

      for (Entry<String, String> entry : m.entrySet()) {
         trueMap.put("general." + entry.getKey(), "client." + entry.getValue());
      }

      return migrate(contents, trueMap);
   }

   public static String migrateCommon(String contents) {
      Map<String, String> m = new HashMap<>();
      m.put("registerMissingTracks", "registerMissingTracks");
      m.put("disableDatafixer", "disableDatafixer");
      Map<String, String> trueMap = new HashMap<>();

      for (Entry<String, String> entry : m.entrySet()) {
         trueMap.put("general." + entry.getKey(), entry.getValue());
      }

      return migrate(contents, trueMap);
   }

   @Internal
   public static String migrate(String contents, Map<String, String> pathMap) {
      CRConfigs.TomlGroup root = CRConfigs.TomlGroup.root();
      String keyPrefix = "";

      for (String line : contents.lines().toList()) {
         if (!line.isEmpty()) {
            int commentIdx = line.indexOf(35);
            if (commentIdx != -1) {
               line = line.substring(0, commentIdx);
            }

            line = line.trim().replaceAll(" ", "");
            if (!line.isEmpty()) {
               if (line.startsWith("[") && line.endsWith("]")) {
                  keyPrefix = line.substring(1, line.length() - 1) + ".";
               } else if (line.contains("=")) {
                  String[] pieces = line.split("=", 2);
                  String key = keyPrefix + pieces[0].trim();
                  if (pathMap.containsKey(key)) {
                     root.add(pathMap.get(key), pieces[1].trim());
                  }
               }
            }
         }
      }

      return root.write();
   }

   private static void preloadValues() {
      Path configDir = Utils.configDir();
      Path commonConfig = configDir.resolve("railways-common.toml");

      try (Reader reader = new FileReader(commonConfig.toFile())) {
         CommentedConfig config = new TomlParser().parse(reader);
         cachedDisableDatafixer = (Boolean)config.getRaw("disableDatafixer");
         cachedRegisterMissingTracks = (Boolean)config.getRaw("registerMissingTracks");
      } catch (IOException e) {
         cachedDisableDatafixer = null;
         cachedRegisterMissingTracks = null;
      }

      if (cachedDisableDatafixer == null) {
         cachedDisableDatafixer = false;
      }

      if (cachedRegisterMissingTracks == null) {
         cachedRegisterMissingTracks = false;
      }
   }

   public static boolean getDisableDatafixer() {
      if (common != null) {
         return (Boolean)common.disableDatafixer.get();
      }

      if (cachedDisableDatafixer == null) {
         preloadValues();
      }

      return cachedDisableDatafixer;
   }

   public static boolean getRegisterMissingTracks() {
      if (common != null) {
         return (Boolean)common.registerMissingTracks.get();
      }

      if (cachedRegisterMissingTracks == null) {
         preloadValues();
      }

      return cachedRegisterMissingTracks;
   }

   private static class TomlGroup {
      private final Map<String, CRConfigs.TomlGroup> subgroups = new HashMap<>();
      private final Map<String, String> entries = new HashMap<>();
      private final String path;

      private static CRConfigs.TomlGroup root() {
         return new CRConfigs.TomlGroup("");
      }

      private TomlGroup(String path) {
         this.path = path;
      }

      public boolean isRoot() {
         return this.path.isEmpty();
      }

      public void add(String key, String value) {
         if (!this.isRoot()) {
            throw new NotImplementedException();
         }

         String[] pieces = key.split("\\.");
         String subKey = pieces[pieces.length - 1];
         CRConfigs.TomlGroup targetedGroup = this;

         for (int i = 0; i < pieces.length - 1; i++) {
            targetedGroup = targetedGroup.getOrCreateSubGroup(pieces[i]);
         }

         targetedGroup.entries.put(subKey, value);
      }

      private CRConfigs.TomlGroup getOrCreateSubGroup(String subKey) {
         return this.subgroups.computeIfAbsent(subKey, sk -> new CRConfigs.TomlGroup(this.path.isEmpty() ? sk : this.path + "." + sk));
      }

      private void write(StringBuilder b) {
         if (!this.isRoot()) {
            b.append("\n[").append(this.path).append("]");
         }

         for (Entry<String, String> entry : this.entries.entrySet()) {
            b.append("\n").append(entry.getKey()).append(" = ").append(entry.getValue());
         }

         for (CRConfigs.TomlGroup subGroup : this.subgroups.values()) {
            subGroup.write(b);
         }
      }

      private String write() {
         StringBuilder b = new StringBuilder();
         b.append("# Automatically written by a converter");
         this.write(b);
         b.append("\n");
         return b.toString();
      }
   }
}
