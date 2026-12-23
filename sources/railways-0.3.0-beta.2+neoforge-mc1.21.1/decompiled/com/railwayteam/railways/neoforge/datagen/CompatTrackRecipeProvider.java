package com.railwayteam.railways.neoforge.datagen;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.compat.tracks.TrackCompatUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.ResourceLocation;

public class CompatTrackRecipeProvider implements DataProvider {
   private static final String SLEEPERS_TAG = "create:sleepers";
   private static final List<String> MOD_IDS_BY_LENGTH = TrackCompatUtils.TRACK_COMPAT_MODS
      .stream()
      .sorted(Comparator.comparingInt(String::length).reversed())
      .toList();
   private final PackOutput output;

   public CompatTrackRecipeProvider(PackOutput output, CompletableFuture<Provider> registries) {
      this.output = output;
   }

   public CompletableFuture<?> run(CachedOutput cache) {
      return CompletableFuture.runAsync(() -> this.processRecipes(cache));
   }

   private void processRecipes(CachedOutput cache) {
      Path recipesPath = this.output.getOutputFolder(Target.DATA_PACK).resolve("railways").resolve("recipe").resolve("sequenced_assembly");

      try {
         if (!Files.exists(recipesPath)) {
            return;
         }

         Files.list(recipesPath)
            .filter(path -> path.getFileName().toString().startsWith("track_") && path.getFileName().toString().endsWith(".json"))
            .forEach(path -> this.processRecipeFile(path, cache));
      } catch (Exception e) {
         Railways.LOGGER.warn("Failed to process compat track recipe files", e);
      }
   }

   private void processRecipeFile(Path filePath, CachedOutput cache) {
      try {
         String fileName = filePath.getFileName().toString();
         String nameWithoutExt = fileName.substring(0, fileName.length() - 5);
         if (!nameWithoutExt.startsWith("track_")) {
            return;
         }

         String materialName = nameWithoutExt.substring("track_".length());
         if (materialName.endsWith("_wide")) {
            materialName = materialName.substring(0, materialName.length() - "_wide".length());
         } else if (materialName.endsWith("_narrow")) {
            materialName = materialName.substring(0, materialName.length() - "_narrow".length());
         }

         String compatModId = null;
         String woodName = null;

         for (String modId : MOD_IDS_BY_LENGTH) {
            String prefix = modId + "_";
            if (materialName.startsWith(prefix)) {
               compatModId = modId;
               woodName = materialName.substring(prefix.length());
               break;
            }
         }

         if (compatModId == null || woodName == null || woodName.isBlank()) {
            return;
         }

         JsonObject json = JsonParser.parseString(Files.readString(filePath)).getAsJsonObject();
         ResourceLocation trueSlabId = resolveCompatSlabId(compatModId, woodName);
         ResourceLocation generatedTagId = ResourceLocation.fromNamespaceAndPath("railways", "compat_slabs/" + compatModId + "/" + woodName);
         boolean changed = false;
         if (!json.has("neoforge:conditions")) {
            JsonArray conditions = new JsonArray();
            JsonObject modLoadedObj = new JsonObject();
            modLoadedObj.addProperty("type", "neoforge:mod_loaded");
            modLoadedObj.addProperty("modid", compatModId);
            conditions.add(modLoadedObj);
            json.add("neoforge:conditions", conditions);
            changed = true;
         }

         changed |= replaceTagsWithItem(json, trueSlabId);
         changed |= replaceItemsWithItem(json, trueSlabId);
         if (changed) {
            String modifiedContent = new GsonBuilder().setPrettyPrinting().create().toJson(json);
            Files.writeString(filePath, modifiedContent);
         }
      } catch (Exception e) {
         Railways.LOGGER.warn("Failed to process compat track recipe file: {}", filePath, e);
      }
   }

   private static boolean replaceTagsWithItem(JsonElement element, ResourceLocation slabId) {
      boolean changed = false;
      if (element.isJsonObject()) {
         JsonObject obj = element.getAsJsonObject();
         if (obj.has("tag") && ("create:sleepers".equals(obj.get("tag").getAsString()) || obj.get("tag").getAsString().startsWith("railways:compat_slabs/"))) {
            obj.remove("tag");
            obj.addProperty("item", slabId.toString());
            changed = true;
         }

         for (String key : new ArrayList(obj.keySet())) {
            changed |= replaceTagsWithItem(obj.get(key), slabId);
         }
      } else if (element.isJsonArray()) {
         for (JsonElement child : element.getAsJsonArray()) {
            changed |= replaceTagsWithItem(child, slabId);
         }
      }

      return changed;
   }

   private static boolean replaceItemsWithItem(JsonElement element, ResourceLocation slabId) {
      boolean changed = false;
      if (element.isJsonObject()) {
         JsonObject obj = element.getAsJsonObject();
         if (obj.has("item") && obj.get("item").isJsonPrimitive()) {
            ResourceLocation itemId = ResourceLocation.tryParse(obj.get("item").getAsString());
            if (itemId != null
               && (itemId.equals(slabId) || TrackCompatUtils.TRACK_COMPAT_MODS.contains(itemId.getNamespace()) && !BuiltInRegistries.ITEM.containsKey(itemId))) {
               obj.addProperty("item", slabId.toString());
               changed = true;
            }
         }

         for (String key : new ArrayList(obj.keySet())) {
            changed |= replaceItemsWithItem(obj.get(key), slabId);
         }
      } else if (element.isJsonArray()) {
         for (JsonElement child : element.getAsJsonArray()) {
            changed |= replaceItemsWithItem(child, slabId);
         }
      }

      return changed;
   }

   private static ResourceLocation resolveCompatSlabId(String modId, String woodName) {
      return switch (modId) {
         case "twilightforest" -> {
            yield ResourceLocation.fromNamespaceAndPath(modId, switch (woodName) {
               case "minewood" -> "mining_slab";
               case "transwood" -> "transformation_slab";
               default -> woodName.replace("wood", "") + "_slab";
            });
         }
         case "quark" -> {
            yield ResourceLocation.fromNamespaceAndPath(modId, switch (woodName) {
               case "blossom", "ancient", "azalea" -> woodName + "_planks_slab";
               default -> woodName + "_slab";
            });
         }
         case "tfc" -> ResourceLocation.fromNamespaceAndPath(modId, "wood/planks/" + woodName + "_slab");
         case "hexcasting" -> ResourceLocation.fromNamespaceAndPath(modId, "edified_slab");
         default -> ResourceLocation.fromNamespaceAndPath(modId, woodName + "_slab");
      };
   }

   public String getName() {
      return "Compat Track Recipe Post-Processor";
   }
}
