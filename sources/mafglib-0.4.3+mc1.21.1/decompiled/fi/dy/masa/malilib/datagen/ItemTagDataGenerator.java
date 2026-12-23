package fi.dy.masa.malilib.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider.TagLookup;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import team.cagayakegirls.mafglib.utils.DataGenProvider;

public class ItemTagDataGenerator extends DataGenProvider.ItemTags {
   public ItemTagDataGenerator(
      PackOutput output,
      CompletableFuture<Provider> completableFuture,
      CompletableFuture<TagLookup<Block>> blockTagProvider,
      ExistingFileHelper existingFileHelper
   ) {
      super(output, completableFuture, blockTagProvider, existingFileHelper);
   }

   protected void addTags(Provider wrapperLookup) {
   }
}
