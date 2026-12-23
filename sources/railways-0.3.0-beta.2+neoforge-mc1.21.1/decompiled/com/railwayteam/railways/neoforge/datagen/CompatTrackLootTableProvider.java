package com.railwayteam.railways.neoforge.datagen;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.railwayteam.railways.Railways;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.Target;

public class CompatTrackLootTableProvider implements DataProvider {
   private static final Map<String, String> MOD_ID_MAP = Map.ofEntries(
      Map.entry("biomesoplenty", "biomesoplenty"),
      Map.entry("blue_skies", "blue_skies"),
      Map.entry("byg", "byg"),
      Map.entry("create_dd", "create_dd"),
      Map.entry("hexcasting", "hexcasting"),
      Map.entry("natures_spirit", "natures_spirit"),
      Map.entry("quark", "quark"),
      Map.entry("tfc", "tfc"),
      Map.entry("twilightforest", "twilightforest")
   );
   private final PackOutput output;
   private final CompletableFuture<Provider> registries;

   public CompatTrackLootTableProvider(PackOutput output, CompletableFuture<Provider> registries) {
      this.output = output;
      this.registries = registries;
   }

   public CompletableFuture<?> run(CachedOutput cache) {
      return CompletableFuture.runAsync(() -> this.processLootTables());
   }

   private void processLootTables() {
      Path lootTablesPath = this.output.getOutputFolder(Target.DATA_PACK).resolve("railways").resolve("loot_table").resolve("blocks");

      try {
         if (Files.exists(lootTablesPath)) {
            Files.list(lootTablesPath)
               .filter(path -> path.getFileName().toString().startsWith("track_") && path.getFileName().toString().endsWith(".json"))
               .forEach(this::processLootTableFile);
         }
      } catch (Exception e) {
         Railways.LOGGER.warn("Failed to process compat track loot tables", e);
      }
   }

   private void processLootTableFile(Path filePath) {
      try {
         String fileName = filePath.getFileName().toString();
         String nameWithoutExt = fileName.substring(0, fileName.length() - 5);
         String[] parts = nameWithoutExt.substring("track_".length()).split("_");
         if (parts.length > 0) {
            String modPrefix = parts[0];
            String modId = MOD_ID_MAP.get(modPrefix);
            if (modId != null) {
               String content = new String(Files.readAllBytes(filePath));
               JsonObject json = JsonParser.parseString(content).getAsJsonObject();
               if (!json.has("conditions")) {
                  json.add("conditions", new JsonArray());
               }

               JsonArray conditions = json.getAsJsonArray("conditions");
               boolean hasModLoadedCondition = false;

               for (JsonElement elem : conditions) {
                  if (elem.isJsonObject()) {
                     JsonObject cond = elem.getAsJsonObject();
                     if ("neoforge:mod_loaded".equals(cond.get("condition").getAsString()) && modId.equals(cond.get("modid").getAsString())) {
                        hasModLoadedCondition = true;
                        break;
                     }
                  }
               }

               if (!hasModLoadedCondition) {
                  JsonObject modLoadedCondition = new JsonObject();
                  modLoadedCondition.addProperty("condition", "neoforge:mod_loaded");
                  modLoadedCondition.addProperty("modid", modId);
                  conditions.add(modLoadedCondition);
                  String modifiedContent = new GsonBuilder().setPrettyPrinting().create().toJson(json);
                  Files.write(filePath, modifiedContent.getBytes());
               }
            }
         }
      } catch (Exception e) {
         Railways.LOGGER.warn("Failed to process loot table file: {}", filePath, e);
      }
   }

   public String getName() {
      return "Compat Track Loot Table Post-Processor";
   }
}
