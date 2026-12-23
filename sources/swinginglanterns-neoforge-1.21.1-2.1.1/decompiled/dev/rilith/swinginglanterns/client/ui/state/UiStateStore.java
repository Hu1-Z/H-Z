package dev.rilith.swinginglanterns.client.ui.state;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.rilith.swinginglanterns.SwingingLanterns;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

public final class UiStateStore {
   private static final int SCHEMA_VERSION = 1;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static volatile boolean warned;
   private final Path path;
   private UiStateStore.Sky sky;
   private boolean night;
   private boolean roof;
   private final Set<String> openFolds = new TreeSet<>();
   private int promoDismissedCatalogVersion;
   private int addonsSeenCatalogVersion;
   private boolean previewHintDismissed;
   private String persisted;

   public UiStateStore(Path path) {
      this.path = path;
      this.reset();
   }

   public static UiStateStore atDefaultPath() {
      return new UiStateStore(defaultPath());
   }

   public static Path defaultPath() {
      return Path.of("config", "swinginglanterns", "ui.json");
   }

   public Path path() {
      return this.path;
   }

   public void load() {
      this.reset();

      try {
         String text = Files.readString(this.path);
         if (!text.isBlank()) {
            JsonElement parsed = JsonParser.parseString(text);
            if (parsed.isJsonObject()) {
               this.read(parsed.getAsJsonObject());
            } else {
               warnOnce("Settings screen state in " + this.path + " is not a JSON object, using defaults", null);
            }
         }
      } catch (NoSuchFileException var3) {
      } catch (IOException | RuntimeException failure) {
         this.reset();
         warnOnce("Unable to read the settings screen state in " + this.path + ", using defaults", failure);
      }

      this.persisted = this.serialise();
   }

   public boolean save() {
      String content = this.serialise();
      if (content.equals(this.persisted)) {
         return true;
      }

      try {
         Path parent = this.path.getParent();
         if (parent != null) {
            Files.createDirectories(parent);
         }

         Files.writeString(this.path, content);
      } catch (IOException failure) {
         SwingingLanterns.LOGGER.warn("Unable to save the settings screen state to {}", this.path, failure);
         return false;
      }

      this.persisted = content;
      return true;
   }

   public UiStateStore.Sky sky() {
      return this.sky;
   }

   public void setSky(UiStateStore.Sky value) {
      this.sky = value != null ? value : UiStateStore.Sky.CLEAR;
   }

   public boolean night() {
      return this.night;
   }

   public void setNight(boolean value) {
      this.night = value;
   }

   public boolean roof() {
      return this.roof;
   }

   public void setRoof(boolean value) {
      this.roof = value;
   }

   public boolean isFoldOpen(String foldId) {
      return foldId != null && this.openFolds.contains(foldId);
   }

   public void setFoldOpen(String foldId, boolean open) {
      if (foldId != null && !foldId.isBlank()) {
         if (open) {
            this.openFolds.add(foldId);
         } else {
            this.openFolds.remove(foldId);
         }
      }
   }

   public Set<String> openFolds() {
      return Set.copyOf(this.openFolds);
   }

   public int promoDismissedCatalogVersion() {
      return this.promoDismissedCatalogVersion;
   }

   public void setPromoDismissedCatalogVersion(int version) {
      this.promoDismissedCatalogVersion = Math.max(0, version);
   }

   public boolean promoDismissed() {
      return this.promoDismissedCatalogVersion >= 1;
   }

   public void dismissPromo() {
      this.setPromoDismissedCatalogVersion(Math.max(this.promoDismissedCatalogVersion, 1));
   }

   public int addonsSeenCatalogVersion() {
      return this.addonsSeenCatalogVersion;
   }

   public void setAddonsSeenCatalogVersion(int version) {
      this.addonsSeenCatalogVersion = Math.max(0, version);
   }

   public boolean addonsSeen() {
      return this.addonsSeenCatalogVersion >= 1;
   }

   public void markAddonsSeen() {
      this.setAddonsSeenCatalogVersion(Math.max(this.addonsSeenCatalogVersion, 1));
   }

   public boolean previewHintDismissed() {
      return this.previewHintDismissed;
   }

   public void setPreviewHintDismissed(boolean value) {
      this.previewHintDismissed = value;
   }

   private void reset() {
      this.sky = UiStateStore.Sky.CLEAR;
      this.night = false;
      this.roof = false;
      this.openFolds.clear();
      this.promoDismissedCatalogVersion = 0;
      this.addonsSeenCatalogVersion = 0;
      this.previewHintDismissed = false;
   }

   private void read(JsonObject root) {
      this.sky = readSky(root.get("previewSky"));
      this.night = readBoolean(root.get("previewNight"));
      this.roof = readBoolean(root.get("previewRoof"));
      JsonElement folds = root.get("openFolds");
      if (folds != null && folds.isJsonArray()) {
         for (JsonElement fold : folds.getAsJsonArray()) {
            if (isString(fold)) {
               this.setFoldOpen(fold.getAsString(), true);
            }
         }
      }

      this.setPromoDismissedCatalogVersion(readVersion(root.get("promoDismissedCatalogVersion")));
      this.setAddonsSeenCatalogVersion(readVersion(root.get("addonsSeenCatalogVersion")));
      this.previewHintDismissed = readBoolean(root.get("previewHintDismissed"));
   }

   private String serialise() {
      JsonObject root = new JsonObject();
      root.addProperty("schemaVersion", 1);
      root.addProperty("previewSky", this.sky.name());
      root.addProperty("previewNight", this.night);
      root.addProperty("previewRoof", this.roof);
      JsonArray folds = new JsonArray();

      for (String fold : this.openFolds) {
         folds.add(fold);
      }

      root.add("openFolds", folds);
      root.addProperty("promoDismissedCatalogVersion", this.promoDismissedCatalogVersion);
      root.addProperty("addonsSeenCatalogVersion", this.addonsSeenCatalogVersion);
      root.addProperty("previewHintDismissed", this.previewHintDismissed);
      return GSON.toJson(root);
   }

   private static UiStateStore.Sky readSky(JsonElement value) {
      if (isString(value)) {
         String name = value.getAsString().trim().toUpperCase(Locale.ROOT);

         for (UiStateStore.Sky candidate : UiStateStore.Sky.values()) {
            if (candidate.name().equals(name)) {
               return candidate;
            }
         }
      }

      return UiStateStore.Sky.CLEAR;
   }

   private static boolean readBoolean(JsonElement value) {
      return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean() && value.getAsBoolean();
   }

   private static int readVersion(JsonElement value) {
      if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
         try {
            return value.getAsInt();
         } catch (NumberFormatException failure) {
            return 0;
         }
      } else {
         return 0;
      }
   }

   private static boolean isString(JsonElement value) {
      return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
   }

   private static void warnOnce(String message, Throwable failure) {
      if (!warned) {
         warned = true;
         if (failure != null) {
            SwingingLanterns.LOGGER.warn(message, failure);
         } else {
            SwingingLanterns.LOGGER.warn(message);
         }
      }
   }

   public enum Sky {
      CLEAR,
      RAIN,
      STORM,
      SNOW;
   }
}
