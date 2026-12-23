package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockStateGenerator;
import com.github.talrey.createdeco.CreateDecoMod;
import com.github.talrey.createdeco.blocks.ShippingContainerBlock;
import com.github.talrey.createdeco.connected.ShippingContainerCTBehavior;
import com.github.talrey.createdeco.items.ShippingContainerBlockItem;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.advancements.critereon.ItemPredicate.Builder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.apache.commons.lang3.text.WordUtils;

public class ShippingContainers {
   public static BlockBuilder<ShippingContainerBlock, ?> build(CreateRegistrate reg, DyeColor color) {
      String regName = color.getName() + "_shipping_container";
      String visName = WordUtils.capitalizeFully(color.getName().replaceAll("_", " "));
      return (BlockBuilder<ShippingContainerBlock, ?>)((BlockBuilder)((BlockBuilder)((BlockBuilder)reg.block(regName, p -> new ShippingContainerBlock(p, color))
                  .initialProperties(SharedProperties::softMetal)
                  .properties(Properties::requiresCorrectToolForDrops)
                  .properties(p -> p.sound(SoundType.NETHERITE_BLOCK).explosionResistance(1200.0F))
                  .transform(TagGen.pickaxeOnly()))
               .item(ShippingContainerBlockItem::new)
               .build())
            .tag(new TagKey[]{CreateDecoTags.SHIPPING_CONTAINERS})
            .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
            .lang(visName + " Shipping Container")
            .blockstate((ctx, prov) -> BlockStateGenerator.shippingContainer(CreateDecoMod.REGISTRATE, color, ctx, prov))
            .transform(MountedItemStorageType.mountedItemStorage(AllMountedStorageTypes.VAULT)))
         .onRegister(CreateRegistrate.connectedTextures(ShippingContainerCTBehavior::new));
   }

   public static <T extends Block> void recipeCrafting(DyeColor color, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, (ItemLike)ctx.get())
         .pattern("CS")
         .pattern("SB")
         .define('S', AllItems.IRON_SHEET)
         .define('C', DyeItem.byColor(color))
         .define('B', Items.BARREL)
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(new ItemLike[]{AllItems.IRON_SHEET}).build()}))
         .save(prov, color.getName() + "_shipping_container");
   }

   public static <T extends Block> void recipeDyeing(DyeColor color, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, (ItemLike)ctx.get())
         .requires(DyeItem.byColor(color))
         .requires(AllBlocks.ITEM_VAULT.asItem())
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemPredicate[]{Builder.item().of(new ItemLike[]{AllBlocks.ITEM_VAULT.asItem()}).build()}))
         .save(prov, color.getName() + "_shipping_container_from_dyeing_vaults");
   }
}
