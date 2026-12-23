package ru.liko.warbornrenewed.packs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ru.liko.warbornrenewed.platform.Services;

public class WarbornPackManager {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Map<String, ArmorDef> ARMOR_DEFS = new HashMap<>();
   private static final Map<String, List<ArmorDef>> PACK_DEFS = new LinkedHashMap<>();
   private static final Map<String, PackDef> PACK_INFOS = new HashMap<>();
   private static final Map<String, Map<String, String>> PACK_TRANSLATIONS = new HashMap<>();

   public static synchronized void loadPacks() {
      ARMOR_DEFS.clear();
      PACK_TRANSLATIONS.clear();
      PACK_DEFS.clear();
      PACK_INFOS.clear();
      Path gameDir = Services.PLATFORM.getGameDir();
      File packsDir = new File(gameDir.toFile(), "warbornrenewed/packs");
      if (!packsDir.exists()) {
         if (packsDir.mkdirs()) {
            System.out.println("[WarbornPacks] Created packs directory: " + packsDir.getAbsolutePath());
         } else {
            System.err.println("[WarbornPacks] Failed to create packs directory: " + packsDir.getAbsolutePath());
         }
      } else if (packsDir.isDirectory()) {
         File[] packDirs = packsDir.listFiles(File::isDirectory);
         if (packDirs != null) {
            for (File packDir : packDirs) {
               loadPack(packDir);
            }
         }
      }
   }

   private static void loadPack(File packDir) {
      String packName = packDir.getName();
      List<ArmorDef> packArmorDefs = new ArrayList<>();
      File packJsonFile = new File(packDir, "pack.json");
      if (packJsonFile.exists() && packJsonFile.isFile()) {
         try (Reader reader = new FileReader(packJsonFile)) {
            PackDef packDef = (PackDef)GSON.fromJson(reader, PackDef.class);
            if (packDef != null) {
               PACK_INFOS.put(packName, packDef);
            }
         } catch (Exception e) {
            System.err.println("[WarbornPacks] Failed to load pack.json for: " + packName);
            e.printStackTrace();
         }
      }

      File armorDir = new File(packDir, "json/armor");
      if (armorDir.exists() && armorDir.isDirectory()) {
         File[] jsonFiles = armorDir.listFiles((dir, name) -> name.endsWith(".json"));
         if (jsonFiles != null) {
            for (File file : jsonFiles) {
               try (Reader reader = new FileReader(file)) {
                  ArmorDef def = (ArmorDef)GSON.fromJson(reader, ArmorDef.class);
                  if (def != null && def.getId() != null) {
                     ARMOR_DEFS.put(def.getId(), def);
                     packArmorDefs.add(def);
                  }
               } catch (Exception e) {
                  System.err.println("[WarbornPacks] Failed to load armor def: " + file.getAbsolutePath());
                  e.printStackTrace();
               }
            }
         }
      }

      if (!packArmorDefs.isEmpty()) {
         PACK_DEFS.put(packName, packArmorDefs);
         System.out.println("[WarbornPacks] Loaded pack '" + packName + "' with " + packArmorDefs.size() + " armor def(s)");
      }

      File langDir = new File(packDir, "lang");
      if (langDir.exists() && langDir.isDirectory()) {
         File[] langFiles = langDir.listFiles((dir, name) -> name.endsWith(".json"));
         if (langFiles != null) {
            Type mapType = (new TypeToken<Map<String, String>>() {}).getType();

            for (File langFile : langFiles) {
               String locale = langFile.getName().replace(".json", "").toLowerCase();

               try (Reader reader = new FileReader(langFile)) {
                  Map<String, String> translations = (Map<String, String>)GSON.fromJson(reader, mapType);
                  if (translations != null) {
                     PACK_TRANSLATIONS.computeIfAbsent(locale, k -> new HashMap<>()).putAll(translations);
                  }
               } catch (Exception e) {
                  System.err.println("[WarbornPacks] Failed to load lang file: " + langFile.getAbsolutePath());
                  e.printStackTrace();
               }
            }
         }
      }
   }

   public static ArmorDef getArmorDef(String id) {
      return ARMOR_DEFS.get(id);
   }

   public static Map<String, ArmorDef> getAllArmorDefs() {
      return ARMOR_DEFS;
   }

   public static Set<String> getPackNames() {
      return PACK_DEFS.keySet();
   }

   public static List<ArmorDef> getPackDefs(String packName) {
      return PACK_DEFS.getOrDefault(packName, List.of());
   }

   public static PackDef getPackInfo(String packName) {
      return PACK_INFOS.get(packName);
   }

   public static String getTranslation(String key, String locale) {
      Map<String, String> localeMap = PACK_TRANSLATIONS.get(locale != null ? locale.toLowerCase() : "en_us");
      if (localeMap != null) {
         String value = localeMap.get(key);
         if (value != null) {
            return value;
         }
      }

      if (locale != null && !locale.equalsIgnoreCase("en_us")) {
         Map<String, String> fallback = PACK_TRANSLATIONS.get("en_us");
         if (fallback != null) {
            return fallback.get(key);
         }
      }

      return null;
   }

   public static String getDisplayName(String armorId, String locale) {
      String translationKey = "item.warbornrenewed.pack." + armorId.replace(":", ".");
      String fromLang = getTranslation(translationKey, locale);
      if (fromLang != null && !fromLang.isEmpty()) {
         return fromLang;
      }

      ArmorDef def = getArmorDef(armorId);
      return def != null ? def.getDisplayName(locale) : armorId;
   }
}
