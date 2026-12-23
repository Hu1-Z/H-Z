package com.railwayteam.railways.base.data.compat.emi;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.railwayteam.railways.multiloader.CommonTag;
import com.railwayteam.railways.multiloader.CommonTags;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class EmiExcludedTagGen implements DataProvider {
   private static final String INDENT = "  ";
   private final PackOutput packOutput;

   public EmiExcludedTagGen(PackOutput packOutput) {
      this.packOutput = packOutput;
   }

   @NotNull
   public CompletableFuture<?> run(@NotNull CachedOutput output) {
      Path path = this.packOutput.getOutputFolder().resolve("assets/emi/tag/exclusions/railways.json");
      return DataProvider.saveStable(output, this.run(), path);
   }

   private JsonElement run() {
      JsonObject object = new JsonObject();
      JsonArray item = new JsonArray();

      for (CommonTag<Item> itemTag : CommonTags.ALL_ITEMS) {
         item.add(itemTag.tag.location().toString());
      }

      object.add("item", item);
      item = new JsonArray();

      for (CommonTag<Block> blockTag : CommonTags.ALL_BLOCKS) {
         item.add(blockTag.tag.location().toString());
      }

      object.add("block", item);
      return object;
   }

   public String getName() {
      return "Steam 'n' Rails EMI excluded tags";
   }
}
