package com.railwayteam.railways.base.data.compat.emi;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;

public class EmiRecipeDefaultsGen implements DataProvider {
   public static final List<ResourceLocation> DEFAULT_RECIPES = new ArrayList<>();
   public static final Map<TagKey<Item>, ResourceLocation> TAG_DEFAULTS = new LinkedHashMap<>();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final PackOutput packOutput;

   public EmiRecipeDefaultsGen(PackOutput packOutput) {
      this.packOutput = packOutput;
   }

   public CompletableFuture<?> run(@NotNull CachedOutput output) {
      Path path = this.packOutput.getOutputFolder().resolve("assets/emi/recipe/defaults/railways.json");
      return DataProvider.saveStable(output, this.run(), path);
   }

   private JsonElement run() {
      JsonObject object = new JsonObject();
      JsonArray added = new JsonArray();
      JsonObject tags = new JsonObject();
      DEFAULT_RECIPES.forEach(loc -> added.add(loc.toString()));
      TAG_DEFAULTS.forEach((tag, itemLoc) -> {
         String tagString = "#item:" + tag.location();
         String itemString = "item:" + itemLoc;
         tags.addProperty(tagString, itemString);
      });
      object.add("added", added);
      object.add("tags", tags);
      object.add("resolutions", new JsonObject());
      object.add("disabled", new JsonArray());
      return object;
   }

   @NotNull
   public String getName() {
      return "Steam 'n' Rails EMI recipe tree defaults";
   }
}
