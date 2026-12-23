package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockStateGenerator;
import com.github.talrey.createdeco.blocks.SupportWedgeBlock;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import java.util.Locale;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.advancements.critereon.ItemPredicate.Builder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

public class Wedges {
   public static BlockBuilder<SupportWedgeBlock, ?> build(CreateRegistrate reg, String metal) {
      String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_support_wedge";
      return ((BlockBuilder)reg.block(regName, SupportWedgeBlock::new)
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
         .tag(new TagKey[]{CreateDecoTags.WEDGES})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
         .blockstate((ctx, prov) -> BlockStateGenerator.supportWedge(reg, metal, ctx, prov))
         .lang(metal + " Support Wedge");
   }

   public static <T extends Block> void recipe(String metal, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 3)
         .pattern(" p")
         .pattern("pp")
         .define('p', CreateDecoTags.plate(metal))
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(CreateDecoTags.plate(metal)).build()}))
         .save(prov);
   }
}
