package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockStateGenerator;
import com.github.talrey.createdeco.blocks.MeshFenceBlock;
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
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

public class MeshFences {
   public static <T extends Block> void fenceRecipe(String metal, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 16)
         .pattern("psp")
         .pattern("psp")
         .define('p', CreateDecoTags.plate(metal))
         .define('s', Items.STRING)
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(CreateDecoTags.plate(metal)).build()}))
         .save(prov);
   }

   public static BlockBuilder<MeshFenceBlock, ?> build(CreateRegistrate reg, String metal) {
      return ((BlockBuilder)reg.block(metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_mesh_fence", MeshFenceBlock::new)
            .properties(props -> props.strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.CHAIN))
            .addLayer(() -> RenderType::translucent)
            .tag(new TagKey[]{BlockTags.FENCES})
            .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
            .item()
            .tag(new TagKey[]{ItemTags.FENCES})
            .properties(p -> metal.equals("Netherite") ? p.fireResistant() : p)
            .model(
               (ctx, prov) -> prov.singleTexture(
                  ctx.getName(),
                  prov.mcLoc("item/generated"),
                  "layer0",
                  prov.modLoc("block/palettes/chain_link_fence/" + metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_chain_link")
               )
            )
            .build())
         .blockstate((ctx, prov) -> BlockStateGenerator.fence(metal, ctx, prov));
   }
}
