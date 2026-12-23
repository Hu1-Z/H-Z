package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockStateGenerator;
import com.github.talrey.createdeco.connected.SpriteShifts;
import com.simibubi.create.content.decoration.palettes.ConnectedPillarBlock;
import com.simibubi.create.foundation.block.connected.RotatedPillarCTBehaviour;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import java.util.Locale;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.advancements.critereon.ItemPredicate.Builder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

public class SheetMetal {
   public static BlockBuilder<ConnectedPillarBlock, ?> buildBlock(CreateRegistrate reg, String metal) {
      String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_sheet_metal";
      return (BlockBuilder<ConnectedPillarBlock, ?>)((BlockBuilder)reg.block(regName, ConnectedPillarBlock::new)
            .properties(props -> props.strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK))
            .item()
            .build())
         .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
         .blockstate((ctx, prov) -> BlockStateGenerator.sheetMetal(metal, ctx, prov))
         .lang(metal + " Sheet Metal")
         .onRegister(CreateRegistrate.connectedTextures(() -> new RotatedPillarCTBehaviour(SpriteShifts.SHEET_METAL_SIDES.get(metal), null)));
   }

   public static <T extends Block> void recipeCrafting(String metal, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 4)
         .pattern("mm")
         .pattern("mm")
         .define('m', CreateDecoTags.plate(metal))
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(CreateDecoTags.plate(metal)).build()}))
         .save(prov);
   }
}
