package net.mehvahdjukaar.supplementaries.common.items.crafting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.misc.HolderRef;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.items.AntiqueInkItem;
import net.mehvahdjukaar.supplementaries.common.items.BambooSpikesTippedItem;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.common.items.components.ConfettiColors;
import net.mehvahdjukaar.supplementaries.common.utils.SoapWashableHelper;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.armortrim.TrimPatterns;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.level.block.entity.BannerPatternLayers.Layer;

public class SpecialRecipeDisplays {
   private static List<RecipeHolder<? extends CraftingRecipe>> createAntiqueMapRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "supplementaries.antique_map";
      ItemStack stack = new ItemStack(Items.FILLED_MAP);
      stack.set(DataComponents.ITEM_NAME, Component.translatable("filled_map.antique"));
      AntiqueInkItem.setAntiqueInk(stack, true);
      Ingredient ink = Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)ModRegistry.ANTIQUE_INK.get())});
      Ingredient map = Ingredient.of(new ItemStack[]{new ItemStack(Items.FILLED_MAP)});
      NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{map, ink});
      ResourceLocation id = Supplementaries.res("antique_map_create_display");
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.MISC, stack, inputs);
      recipes.add(new RecipeHolder(id, recipe));
      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createAntiqueBookRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "supplementaries.antique_book";
      ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
      AntiqueInkItem.setAntiqueInk(stack, true);
      Ingredient ink = Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)ModRegistry.ANTIQUE_INK.get())});
      Ingredient map = Ingredient.of(new ItemStack[]{new ItemStack(Items.WRITTEN_BOOK)});
      NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{map, ink});
      ResourceLocation id = Supplementaries.res("/antique_book_create_display");
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.MISC, stack, inputs);
      recipes.add(new RecipeHolder(id, recipe));
      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createRopeArrowCreateRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "supplementaries.rope_arrow";
      ItemStack ropeArrow = new ItemStack((ItemLike)ModRegistry.ROPE_ARROW_ITEM.get());
      ropeArrow.setDamageValue(ropeArrow.getMaxDamage() - 4);
      Ingredient arrow = Ingredient.of(new ItemStack[]{new ItemStack(Items.ARROW)});
      Ingredient rope = Ingredient.of(ModTags.ROPES);
      NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{arrow, rope, rope, rope, rope});
      ResourceLocation id = Supplementaries.res("/rope_arrow_create_display");
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.EQUIPMENT, ropeArrow, inputs);
      recipes.add(new RecipeHolder(id, recipe));
      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createRopeArrowAddRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "supplementaries.rope_arrow_add";
      ItemStack ropeArrow = new ItemStack((ItemLike)ModRegistry.ROPE_ARROW_ITEM.get());
      ItemStack ropeArrow2 = ropeArrow.copy();
      ropeArrow2.setDamageValue(8);
      Ingredient arrow = Ingredient.of(new ItemStack[]{ropeArrow2});
      Ingredient rope = Ingredient.of(ModTags.ROPES);
      NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{rope, rope, rope, rope, arrow, rope, rope, rope, rope});
      ResourceLocation id = Supplementaries.res("/rope_arrow_add_display");
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.EQUIPMENT, ropeArrow, inputs);
      recipes.add(new RecipeHolder(id, recipe));
      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createSoapCleanRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "supplementaries.soap";

      for (String k : BlocksColorAPI.getBlockKeys()) {
         Item out = BlocksColorAPI.getColoredItem(k, null);
         if (out != null && SoapWashableHelper.canCleanColor(out)) {
            HolderSet<Item> n = BlocksColorAPI.getItemHolderSet(k);
            if (n != null) {
               Ingredient ing = (Ingredient)n.unwrap().map(Ingredient::of, l -> Ingredient.of(l.stream().map(Holder::value).map(Item::getDefaultInstance)));
               NonNullList<Ingredient> inputs = NonNullList.of(
                  Ingredient.EMPTY, new Ingredient[]{ing, Ingredient.of(new ItemLike[]{(ItemLike)ModRegistry.SOAP.get()})}
               );
               ItemStack output = out.getDefaultInstance();
               ResourceLocation id = Supplementaries.res("/soap_clean_" + k.replace(":", "_"));
               ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.MISC, output, inputs);
               recipes.add(new RecipeHolder(id, recipe));
            }
         }
      }

      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createTrappedPresentRecipes() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "supplementaries.trapped_presents";

      for (DyeColor color : DyeColor.values()) {
         Ingredient baseShulkerIngredient = Ingredient.of(new ItemLike[]{(ItemLike)ModRegistry.PRESENTS.get(color).get()});
         ItemStack output = ModRegistry.TRAPPED_PRESENTS.get(color).get().asItem().getDefaultInstance();
         NonNullList<Ingredient> inputs = NonNullList.of(
            Ingredient.EMPTY, new Ingredient[]{baseShulkerIngredient, Ingredient.of(new ItemLike[]{Items.TRIPWIRE_HOOK})}
         );
         ResourceLocation id = Supplementaries.res("/trapped_present_" + color.getName() + "_display");
         ShapelessRecipe shapelessRecipe = new ShapelessRecipe(group, CraftingBookCategory.BUILDING, output, inputs);
         recipes.add(new RecipeHolder(id, shapelessRecipe));
      }

      Ingredient ingredients = Ingredient.of(new ItemLike[]{(ItemLike)ModRegistry.PRESENTS.get(null).get()});
      ItemStack output = ModRegistry.TRAPPED_PRESENTS.get(null).get().asItem().getDefaultInstance();
      NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{ingredients, Ingredient.of(new ItemLike[]{Items.TRIPWIRE_HOOK})});
      ResourceLocation id = Supplementaries.res("trapped_present_display");
      ShapelessRecipe shapelessRecipe = new ShapelessRecipe(group, CraftingBookCategory.BUILDING, output, inputs);
      recipes.add(new RecipeHolder(id, shapelessRecipe));
      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createPresentColoringRecipes() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "presents";
      Ingredient ingredients = Ingredient.of(new ItemLike[]{(ItemLike)ModRegistry.PRESENTS.get(null).get()});

      for (DyeColor color : DyeColor.values()) {
         DyeItem dye = DyeItem.byColor(color);
         ItemStack output = ModRegistry.PRESENTS.get(color).get().asItem().getDefaultInstance();
         NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{ingredients, Ingredient.of(new ItemLike[]{dye})});
         ResourceLocation id = Supplementaries.res("/present_" + color.getName() + "_display");
         ShapelessRecipe shapelessRecipe = new ShapelessRecipe(group, CraftingBookCategory.BUILDING, output, inputs);
         recipes.add(new RecipeHolder(id, shapelessRecipe));
      }

      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createSackColoringRecipes() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "sacks";
      Ingredient ingredients = Ingredient.of(new ItemLike[]{(ItemLike)ModRegistry.SACK.get()});

      for (DyeColor color : DyeColor.values()) {
         DyeItem dye = DyeItem.byColor(color);
         Item output = BlocksColorAPI.changeColor(ModRegistry.SACK.get().asItem(), color);
         if (output == null) {
            break;
         }

         NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{ingredients, Ingredient.of(new ItemLike[]{dye})});
         ResourceLocation id = Supplementaries.res("/sack_" + color.getName() + "_display");
         ShapelessRecipe shapelessRecipe = new ShapelessRecipe(group, CraftingBookCategory.BUILDING, output.getDefaultInstance(), inputs);
         recipes.add(new RecipeHolder(id, shapelessRecipe));
      }

      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createConfettiDye() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "confetti_dye";
      Ingredient ingredients = Ingredient.of(new ItemLike[]{(ItemLike)ModRegistry.CONFETTI_POPPER.get()});

      for (DyeColor color : DyeColor.values()) {
         DyeItem dye = DyeItem.byColor(color);
         ItemStack output = ModRegistry.CONFETTI_POPPER.get().getDefaultInstance();
         output.set(ModComponents.CONFETTI_COLORS.get(), ConfettiColors.of(dye.getDyeColor().getTextureDiffuseColor()));
         NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{ingredients, Ingredient.of(new ItemLike[]{dye})});
         ResourceLocation id = Supplementaries.res("/confetti_" + color.getName() + "_display");
         ShapelessRecipe shapelessRecipe = new ShapelessRecipe(group, CraftingBookCategory.MISC, output, inputs);
         recipes.add(new RecipeHolder(id, shapelessRecipe));
      }

      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createItemLoreRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "item_lore";
      ItemStack output = new ItemStack(Items.SLIME_BALL);
      ItemStack tag = new ItemStack(Items.NAME_TAG);
      MutableComponent c = Component.literal("Ew sticky!");
      tag.set(DataComponents.ITEM_NAME, c);
      output.set(DataComponents.LORE, new ItemLore(List.of(c)));
      NonNullList<Ingredient> inputs = NonNullList.of(
         Ingredient.EMPTY, new Ingredient[]{Ingredient.of(new ItemLike[]{Items.SLIME_BALL}), Ingredient.of(new ItemStack[]{tag})}
      );
      ResourceLocation id = Supplementaries.res("/item_lore_display");
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.MISC, output, inputs);
      recipes.add(new RecipeHolder(id, recipe));
      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createRemoveLoreRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "remove_lore";
      ItemStack output = new ItemStack(Items.COCOA_BEANS);
      ItemStack soap = new ItemStack((ItemLike)ModRegistry.SOAP.get());
      MutableComponent c = Component.literal("Stinky!");
      ItemStack input = output.copy();
      input.set(DataComponents.LORE, new ItemLore(List.of(c)));
      NonNullList<Ingredient> inputs = NonNullList.of(
         Ingredient.EMPTY, new Ingredient[]{Ingredient.of(new ItemStack[]{input}), Ingredient.of(new ItemStack[]{soap})}
      );
      ResourceLocation id = Supplementaries.res("/remove_lore_display");
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.MISC, output, inputs);
      recipes.add(new RecipeHolder(id, recipe));
      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createRemoveTrimRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "remove_trim";
      ItemStack output = new ItemStack(Items.IRON_CHESTPLATE);
      ItemStack input = output.copy();
      RegistryAccess reg = Utils.hackyGetRegistryAccess();
      input.set(DataComponents.TRIM, new ArmorTrim(HolderRef.of(TrimMaterials.GOLD).getHolder(reg), HolderRef.of(TrimPatterns.SENTRY).getHolder(reg)));
      NonNullList<Ingredient> inputs = NonNullList.of(
         Ingredient.EMPTY, new Ingredient[]{Ingredient.of(new ItemStack[]{input}), Ingredient.of(new ItemLike[]{(ItemLike)ModRegistry.SOAP.get()})}
      );
      ResourceLocation id = Supplementaries.res("/remove_trim_display");
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.MISC, output, inputs);
      recipes.add(new RecipeHolder(id, recipe));
      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createSusRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "sus_crafting";
      Map<Block, Block> blocks = new HashMap<>();
      if (CommonConfigs.Tweaks.SUS_RECIPES.get()) {
         blocks.put(Blocks.SAND, Blocks.SUSPICIOUS_SAND);
         blocks.put(Blocks.GRAVEL, Blocks.SUSPICIOUS_GRAVEL);
         if (CommonConfigs.Building.GRAVEL_BRICKS_ENABLED.get()) {
            blocks.put(ModRegistry.GRAVEL_BRICKS.get(), ModRegistry.SUS_GRAVEL_BRICKS.get());
         }
      }

      ItemStack content = Items.GOLD_INGOT.getDefaultInstance();
      content.set(DataComponents.ITEM_NAME, Component.literal("Precious Item"));

      for (Entry<Block, Block> e : blocks.entrySet()) {
         ItemStack output = new ItemStack((ItemLike)e.getValue());
         ItemStack input = new ItemStack((ItemLike)e.getKey());
         NonNullList<Ingredient> inputs = NonNullList.of(
            Ingredient.EMPTY, new Ingredient[]{Ingredient.of(new ItemStack[]{input}), Ingredient.of(new ItemStack[]{content})}
         );
         ResourceLocation id = Supplementaries.res("/" + Utils.getID(output.getItem()).getPath());
         ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.MISC, output, inputs);
         recipes.add(new RecipeHolder(id, recipe));
      }

      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createBubbleBlowerChargeRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "bubble_blower";
      ItemStack ropeArrow = new ItemStack((ItemLike)ModRegistry.BUBBLE_BLOWER.get());
      ItemStack empty = ropeArrow.copy();
      empty.setDamageValue(empty.getMaxDamage());
      Ingredient base = Ingredient.of(new ItemStack[]{empty});
      Ingredient soap = Ingredient.of(new ItemLike[]{(ItemLike)ModRegistry.SOAP.get()});
      NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{base, soap});
      ResourceLocation id = Supplementaries.res("/bubble_blower_charge_display");
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.MISC, ropeArrow, inputs);
      recipes.add(new RecipeHolder(id, recipe));
      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createSafeRecipe() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "safe";
      ItemStack safe = new ItemStack((ItemLike)ModRegistry.SAFE.get());
      Ingredient base = Ingredient.of(ModTags.SHULKER_BOXES);
      Ingredient ingot = Ingredient.of(new ItemLike[]{Items.NETHERITE_INGOT});
      NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{base, ingot});
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.MISC, safe, inputs);
      recipes.add(new RecipeHolder(Supplementaries.res("/safe_display"), recipe));
      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createTippedBambooSpikesRecipes() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "tipped_spikes";

      for (Reference<Potion> potionType : BuiltInRegistries.POTION.holders().toList()) {
         if (!((Potion)potionType.value()).getEffects().isEmpty() && BambooSpikesTippedItem.isPotionValid(new PotionContents(potionType))) {
            recipes.add(makeSpikeRecipe(potionType, group));
         }
      }

      return recipes;
   }

   private static RecipeHolder<ShapelessRecipe> makeSpikeRecipe(Holder<Potion> potionType, String group) {
      ItemStack spikes = ModRegistry.BAMBOO_SPIKES_ITEM.get().getDefaultInstance();
      ItemStack lingeringPotion = PotionContents.createItemStack(Items.LINGERING_POTION, potionType);
      Ingredient spikeIngredient = Ingredient.of(new ItemStack[]{spikes});
      Ingredient potionIngredient = Ingredient.of(new ItemStack[]{lingeringPotion});
      NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{spikeIngredient, potionIngredient});
      ItemStack output = BambooSpikesTippedItem.createItemStack(potionType);
      ResourceLocation id = Supplementaries.res("/" + Potion.getName(Optional.of(potionType), "tipped_spikes_display."));
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.BUILDING, output, inputs);
      return new RecipeHolder(id, recipe);
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createFlagFromBanner() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "flag_from_banner";

      for (DyeColor color : DyeColor.values()) {
         ItemStack banner = new ItemStack(BannerBlock.byColor(color).asItem());
         ItemStack fullFlag = new ItemStack((ItemLike)ModRegistry.FLAGS.get(color).get());
         BannerPatternLayers patterns = new BannerPatternLayers(
            List.of(
               new Layer(HolderRef.of(BannerPatterns.BASE).getHolder(Utils.hackyGetRegistryAccess()), color == DyeColor.WHITE ? DyeColor.BLACK : DyeColor.WHITE)
            )
         );
         banner.set(DataComponents.BANNER_PATTERNS, patterns);
         fullFlag.set(DataComponents.BANNER_PATTERNS, patterns);
         Ingredient emptyFlag = Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)ModRegistry.FLAGS.get(color).get())});
         NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{emptyFlag, Ingredient.of(new ItemStack[]{banner})});
         ResourceLocation id = Supplementaries.res("/flag_from_banner_display_" + color.getName());
         ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.BUILDING, fullFlag, inputs);
         recipes.add(new RecipeHolder(id, recipe));
      }

      return recipes;
   }

   private static List<RecipeHolder<? extends CraftingRecipe>> createBlackboardDuplicate() {
      List<RecipeHolder<? extends CraftingRecipe>> recipes = new ArrayList<>();
      String group = "supplementaries.blackboard_duplicate";
      ItemStack blackboard = getTroll();
      Ingredient emptyBoard = Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)ModRegistry.BLACKBOARD_ITEM.get())});
      Ingredient fullBoard = Ingredient.of(new ItemStack[]{blackboard});
      NonNullList<Ingredient> inputs = NonNullList.of(Ingredient.EMPTY, new Ingredient[]{emptyBoard, fullBoard});
      ResourceLocation id = Supplementaries.res("/blackboard_duplicate_display");
      ShapelessRecipe recipe = new ShapelessRecipe(group, CraftingBookCategory.BUILDING, blackboard, inputs);
      recipes.add(new RecipeHolder(id, recipe));
      return recipes;
   }

   private static ItemStack getTroll() {
      ItemStack blackboard = new ItemStack((ItemLike)ModRegistry.BLACKBOARD_ITEM.get());
      new CompoundTag();
      byte[][] pixels = new byte[][]{
         {0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0},
         {0, 0, 0, 1, 1, 0, 0, 1, 1, 1, 1, 0, 0, 0, 1, 0},
         {0, 0, 1, 0, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 1, 0},
         {0, 0, 1, 0, 0, 1, 1, 1, 0, 1, 1, 1, 0, 0, 1, 0},
         {0, 0, 1, 0, 0, 1, 1, 0, 1, 1, 0, 1, 0, 0, 1, 0},
         {0, 0, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 1, 0},
         {0, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 0},
         {0, 0, 1, 0, 0, 1, 0, 0, 0, 1, 1, 1, 0, 1, 0, 0},
         {0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0, 1, 0, 1, 0, 0},
         {0, 0, 1, 0, 0, 1, 1, 0, 1, 0, 1, 0, 0, 1, 0, 0},
         {0, 0, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0, 1, 0, 0, 0},
         {0, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 1, 0, 0, 0},
         {0, 0, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 0, 0, 0, 0},
         {0, 0, 0, 1, 1, 0, 0, 1, 1, 0, 1, 0, 0, 0, 0, 0},
         {0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0},
         {0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0}
      };
      blackboard.set(ModComponents.BLACKBOARD.get(), new BlackboardData(pixels, false, false));
      return blackboard;
   }

   private static ItemStack getSans() {
      ItemStack blackboard = new ItemStack((ItemLike)ModRegistry.BLACKBOARD_ITEM.get());
      new CompoundTag();
      byte[][] pixels = new byte[][]{
         {0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 1, 0, 0, 0},
         {0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0, 1, 0, 0},
         {0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0},
         {0, 0, 1, 0, 0, 0, 1, 1, 1, 0, 1, 1, 0, 0, 1, 0},
         {0, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0, 1, 0, 0, 1, 0},
         {0, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0, 1, 1, 1, 0, 1},
         {0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1},
         {0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 1, 0, 1},
         {0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1, 0, 1},
         {0, 1, 0, 0, 0, 0, 0, 3, 0, 0, 0, 1, 1, 1, 0, 1},
         {0, 1, 0, 0, 0, 3, 3, 3, 3, 0, 0, 1, 0, 1, 0, 1},
         {0, 1, 0, 0, 3, 0, 3, 0, 3, 0, 0, 1, 1, 0, 1, 0},
         {0, 0, 1, 0, 0, 0, 3, 3, 3, 0, 1, 1, 0, 0, 1, 0},
         {0, 0, 1, 0, 0, 0, 0, 3, 0, 0, 0, 0, 0, 1, 0, 0},
         {0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0, 1, 0, 0},
         {0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 1, 0, 0, 0}
      };
      blackboard.set(ModComponents.BLACKBOARD.get(), new BlackboardData(pixels, false, false));
      return blackboard;
   }

   public static void registerCraftingRecipes(RecipeSpecialDisplayOutput<CraftingRecipe> registry) {
      for (RecipeBookCategories c : (List)RecipeBookCategories.AGGREGATE_CATEGORIES.get(RecipeBookCategories.CRAFTING_SEARCH)) {
         registerRecipes(c, registry);
      }
   }

   public static void registerRecipes(RecipeBookCategories category, RecipeSpecialDisplayOutput<CraftingRecipe> registry) {
      if (category == RecipeBookCategories.CRAFTING_MISC) {
         registry.add("bamboo_spikes_tipped", SpecialRecipeDisplays::createTippedBambooSpikesRecipes);
         registry.add("flags/flag_from_banner", SpecialRecipeDisplays::createFlagFromBanner);
         registry.add("safe", SpecialRecipeDisplays::createSafeRecipe);
         registry.add("antique_map", SpecialRecipeDisplays::createAntiqueMapRecipe);
         registry.add("antique_book", SpecialRecipeDisplays::createAntiqueBookRecipe);
         registry.add("suppsquared:sack_dye", SpecialRecipeDisplays::createSackColoringRecipes);
         registry.add("item_lore", SpecialRecipeDisplays::createItemLoreRecipe);
         registry.add("item_lore_clear", SpecialRecipeDisplays::createRemoveLoreRecipe);
         registry.add("soap/clear", SpecialRecipeDisplays::createSoapCleanRecipe);
         registry.add("soap/clear", SpecialRecipeDisplays::createRemoveTrimRecipe);
         registry.add("present_dye", SpecialRecipeDisplays::createPresentColoringRecipes);
         registry.add("trapped_present", SpecialRecipeDisplays::createTrappedPresentRecipes);
         registry.add("sus_crafting", SpecialRecipeDisplays::createSusRecipe);
         registry.add("confetti_popper_dye", SpecialRecipeDisplays::createConfettiDye);
      } else if (category == RecipeBookCategories.CRAFTING_BUILDING_BLOCKS) {
         registry.add("blackboard_duplicate", SpecialRecipeDisplays::createBlackboardDuplicate);
      } else if (category == RecipeBookCategories.CRAFTING_EQUIPMENT) {
         registry.add("rope_arrow_create", SpecialRecipeDisplays::createRopeArrowCreateRecipe);
         registry.add("rope_arrow_add", SpecialRecipeDisplays::createRopeArrowAddRecipe);
         registry.add("bubble_blower_charge", SpecialRecipeDisplays::createBubbleBlowerChargeRecipe);
      }
   }
}
