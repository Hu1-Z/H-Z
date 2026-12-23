package net.lionarius.skinrestorer.util;

import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.UnaryOperator;
import net.lionarius.skinrestorer.SkinRestorer;

public final class JsonMigrator {
   public static final String VERSION_KEY = "version";
   private final String name;
   private final int currentVersion;
   private final NavigableMap<Integer, UnaryOperator<JsonObject>> migrations;

   private JsonMigrator(String name, int currentVersion, NavigableMap<Integer, UnaryOperator<JsonObject>> migrations) {
      this.name = name;
      this.currentVersion = currentVersion;
      this.migrations = Collections.unmodifiableNavigableMap(new TreeMap<>(migrations));
   }

   public int getCurrentVersion() {
      return this.currentVersion;
   }

   public int detectVersion(JsonObject json) {
      return json.has("version") ? json.get("version").getAsInt() : 1;
   }

   public JsonObject migrateToLatest(JsonObject json) {
      int version = this.detectVersion(json);
      if (version > this.currentVersion) {
         throw new IllegalStateException("%s version %d is newer than supported version %d".formatted(this.name, version, this.currentVersion));
      }

      if (version < this.currentVersion) {
         SkinRestorer.LOGGER.info("Migrating {} from version {} to {}", new Object[]{this.name, version, this.currentVersion});
      }

      for (int v = version; v < this.currentVersion; v++) {
         UnaryOperator<JsonObject> migration = this.migrations.get(v);
         if (migration == null) {
            throw new IllegalStateException("No migration defined for %s from version %d".formatted(this.name, v));
         }

         json = migration.apply(json);
      }

      return json;
   }

   public void stampVersion(JsonObject json) {
      json.addProperty("version", this.currentVersion);
   }

   public static JsonMigrator.Builder builder(String name) {
      return new JsonMigrator.Builder(name);
   }

   public static final class Builder {
      private final String name;
      private final TreeMap<Integer, UnaryOperator<JsonObject>> migrations = new TreeMap<>();

      private Builder(String name) {
         this.name = name;
      }

      public JsonMigrator.Builder migration(int fromVersion, UnaryOperator<JsonObject> migration) {
         if (this.migrations.containsKey(fromVersion)) {
            throw new IllegalArgumentException("Duplicate migration for version " + fromVersion);
         }

         this.migrations.put(fromVersion, migration);
         return this;
      }

      public JsonMigrator build() {
         int currentVersion = this.migrations.isEmpty() ? 1 : this.migrations.lastKey() + 1;
         if (!this.migrations.isEmpty()) {
            int first = this.migrations.firstKey();

            for (int v = first; v < currentVersion; v++) {
               if (!this.migrations.containsKey(v)) {
                  throw new IllegalStateException("Missing migration from version " + v);
               }
            }
         }

         return new JsonMigrator(this.name, currentVersion, this.migrations);
      }
   }
}
