package com.github.talrey.createdeco;

import com.github.talrey.createdeco.api.Coins;
import com.github.talrey.createdeco.api.CreateDecoTags;
import com.github.talrey.createdeco.items.CoinStackItem;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.tterrag.registrate.util.entry.ItemEntry;
import java.util.HashMap;
import java.util.function.Function;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item.Properties;

public class ItemRegistry {
   public static ItemEntry<Item> ANDESITE_SHEET;
   public static ItemEntry<Item> ZINC_SHEET;
   public static ItemEntry<Item> NETHERITE_SHEET;
   public static ItemEntry<Item> NETHERITE_NUGGET;
   public static ItemEntry<Item> INDUSTRIAL_IRON_NUGGET;
   public static ItemEntry<Item> INDUSTRIAL_IRON_INGOT;
   public static ItemEntry<Item> INDUSTRIAL_IRON_SHEET;
   public static HashMap<String, Function<String, Item>> METAL_TYPES = new HashMap<>();
   public static HashMap<String, Function<String, Item>> COIN_METALS = new HashMap<>();
   public static HashMap<String, ItemEntry<Item>> COINS = new HashMap<>();
   public static HashMap<String, ItemEntry<CoinStackItem>> COINSTACKS = new HashMap<>();

   public static void init() {
      CreateDecoMod.LOGGER.info("Registering items for Create Deco");
      CreateDecoMod.REGISTRATE.defaultCreativeTab("props_tab");
      CreateDecoMod.REGISTRATE.addLang("itemGroup", CreateDecoMod.id("props_tab"), "Create Deco Props");
      CreateDecoMod.REGISTRATE.addLang("itemGroup", CreateDecoMod.id("bricks_tab"), "Create Deco Bricks");
      METAL_TYPES.put("Andesite", str -> (Item)AllItems.ANDESITE_ALLOY.get());
      METAL_TYPES.put("Zinc", str -> (Item)AllItems.ZINC_INGOT.get());
      METAL_TYPES.put("Copper", str -> Items.COPPER_INGOT);
      METAL_TYPES.put("Brass", str -> (Item)AllItems.BRASS_INGOT.get());
      METAL_TYPES.put("Iron", str -> Items.IRON_INGOT);
      METAL_TYPES.put("Industrial Iron", str -> (Item)INDUSTRIAL_IRON_INGOT.get());
      COIN_METALS.put("Zinc", str -> (Item)AllItems.ZINC_INGOT.get());
      COIN_METALS.put("Copper", str -> Items.COPPER_INGOT);
      COIN_METALS.put("Brass", str -> (Item)AllItems.BRASS_INGOT.get());
      COIN_METALS.put("Iron", str -> Items.IRON_INGOT);
      COIN_METALS.put("Industrial Iron", str -> (Item)INDUSTRIAL_IRON_INGOT.get());
      COIN_METALS.put("Gold", str -> Items.GOLD_INGOT);
      COIN_METALS.put("Netherite", str -> Items.NETHERITE_INGOT);
      CreateDecoTags.init();
      registerSheets();
      registerNuggets();
      registerIngots();
      COIN_METALS.forEach(ItemRegistry::registerCoins);
   }

   private static void registerSheets() {
      ANDESITE_SHEET = CreateDecoMod.REGISTRATE
         .item("andesite_sheet", Item::new)
         .tag(new TagKey[]{CreateDecoTags.plate("Andesite")})
         .tag(new TagKey[]{CreateDecoTags.plate()})
         .lang("Andesite Alloy Sheet")
         .register();
      ZINC_SHEET = CreateDecoMod.REGISTRATE
         .item("zinc_sheet", Item::new)
         .tag(new TagKey[]{CreateDecoTags.plate("Zinc")})
         .tag(new TagKey[]{CreateDecoTags.plate()})
         .lang("Zinc Sheet")
         .register();
      INDUSTRIAL_IRON_SHEET = CreateDecoMod.REGISTRATE
         .item("industrial_iron_sheet", Item::new)
         .tag(new TagKey[]{CreateDecoTags.plate("Industrial Iron")})
         .tag(new TagKey[]{CreateDecoTags.plate()})
         .lang("Industrial Iron Sheet")
         .register();
   }

   private static void registerNuggets() {
      NETHERITE_NUGGET = CreateDecoMod.REGISTRATE
         .item("netherite_nugget", Item::new)
         .properties(Properties::fireResistant)
         .tag(new TagKey[]{CreateDecoTags.nugget("Netherite")})
         .tag(new TagKey[]{CreateDecoTags.nugget()})
         .lang("Netherite Nugget")
         .recipe((ctx, prov) -> prov.storage(ctx, RecipeCategory.MISC, () -> Items.NETHERITE_INGOT))
         .register();
      INDUSTRIAL_IRON_NUGGET = CreateDecoMod.REGISTRATE
         .item("industrial_iron_nugget", Item::new)
         .tag(new TagKey[]{CreateDecoTags.nugget("Industrial Iron")})
         .tag(new TagKey[]{CreateDecoTags.nugget()})
         .lang("Industrial Iron Nugget")
         .recipe((ctx, prov) -> prov.storage(ctx, RecipeCategory.MISC, INDUSTRIAL_IRON_INGOT))
         .register();
   }

   private static void registerIngots() {
      INDUSTRIAL_IRON_INGOT = CreateDecoMod.REGISTRATE
         .item("industrial_iron_ingot", Item::new)
         .tag(new TagKey[]{CreateDecoTags.ingot("Industrial Iron")})
         .tag(new TagKey[]{CreateDecoTags.ingot()})
         .lang("Industrial Iron Ingot")
         .recipe((ctx, prov) -> prov.storage(ctx, RecipeCategory.MISC, AllBlocks.INDUSTRIAL_IRON_BLOCK))
         .register();
   }

   private static void registerCoins(String metal, Function<String, Item> getter) {
      if (!metal.equals("Andesite")) {
         COINS.put(metal, Coins.buildCoinItem(CreateDecoMod.REGISTRATE, () -> (Item)COINSTACKS.get(metal).get(), metal).register());
         COINSTACKS.put(metal, Coins.buildCoinStackItem(CreateDecoMod.REGISTRATE, () -> (Item)COINS.get(metal).get(), metal).register());
      }
   }
}
