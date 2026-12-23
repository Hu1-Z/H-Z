package com.euphoriapatches.euphoria_patcher.util;

import com.euphoriapatches.euphoria_patcher.config.Config;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import com.euphoriapatches.shadow.com.google.gson.Gson;
import com.euphoriapatches.shadow.com.google.gson.GsonBuilder;
import com.euphoriapatches.shadow.com.google.gson.JsonElement;
import com.euphoriapatches.shadow.com.google.gson.JsonObject;
import com.euphoriapatches.shadow.com.google.gson.JsonSyntaxException;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

public class UserPersistentData {
   private static final Path DATA_FILE = Config.CONFIG_DIR.resolve(".data.json");
   private static final Path LEGACY_DATA_FILE = Config.CONFIG_DIR.resolve("data.json");
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static UserPersistentData.PersistentShaderData cachedData = null;

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[UserPersistentData] " + message);
   }

   public static void save(UserPersistentData.SaveData... updates) {
      if (updates != null && updates.length != 0) {
         debugLog("Saving " + updates.length + " field(s) to data file");

         try {
            removeLegacyDataFileIfPresent();
            if (!Files.exists(Config.CONFIG_DIR)) {
               Files.createDirectories(Config.CONFIG_DIR);
               debugLog("Created config directory: " + Config.CONFIG_DIR);
            }

            JsonObject jsonObject;
            if (dataFileExists()) {
               Reader reader = new InputStreamReader(Files.newInputStream(DATA_FILE), StandardCharsets.UTF_8);

               try {
                  JsonElement element = GSON.fromJson(reader, JsonElement.class);
                  jsonObject = element != null && element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
               } catch (Throwable var26) {
                  try {
                     reader.close();
                  } catch (Throwable var22) {
                     var26.addSuppressed(var22);
                  }

                  throw var26;
               }

               reader.close();
            } else {
               jsonObject = new JsonObject();
            }

            Set<String> allowedKeys = UserPersistentData.DataField.getAllowedKeys();
            Set<String> keysToRemove = new HashSet<>();

            for (String key : jsonObject.keySet()) {
               if (!allowedKeys.contains(key)) {
                  keysToRemove.add(key);
               }
            }

            if (!keysToRemove.isEmpty()) {
               debugLog("Removing " + keysToRemove.size() + " old/unknown field(s): " + keysToRemove);

               for (String key : keysToRemove) {
                  jsonObject.remove(key);
               }
            }

            for (UserPersistentData.SaveData update : updates) {
               String jsonKey = update.field.getJsonKey();

               try {
                  Field dataField = UserPersistentData.PersistentShaderData.class.getField(jsonKey);
                  Class<?> fieldType = dataField.getType();
                  if (fieldType == Boolean.class) {
                     jsonObject.addProperty(jsonKey, (Boolean)update.value);
                  } else if (fieldType == String.class) {
                     jsonObject.addProperty(jsonKey, (String)update.value);
                  } else {
                     if (fieldType != Integer.class) {
                        debugLog("Unsupported field type for " + update.field + ": " + fieldType);
                        continue;
                     }

                     jsonObject.addProperty(jsonKey, (Number)update.value);
                  }

                  debugLog("Updating " + update.field + " to " + update.value);
               } catch (NoSuchFieldException e) {
                  debugLog("Field not found in PersistentShaderData: " + jsonKey);
               } catch (ClassCastException e) {
                  debugLog("Invalid type for field " + update.field + ": " + e.getMessage());
               }
            }

            setDataFileWritable();
            Writer writer = new OutputStreamWriter(Files.newOutputStream(DATA_FILE), StandardCharsets.UTF_8);

            try {
               GSON.toJson(jsonObject, writer);
               ensureDataFileHidden();
               debugLog("Successfully saved data to " + DATA_FILE);
               cachedData = null;
            } catch (Throwable var23) {
               try {
                  writer.close();
               } catch (Throwable var21) {
                  var23.addSuppressed(var21);
               }

               throw var23;
            }

            writer.close();
         } catch (IOException e) {
            debugLog("Error saving data: " + e.getMessage());
         } catch (ClassCastException e) {
            debugLog("Invalid type for field update: " + e.getMessage());
         } finally {
            setDataFileWritable();
         }
      } else {
         debugLog("No updates provided to save");
      }
   }

   public static UserPersistentData.PersistentShaderData load() {
      if (cachedData != null) {
         debugLog("Returning cached shader data");
         return cachedData;
      }

      removeLegacyDataFileIfPresent();
      debugLog("Loading shader data from " + DATA_FILE);
      if (!Files.exists(DATA_FILE)) {
         debugLog("Data file does not exist, returning default values");
         cachedData = new UserPersistentData.PersistentShaderData();
         return cachedData;
      }

      try {
         Reader reader = new InputStreamReader(Files.newInputStream(DATA_FILE), StandardCharsets.UTF_8);

         UserPersistentData.PersistentShaderData var2;
         try {
            UserPersistentData.PersistentShaderData data = GSON.fromJson(reader, UserPersistentData.PersistentShaderData.class);
            cachedData = data;
            var2 = cachedData;
         } catch (Throwable var4) {
            try {
               reader.close();
            } catch (Throwable var3) {
               var4.addSuppressed(var3);
            }

            throw var4;
         }

         reader.close();
         return var2;
      } catch (IOException e) {
         debugLog("Error loading shader data: " + e.getMessage());
         cachedData = new UserPersistentData.PersistentShaderData();
         return cachedData;
      } catch (JsonSyntaxException e) {
         debugLog("Invalid JSON format in data file: " + e.getMessage());
         cachedData = new UserPersistentData.PersistentShaderData();
         return cachedData;
      }
   }

   public static boolean dataFileExists() {
      removeLegacyDataFileIfPresent();
      return Files.exists(DATA_FILE);
   }

   public static void deleteDataFile() {
      removeLegacyDataFileIfPresent();
      debugLog("Deleting data file: " + DATA_FILE);

      try {
         if (Files.exists(DATA_FILE)) {
            setDataFileWritable();
            Files.delete(DATA_FILE);
            debugLog("Successfully deleted data file");
            cachedData = null;
            return;
         }

         debugLog("Data file does not exist, nothing to delete");
      } catch (IOException e) {
         debugLog("Error deleting data file: " + e.getMessage());
      }
   }

   private static void setDataFileWritable() {
      File file = DATA_FILE.toFile();
      if (file.exists()) {
         boolean isSetWriteable = file.setWritable(true, false);
         if (isSetWriteable) {
            debugLog("Set writable state to true for " + DATA_FILE);
         } else {
            debugLog("Could not set data file writable=true: " + DATA_FILE);
         }
      }
   }

   private static void removeLegacyDataFileIfPresent() {
      try {
         if (!Files.exists(LEGACY_DATA_FILE)) {
            return;
         }

         File legacyFile = LEGACY_DATA_FILE.toFile();
         legacyFile.setWritable(true, false);
         Files.delete(LEGACY_DATA_FILE);
         debugLog("Removed legacy data file: " + LEGACY_DATA_FILE);
      } catch (IOException e) {
         debugLog("Could not remove legacy data file " + LEGACY_DATA_FILE + ": " + e.getMessage());
      }
   }

   private static void ensureDataFileHidden() {
      if (Files.exists(DATA_FILE)) {
         if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
            try {
               Files.setAttribute(DATA_FILE, "dos:hidden", true, LinkOption.NOFOLLOW_LINKS);
            } catch (UnsupportedOperationException e) {
               debugLog("Hidden attribute unsupported for " + DATA_FILE);
            } catch (IOException e) {
               debugLog("Could not set hidden attribute for " + DATA_FILE + ": " + e.getMessage());
            }
         }
      }
   }

   public static void saveShaderStyles(boolean styleReimagined, boolean styleUnbound) {
      save(
         UserPersistentData.SaveData.of(UserPersistentData.DataField.STYLE_REIMAGINED, styleReimagined),
         UserPersistentData.SaveData.of(UserPersistentData.DataField.STYLE_UNBOUND, styleUnbound)
      );
   }

   public static void recordFirstEPOptionsTimestampIfAbsent() {
      UserPersistentData.PersistentShaderData data = load();
      if (data.firstEPOptionsTimestamp != null && !data.firstEPOptionsTimestamp.trim().isEmpty()) {
         debugLog("First EP options timestamp already recorded: " + data.firstEPOptionsTimestamp);
      } else {
         String timestamp = Instant.now().toString();
         debugLog("Recording first EP options timestamp: " + timestamp);
         save(UserPersistentData.SaveData.of(UserPersistentData.DataField.FIRST_EP_OPTIONS_TIMESTAMP, timestamp));
      }
   }

   public static int getTimesSettingsChanged() {
      Integer value = load().timesSettingsChanged;
      return value == null ? 0 : value;
   }

   public static void incrementTimesSettingsChanged() {
      int updated = getTimesSettingsChanged() + 1;
      debugLog("Incrementing timesSettingsChanged to " + updated);
      save(UserPersistentData.SaveData.of(UserPersistentData.DataField.TIMES_SETTINGS_CHANGED, updated));
   }

   public static Set<String> getKnownAlternativeShaderNames() {
      return parseAlternativeShaderNames(load().alternativeShaderNames);
   }

   public static boolean hasKnownAlternativeShaderName(String name) {
      String normalizedName = normalizeAlternativeShaderName(name);
      return normalizedName != null && getKnownAlternativeShaderNames().contains(normalizedName);
   }

   public static void rememberAlternativeShaderNames(String... names) {
      if (names != null && names.length != 0) {
         Set<String> knownNames = new TreeSet<>(getKnownAlternativeShaderNames());
         boolean changed = false;

         for (String name : names) {
            String normalizedName = normalizeAlternativeShaderName(name);
            if (normalizedName != null && knownNames.add(normalizedName)) {
               changed = true;
            }
         }

         if (changed) {
            save(UserPersistentData.SaveData.of(UserPersistentData.DataField.ALTERNATIVE_SHADER_NAMES, String.join(",", knownNames)));
         }
      }
   }

   public static void pruneAlternativeShaderNames(Set<String> allowedNames) {
      Set<String> normalizedAllowedNames = new TreeSet<>();
      if (allowedNames != null) {
         for (String name : allowedNames) {
            String normalizedName = normalizeAlternativeShaderName(name);
            if (normalizedName != null) {
               normalizedAllowedNames.add(normalizedName);
            }
         }
      }

      Set<String> knownNames = new TreeSet<>(getKnownAlternativeShaderNames());
      if (!knownNames.equals(normalizedAllowedNames)) {
         knownNames.retainAll(normalizedAllowedNames);
         save(UserPersistentData.SaveData.of(UserPersistentData.DataField.ALTERNATIVE_SHADER_NAMES, String.join(",", knownNames)));
      }
   }

   private static Set<String> parseAlternativeShaderNames(String rawNames) {
      Set<String> names = new HashSet<>();
      if (rawNames != null && !rawNames.trim().isEmpty()) {
         for (String name : rawNames.split(",")) {
            String normalizedName = normalizeAlternativeShaderName(name);
            if (normalizedName != null) {
               names.add(normalizedName);
            }
         }

         return names;
      } else {
         return names;
      }
   }

   private static String normalizeAlternativeShaderName(String name) {
      if (name == null) {
         return null;
      }

      String trimmedName = name.trim();
      return trimmedName.isEmpty() ? null : trimmedName;
   }

   public static void resetShaderStyles() {
      save(
         UserPersistentData.SaveData.of(UserPersistentData.DataField.STYLE_REIMAGINED, false),
         UserPersistentData.SaveData.of(UserPersistentData.DataField.STYLE_UNBOUND, false)
      );
   }

   public static boolean isIncorrectVersion() {
      debugLog("Checking patch version");
      String currentVersion = "_1.11.2".replace("_", "");
      debugLog("Current patch version: " + currentVersion);
      if (!dataFileExists()) {
         debugLog("Data file does not exist, will create with current patch version");
         save(UserPersistentData.SaveData.of(UserPersistentData.DataField.EP_VERSION, currentVersion));
         return false;
      } else {
         UserPersistentData.PersistentShaderData data = load();
         if (data.EPVersion == null) {
            debugLog("No patch version stored in data file, will save current one");
            save(UserPersistentData.SaveData.of(UserPersistentData.DataField.EP_VERSION, currentVersion));
            return true;
         } else if (!data.EPVersion.equals(currentVersion)) {
            debugLog("Patch version mismatch! Stored: " + data.EPVersion + ", Current: " + currentVersion);
            save(UserPersistentData.SaveData.of(UserPersistentData.DataField.EP_VERSION, currentVersion));
            return true;
         } else {
            debugLog("Patch version matches: " + currentVersion);
            return false;
         }
      }
   }

   public static void validateShaderDataHash() {
      debugLog("Validating shaderpacks directory hash");
      setDataFileWritable();
      String currentShadersDir = ModLoaderSpecifics.defaultShaderpacks().toString();
      debugLog("Current shaderpacks directory: " + currentShadersDir);
      String currentShaderHash = HashUtils.calculateSHA256(currentShadersDir);
      if (currentShaderHash == null) {
         debugLog("Failed to calculate hash for current shaderpacks directory");
      } else {
         debugLog("Current shaderpacks directory hash: " + currentShaderHash);
         if (!dataFileExists()) {
            debugLog("Data file does not exist, will create with current shaderpacks hash");
            save(UserPersistentData.SaveData.of(UserPersistentData.DataField.SHADER_HASH, currentShaderHash));
         } else {
            UserPersistentData.PersistentShaderData data = load();
            if (data.shaderHash == null) {
               debugLog("No shaderpacks hash stored in data file, will save current one");
               save(UserPersistentData.SaveData.of(UserPersistentData.DataField.SHADER_HASH, currentShaderHash));
            } else {
               if (!data.shaderHash.equals(currentShaderHash)) {
                  debugLog("Shaderpacks hash mismatch! Stored: " + data.shaderHash + ", Current: " + currentShaderHash);
                  debugLog("Deleting data file to ensure user-specific data");
                  deleteDataFile();
                  save(UserPersistentData.SaveData.of(UserPersistentData.DataField.SHADER_HASH, currentShaderHash));
               } else {
                  debugLog("Current shader data directory hash: " + data.shaderHash);
                  debugLog("Shaderpacks hash matches, data file is valid for this user");
               }
            }
         }
      }
   }

   public enum DataField {
      STYLE_REIMAGINED("styleReimagined"),
      STYLE_UNBOUND("styleUnbound"),
      SHADER_HASH("shaderHash"),
      SUPPORT_EP_BUTTON("supportEPButtonVisible"),
      EP_VERSION("EPVersion"),
      ALTERNATIVE_SHADER_NAMES("alternativeShaderNames"),
      FIRST_EP_OPTIONS_TIMESTAMP("firstEPOptionsTimestamp"),
      TIMES_SETTINGS_CHANGED("timesSettingsChanged"),
      CLICKED_SUPPORT_POPUP("clickedSupportPopup");

      private final String jsonKey;

      DataField(String jsonKey) {
         this.jsonKey = jsonKey;
      }

      public String getJsonKey() {
         return this.jsonKey;
      }

      public static Set<String> getAllowedKeys() {
         Set<String> keys = new HashSet<>();

         for (UserPersistentData.DataField field : values()) {
            keys.add(field.getJsonKey());
         }

         return keys;
      }
   }

   public static class PersistentShaderData {
      public Boolean styleReimagined = null;
      public Boolean styleUnbound = null;
      public String shaderHash = null;
      public Boolean supportEPButtonVisible = null;
      public String EPVersion = null;
      public String alternativeShaderNames = null;
      public String firstEPOptionsTimestamp = null;
      public Integer timesSettingsChanged = null;
      public Boolean clickedSupportPopup = null;
   }

   public static class SaveData {
      public final UserPersistentData.DataField field;
      public final Object value;

      private SaveData(UserPersistentData.DataField field, Object value) {
         this.field = field;
         this.value = value;
      }

      public static UserPersistentData.SaveData of(UserPersistentData.DataField field, Object value) {
         return new UserPersistentData.SaveData(field, value);
      }
   }
}
