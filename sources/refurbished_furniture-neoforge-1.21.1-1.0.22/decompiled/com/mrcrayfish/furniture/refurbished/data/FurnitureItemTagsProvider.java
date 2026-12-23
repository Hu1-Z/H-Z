package com.mrcrayfish.furniture.refurbished.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider.TagLookup;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class FurnitureItemTagsProvider extends ItemTagsProvider {
   public FurnitureItemTagsProvider(
      PackOutput output, CompletableFuture<Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockLookup, @Nullable ExistingFileHelper helper
   ) {
      super(output, lookupProvider, blockLookup, "refurbished_furniture", helper);
   }

   protected void addTags(Provider provider) {
      CommonItemTagsProvider.accept(key -> new PlatformTagBuilder<>(this.tag(key)));
   }
}
