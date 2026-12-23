package team.cagayakegirls.mafglib.utils;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider.TagLookup;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class DataGenProvider {
   public abstract static class BlockTags extends BlockTagsProvider {
      public BlockTags(PackOutput output, CompletableFuture<Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
         super(output, lookupProvider, "mafglib", existingFileHelper);
      }
   }

   public abstract static class ItemTags extends ItemTagsProvider {
      public ItemTags(
         PackOutput output,
         CompletableFuture<Provider> lookupProvider,
         CompletableFuture<TagLookup<Block>> blockTagProvider,
         ExistingFileHelper existingFileHelper
      ) {
         super(output, lookupProvider, blockTagProvider, "mafglib", existingFileHelper);
      }
   }
}
