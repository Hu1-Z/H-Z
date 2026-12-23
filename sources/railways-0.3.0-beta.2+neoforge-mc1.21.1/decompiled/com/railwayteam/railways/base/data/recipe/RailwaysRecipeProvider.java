package com.railwayteam.railways.base.data.recipe;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.buffer.headstock.HeadstockStyle;
import com.railwayteam.railways.content.buffer.single_deco.LinkPinBlock;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.PaintFluid;
import com.railwayteam.railways.multiloader.CommonTags;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRFluids;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.registry.CRTags;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.NotNull;

public abstract class RailwaysRecipeProvider extends RecipeProvider {
   protected final List<RailwaysRecipeProvider.GeneratedRecipe> all = new ArrayList<>();

   public RailwaysRecipeProvider(PackOutput pOutput, CompletableFuture<Provider> lookupProvider) {
      super(pOutput, lookupProvider);
   }

   public void buildRecipes(@NotNull RecipeOutput RecipeOutputConsumer) {
      this.all.forEach(c -> c.register(RecipeOutputConsumer));
      Railways.LOGGER.info(this.getName() + " registered " + this.all.size() + " recipe" + (this.all.size() == 1 ? "" : "s"));
   }

   protected RailwaysRecipeProvider.GeneratedRecipe register(RailwaysRecipeProvider.GeneratedRecipe recipe) {
      this.all.add(recipe);
      return recipe;
   }

   @FunctionalInterface
   public interface GeneratedRecipe {
      void register(RecipeOutput var1);
   }

   public static class Ingredients {
      public static TagKey<Item> string() {
         return CommonTags.STRING.tag;
      }

      public static ItemLike precisionMechanism() {
         return (ItemLike)AllItems.PRECISION_MECHANISM.get();
      }

      public static TagKey<Item> ironNugget() {
         return CommonTags.IRON_NUGGETS.tag;
      }

      public static TagKey<Item> ironIngot() {
         return CommonTags.IRON_INGOTS.tag;
      }

      public static TagKey<Item> zincNugget() {
         return CommonTags.ZINC_NUGGETS.tag;
      }

      public static ItemLike girder() {
         return (ItemLike)AllBlocks.METAL_GIRDER.get();
      }

      public static ItemLike metalBracket() {
         return (ItemLike)AllBlocks.METAL_BRACKET.get();
      }

      public static TagKey<Item> ironSheet() {
         return CommonTags.IRON_PLATES.tag;
      }

      public static TagKey<Item> fence() {
         return TagKey.create(Registries.ITEM, ResourceLocation.parse("minecraft:fences"));
      }

      public static ItemLike campfire() {
         return Blocks.CAMPFIRE;
      }

      public static ItemLike redstone() {
         return Items.REDSTONE;
      }

      public static ItemLike lever() {
         return Items.LEVER;
      }

      public static ItemLike cogwheel() {
         return (ItemLike)AllBlocks.COGWHEEL.get();
      }

      public static ItemLike railwayCasing() {
         return (ItemLike)AllBlocks.RAILWAY_CASING.get();
      }

      public static ItemLike brassCasing() {
         return (ItemLike)AllBlocks.BRASS_CASING.get();
      }

      public static ItemLike andesiteCasing() {
         return (ItemLike)AllBlocks.ANDESITE_CASING.get();
      }

      public static ItemLike propeller() {
         return (ItemLike)AllItems.PROPELLER.get();
      }

      public static ItemLike electronTube() {
         return (ItemLike)AllItems.ELECTRON_TUBE.get();
      }

      public static TagKey<Item> copperIngot() {
         return CommonTags.COPPER_INGOTS.tag;
      }

      public static TagKey<Item> brassNugget() {
         return CommonTags.BRASS_NUGGETS.tag;
      }

      public static ItemLike phantomMembrane() {
         return Items.PHANTOM_MEMBRANE;
      }

      public static ItemLike eyeOfEnder() {
         return Items.ENDER_EYE;
      }

      public static ItemLike industrialIron() {
         return (ItemLike)AllBlocks.INDUSTRIAL_IRON_BLOCK.get();
      }

      public static TagKey<Item> brassSheet() {
         return CommonTags.BRASS_PLATES.tag;
      }

      public static TagKey<Item> woodenSlab() {
         return ItemTags.WOODEN_SLABS;
      }

      public static ItemLike contraptionControls() {
         return (ItemLike)AllBlocks.CONTRAPTION_CONTROLS.get();
      }

      public static ItemLike stick() {
         return Items.STICK;
      }

      public static ItemLike andesiteAlloy() {
         return (ItemLike)AllItems.ANDESITE_ALLOY.get();
      }

      public static ItemLike smallCog() {
         return (ItemLike)AllBlocks.COGWHEEL.get();
      }

      public static ItemLike ironBlock() {
         return Blocks.IRON_BLOCK;
      }

      public static TagKey<Item> dye(@NotNull DyeColor color) {
         return CommonTags.DYES.get(color).tag;
      }

      public static TagKey<Item> brassIngot() {
         return CommonTags.BRASS_INGOTS.tag;
      }

      public static ItemLike shaft() {
         return (ItemLike)AllBlocks.SHAFT.get();
      }

      public static ItemLike smallBuffer() {
         return (ItemLike)CRBlocks.SMALL_BUFFER.get();
      }

      public static ItemLike linkPin() {
         return (ItemLike)CRBlocks.LINK_AND_PIN_GROUP.get(LinkPinBlock.Style.LINK).get();
      }

      public static TagKey<Item> linkPinTag() {
         return CRTags.AllItemTags.DECO_COUPLERS.tag;
      }

      public static ItemLike headstock() {
         return (ItemLike)CRBlocks.HEADSTOCK_GROUP.get(HeadstockStyle.LINK).get();
      }

      public static TagKey<Item> headstockTag() {
         return CRTags.AllItemTags.WOODEN_HEADSTOCKS.tag;
      }

      public static ItemLike copycatHeadstock() {
         return (ItemLike)CRBlocks.COPYCAT_HEADSTOCK_GROUP.get(HeadstockStyle.LINK).get();
      }

      public static ItemLike copycatPanel() {
         return (ItemLike)AllBlocks.COPYCAT_PANEL.get();
      }

      public static ItemLike sturdySheet() {
         return (ItemLike)AllItems.STURDY_SHEET.get();
      }

      public static ItemLike chute() {
         return (ItemLike)AllBlocks.CHUTE.get();
      }

      public static ItemLike flywheel() {
         return (ItemLike)AllBlocks.FLYWHEEL.get();
      }

      public static TagKey<Item> woodenDoors() {
         return ItemTags.WOODEN_DOORS;
      }

      public static TagKey<Item> woodenTrapdoors() {
         return ItemTags.WOODEN_TRAPDOORS;
      }

      public static TagKey<Item> colorlessGlass() {
         return CommonTags.COLORLESS_GLASS_I.tag;
      }

      public static ItemLike emptyPaintPitcher() {
         return (ItemLike)CRItems.EMPTY_PAINT_PITCHER.get();
      }

      public static ItemLike paintBrush() {
         return (ItemLike)CRItems.PAINT_BRUSH.get();
      }

      public static ItemLike feather() {
         return Items.FEATHER;
      }

      public static TagKey<Item> bindingAgent() {
         return CRTags.AllItemTags.BINDING_AGENTS.tag;
      }

      public static SizedFluidIngredient palettesPaint(@NotNull PalettesColor color, long amount) {
         FluidStack stack = new FluidStack(CRFluids.paintSource(), (int)amount);
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(PaintFluid.setColor(new CompoundTag(), color)));
         return new SizedFluidIngredient(DataComponentFluidIngredient.of(false, stack), (int)amount);
      }
   }
}
