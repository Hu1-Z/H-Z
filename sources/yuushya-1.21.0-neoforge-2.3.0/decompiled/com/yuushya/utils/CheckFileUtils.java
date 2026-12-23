package com.yuushya.utils;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import dev.architectury.platform.Platform;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;

public class CheckFileUtils {
   public static final Gson NormalGSON = new GsonBuilder()
      .disableHtmlEscaping()
      .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
      .setPrettyPrinting()
      .create();
   private static Map<String, CheckFileUtils.Info> information = new HashMap<>();
   public static final Map<String, CheckFileUtils.Info> ctm = new HashMap<>();
   public static final Map<String, CheckFileUtils.Info> resourcepacks = new HashMap<>();
   public static final Map<String, CheckFileUtils.Info> recommend = new HashMap<>();
   private static String version;
   private static String api;
   private static final InputStream INFORMATION_FILE = CheckFileUtils.class.getResourceAsStream("/assets/yuushya/information/information.json");
   private static final String MOD_ID_INDIUM = "indium";
   private static final String MOD_ID_SODIUM = "sodium";
   private static final String MOD_ID_YUUSHYA_MODELLING = "yuushya_modelling";
   private static final String MOD_ID_CONTINUITY = "continuity";

   public static CheckFileUtils.Info info(String id) {
      return information.get(id);
   }

   public static void loadInformation() {
      version = SharedConstants.getCurrentVersion().getName();
      api = Platform.isFabric() ? "fabric" : (Platform.isMinecraftForge() ? "forge" : (Platform.isNeoForge() ? "neoforge" : ""));
      if (INFORMATION_FILE != null) {
         try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(INFORMATION_FILE))) {
            JsonElement jsonElement = JsonParser.parseReader(bufferedReader);
            information = (Map<String, CheckFileUtils.Info>)NormalGSON.fromJson(jsonElement, (new TypeToken<Map<String, CheckFileUtils.Info>>() {}).getType());

            for (Entry<String, CheckFileUtils.Info> entry : information.entrySet()) {
               CheckFileUtils.Info info = entry.getValue();
               if (info.api.contains(api) && info.minecraft.contains(version)) {
                  switch (info.type) {
                     case "ctm":
                        ctm.put(entry.getKey(), info);
                        break;
                     case "resourcepack":
                        resourcepacks.put(entry.getKey(), info);
                        break;
                     case "recommend":
                        recommend.put(entry.getKey(), info);
                  }
               }
            }
         } catch (IOException var9) {
         }
      }
   }

   public static void printInformation() {
      for (CheckFileUtils.Info info : information.values()) {
         System.out.println(info);
      }
   }

   public static List<CheckFileUtils.Info> checkCTM() {
      for (CheckFileUtils.Info info : ctm.values()) {
         if (checkMod(info.id)) {
            return List.of();
         }
      }

      return ctm.values().stream().toList();
   }

   public static List<CheckFileUtils.Info> checkResourcePacks() {
      return resourcepacks.values().stream().filter(info -> !checkResourceFile(info.id)).toList();
   }

   public static List<CheckFileUtils.Info> checkRecommend() {
      List<CheckFileUtils.Info> list = new ArrayList<>(recommend.values().stream().filter(info -> !"indium".equals(info.id) && !checkMod(info.id)).toList());
      if (Platform.isFabric() && checkMod("sodium") && (checkMod("yuushya_modelling") || checkMod("continuity")) && !checkMod("indium")) {
         list.add(recommend.get("indium"));
      }

      return list;
   }

   public static boolean checkMod(String id) {
      return Platform.getModIds().contains(id);
   }

   public static boolean checkResourceFile(String id) {
      Minecraft minecraft = Minecraft.getInstance();
      String id1 = id.replace("_", "").toLowerCase();

      for (String selectedId : minecraft.getResourcePackRepository().getSelectedIds()) {
         if (selectedId.replaceAll("\\s", "").replaceAll("_", "").toLowerCase().contains(id1)) {
            return true;
         }
      }

      return false;
   }

   public static int compareVersion(String version1, String version2) {
      String ver1 = version1.substring(2);
      String ver2 = version2.substring(2);
      return Double.compare(Double.parseDouble(ver1), Double.parseDouble(ver2));
   }

   public static boolean between(String version, String begin, String end) {
      if (begin == null) {
         return end == null ? true : compareVersion(version, end) < 0;
      } else {
         return end == null ? compareVersion(version, begin) >= 0 : compareVersion(version, begin) >= 0 && compareVersion(version, end) < 0;
      }
   }

   public record Info(String id, String type, List<String> api, String version, List<String> minecraft, Map<String, String> link) {
   }
}
