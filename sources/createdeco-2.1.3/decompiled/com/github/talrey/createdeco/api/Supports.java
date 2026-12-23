package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockStateGenerator;
import com.github.talrey.createdeco.blocks.SupportBlock;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

public class Supports {
   public static BlockBuilder<SupportBlock, ?> build(CreateRegistrate reg, String metal) {
      String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_support";
      return ((BlockBuilder)reg.block(regName, SupportBlock::new)
            .properties(
               props -> props.strength(5.0F, 6.0F)
                  .requiresCorrectToolForDrops()
                  .sound(SoundType.NETHERITE_BLOCK)
                  .noOcclusion()
                  .isViewBlocking((a, b, c) -> false)
                  .isSuffocating((a, b, c) -> false)
            )
            .addLayer(() -> RenderType::translucent)
            .item()
            .build())
         .tag(new TagKey[]{CreateDecoTags.SUPPORTS})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
         .blockstate((ctx, prov) -> BlockStateGenerator.support(reg, metal, ctx, prov))
         .lang(metal + " Support");
   }

   public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateRecipeProvider> recipe(Supplier<Item> ingot) {
      return (ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 4)
         .pattern(" b ")
         .pattern("b b")
         .pattern(" b ")
         .define('b', (ItemLike)ingot.get())
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemLike[]{(ItemLike)ingot.get()}))
         .save(prov);
   }
}
