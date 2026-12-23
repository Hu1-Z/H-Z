package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockStateGenerator;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.advancements.critereon.ItemPredicate.Builder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SoundType;

public class Bars {
   public static BlockBuilder<IronBarsBlock, ?> build(CreateRegistrate reg, String metal, String suffix, boolean doPost) {
      String base = metal.replace(' ', '_').toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_bars";
      String suf = suffix.equals("") ? "" : "_" + suffix.replace(' ', '_').toLowerCase(Locale.ROOT);
      String post = "block/palettes/metal_bars/" + base + (doPost ? "_post" : "");
      ResourceLocation barTexture;
      ResourceLocation postTexture;
      if (metal.equals("Iron")) {
         barTexture = ResourceLocation.fromNamespaceAndPath("minecraft", "block/iron_bars");
         postTexture = barTexture;
      } else {
         barTexture = ResourceLocation.fromNamespaceAndPath(reg.getModid(), "block/palettes/metal_bars/" + base);
         postTexture = ResourceLocation.fromNamespaceAndPath(reg.getModid(), post);
      }

      ResourceLocation bartex = barTexture;
      ResourceLocation postex = postTexture;
      BlockBuilder<IronBarsBlock, CreateRegistrate> block = (BlockBuilder<IronBarsBlock, CreateRegistrate>)reg.block(base + suf, IronBarsBlock::new)
         .properties(props -> props.noOcclusion().strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK))
         .blockstate((ctx, prov) -> BlockStateGenerator.bar(base, suf, bartex, postex, ctx, prov))
         .addLayer(() -> RenderType::cutoutMipped)
         .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
         .tag(new TagKey[]{CreateDecoTags.BARS})
         .item()
         .model((ctx, prov) -> BlockStateGenerator.barItem(base, suf, bartex, ctx, prov))
         .properties(p -> metal.equals("Netherite") ? p.fireResistant() : p)
         .build();
      if (!suffix.equals("overlay")) {
         block = block.tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag});
      }

      return block;
   }

   public static <T extends Block> void recipeStonecutting(Supplier<Item> ingot, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      SingleItemRecipeBuilder.stonecutting(Ingredient.of(new ItemLike[]{(ItemLike)ingot.get()}), RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 4)
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(new ItemLike[]{(ItemLike)ingot.get()}).build()}))
         .save(prov, ctx.getName() + "_from_stonecutting");
   }

   public static <T extends Block> void recipeCrafting(Supplier<Item> ingot, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 16)
         .pattern("bbb")
         .pattern("bbb")
         .define('b', (ItemLike)ingot.get())
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemLike[]{(ItemLike)ingot.get()}))
         .save(prov, ctx.getName());
   }

   public static <T extends Block> void recipeCraftingPanels(String metal, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 16)
         .pattern("ppp")
         .pattern("ppp")
         .define('p', CreateDecoTags.plate(metal))
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(CreateDecoTags.plate(metal)).build()}))
         .save(prov, ctx.getName());
   }
}
