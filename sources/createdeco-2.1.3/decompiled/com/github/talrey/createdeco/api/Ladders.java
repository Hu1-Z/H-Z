package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockStateGenerator;
import com.simibubi.create.content.decoration.MetalLadderBlock;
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
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;

public class Ladders {
   public static BlockBuilder<MetalLadderBlock, ?> build(CreateRegistrate reg, String metal) {
      String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_");
      return (BlockBuilder<MetalLadderBlock, ?>)reg.block(regName + "_ladder", MetalLadderBlock::new)
         .initialProperties(() -> Blocks.LADDER)
         .addLayer(() -> RenderType::cutout)
         .blockstate((ctx, prov) -> BlockStateGenerator.ladder(ctx, prov, regName))
         .properties(p -> p.sound(SoundType.COPPER))
         .tag(new TagKey[]{BlockTags.CLIMBABLE})
         .tag(new TagKey[]{CreateDecoTags.LADDERS})
         .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
         .lang(metal + " Ladder")
         .item()
         .model((ctx, prov) -> prov.blockSprite(ctx::get, prov.modLoc("block/palettes/ladders/ladder_" + regName)))
         .build();
   }

   public static <T extends Block> void recipeStonecutting(Supplier<Item> ingot, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      SingleItemRecipeBuilder.stonecutting(Ingredient.of(new ItemLike[]{(ItemLike)ingot.get()}), RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 2)
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(new ItemLike[]{(ItemLike)ingot.get()}).build()}))
         .save(prov, ctx.getName() + "_from_stonecutting");
   }
}
