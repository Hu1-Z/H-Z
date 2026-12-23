package com.copycatsplus.copycats.datagen.recipes;

import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.CCItems;
import com.copycatsplus.copycats.CCTags;
import com.copycatsplus.copycats.datagen.recipes.gen.CopycatsRecipeProvider;
import com.copycatsplus.copycats.datagen.recipes.gen.GeneratedRecipeBuilder;
import com.copycatsplus.copycats.datagen.recipes.neoforge.CCStandardRecipesImpl;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.utility.Platform;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class CCStandardRecipes extends CopycatsRecipeProvider {
   private final Set<Block> copycatsWithRecipes = new HashSet<>();
   private final CCStandardRecipes.Marker PALETTES = this.enterFolder("palettes");
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLAB = this.copycat(CCBlocks.COPYCAT_SLAB, 2);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLAB_FROM_PANELS = create(CCBlocks.COPYCAT_SLAB)
      .withSuffix("_from_panels")
      .unlockedBy(AllBlocks.COPYCAT_PANEL::get)
      .requiresResultFeature()
      .viaShaped(b -> b.define('p', AllBlocks.COPYCAT_PANEL).pattern("p").pattern("p"));
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLAB_FROM_STEPS = create(CCBlocks.COPYCAT_SLAB)
      .withSuffix("_from_steps")
      .unlockedBy(AllBlocks.COPYCAT_STEP::get)
      .requiresResultFeature()
      .viaShaped(b -> b.define('s', AllBlocks.COPYCAT_STEP).pattern("ss"));
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLAB_FROM_BEAMS = create(CCBlocks.COPYCAT_SLAB)
      .withSuffix("_from_beams")
      .unlockedByTag(() -> CCTags.Items.COPYCAT_BEAM.tag)
      .requiresResultFeature()
      .requiresFeature(CCBlocks.COPYCAT_BEAM)
      .viaShaped(b -> b.define('s', CCTags.Items.COPYCAT_BEAM.tag).pattern("ss"));
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_BLOCK = this.copycat(CCBlocks.COPYCAT_BLOCK, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_BLOCK_FROM_SLABS = create(CCBlocks.COPYCAT_BLOCK)
      .withSuffix("_from_slabs")
      .unlockedByTag(() -> CCTags.Items.COPYCAT_SLAB.tag)
      .requiresResultFeature()
      .requiresFeature(CCBlocks.COPYCAT_SLAB)
      .viaShaped(b -> b.define('s', CCTags.Items.COPYCAT_SLAB.tag).pattern("s").pattern("s"));
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_BEAM = this.copycat(CCBlocks.COPYCAT_BEAM, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_VERTICAL_STEP = this.copycat(CCBlocks.COPYCAT_VERTICAL_STEP, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_STEP_CYCLE_1 = create(AllBlocks.COPYCAT_STEP)
      .withSuffix("_from_conversion")
      .unlockedByTag(() -> CCTags.Items.COPYCAT_VERTICAL_STEP.tag)
      .requiresFeature(CCBlocks.COPYCAT_VERTICAL_STEP)
      .viaShapeless(b -> b.requires(CCTags.Items.COPYCAT_VERTICAL_STEP.tag));
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_STEP_CYCLE_2 = create(CCBlocks.COPYCAT_VERTICAL_STEP)
      .withSuffix("_from_conversion")
      .unlockedBy(AllBlocks.COPYCAT_STEP::get)
      .requiresResultFeature()
      .viaShapeless(b -> b.requires(AllBlocks.COPYCAT_STEP));
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_HALF_PANEL = this.copycat(CCBlocks.COPYCAT_HALF_PANEL, 8);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_PANEL_FROM_HALF_PANELS = create(AllBlocks.COPYCAT_PANEL)
      .withSuffix("_from_half_panels")
      .unlockedBy(CCBlocks.COPYCAT_HALF_PANEL::get)
      .requiresFeature(CCBlocks.COPYCAT_HALF_PANEL)
      .viaShaped(b -> b.define('s', CCBlocks.COPYCAT_HALF_PANEL).pattern("ss"));
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_STAIRS = this.copycat(CCBlocks.COPYCAT_STAIRS, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_FENCE = this.copycat(CCBlocks.COPYCAT_FENCE, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_FENCE_GATE = this.copycat(CCBlocks.COPYCAT_FENCE_GATE, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_TRAPDOOR = this.copycat(CCBlocks.COPYCAT_TRAPDOOR, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_IRON_TRAPDOOR = this.copycat(CCBlocks.COPYCAT_IRON_TRAPDOOR, 2);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_TRAPDOOR_CYCLE = this.conversionCycle(AllBlocks.COPYCAT_PANEL, CCBlocks.COPYCAT_TRAPDOOR);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_WALL = this.copycat(CCBlocks.COPYCAT_WALL, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_BOARD = this.copycat(CCBlocks.COPYCAT_BOARD, 8);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_BOX = create(CCItems.COPYCAT_BOX)
      .unlockedByTag(() -> CCTags.Items.COPYCAT_BOARD.tag)
      .requiresResultFeature()
      .viaShaped(b -> b.define('s', CCTags.Items.COPYCAT_BOARD.tag).pattern("ss ").pattern("s s").pattern(" ss"));
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_CATWALK = create(CCItems.COPYCAT_CATWALK)
      .unlockedByTag(() -> CCTags.Items.COPYCAT_BOARD.tag)
      .requiresResultFeature()
      .viaShaped(b -> b.define('s', CCTags.Items.COPYCAT_BOARD.tag).pattern("s s").pattern(" s "));
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_BYTE = this.copycat(CCBlocks.COPYCAT_BYTE, 8);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_BYTE_PANEL = this.copycat(CCBlocks.COPYCAT_BYTE_PANEL, 16);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_LAYER = this.copycat(CCBlocks.COPYCAT_LAYER, 8);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLICE = this.copycat(CCBlocks.COPYCAT_SLICE, 16);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_VERTICAL_SLICE = this.copycat(CCBlocks.COPYCAT_VERTICAL_SLICE, 16);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_CORNER_SLICE = this.copycat(CCBlocks.COPYCAT_CORNER_SLICE, 16);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLICE_CYCLE = this.conversionCycle(CCBlocks.COPYCAT_SLICE, CCBlocks.COPYCAT_VERTICAL_SLICE);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_HALF_LAYER = this.copycat(CCBlocks.COPYCAT_HALF_LAYER, 16);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_VERTICAL_HALF_LAYER = this.copycat(CCBlocks.COPYCAT_VERTICAL_HALF_LAYER, 16);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_STACKED_HALF_LAYER = this.copycat(CCBlocks.COPYCAT_STACKED_HALF_LAYER, 16);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_HALF_LAYER_CYCLE = this.conversionCycle(
      CCBlocks.COPYCAT_HALF_LAYER, CCBlocks.COPYCAT_VERTICAL_HALF_LAYER, CCBlocks.COPYCAT_STACKED_HALF_LAYER
   );
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_LAYER_FROM_HALF_LAYERS = create(CCBlocks.COPYCAT_LAYER)
      .withSuffix("_from_half_layers")
      .unlockedBy(CCBlocks.COPYCAT_HALF_LAYER::get)
      .requiresFeature(CCBlocks.COPYCAT_HALF_LAYER)
      .viaShaped(b -> b.define('s', CCBlocks.COPYCAT_HALF_LAYER).pattern("ss"));
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_WOODEN_BUTTON = this.copycat(CCBlocks.COPYCAT_WOODEN_BUTTON, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_STONE_BUTTON = this.copycat(CCBlocks.COPYCAT_STONE_BUTTON, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_WOOD_PRESSURE_PLATE = this.copycat(CCBlocks.COPYCAT_WOODEN_PRESSURE_PLATE, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_STONE_PRESSURE_PLATE = this.copycat(CCBlocks.COPYCAT_STONE_PRESSURE_PLATE, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_LIGHT_WEIGHTED_PRESSURE_PLATE = this.copycat(CCBlocks.COPYCAT_LIGHT_WEIGHTED_PRESSURE_PLATE, 2);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_HEAVY_WEIGHTED_PRESSURE_PLATE = this.copycat(CCBlocks.COPYCAT_HEAVY_WEIGHTED_PRESSURE_PLATE, 2);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_VERTICAL_STAIRS = this.copycat(CCBlocks.COPYCAT_VERTICAL_STAIRS, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_STAIRS_CYCLE = this.conversionCycle(CCBlocks.COPYCAT_STAIRS, CCBlocks.COPYCAT_VERTICAL_STAIRS);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_GHOST_BLOCK = this.copycat(CCBlocks.COPYCAT_GHOST_BLOCK, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_LADDER = this.copycat(CCBlocks.COPYCAT_LADDER, 6);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLOPE = this.copycat(CCBlocks.COPYCAT_SLOPE, 2);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_VERTICAL_SLOPE = this.copycat(CCBlocks.COPYCAT_VERTICAL_SLOPE, 2);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLOPE_CYCLE = this.conversionCycle(CCBlocks.COPYCAT_SLOPE, CCBlocks.COPYCAT_VERTICAL_SLOPE);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLOPE_LAYER = this.copycat(CCBlocks.COPYCAT_SLOPE_LAYER, 8);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SHAFT = this.copycat(CCBlocks.COPYCAT_SHAFT, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_COGWHEEL = this.copycatWithBaseItem(AllBlocks.COGWHEEL, CCBlocks.COPYCAT_COGWHEEL, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_LARGE_COGWHEEL = this.copycatWithBaseItem(AllBlocks.LARGE_COGWHEEL, CCBlocks.COPYCAT_LARGE_COGWHEEL, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_FLUID_PIPE = this.copycatWithBaseItem(AllBlocks.FLUID_PIPE, CCBlocks.COPYCAT_FLUID_PIPE, 4);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_DOOR = this.copycat(CCBlocks.COPYCAT_DOOR, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_IRON_DOOR = this.copycatWithBaseItem(Items.IRON_DOOR, CCBlocks.COPYCAT_IRON_DOOR, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_PANE = this.copycat(CCBlocks.COPYCAT_PANE, 8);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLIDING_DOOR = this.copycat(CCBlocks.COPYCAT_SLIDING_DOOR, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_FOLDING_DOOR = this.copycat(CCBlocks.COPYCAT_FOLDING_DOOR, 1);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_SLIDING_DOOR_CYCLE = this.conversionCycle(CCBlocks.COPYCAT_SLIDING_DOOR, CCBlocks.COPYCAT_FOLDING_DOOR);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_FLAT_PANE = this.copycat(CCBlocks.COPYCAT_FLAT_PANE, 8);
   GeneratedRecipeBuilder.GeneratedRecipe COPYCAT_PANE_CYCLE = this.conversionCycle(CCBlocks.COPYCAT_PANE, CCBlocks.COPYCAT_FLAT_PANE);
   Set<RegistryEntry<? extends Block, ?>> blocksWithoutRecipe = Set.of(CCBlocks.COPYCAT_BASE, CCBlocks.COPYCAT_GLASS_FLUID_PIPE);
   String currentFolder = "";

   CCStandardRecipes.Marker enterFolder(String folder) {
      this.currentFolder = folder;
      return new CCStandardRecipes.Marker();
   }

   @ExpectPlatform
   @Transformed
   static GeneratedRecipeBuilder create(Supplier<ItemLike> result) {
      return CCStandardRecipesImpl.create(result);
   }

   @ExpectPlatform
   @Transformed
   static GeneratedRecipeBuilder create(ResourceLocation result) {
      return CCStandardRecipesImpl.create(result);
   }

   static GeneratedRecipeBuilder create(ItemProviderEntry<? extends ItemLike, ?> result) {
      return create(result::get);
   }

   static GeneratedRecipeBuilder create(ItemLike result) {
      return create(() -> result);
   }

   GeneratedRecipeBuilder.GeneratedRecipe copycat(ItemProviderEntry<? extends ItemLike, ?> result, int resultCount) {
      if (result.get() instanceof ICopycatBlock) {
         this.copycatsWithRecipes.add((Block)result.get());
      }

      return create(result)
         .unlockedBy(AllItems.ZINC_INGOT::get)
         .returns(resultCount)
         .requiresResultFeature()
         .viaStonecuttingTag(CCStandardRecipes.TaggedIngredients.ZINC::getTag)
         .create();
   }

   GeneratedRecipeBuilder.GeneratedRecipe copycatWithBaseItem(
      ItemProviderEntry<? extends ItemLike, ?> base, ItemProviderEntry<? extends ItemLike, ?> result, int resultCount
   ) {
      if (result.get() instanceof ICopycatBlock) {
         this.copycatsWithRecipes.add((Block)result.get());
      }

      return create(result)
         .unlockedBy(base)
         .returns(resultCount)
         .requiresResultFeature()
         .viaShapeless(b -> b.requires(base, resultCount).requires(AllItems.ZINC_INGOT));
   }

   GeneratedRecipeBuilder.GeneratedRecipe copycatWithBaseItem(ItemLike base, ItemProviderEntry<? extends ItemLike, ?> result, int resultCount) {
      if (result.get() instanceof ICopycatBlock) {
         this.copycatsWithRecipes.add((Block)result.get());
      }

      return create(result)
         .unlockedBy(() -> base)
         .returns(resultCount)
         .requiresResultFeature()
         .viaShapeless(b -> b.requires(base, resultCount).requires(AllItems.ZINC_INGOT));
   }

   @SafeVarargs
   final GeneratedRecipeBuilder.GeneratedRecipe conversionCycle(ItemProviderEntry<? extends ItemLike, ?>... cycle) {
      GeneratedRecipeBuilder.GeneratedRecipe result = null;

      for (int i = 0; i < cycle.length; i++) {
         ItemProviderEntry<? extends ItemLike, ?> currentEntry = cycle[i];
         ItemProviderEntry<? extends ItemLike, ?> nextEntry = cycle[(i + 1) % cycle.length];
         result = create(nextEntry)
            .withSuffix("_from_conversion")
            .unlockedBy(currentEntry::get)
            .requiresFeature(currentEntry.getId())
            .requiresFeature(nextEntry.getId())
            .viaShapeless(b -> b.requires((ItemLike)currentEntry.get()));
      }

      return result;
   }

   public CCStandardRecipes(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries);
      List<ResourceLocation> missingRecipes = new LinkedList<>();

      for (RegistryEntry<? extends Block, ?> entry : CCBlocks.getAllRegisteredBlocksWithoutWrapped()) {
         if (!this.blocksWithoutRecipe.contains(entry) && !this.copycatsWithRecipes.contains(entry.get())) {
            missingRecipes.add(entry.getId());
         }
      }

      if (!missingRecipes.isEmpty()) {
         throw new AssertionError(
            "The following copycats do not have a crafting recipe: \n"
               + missingRecipes.stream().<CharSequence>map(ResourceLocation::toString).collect(Collectors.joining(", "))
         );
      }
   }

   protected static class Marker {
   }

   public enum TaggedIngredients {
      ZINC(CCTags.commonItemTag("ingots/zinc"), CCTags.commonItemTag("zinc_ingots"));

      private final TagKey<Item> neoforge;
      private final TagKey<Item> fabric;

      TaggedIngredients(TagKey<Item> neoforge, TagKey<Item> fabric) {
         this.neoforge = neoforge;
         this.fabric = fabric;
      }

      public TagKey<Item> getTag() {
         return Platform.getCurrent().equals(Platform.NEOFORGE) ? this.neoforge : this.fabric;
      }
   }
}
