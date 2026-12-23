package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockStateGenerator;
import com.github.talrey.createdeco.blocks.CoinStackBlock;
import com.github.talrey.createdeco.items.CoinStackItem;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import java.util.Locale;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class Coins {
   public static ItemBuilder<Item, ?> buildCoinItem(CreateRegistrate reg, NonNullSupplier<Item> coinstack, String metal) {
      String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_coin";
      return reg.item(regName, Item::new)
         .properties(p -> metal.contains("Netherite") ? p.fireResistant() : p)
         .recipe(
            (ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, (ItemLike)ctx.get(), 4)
               .requires((ItemLike)coinstack.get())
               .unlockedBy("has_item", TriggerInstance.hasItems(new ItemLike[]{(ItemLike)coinstack.get()}))
               .save(prov)
         )
         .lang(metal + " Coin");
   }

   public static ItemBuilder<CoinStackItem, ?> buildCoinStackItem(CreateRegistrate reg, NonNullSupplier<Item> coin, String metal) {
      String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_coinstack";
      return reg.item(regName, p -> new CoinStackItem(p, metal))
         .properties(p -> metal.contains("Netherite") ? p.fireResistant() : p)
         .recipe(
            (ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, (ItemLike)ctx.get())
               .requires((ItemLike)coin.get(), 4)
               .unlockedBy("has_item", TriggerInstance.hasItems(new ItemLike[]{(ItemLike)coin.get()}))
               .save(prov)
         )
         .lang(metal + " Coin Stack");
   }

   public static BlockBuilder<CoinStackBlock, ?> buildCoinStackBlock(
      CreateRegistrate reg, NonNullSupplier<Item> material, String metal, ResourceLocation side, ResourceLocation bottom, ResourceLocation top
   ) {
      String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_coinstack";
      return reg.block(regName, p -> new CoinStackBlock(p, metal))
         .properties(props -> props.noOcclusion().strength(0.5F).sound(SoundType.CHAIN))
         .blockstate((ctx, prov) -> BlockStateGenerator.coinstackBlock(side, bottom, top, ctx, prov))
         .addLayer(() -> RenderType::cutoutMipped)
         .tag(new TagKey[]{CreateDecoTags.COIN_BLOCKS})
         .lang(metal + "Coin Stack Block")
         .loot(
            (table, block) -> {
               net.minecraft.world.level.storage.loot.LootTable.Builder builder = LootTable.lootTable();
               net.minecraft.world.level.storage.loot.LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));

               for (int layer = 1; layer <= 8; layer++) {
                  Builder<?> entry = LootItem.lootTableItem((ItemLike)material.get());
                  ((Builder)entry.when(
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                           .setProperties(
                              net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties()
                                 .hasProperty(BlockStateProperties.LAYERS, layer)
                           )
                     ))
                     .apply(SetItemCountFunction.setCount(ConstantValue.exactly(layer * 4)));
                  pool.add(entry);
               }

               table.add(block, builder.withPool(pool));
            }
         );
   }
}
