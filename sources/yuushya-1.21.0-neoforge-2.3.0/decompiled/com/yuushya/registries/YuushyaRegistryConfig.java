package com.yuushya.registries;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.yuushya.utils.GsonTools;
import dev.architectury.platform.Platform;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class YuushyaRegistryConfig {
   public static final Map<String, YuushyaRegistryData.Block> YuushyaRawBlockMap = new LinkedHashMap<>();
   public static final Map<String, YuushyaRegistryData.Item> YuushyaRawItemMap = new LinkedHashMap<>();
   public static final Map<String, YuushyaRegistryData.Particle> YuushyaRawParticleMap = new LinkedHashMap<>();
   public static final Map<String, YuushyaRegistryData.ItemGroup> YuushyaRawItemGroupMap = new LinkedHashMap<>();
   public static final File CONFIG_FILE = Platform.getConfigFolder().resolve("com.yuushya/register.json").toFile();
   public static final String VERSION = Platform.getMod("yuushya").getVersion();
   public static final InputStream InnerFileInputStream = YuushyaRegistryConfig.class.getResourceAsStream("/data/yuushya/register/inner.json");
   private static final Map<String, JsonObject> BlockClass = new HashMap<>();

   public static void addResultToRawMap(YuushyaRegistryData from) {
      if (from.block != null) {
         from.block.forEach(e -> YuushyaRawBlockMap.put(e.name, e));
      }

      if (from.item != null) {
         from.item.forEach(e -> YuushyaRawItemMap.put(e.name, e));
      }

      if (from.particle != null) {
         from.particle.forEach(e -> YuushyaRawParticleMap.put(e.name, e));
      }

      if (from.itemGroup != null) {
         from.itemGroup.forEach(e -> YuushyaRawItemGroupMap.put(e.name, e));
      }
   }

   @Deprecated
   public static void readRegistrySelf() {
      YuushyaRegistryData yuushyaData = readRegistryInner(InnerFileInputStream);
      addResultToRawMap(yuushyaData);
   }

   @Deprecated
   public static void readRegistryConfig() {
      if (!CONFIG_FILE.exists()) {
         YuushyaRegistryData yuushyaData = readRegistryInner(InnerFileInputStream);
         addResultToRawMap(yuushyaData);
      } else {
         try (BufferedReader reader = new BufferedReader(new FileReader(CONFIG_FILE))) {
            JsonElement configJson = JsonParser.parseReader(reader);
            mergeYuushyaRegistryBlockClass(configJson);
            YuushyaRegistryData yuushyaRegistryData = (YuushyaRegistryData)GsonTools.NormalGSON.fromJson(configJson, YuushyaRegistryData.class);
            if (yuushyaRegistryData.version.equals(VERSION)) {
               addResultToRawMap(yuushyaRegistryData);
            } else {
               YuushyaRegistryData yuushyaData = readRegistryInner(InnerFileInputStream);
               addResultToRawMap(yuushyaRegistryData);
               addResultToRawMap(yuushyaData);
            }
         } catch (IOException e) {
            e.printStackTrace();
         }
      }
   }

   @Deprecated
   public static YuushyaRegistryData readRegistryInner(InputStream innerFileInputStream) {
      if (innerFileInputStream != null) {
         try (BufferedReader reader = new BufferedReader(new InputStreamReader(innerFileInputStream))) {
            JsonElement innerJson = JsonParser.parseReader(reader);
            mergeYuushyaRegistryBlockClass(innerJson);
            return (YuushyaRegistryData)GsonTools.NormalGSON.fromJson(innerJson, YuushyaRegistryData.class);
         } catch (IOException e) {
            e.printStackTrace();
         }
      }

      return new YuushyaRegistryData();
   }

   public static void mergeYuushyaRegistryBlockClass(JsonElement innerJson) {
      if (innerJson instanceof JsonObject jsonObject && jsonObject.has("block") && jsonObject.get("block") instanceof JsonArray blockArray) {
         mergeYuushyaRegistryBlockJson(blockArray);
      }
   }

   public static void mergeYuushyaRegistryBlockJson(JsonArray blockList) {
      blockList.forEach(block -> {
         JsonObject blockObject = block.getAsJsonObject();
         String classType = blockObject.get("class_type").getAsString();
         if ("class".equals(classType)) {
            BlockClass.put(blockObject.get("name").getAsString(), blockObject);
         } else if (BlockClass.containsKey(classType)) {
            try {
               GsonTools.extendJsonObject(blockObject, GsonTools.ConflictStrategy.PREFER_FIRST_OBJ, BlockClass.get(classType));
            } catch (GsonTools.JsonObjectExtensionConflictException e) {
               e.printStackTrace();
            }
         }
      });
   }
}
