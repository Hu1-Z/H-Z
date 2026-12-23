package dev.rilith.swinginglanterns.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dev.rilith.swinginglanterns.SwingingLanterns;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AddonSettings {
   public static final int MIN_PERCENT = 0;
   public static final int MAX_PERCENT = 200;
   public static final int DEFAULT_PERCENT = 100;
   private static final int SCHEMA_VERSION = 1;
   private static final Path PATH = LanternConfig.CONFIG_DIR.resolve("addons.json");
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static volatile Map<String, AddonSettings.Entry> entries;
   private static volatile int version;

   private AddonSettings() {
   }

   public static AddonSettings.Entry get(String typeId) {
      AddonSettings.Entry entry = loaded().get(typeId);
      return entry != null ? entry : AddonSettings.Entry.DEFAULT;
   }

   public static boolean enabled(String typeId) {
      return get(typeId).enabled();
   }

   public static int version() {
      return version;
   }

   public static synchronized void set(String typeId, AddonSettings.Entry entry) {
      if (typeId != null && entry != null && !entry.equals(loaded().get(typeId))) {
         Map<String, AddonSettings.Entry> changed = new LinkedHashMap<>(loaded());
         changed.put(typeId, entry);
         publish(changed);
      }
   }

   public static Map<String, AddonSettings.Entry> snapshot() {
      return loaded();
   }

   public static synchronized void restore(Map<String, AddonSettings.Entry> snapshot) {
      if (snapshot != null && !snapshot.equals(loaded())) {
         publish(new LinkedHashMap<>(snapshot));
      }
   }

   public static synchronized void resetToDefaults(Collection<String> typeIds) {
      Map<String, AddonSettings.Entry> changed = new LinkedHashMap<>(loaded());
      boolean any = false;

      for (String typeId : typeIds) {
         AddonSettings.Entry previous = changed.put(typeId, AddonSettings.Entry.DEFAULT);
         any |= !AddonSettings.Entry.DEFAULT.equals(previous == null ? AddonSettings.Entry.DEFAULT : previous);
      }

      if (any) {
         publish(changed);
      }
   }

   public static synchronized boolean save() {
      JsonObject root = new JsonObject();
      root.addProperty("schemaVersion", 1);
      JsonObject types = new JsonObject();

      for (Map.Entry<String, AddonSettings.Entry> type : loaded().entrySet()) {
         JsonObject value = new JsonObject();
         value.addProperty("enabled", type.getValue().enabled());
         value.addProperty("windPercent", type.getValue().windPercent());
         value.addProperty("pushPercent", type.getValue().pushPercent());
         value.addProperty("playerPassThrough", type.getValue().playerPassThrough());
         types.add(type.getKey(), value);
      }

      root.add("types", types);

      try {
         Files.createDirectories(PATH.getParent());

         try (Writer writer = Files.newBufferedWriter(PATH)) {
            GSON.toJson(root, writer);
         }

         return true;
      } catch (IOException | JsonIOException failure) {
         SwingingLanterns.LOGGER.warn("Unable to save the add-on settings", failure);
         return false;
      }
   }

   private static void publish(Map<String, AddonSettings.Entry> changed) {
      entries = Collections.unmodifiableMap(new LinkedHashMap<>(changed));
      version++;
   }

   private static Map<String, AddonSettings.Entry> loaded() {
      Map<String, AddonSettings.Entry> current = entries;
      if (current == null) {
         synchronized (AddonSettings.class) {
            current = entries;
            if (current == null) {
               current = read();
               entries = current;
            }
         }
      }

      return current;
   }

   private static Map<String, AddonSettings.Entry> read() {
      if (!Files.exists(PATH)) {
         return Map.of();
      }

      Map<String, AddonSettings.Entry> result = new LinkedHashMap<>();

      try (Reader reader = Files.newBufferedReader(PATH)) {
         JsonElement parsed = JsonParser.parseReader(reader);
         JsonObject types = parsed.isJsonObject() && parsed.getAsJsonObject().has("types") && parsed.getAsJsonObject().get("types").isJsonObject()
            ? parsed.getAsJsonObject().getAsJsonObject("types")
            : new JsonObject();

         for (Map.Entry<String, JsonElement> type : types.entrySet()) {
            if (type.getValue().isJsonObject()) {
               JsonObject value = type.getValue().getAsJsonObject();
               result.put(
                  type.getKey(),
                  new AddonSettings.Entry(
                     readBoolean(value, "enabled", AddonSettings.Entry.DEFAULT.enabled()),
                     readInt(value, "windPercent", 100),
                     readInt(value, "pushPercent", 100),
                     readBoolean(value, "playerPassThrough", AddonSettings.Entry.DEFAULT.playerPassThrough())
                  )
               );
            }
         }
      } catch (IOException | JsonParseException | IllegalStateException | UnsupportedOperationException failure) {
         SwingingLanterns.LOGGER.warn("Unable to read the add-on settings, using defaults", failure);
         return Map.of();
      }

      return Collections.unmodifiableMap(result);
   }

   private static boolean readBoolean(JsonObject value, String key, boolean fallback) {
      try {
         return value.has(key) ? value.get(key).getAsBoolean() : fallback;
      } catch (RuntimeException failure) {
         return fallback;
      }
   }

   private static int readInt(JsonObject value, String key, int fallback) {
      try {
         return value.has(key) ? value.get(key).getAsInt() : fallback;
      } catch (RuntimeException failure) {
         return fallback;
      }
   }

   private static int clampPercent(int percent) {
      return Math.max(0, Math.min(200, percent));
   }

   public record Entry(boolean enabled, int windPercent, int pushPercent, boolean playerPassThrough) {
      public static final AddonSettings.Entry DEFAULT = new AddonSettings.Entry(true, 100, 100, true);

      public Entry {
         windPercent = AddonSettings.clampPercent(windPercent);
         pushPercent = AddonSettings.clampPercent(pushPercent);
      }

      public Entry(boolean enabled, int windPercent, int pushPercent) {
         this(enabled, windPercent, pushPercent, true);
      }

      public double windScale() {
         return this.windPercent / 100.0;
      }

      public double pushScale() {
         return this.pushPercent / 100.0;
      }

      public AddonSettings.Entry withEnabled(boolean value) {
         return new AddonSettings.Entry(value, this.windPercent, this.pushPercent, this.playerPassThrough);
      }

      public AddonSettings.Entry withWindPercent(int value) {
         return new AddonSettings.Entry(this.enabled, value, this.pushPercent, this.playerPassThrough);
      }

      public AddonSettings.Entry withPushPercent(int value) {
         return new AddonSettings.Entry(this.enabled, this.windPercent, value, this.playerPassThrough);
      }

      public AddonSettings.Entry withPlayerPassThrough(boolean value) {
         return new AddonSettings.Entry(this.enabled, this.windPercent, this.pushPercent, value);
      }
   }
}
