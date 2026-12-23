package com.railwayteam.railways.base.data.recipe;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.compat.emi.EmiRecipeDefaultsGen;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.registry.CRPalettes;
import com.railwayteam.railways.registry.CRTags;
import com.railwayteam.railways.util.AbstractionUtils;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.createmod.catnip.data.Pair;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemPredicate.Builder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCookingSerializer;
import net.minecraft.world.level.ItemLike;

public class RailwaysStandardRecipeGen extends RailwaysRecipeProvider {
   RailwaysRecipeProvider.GeneratedRecipe TRACK_COUPLER = this.create(CRBlocks.TRACK_COUPLER)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::railwayCasing)
      .viaShaped(
         b -> b.define('=', RailwaysRecipeProvider.Ingredients.ironSheet())
            .define('#', RailwaysRecipeProvider.Ingredients.redstone())
            .define('T', RailwaysRecipeProvider.Ingredients.railwayCasing())
            .pattern("=")
            .pattern("#")
            .pattern("T")
      );
   RailwaysRecipeProvider.GeneratedRecipe CONDUCTOR_WHISTLE = this.create(CRBlocks.CONDUCTOR_WHISTLE_FLAG)
      .unlockedByTag(() -> CRTags.AllItemTags.CONDUCTOR_CAPS.tag)
      .viaShapeless(b -> b.requires(RailwaysRecipeProvider.Ingredients.copperIngot()).requires(RailwaysRecipeProvider.Ingredients.brassNugget()));
   RailwaysRecipeProvider.GeneratedRecipe REMOTE_LENS = this.create(CRItems.REMOTE_LENS)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::precisionMechanism)
      .viaShapeless(
         b -> b.requires(RailwaysRecipeProvider.Ingredients.precisionMechanism())
            .requires(RailwaysRecipeProvider.Ingredients.eyeOfEnder())
            .requires(RailwaysRecipeProvider.Ingredients.brassSheet())
      );
   RailwaysRecipeProvider.GeneratedRecipe COALBURNER_STACK = this.create((ItemProviderEntry<?, ? extends ItemLike>)CRBlocks.COALBURNER_STACKS.getFirst())
      .unlockedBy(RailwaysRecipeProvider.Ingredients::campfire)
      .viaShaped(
         b -> b.define('#', RailwaysRecipeProvider.Ingredients.ironSheet())
            .define('+', RailwaysRecipeProvider.Ingredients.campfire())
            .pattern("# #")
            .pattern("# #")
            .pattern("#+#")
      );
   RailwaysRecipeProvider.GeneratedRecipe DIESEL_STACK = this.create(CRBlocks.DIESEL_STACK)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::campfire)
      .viaShaped(b -> b.define('#', RailwaysRecipeProvider.Ingredients.ironSheet()).define('*', RailwaysRecipeProvider.Ingredients.propeller()).pattern("#*#"));
   RailwaysRecipeProvider.GeneratedRecipe CABOOSE_STACK = this.create(CRBlocks.CABOOSESTYLE_STACK)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::campfire)
      .viaShaped(
         b -> b.define('#', RailwaysRecipeProvider.Ingredients.ironSheet())
            .define('+', RailwaysRecipeProvider.Ingredients.campfire())
            .define('.', RailwaysRecipeProvider.Ingredients.ironNugget())
            .pattern(".#.")
            .pattern(" + ")
      );
   RailwaysRecipeProvider.GeneratedRecipe OILBURNER_STACK = this.create((ItemProviderEntry<?, ? extends ItemLike>)CRBlocks.OILBURNER_STACKS.getFirst())
      .unlockedBy(RailwaysRecipeProvider.Ingredients::campfire)
      .viaShaped(
         b -> b.define('#', RailwaysRecipeProvider.Ingredients.ironSheet())
            .define('+', RailwaysRecipeProvider.Ingredients.campfire())
            .pattern("# #")
            .pattern("#+#")
      );
   RailwaysRecipeProvider.GeneratedRecipe STREAMLINED_STACK = this.create((ItemProviderEntry<?, ? extends ItemLike>)CRBlocks.STREAMLINED_STACKS.getFirst())
      .unlockedBy(RailwaysRecipeProvider.Ingredients::campfire)
      .viaShaped(b -> b.define('#', RailwaysRecipeProvider.Ingredients.ironSheet()).define('+', RailwaysRecipeProvider.Ingredients.campfire()).pattern("#+#"));
   RailwaysRecipeProvider.GeneratedRecipe WOODBURNER_STACK = this.create((ItemProviderEntry<?, ? extends ItemLike>)CRBlocks.WOODBURNER_STACKS.getFirst())
      .unlockedBy(RailwaysRecipeProvider.Ingredients::campfire)
      .viaShaped(
         b -> b.define('#', RailwaysRecipeProvider.Ingredients.ironSheet())
            .define('+', RailwaysRecipeProvider.Ingredients.campfire())
            .define('.', RailwaysRecipeProvider.Ingredients.ironNugget())
            .pattern(".#.")
            .pattern("#+#")
      );
   RailwaysRecipeProvider.GeneratedRecipe LONG_STACK = this.create((ItemProviderEntry<?, ? extends ItemLike>)CRBlocks.LONG_STACKS.getFirst())
      .unlockedBy(RailwaysRecipeProvider.Ingredients::campfire)
      .viaShaped(b -> b.define('+', RailwaysRecipeProvider.Ingredients.campfire()).define('.', RailwaysRecipeProvider.Ingredients.ironNugget()).pattern(".+."));
   RailwaysRecipeProvider.GeneratedRecipe SEMAPHORE = this.create(CRBlocks.SEMAPHORE)
      .unlockedBy(AllItems.ELECTRON_TUBE)
      .returns(4)
      .viaShaped(
         b -> b.define('C', RailwaysRecipeProvider.Ingredients.andesiteCasing())
            .define('T', RailwaysRecipeProvider.Ingredients.electronTube())
            .define('F', RailwaysRecipeProvider.Ingredients.fence())
            .define('S', RailwaysRecipeProvider.Ingredients.ironSheet())
            .pattern(" S ")
            .pattern("FCT")
            .pattern(" S ")
      );
   RailwaysRecipeProvider.GeneratedRecipe ANDESITE_SWITCH = this.create(CRBlocks.ANDESITE_SWITCH)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::andesiteCasing)
      .viaShaped(
         b -> b.define('L', RailwaysRecipeProvider.Ingredients.lever())
            .define('C', RailwaysRecipeProvider.Ingredients.andesiteCasing())
            .define('W', RailwaysRecipeProvider.Ingredients.cogwheel())
            .pattern("L")
            .pattern("C")
            .pattern("W")
      );
   RailwaysRecipeProvider.GeneratedRecipe BRASS_SWITCH = this.create(CRBlocks.BRASS_SWITCH)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::precisionMechanism)
      .viaShaped(
         b -> b.define('L', RailwaysRecipeProvider.Ingredients.lever())
            .define('C', RailwaysRecipeProvider.Ingredients.brassCasing())
            .define('P', RailwaysRecipeProvider.Ingredients.precisionMechanism())
            .pattern("L")
            .pattern("C")
            .pattern("P")
      );
   RailwaysRecipeProvider.GeneratedRecipe HANDCAR = this.create(CRBlocks.HANDCAR)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::contraptionControls)
      .viaShaped(
         b -> b.define('/', RailwaysRecipeProvider.Ingredients.stick())
            .define('%', RailwaysRecipeProvider.Ingredients.andesiteAlloy())
            .define('_', RailwaysRecipeProvider.Ingredients.woodenSlab())
            .define('C', RailwaysRecipeProvider.Ingredients.contraptionControls())
            .define('#', RailwaysRecipeProvider.Ingredients.andesiteCasing())
            .define('*', RailwaysRecipeProvider.Ingredients.smallCog())
            .pattern("/%/")
            .pattern("_C_")
            .pattern("#*#")
      );
   RailwaysRecipeProvider.GeneratedRecipe SMALL_BUFFER = this.create(CRBlocks.SMALL_BUFFER)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::industrialIron)
      .returns(4)
      .viaShaped(
         b -> b.define('#', RailwaysRecipeProvider.Ingredients.industrialIron())
            .define('_', RailwaysRecipeProvider.Ingredients.ironSheet())
            .define('I', RailwaysRecipeProvider.Ingredients.shaft())
            .pattern("#I_")
      );
   RailwaysRecipeProvider.GeneratedRecipe BIG_BUFFER = this.create(CRBlocks.BIG_BUFFER)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::smallBuffer)
      .returns(4)
      .viaShaped(
         b -> b.define('#', RailwaysRecipeProvider.Ingredients.industrialIron())
            .define('_', RailwaysRecipeProvider.Ingredients.ironSheet())
            .define('I', RailwaysRecipeProvider.Ingredients.smallBuffer())
            .pattern("#I_")
      );
   RailwaysRecipeProvider.GeneratedRecipe LINK_AND_PIN = this.create(RailwaysRecipeProvider.Ingredients::linkPin)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::industrialIron)
      .returns(4)
      .viaShaped(
         b -> b.define('#', RailwaysRecipeProvider.Ingredients.industrialIron())
            .define('_', RailwaysRecipeProvider.Ingredients.ironSheet())
            .define('I', RailwaysRecipeProvider.Ingredients.shaft())
            .define(',', RailwaysRecipeProvider.Ingredients.ironNugget())
            .pattern("__ ")
            .pattern("#I,")
            .pattern("__ ")
      );
   RailwaysRecipeProvider.GeneratedRecipe HEADSTOCK = this.create(RailwaysRecipeProvider.Ingredients::headstock)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::linkPin)
      .viaShaped(
         b -> b.define('#', RailwaysRecipeProvider.Ingredients.linkPinTag())
            .define('_', RailwaysRecipeProvider.Ingredients.woodenSlab())
            .pattern(" # ")
            .pattern("___")
      );
   RailwaysRecipeProvider.GeneratedRecipe COPYCAT_HEADSTOCK = this.create(RailwaysRecipeProvider.Ingredients::copycatHeadstock)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::linkPin)
      .viaShaped(
         b -> b.define('#', RailwaysRecipeProvider.Ingredients.linkPinTag())
            .define('_', RailwaysRecipeProvider.Ingredients.copycatPanel())
            .pattern(" # ")
            .pattern("___")
      );
   RailwaysRecipeProvider.GeneratedRecipe BUFFER = this.create(CRBlocks.TRACK_BUFFER)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::headstock)
      .viaShaped(
         b -> b.define('#', RailwaysRecipeProvider.Ingredients.industrialIron())
            .define('>', RailwaysRecipeProvider.Ingredients.headstockTag())
            .define('=', RailwaysRecipeProvider.Ingredients.girder())
            .pattern(">>>")
            .pattern("===")
            .pattern("# #")
      );
   RailwaysRecipeProvider.GeneratedRecipe RIVETED_LOCOMETAL = this.create(CRPalettes.Styles.RIVETED.get(PalettesColor.NETHERITE))
      .returns(8)
      .setEmiDefault()
      .viaStonecutting(RailwaysRecipeProvider.Ingredients::ironBlock)
      .create();
   CRPalettes.CyclingStyleList<EnumRecipeList.PalettesRecipeList> LOCOMETAL_LADDERS = new CRPalettes.CyclingStyleList<>(
      CRPalettes.CycleGroupCategory.LADDERS,
      style -> new EnumRecipeList.PalettesRecipeList(
         color -> new RailwaysStandardRecipeGen.GeneratedRecipeBuilder("palettes/ladders", (Supplier<? extends ItemLike>)style.get(color))
            .returns(2)
            .setEmiDefault(color.isNetherite())
            .viaStonecuttingTag(() -> CRPalettes.CycleGroupCategory.BASE.getTag(color))
            .create()
      )
   );
   EnumRecipeList.PalettesRecipeList LOCOMETAL_DOORS = new EnumRecipeList.PalettesRecipeList(
      color -> new RailwaysStandardRecipeGen.GeneratedRecipeBuilder("palettes/doors", (Supplier<? extends ItemLike>)CRPalettes.Styles.HINGED_DOOR.get(color))
         .setEmiDefault(color.isNetherite())
         .unlockedByTag(RailwaysRecipeProvider.Ingredients::woodenDoors)
         .viaShapeless(b -> b.requires(RailwaysRecipeProvider.Ingredients.woodenDoors()).requires(CRPalettes.Styles.RIVETED.get(color)))
   );
   EnumRecipeList.PalettesRecipeList LOCOMETAL_TRAPDOORS = new EnumRecipeList.PalettesRecipeList(
      color -> new RailwaysStandardRecipeGen.GeneratedRecipeBuilder("palettes/trapdoors", (Supplier<? extends ItemLike>)CRPalettes.Styles.TRAPDOOR.get(color))
         .setEmiDefault(color.isNetherite())
         .unlockedByTag(RailwaysRecipeProvider.Ingredients::woodenTrapdoors)
         .viaShapeless(b -> b.requires(RailwaysRecipeProvider.Ingredients.woodenTrapdoors()).requires(CRPalettes.Styles.RIVETED.get(color)))
   );
   EnumRecipeList.PalettesRecipeList LOCOMETAL_WINDOWS = new EnumRecipeList.PalettesRecipeList(
      color -> new RailwaysStandardRecipeGen.GeneratedRecipeBuilder(
            "palettes/windows", (Supplier<? extends ItemLike>)CRPalettes.Styles.SINGLE_PANE_WINDOW.get(color)
         )
         .setEmiDefault(color.isNetherite())
         .unlockedByTag(RailwaysRecipeProvider.Ingredients::colorlessGlass)
         .viaShapeless(b -> b.requires(RailwaysRecipeProvider.Ingredients.colorlessGlass()).requires(CRPalettes.Styles.RIVETED.get(color)))
   );
   EnumRecipeList.PalettesRecipeList HAZARD_STRIPES_DIAGONAL_BLACK_A = this.hazardStripesDiagonal(
      PalettesColor.BLACK, CRPalettes.Styles.HAZARD_STRIPES_DIAGONAL_BLACK, false
   );
   EnumRecipeList.PalettesRecipeList HAZARD_STRIPES_DIAGONAL_BLACK_B = this.hazardStripesDiagonal(
      PalettesColor.BLACK, CRPalettes.Styles.HAZARD_STRIPES_DIAGONAL_BLACK, true
   );
   EnumRecipeList.PalettesRecipeList HAZARD_STRIPES_DIAGONAL_WHITE_A = this.hazardStripesDiagonal(
      PalettesColor.WHITE, CRPalettes.Styles.HAZARD_STRIPES_DIAGONAL_WHITE, false
   );
   EnumRecipeList.PalettesRecipeList HAZARD_STRIPES_DIAGONAL_WHITE_B = this.hazardStripesDiagonal(
      PalettesColor.WHITE, CRPalettes.Styles.HAZARD_STRIPES_DIAGONAL_WHITE, true
   );
   EnumRecipeList.PalettesRecipeList LOCOMETAL_WRAPPING_BRASS = new EnumRecipeList.PalettesRecipeList(
      color -> new RailwaysStandardRecipeGen.GeneratedRecipeBuilder(
            "palettes/wrapping", (Supplier<? extends ItemLike>)CRPalettes.Styles.BRASS_WRAPPED_SLASHED.get(color)
         )
         .unlockedBy(() -> (ItemLike)CRPalettes.Styles.SLASHED.get(color).get())
         .returns(8)
         .setEmiDefault(color.isNetherite())
         .viaShaped(
            b -> b.define('#', (ItemLike)CRPalettes.Styles.SLASHED.get(color).get())
               .define('d', RailwaysRecipeProvider.Ingredients.brassIngot())
               .pattern("###")
               .pattern("#d#")
               .pattern("###")
         )
   );
   EnumRecipeList.PalettesRecipeList LOCOMETAL_WRAPPING_COPPER = new EnumRecipeList.PalettesRecipeList(
      color -> new RailwaysStandardRecipeGen.GeneratedRecipeBuilder(
            "palettes/wrapping", (Supplier<? extends ItemLike>)CRPalettes.Styles.COPPER_WRAPPED_SLASHED.get(color)
         )
         .unlockedBy(() -> (ItemLike)CRPalettes.Styles.SLASHED.get(color).get())
         .returns(8)
         .setEmiDefault(color.isNetherite())
         .viaShaped(
            b -> b.define('#', (ItemLike)CRPalettes.Styles.SLASHED.get(color).get())
               .define('d', RailwaysRecipeProvider.Ingredients.copperIngot())
               .pattern("###")
               .pattern("#d#")
               .pattern("###")
         )
   );
   EnumRecipeList.PalettesRecipeList LOCOMETAL_WRAPPING_IRON = new EnumRecipeList.PalettesRecipeList(
      color -> new RailwaysStandardRecipeGen.GeneratedRecipeBuilder(
            "palettes/wrapping", (Supplier<? extends ItemLike>)CRPalettes.Styles.IRON_WRAPPED_SLASHED.get(color)
         )
         .unlockedBy(() -> (ItemLike)CRPalettes.Styles.SLASHED.get(color).get())
         .returns(8)
         .setEmiDefault(color.isNetherite())
         .viaShaped(
            b -> b.define('#', (ItemLike)CRPalettes.Styles.SLASHED.get(color).get())
               .define('d', RailwaysRecipeProvider.Ingredients.ironIngot())
               .pattern("###")
               .pattern("#d#")
               .pattern("###")
         )
   );
   CRPalettes.CycleCategoryList<CRPalettes.CyclingStyleList<EnumRecipeList.PalettesRecipeList>> LOCOMETAL_CYCLING = new CRPalettes.CycleCategoryList<>(
      category -> new CRPalettes.CyclingStyleList<>(
         category,
         style -> new EnumRecipeList.PalettesRecipeList(
            color -> new RailwaysStandardRecipeGen.GeneratedRecipeBuilder("palettes/cycling", (Supplier<? extends ItemLike>)style.get(color))
               .setEmiDefault(color.isNetherite() && style != category.baseStyle.get())
               .viaStonecuttingTag(() -> CRPalettes.CYCLE_GROUPS.get(Pair.of(color, style.cycleGroupCategory)))
               .create()
         )
      )
   );
   RailwaysRecipeProvider.GeneratedRecipe FUEL_TANK = this.create(AbstractionUtils.getFluidTankBlockEntry())
      .unlockedBy(AllBlocks.FLUID_TANK)
      .viaShaped(
         b -> b.define('S', RailwaysRecipeProvider.Ingredients.sturdySheet())
            .define('F', (ItemLike)AllBlocks.FLUID_TANK.get())
            .pattern("S")
            .pattern("F")
            .pattern("S")
      );
   RailwaysRecipeProvider.GeneratedRecipe PORTABLE_FUEL_INTERFACE = this.create(AbstractionUtils.getPortableFuelInterfaceBlockEntry())
      .unlockedBy(AllBlocks.PORTABLE_FLUID_INTERFACE)
      .viaShapeless(b -> b.requires(RailwaysRecipeProvider.Ingredients.railwayCasing()).requires(RailwaysRecipeProvider.Ingredients.chute()));
   RailwaysRecipeProvider.GeneratedRecipe EMPTY_PAINT_PITCHER = this.create(RailwaysRecipeProvider.Ingredients::emptyPaintPitcher)
      .unlockedByTag(RailwaysRecipeProvider.Ingredients::colorlessGlass)
      .returns(5)
      .viaShaped(b -> b.define('G', RailwaysRecipeProvider.Ingredients.colorlessGlass()).pattern("G G").pattern("G G").pattern(" G "));
   RailwaysRecipeProvider.GeneratedRecipe PAINT_BRUSH = this.create(RailwaysRecipeProvider.Ingredients::paintBrush)
      .unlockedBy(RailwaysRecipeProvider.Ingredients::feather)
      .viaShaped(
         b -> b.define('F', RailwaysRecipeProvider.Ingredients.feather())
            .define('_', RailwaysRecipeProvider.Ingredients.ironIngot())
            .define('|', RailwaysRecipeProvider.Ingredients.stick())
            .pattern("F")
            .pattern("_")
            .pattern("|")
      );

   private EnumRecipeList.PalettesRecipeList hazardStripesDiagonal(PalettesColor baseColor, CRPalettes.Styles hazardStyle, boolean flipped) {
      char c1 = (char)(flipped ? 46 : 35);
      char c2 = (char)(flipped ? 35 : 46);
      return new EnumRecipeList.PalettesRecipeList(
         color -> new RailwaysStandardRecipeGen.GeneratedRecipeBuilder(
               "palettes/hazard_stripes_" + (flipped ? "b" : "a") + "/", (Supplier<? extends ItemLike>)hazardStyle.get(color)
            )
            .setEmiDefault()
            .unlockedBy(() -> (ItemLike)CRPalettes.Styles.SLASHED.get(baseColor).get())
            .returns(4)
            .viaShaped(
               b -> b.define(c1, (ItemLike)CRPalettes.Styles.SLASHED.get(color).get())
                  .define(c2, (ItemLike)CRPalettes.Styles.SLASHED.get(baseColor).get())
                  .pattern(".#")
                  .pattern("#.")
            )
      );
   }

   RailwaysStandardRecipeGen.GeneratedRecipeBuilder create(Supplier<ItemLike> result) {
      return new RailwaysStandardRecipeGen.GeneratedRecipeBuilder("/", result);
   }

   RailwaysStandardRecipeGen.GeneratedRecipeBuilder create(ResourceLocation result) {
      return new RailwaysStandardRecipeGen.GeneratedRecipeBuilder("/", result);
   }

   RailwaysStandardRecipeGen.GeneratedRecipeBuilder create(ItemProviderEntry<?, ? extends ItemLike> result) {
      return this.create(result::get);
   }

   public RailwaysStandardRecipeGen(PackOutput pOutput, CompletableFuture<Provider> lookupProvider) {
      super(pOutput, lookupProvider);
   }

   public static RailwaysStandardRecipeGen create(PackOutput output, CompletableFuture<Provider> lookupProvider) {
      return new RailwaysStandardRecipeGen(output, lookupProvider);
   }

   class GeneratedRecipeBuilder {
      private final String path;
      private String suffix;
      private Supplier<? extends ItemLike> result;
      private ResourceLocation compatDatagenOutput;
      private Supplier<ItemPredicate> unlockedBy;
      private int amount;
      private boolean addToEmiDefaults;

      private GeneratedRecipeBuilder(String path) {
         this.path = path;
         this.suffix = "";
         this.amount = 1;
      }

      public GeneratedRecipeBuilder(String path, Supplier<? extends ItemLike> result) {
         this(path);
         this.result = result;
      }

      public GeneratedRecipeBuilder(String path, ResourceLocation result) {
         this(path);
         this.compatDatagenOutput = result;
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder returns(int amount) {
         this.amount = amount;
         return this;
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder unlockedBy(Supplier<? extends ItemLike> item) {
         this.unlockedBy = () -> Builder.item().of(new ItemLike[]{item.get()}).build();
         return this;
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder unlockedByTag(Supplier<TagKey<Item>> tag) {
         this.unlockedBy = () -> Builder.item().of(tag.get()).build();
         return this;
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder withSuffix(String suffix) {
         this.suffix = suffix;
         return this;
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder setEmiDefault() {
         return this.setEmiDefault(true);
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder setEmiDefault(boolean addToEmiDefaults) {
         this.addToEmiDefaults = addToEmiDefaults;
         return this;
      }

      RailwaysRecipeProvider.GeneratedRecipe viaShaped(UnaryOperator<ShapedRecipeBuilder> builder) {
         return RailwaysStandardRecipeGen.this.register(consumer -> {
            ShapedRecipeBuilder b = builder.apply(ShapedRecipeBuilder.shaped(RecipeCategory.MISC, this.result.get(), this.amount));
            if (this.unlockedBy != null) {
               b.unlockedBy("has_item", RailwaysStandardRecipeGen.inventoryTrigger(new ItemPredicate[]{this.unlockedBy.get()}));
            }

            b.save(consumer, this.createLocation("crafting"));
         });
      }

      RailwaysRecipeProvider.GeneratedRecipe viaShapeless(UnaryOperator<ShapelessRecipeBuilder> builder) {
         return RailwaysStandardRecipeGen.this.register(consumer -> {
            ShapelessRecipeBuilder b = builder.apply(ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, this.result.get(), this.amount));
            if (this.unlockedBy != null) {
               b.unlockedBy("has_item", RailwaysStandardRecipeGen.inventoryTrigger(new ItemPredicate[]{this.unlockedBy.get()}));
            }

            b.save(consumer, this.createLocation("crafting"));
         });
      }

      private static ResourceLocation clean(ResourceLocation loc) {
         String path = loc.getPath();

         while (path.contains("//")) {
            path = path.replaceAll("//", "/");
         }

         return ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), path);
      }

      private ResourceLocation createSimpleLocation(String recipeType) {
         ResourceLocation loc = clean(Railways.asResource(recipeType + "/" + this.getRegistryName().getPath() + this.suffix));
         if (this.addToEmiDefaults) {
            EmiRecipeDefaultsGen.DEFAULT_RECIPES.add(loc);
         }

         return loc;
      }

      private ResourceLocation createLocation(String recipeType) {
         ResourceLocation loc = clean(Railways.asResource(recipeType + "/" + this.path + "/" + this.getRegistryName().getPath() + this.suffix));
         if (this.addToEmiDefaults) {
            EmiRecipeDefaultsGen.DEFAULT_RECIPES.add(loc);
         }

         return loc;
      }

      private ResourceLocation getRegistryName() {
         return this.compatDatagenOutput == null ? BuiltInRegistries.ITEM.getKey(this.result.get().asItem()) : this.compatDatagenOutput;
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder viaCooking(Supplier<? extends ItemLike> item) {
         return this.unlockedBy(item).viaCookingIngredient(() -> Ingredient.of(new ItemLike[]{item.get()}));
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder viaCookingTag(Supplier<TagKey<Item>> tag) {
         return this.unlockedByTag(tag).viaCookingIngredient(() -> Ingredient.of(tag.get()));
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder viaCookingIngredient(Supplier<Ingredient> ingredient) {
         return new RailwaysStandardRecipeGen.GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder(ingredient);
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder.GeneratedStonecuttingRecipeBuilder viaStonecutting(Supplier<? extends ItemLike> item) {
         return this.unlockedBy(item).viaStonecuttingIngrdient(() -> Ingredient.of(new ItemLike[]{item.get()}));
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder.GeneratedStonecuttingRecipeBuilder viaStonecuttingTag(Supplier<TagKey<Item>> tag) {
         return this.unlockedByTag(tag).viaStonecuttingIngrdient(() -> Ingredient.of(tag.get()));
      }

      RailwaysStandardRecipeGen.GeneratedRecipeBuilder.GeneratedStonecuttingRecipeBuilder viaStonecuttingIngrdient(Supplier<Ingredient> ingredient) {
         return new RailwaysStandardRecipeGen.GeneratedRecipeBuilder.GeneratedStonecuttingRecipeBuilder(ingredient);
      }

      class GeneratedCookingRecipeBuilder {
         private final Supplier<Ingredient> ingredient;
         private float exp;
         private int cookingTime;
         private final SimpleCookingSerializer<?> FURNACE = (SimpleCookingSerializer<?>)RecipeSerializer.SMELTING_RECIPE;
         private final SimpleCookingSerializer<?> SMOKER = (SimpleCookingSerializer<?>)RecipeSerializer.SMOKING_RECIPE;
         private final SimpleCookingSerializer<?> BLAST = (SimpleCookingSerializer<?>)RecipeSerializer.BLASTING_RECIPE;
         private final SimpleCookingSerializer<?> CAMPFIRE = (SimpleCookingSerializer<?>)RecipeSerializer.CAMPFIRE_COOKING_RECIPE;

         GeneratedCookingRecipeBuilder(Supplier<Ingredient> ingredient) {
            this.ingredient = ingredient;
            this.cookingTime = 200;
            this.exp = 0.0F;
         }

         RailwaysStandardRecipeGen.GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder forDuration(int duration) {
            this.cookingTime = duration;
            return this;
         }

         RailwaysStandardRecipeGen.GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder rewardXP(float xp) {
            this.exp = xp;
            return this;
         }

         RailwaysRecipeProvider.GeneratedRecipe inFurnace() {
            return this.inFurnace(b -> b);
         }

         RailwaysRecipeProvider.GeneratedRecipe inFurnace(UnaryOperator<SimpleCookingRecipeBuilder> builder) {
            return this.create(this.FURNACE, builder, 1.0F);
         }

         RailwaysRecipeProvider.GeneratedRecipe inSmoker() {
            return this.inSmoker(b -> b);
         }

         RailwaysRecipeProvider.GeneratedRecipe inSmoker(UnaryOperator<SimpleCookingRecipeBuilder> builder) {
            this.create(this.FURNACE, builder, 1.0F);
            this.create(this.CAMPFIRE, builder, 3.0F);
            return this.create(this.SMOKER, builder, 0.5F);
         }

         RailwaysRecipeProvider.GeneratedRecipe inBlastFurnace() {
            return this.inBlastFurnace(b -> b);
         }

         RailwaysRecipeProvider.GeneratedRecipe inBlastFurnace(UnaryOperator<SimpleCookingRecipeBuilder> builder) {
            this.create(this.FURNACE, builder, 1.0F);
            return this.create(this.BLAST, builder, 0.5F);
         }

         private RailwaysRecipeProvider.GeneratedRecipe create(
            SimpleCookingSerializer<?> serializer, UnaryOperator<SimpleCookingRecipeBuilder> builder, float cookingTimeModifier
         ) {
            return RailwaysStandardRecipeGen.this.register(
               consumer -> {
                  boolean isOtherMod = GeneratedRecipeBuilder.this.compatDatagenOutput != null;
                  SimpleCookingRecipeBuilder b = builder.apply(
                     SimpleCookingRecipeBuilder.campfireCooking(
                        this.ingredient.get(),
                        RecipeCategory.MISC,
                        (ItemLike)(isOtherMod ? Items.DIRT : GeneratedRecipeBuilder.this.result.get()),
                        this.exp,
                        (int)(this.cookingTime * cookingTimeModifier)
                     )
                  );
                  if (GeneratedRecipeBuilder.this.unlockedBy != null) {
                     b.unlockedBy("has_item", RailwaysStandardRecipeGen.inventoryTrigger(new ItemPredicate[]{GeneratedRecipeBuilder.this.unlockedBy.get()}));
                  }

                  b.save(consumer, GeneratedRecipeBuilder.this.createSimpleLocation(BuiltInRegistries.RECIPE_SERIALIZER.getKey(serializer).getPath()));
               }
            );
         }
      }

      class GeneratedStonecuttingRecipeBuilder {
         private final Supplier<Ingredient> ingredient;

         GeneratedStonecuttingRecipeBuilder(Supplier<Ingredient> ingredient) {
            this.ingredient = ingredient;
         }

         private RailwaysRecipeProvider.GeneratedRecipe create(UnaryOperator<SingleItemRecipeBuilder> builder) {
            return RailwaysStandardRecipeGen.this.register(
               consumer -> {
                  SingleItemRecipeBuilder b = builder.apply(
                     SingleItemRecipeBuilder.stonecutting(
                        this.ingredient.get(), RecipeCategory.MISC, GeneratedRecipeBuilder.this.result.get(), GeneratedRecipeBuilder.this.amount
                     )
                  );
                  if (GeneratedRecipeBuilder.this.unlockedBy != null) {
                     b.unlockedBy("has_item", RailwaysStandardRecipeGen.inventoryTrigger(new ItemPredicate[]{GeneratedRecipeBuilder.this.unlockedBy.get()}));
                  }

                  b.save(consumer, GeneratedRecipeBuilder.this.createLocation("stonecutting"));
               }
            );
         }

         private RailwaysRecipeProvider.GeneratedRecipe create() {
            return this.create(b -> b);
         }
      }
   }
}
