package com.mrcrayfish.furniture.refurbished.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class FurnitureBlockTagsProvider extends BlockTagsProvider {
   public FurnitureBlockTagsProvider(PackOutput output, CompletableFuture<Provider> lookupProvider, @Nullable ExistingFileHelper helper) {
      super(output, lookupProvider, "refurbished_furniture", helper);
   }

   protected void addTags(Provider provider) {
      CommonBlockTagsProvider.accept(key -> new PlatformTagBuilder<>(this.tag(key)));
   }
}
