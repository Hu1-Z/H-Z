package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.BlockStateGenerator;
import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.github.talrey.createdeco.blocks.CatwalkRailingBlock;
import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import com.github.talrey.createdeco.connected.CatwalkCTBehaviour;
import com.github.talrey.createdeco.connected.SpriteShifts;
import com.github.talrey.createdeco.items.CatwalkBlockItem;
import com.github.talrey.createdeco.items.CatwalkStairBlockItem;
import com.github.talrey.createdeco.items.RailingBlockItem;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class Catwalks {
   public static BlockBuilder<CatwalkBlock, ?> build(CreateRegistrate reg, String metal) {
      return (BlockBuilder<CatwalkBlock, ?>)((BlockBuilder)reg.block(metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_catwalk", CatwalkBlock::new)
            .properties(props -> props.strength(5.0F, 6.0F).requiresCorrectToolForDrops().noOcclusion().sound(SoundType.NETHERITE_BLOCK))
            .loot((table, block) -> {
               net.minecraft.world.level.storage.loot.LootTable.Builder builder = LootTable.lootTable();
               net.minecraft.world.level.storage.loot.LootPool.Builder catwalksPool = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
               net.minecraft.world.level.storage.loot.LootPool.Builder supportPool = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
               Builder<?> catwalks = LootItem.lootTableItem(block);
               catwalks.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)));
               catwalksPool.add(catwalks);
               table.add(block, builder.withPool(catwalksPool).withPool(supportPool));
            })
            .addLayer(() -> RenderType::cutoutMipped)
            .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
            .tag(new TagKey[]{CreateDecoTags.CATWALKS})
            .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
            .item(CatwalkBlockItem::new)
            .properties(p -> metal.equals("Netherite") ? p.fireResistant() : p)
            .model((ctx, prov) -> BlockStateGenerator.catwalkItem(metal, ctx, prov))
            .build())
         .blockstate((ctx, prov) -> BlockStateGenerator.catwalk(reg, metal, ctx, prov))
         .onRegister(CreateRegistrate.connectedTextures(new CatwalkCTBehaviour(SpriteShifts.CATWALK_TOPS.get(metal)).getSupplier()));
   }

   public static BlockBuilder<CatwalkStairBlock, ?> buildStair(CreateRegistrate reg, String metal) {
      String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_");
      String texture = reg.getModid() + ":block/palettes/catwalks/" + regName + "_catwalk";
      return (BlockBuilder<CatwalkStairBlock, ?>)reg.block(
            metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_catwalk_stairs", p -> new CatwalkStairBlock(p, metal)
         )
         .properties(props -> props.strength(5.0F, 6.0F).requiresCorrectToolForDrops().noOcclusion().sound(SoundType.NETHERITE_BLOCK))
         .loot(
            (table, block) -> {
               net.minecraft.world.level.storage.loot.LootTable.Builder builder = LootTable.lootTable();
               net.minecraft.world.level.storage.loot.LootPool.Builder stairsPool = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
               net.minecraft.world.level.storage.loot.LootPool.Builder railingsPool = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
               Builder<?> stairs = LootItem.lootTableItem(block);
               stairs.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)));
               Builder<?> rails = LootItem.lootTableItem((ItemLike)BlockRegistry.CATWALK_RAILINGS.get(metal));
               rails.apply(SetItemCountFunction.setCount(ConstantValue.exactly(0.0F)));
               rails.apply(
                  SetItemCountFunction.setCount(ConstantValue.exactly(1.0F), true)
                     .when(
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                           .setProperties(
                              net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties()
                                 .hasProperty(CatwalkStairBlock.RAILING_LEFT, true)
                           )
                     )
               );
               rails.apply(
                  SetItemCountFunction.setCount(ConstantValue.exactly(1.0F), true)
                     .when(
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                           .setProperties(
                              net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties()
                                 .hasProperty(CatwalkStairBlock.RAILING_RIGHT, true)
                           )
                     )
               );
               railingsPool.add(rails);
               stairsPool.add(stairs);
               table.add(block, builder.withPool(stairsPool).withPool(railingsPool));
            }
         )
         .addLayer(() -> RenderType::translucent)
         .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
         .tag(new TagKey[]{BlockTags.STAIRS})
         .tag(new TagKey[]{CreateDecoTags.CATWALK_STAIRS})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .blockstate((ctx, prov) -> BlockStateGenerator.catwalkStair(texture, ctx, prov))
         .item(CatwalkStairBlockItem::new)
         .build();
   }

   public static BlockBuilder<CatwalkRailingBlock, ?> buildRailing(CreateRegistrate reg, String metal) {
      String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_");
      String texture = reg.getModid() + ":block/palettes/catwalks/" + regName + "_catwalk";
      return (BlockBuilder<CatwalkRailingBlock, ?>)reg.block(metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_catwalk_railing", CatwalkRailingBlock::new)
         .properties(props -> props.strength(5.0F, 6.0F).requiresCorrectToolForDrops().noOcclusion().sound(SoundType.NETHERITE_BLOCK))
         .addLayer(() -> RenderType::translucent)
         .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
         .tag(new TagKey[]{CreateDecoTags.RAILINGS})
         .tag(new TagKey[]{AllBlockTags.FAN_TRANSPARENT.tag})
         .blockstate((ctx, prov) -> BlockStateGenerator.catwalkRailing(reg, metal, ctx, prov))
         .recipe((ctx, prov) -> {})
         .loot(
            (table, block) -> {
               net.minecraft.world.level.storage.loot.LootTable.Builder builder = LootTable.lootTable();
               net.minecraft.world.level.storage.loot.LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
               Builder<?> entry = LootItem.lootTableItem(block);
               entry.apply(SetItemCountFunction.setCount(ConstantValue.exactly(0.0F)));

               for (Direction dir : BlockStateProperties.HORIZONTAL_FACING.getPossibleValues()) {
                  entry.apply(
                     SetItemCountFunction.setCount(ConstantValue.exactly(1.0F), true)
                        .when(
                           LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                              .setProperties(
                                 net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties()
                                    .hasProperty(CatwalkRailingBlock.fromDirection(dir), true)
                              )
                        )
                  );
               }

               pool.add(entry);
               table.add(block, builder.withPool(pool));
            }
         )
         .item(RailingBlockItem::new)
         .build();
   }

   public static <T extends Block> void recipeStonecutting(Supplier<Item> ingot, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov, int count) {
      SingleItemRecipeBuilder.stonecutting(Ingredient.of(new ItemLike[]{(ItemLike)ingot.get()}), RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), count)
         .unlockedBy(
            "has_item",
            TriggerInstance.hasItems(
               new ItemPredicate[]{net.minecraft.advancements.critereon.ItemPredicate.Builder.item().of(new ItemLike[]{(ItemLike)ingot.get()}).build()}
            )
         )
         .save(prov, ctx.getName() + "_from_stonecutting");
   }

   public static <T extends Block> void recipeStairs(String metal, ItemLike barItem, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 2)
         .pattern(" c")
         .pattern("cb")
         .define('c', (ItemLike)BlockRegistry.CATWALKS.get(metal).get())
         .define('b', barItem)
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemLike[]{(ItemLike)BlockRegistry.CATWALKS.get(metal).get()}))
         .save(prov);
   }

   public static <T extends Block> void recipeCatwalk(String metal, ItemLike barItem, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 4)
         .pattern(" p ")
         .pattern("pBp")
         .pattern(" p ")
         .define('p', CreateDecoTags.plate(metal))
         .define('B', barItem)
         .unlockedBy(
            "has_item",
            TriggerInstance.hasItems(
               new ItemPredicate[]{net.minecraft.advancements.critereon.ItemPredicate.Builder.item().of(CreateDecoTags.plate(metal)).build()}
            )
         )
         .save(prov, ctx.getName() + "_forge");
   }

   public static <T extends Block> void recipeRailing(String metal, ItemLike barItem, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 8)
         .pattern("ppp")
         .pattern("B B")
         .pattern("B B")
         .define('p', CreateDecoTags.plate(metal))
         .define('B', barItem)
         .unlockedBy(
            "has_item",
            TriggerInstance.hasItems(
               new ItemPredicate[]{net.minecraft.advancements.critereon.ItemPredicate.Builder.item().of(CreateDecoTags.plate(metal)).build()}
            )
         )
         .save(prov, ctx.getName() + "_forge");
   }
}
