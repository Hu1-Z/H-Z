package dev.lopyluna.dndesires.register;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.logistics.box.PackageStyles;
import com.simibubi.create.content.logistics.box.PackageStyles.PackageStyle;
import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import dev.lopyluna.dndesires.DnDesires;
import dev.lopyluna.dndesires.content.items.MilkshakeItem;
import dev.lopyluna.dndesires.content.items.gatling_breaker.GatlingBreakerItem;
import dev.lopyluna.dndesires.content.items.handheld_drill.HandheldDrillItem;
import dev.lopyluna.dndesires.content.items.handheld_saw.HandheldSawItem;
import dev.lopyluna.dndesires.content.items.packages.BurstPackageItem;
import dev.lopyluna.dndesires.register.helpers.ItemTransgender;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.common.Tags.Items;

public class DesiresItems {
   public static final ItemEntry<MilkshakeItem> CHOCOLATE_MILKSHAKE = milkshake(
         "Chocolate Milkshake", () -> new MobEffectInstance(MobEffects.HEALTH_BOOST, 4800, 1, false, false, false)
      )
      .register();
   public static final ItemEntry<MilkshakeItem> VANILLA_MILKSHAKE = milkshake(
         "Vanilla Milkshake", () -> new MobEffectInstance(MobEffects.SATURATION, 200, 0, false, false, false)
      )
      .register();
   public static final ItemEntry<MilkshakeItem> STRAWBERRY_MILKSHAKE = milkshake(
         "Strawberry Milkshake", () -> new MobEffectInstance(MobEffects.REGENERATION, 600, 1, false, false, false)
      )
      .register();
   public static final ItemEntry<MilkshakeItem> GLOWBERRY_MILKSHAKE = milkshake(
         "Glowberry Milkshake", () -> new MobEffectInstance(MobEffects.NIGHT_VISION, 12000, 0, false, false, false)
      )
      .register();
   public static final ItemEntry<MilkshakeItem> PUMPKIN_MILKSHAKE = milkshake(
         "Pumpkin Milkshake", () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1, false, false, false)
      )
      .register();
   public static final ItemEntry<HandheldSawItem> HANDHELD_SAW = DnDesires.REG
      .item("handheld_saw", p -> new HandheldSawItem(Tiers.DIAMOND, p))
      .properties(p -> p.attributes(AxeItem.createAttributes(Tiers.DIAMOND, 1.0F, 1.0F)))
      .model(AssetLookup.itemModelWithPartials())
      .recipe(
         (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
            .pattern("AGS")
            .pattern("CSS")
            .define('A', AllItems.ANDESITE_ALLOY)
            .define('G', (ItemLike)AllBlocks.COGWHEEL.get())
            .define('C', (ItemLike)AllBlocks.ANDESITE_CASING.get())
            .define('S', DesiresTags.commonItemTag("plates/iron"))
            .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
            .save(p, DnDesires.loc("crafting/" + c.getName()))
      )
      .tag(
         new TagKey[]{
            ItemTags.MINING_ENCHANTABLE, ItemTags.MINING_LOOT_ENCHANTABLE, ItemTags.DURABILITY_ENCHANTABLE, ItemTags.BREAKS_DECORATED_POTS, Items.TOOLS
         }
      )
      .register();
   public static final ItemEntry<HandheldDrillItem> HANDHELD_DRILL = DnDesires.REG
      .item("handheld_drill", p -> new HandheldDrillItem(Tiers.DIAMOND, p))
      .properties(p -> p.attributes(PickaxeItem.createAttributes(Tiers.DIAMOND, 1.0F, 1.0F)))
      .model(AssetLookup.itemModelWithPartials())
      .recipe(
         (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
            .pattern("BGA")
            .pattern("CA ")
            .define('A', AllItems.ANDESITE_ALLOY)
            .define('B', DesiresTags.commonItemTag("ingots/brass"))
            .define('G', (ItemLike)AllBlocks.COGWHEEL.get())
            .define('C', (ItemLike)AllBlocks.BRASS_CASING.get())
            .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
            .save(p, DnDesires.loc("crafting/" + c.getName()))
      )
      .tag(
         new TagKey[]{
            ItemTags.MINING_ENCHANTABLE, ItemTags.MINING_LOOT_ENCHANTABLE, ItemTags.DURABILITY_ENCHANTABLE, ItemTags.BREAKS_DECORATED_POTS, Items.TOOLS
         }
      )
      .register();
   public static final ItemEntry<Item> BURNER_STOCK = DnDesires.REG
      .item("burner", Item::new)
      .recipe(
         (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
            .pattern("AB")
            .pattern("BA")
            .define('A', net.minecraft.world.item.Items.NETHERITE_SCRAP)
            .define('B', DesiresTags.commonItemTag("ingots/zinc"))
            .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
            .save(p, DnDesires.loc("crafting/" + c.getName()))
      )
      .lang("Burner Stock")
      .register();
   public static final ItemEntry<GatlingBreakerItem> GATLING_BREAKER = DnDesires.REG
      .item("gatling_breaker", GatlingBreakerItem::new)
      .properties(p -> p.rarity(Rarity.UNCOMMON))
      .tag(
         new TagKey[]{
            ItemTags.MINING_ENCHANTABLE, ItemTags.MINING_LOOT_ENCHANTABLE, ItemTags.DURABILITY_ENCHANTABLE, ItemTags.BREAKS_DECORATED_POTS, Items.TOOLS
         }
      )
      .lang("Gatling Breaker")
      .model(AssetLookup.itemModelWithPartials())
      .register();
   public static final ItemEntry<Item> GOLDEN_WHISK = DnDesires.REG
      .item("gold_whisk", Item::new)
      .model(
         (c, p) -> ((ItemModelBuilder)p.withExistingParent(c.getId().getPath(), ResourceLocation.withDefaultNamespace("item/generated")))
            .texture("layer0", DnDesires.loc("item/" + c.getId().getPath()))
      )
      .recipe(
         (c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)c.get(), 1)
            .pattern(" A ")
            .pattern("GAG")
            .pattern("GGG")
            .define('A', AllItems.ANDESITE_ALLOY)
            .define('G', DesiresTags.commonItemTag("plates/gold"))
            .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
            .save(p, DnDesires.loc("crafting/" + c.getName()))
      )
      .lang("Golden Whisk")
      .register();
   public static final ItemEntry<Item> LAPIS_LAZULI_SHARD = DnDesires.REG
      .item("lapis_lazuli_shard", Item::new)
      .model(
         (c, p) -> ((ItemModelBuilder)p.withExistingParent(c.getId().getPath(), ResourceLocation.withDefaultNamespace("item/generated")))
            .texture("layer0", DnDesires.loc("item/" + c.getId().getPath()))
      )
      .tag(new TagKey[]{DesiresTags.commonItemTag("nuggets/lapis"), DesiresTags.commonItemTag("nuggets")})
      .recipe(
         (c, p) -> {
            Item output = net.minecraft.world.item.Items.LAPIS_LAZULI;
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, output, 1)
               .pattern("CC")
               .pattern("CC")
               .define('C', (ItemLike)c.get())
               .unlockedBy("has_" + getItemName(output), RegistrateRecipeProvider.has(output))
               .save(p, DnDesires.loc("crafting/" + getItemName(output) + "_from_" + c.getName()));
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)c.get(), 8)
               .requires(output)
               .requires(output)
               .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName() + "_from_" + getItemName(output)));
         }
      )
      .register();
   public static final ItemEntry<Item> DIAMOND_SHARD = DnDesires.REG
      .item("diamond_shard", Item::new)
      .model(
         (c, p) -> ((ItemModelBuilder)p.withExistingParent(c.getId().getPath(), ResourceLocation.withDefaultNamespace("item/generated")))
            .texture("layer0", DnDesires.loc("item/" + c.getId().getPath()))
      )
      .tag(new TagKey[]{DesiresTags.commonItemTag("nuggets/diamond"), DesiresTags.commonItemTag("nuggets")})
      .recipe(
         (c, p) -> {
            Item output = net.minecraft.world.item.Items.DIAMOND;
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, output, 1)
               .pattern("CC")
               .pattern("CC")
               .define('C', (ItemLike)c.get())
               .unlockedBy("has_" + getItemName(output), RegistrateRecipeProvider.has(output))
               .save(p, DnDesires.loc("crafting/" + getItemName(output) + "_from_" + c.getName()));
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)c.get(), 4)
               .requires(output)
               .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName() + "_from_" + getItemName(output)));
         }
      )
      .register();
   public static final ItemEntry<Item> COAL_PIECE = DnDesires.REG
      .item("coal_piece", Item::new)
      .model(
         (c, p) -> ((ItemModelBuilder)p.withExistingParent(c.getId().getPath(), ResourceLocation.withDefaultNamespace("item/generated")))
            .texture("layer0", DnDesires.loc("item/" + c.getId().getPath()))
      )
      .tag(new TagKey[]{DesiresTags.commonItemTag("nuggets/coal"), DesiresTags.commonItemTag("nuggets")})
      .recipe(
         (c, p) -> {
            Item output = net.minecraft.world.item.Items.COAL;
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, output, 1)
               .requires((ItemLike)c.get())
               .requires((ItemLike)c.get())
               .requires((ItemLike)c.get())
               .requires((ItemLike)c.get())
               .requires((ItemLike)c.get())
               .requires((ItemLike)c.get())
               .requires((ItemLike)c.get())
               .requires((ItemLike)c.get())
               .unlockedBy("has_" + getItemName(output), RegistrateRecipeProvider.has(output))
               .save(p, DnDesires.loc("crafting/" + getItemName(output) + "_from_" + c.getName()));
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, (ItemLike)c.get(), 8)
               .requires(output)
               .unlockedBy("has_" + c.getName(), RegistrateRecipeProvider.has((ItemLike)c.get()))
               .save(p, DnDesires.loc("crafting/" + c.getName() + "_from_" + getItemName(output)));
         }
      )
      .burnTime(200)
      .register();

   public static ItemBuilder<MilkshakeItem, CreateRegistrate> milkshake(String name, Supplier<MobEffectInstance> effectIn) {
      String id = name.toLowerCase().replace(" ", "_");
      return DnDesires.REG
         .item(id, MilkshakeItem::new)
         .tag(new TagKey[]{AllItemTags.UPRIGHT_ON_BELT.tag})
         .properties(p -> p.stacksTo(16).food(new Builder().nutrition(12).saturationModifier(1.2F).alwaysEdible().effect(effectIn, 1.0F).build()))
         .lang(name);
   }

   protected static String getItemName(ItemLike pItemLike) {
      return BuiltInRegistries.ITEM.getKey(pItemLike.asItem()).getPath();
   }

   public static void register() {
   }

   static {
      List<PackageStyle> styles = PackageStyles.STYLES;
      boolean rareCreated = false;
      boolean normalCreated = false;

      for (PackageStyle style : styles) {
         ItemBuilder<BurstPackageItem, CreateRegistrate> packageItem = ItemTransgender.burstPackageItem(style);
         if (rareCreated && style.rare() || normalCreated && !style.rare()) {
            packageItem.setData(ProviderType.LANG, NonNullBiConsumer.noop());
         }

         rareCreated |= style.rare();
         normalCreated |= !style.rare();
         packageItem.register();
      }
   }
}
