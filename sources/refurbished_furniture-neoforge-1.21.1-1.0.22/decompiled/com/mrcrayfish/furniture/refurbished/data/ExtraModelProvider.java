package com.mrcrayfish.furniture.refurbished.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ExtraModelProvider extends ModelProvider<BlockModelBuilder> {
   private static final String OUTPUT_FOLDER = "extra";

   public ExtraModelProvider(PackOutput output, String modId, ExistingFileHelper existingFileHelper) {
      super(output, modId, "extra", BlockModelBuilder::new, existingFileHelper);
   }

   public CompletableFuture<?> run(CachedOutput cache) {
      return CompletableFuture.allOf();
   }

   protected void registerModels() {
   }

   public CompletableFuture<?> generateAll(CachedOutput cache) {
      return super.generateAll(cache);
   }

   public void clear() {
      super.clear();
   }

   public String getName() {
      return "Extra Models: " + this.modid;
   }
}
