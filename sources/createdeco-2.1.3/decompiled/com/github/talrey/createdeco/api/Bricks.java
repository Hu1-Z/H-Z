package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.BlockStateGenerator;
import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.DataIngredient;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class Bricks {
   public static List<String> TYPES = Arrays.asList("", "short", "tiled", "long", "corner", "cracked", "mossy");
   private static List<String> CAPITALS = Arrays.asList("", "Short ", "Tiled ", "Long ", "Corner ", "Cracked ", "Mossy ");
   public static HashMap<String, AllPaletteStoneTypes> BRICK_STONES = new HashMap<String, AllPaletteStoneTypes>() {
      {
         this.put("blue", AllPaletteStoneTypes.ASURINE);
         this.put("dean", AllPaletteStoneTypes.OCHRUM);
         this.put("dusk", AllPaletteStoneTypes.SCORCHIA);
         this.put("pearl", AllPaletteStoneTypes.LIMESTONE);
         this.put("scarlet", AllPaletteStoneTypes.CRIMSITE);
         this.put("verdant", AllPaletteStoneTypes.VERIDIUM);
         this.put("umber", AllPaletteStoneTypes.SCORIA);
      }
   };

   public static ArrayList<BlockBuilder<Block, ?>> buildBlock(CreateRegistrate reg, String color) {
      ArrayList<BlockBuilder<Block, ?>> ret = new ArrayList<>();

      for (String prefix : TYPES) {
         String name = (prefix.isEmpty() ? "" : prefix + "_") + color + "_bricks";
         if (!color.contains("red") || !prefix.isEmpty()) {
            String finalName = name;
            ret.add(
               reg.block(name, Block::new)
                  .initialProperties(() -> Blocks.BRICKS)
                  .properties(props -> props.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE))
                  .blockstate((ctx, prov) -> BlockStateGenerator.brick(ctx, prov, color))
                  .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
                  .lang(CAPITALS.get(TYPES.indexOf(prefix)) + color.substring(0, 1).toUpperCase() + color.substring(1) + " Bricks")
                  .defaultLoot()
                  .recipe((ctx, prov) -> {
                     if (prefix.isEmpty()) {
                        recipeCrafting(color, ctx, prov);
                     }

                     if (prefix.equals("mossy")) {
                        recipeCraftingMossy(color, ctx, prov);
                     }

                     if (prefix.equals("cracked")) {
                        recipeSmeltingCracked(color, ctx, prov);
                     }

                     recipeStonecuttingBrick(finalName, color, prefix, ctx, prov);
                  })
                  .simpleItem()
            );
         }
      }

      return ret;
   }

   public static ArrayList<BlockBuilder<StairBlock, ?>> buildStair(CreateRegistrate reg, String color) {
      ArrayList<BlockBuilder<StairBlock, ?>> ret = new ArrayList<>();

      for (String prefix : TYPES) {
         if (!color.isEmpty() || !prefix.isEmpty()) {
            String name = (prefix.isEmpty() ? "" : prefix + "_") + color + "_brick_stairs";
            if (!color.contains("red") || !prefix.isEmpty()) {
               String finalName = name;
               ret.add(
                  (BlockBuilder<StairBlock, ?>)reg.block(name, p -> new StairBlock(Blocks.BRICK_STAIRS.defaultBlockState(), p))
                     .initialProperties(() -> Blocks.BRICKS)
                     .properties(props -> props.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE))
                     .blockstate((ctx, prov) -> BlockStateGenerator.brickStair(ctx, prov, color))
                     .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
                     .tag(new TagKey[]{BlockTags.STAIRS})
                     .lang(CAPITALS.get(TYPES.indexOf(prefix)) + color.substring(0, 1).toUpperCase() + color.substring(1) + " Brick Stairs")
                     .defaultLoot()
                     .recipe(
                        (ctx, prov) -> {
                           prov.stairs(
                              DataIngredient.items(
                                 (ItemLike)BlockRegistry.BRICKS
                                    .get(BlockRegistry.fromName(color))
                                    .get((prefix.isEmpty() ? "" : prefix + "_") + color + "_bricks"),
                                 new ItemLike[0]
                              ),
                              RecipeCategory.BUILDING_BLOCKS,
                              ctx,
                              "createdeco",
                              true
                           );
                           recipeStonecuttingStair(finalName, color, prefix, ctx, prov);
                        }
                     )
                     .item()
                     .tag(new TagKey[]{ItemTags.STAIRS})
                     .build()
               );
            }
         }
      }

      return ret;
   }

   public static ArrayList<BlockBuilder<SlabBlock, ?>> buildSlab(CreateRegistrate reg, String color) {
      ArrayList<BlockBuilder<SlabBlock, ?>> ret = new ArrayList<>();

      for (String prefix : TYPES) {
         if (!color.isEmpty() || !prefix.isEmpty()) {
            String name = (prefix.isEmpty() ? "" : prefix + "_") + color + "_brick_slab";
            if (!color.contains("red") || !prefix.isEmpty()) {
               String finalName = name;
               ret.add(
                  reg.block(name, SlabBlock::new)
                     .initialProperties(() -> Blocks.BRICKS)
                     .properties(props -> props.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE))
                     .blockstate((ctx, prov) -> BlockStateGenerator.brickSlab(ctx, prov, color))
                     .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
                     .tag(new TagKey[]{BlockTags.SLABS})
                     .lang(CAPITALS.get(TYPES.indexOf(prefix)) + color.substring(0, 1).toUpperCase() + color.substring(1) + " Brick Slab")
                     .loot(
                        (table, block) -> {
                           Builder builder = LootTable.lootTable();
                           net.minecraft.world.level.storage.loot.LootPool.Builder pool = LootPool.lootPool();
                           pool.setRolls(ConstantValue.exactly(1.0F))
                              .add(
                                 LootItem.lootTableItem(block)
                                    .apply(
                                       SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                          .when(
                                             LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                                .setProperties(
                                                   net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties()
                                                      .hasProperty(BlockStateProperties.SLAB_TYPE, SlabType.DOUBLE)
                                                )
                                          )
                                    )
                              );
                           table.add(block, builder.withPool(pool));
                        }
                     )
                     .recipe(
                        (ctx, prov) -> {
                           prov.slab(
                              DataIngredient.items(
                                 (ItemLike)BlockRegistry.BRICKS
                                    .get(BlockRegistry.fromName(color))
                                    .get((prefix.isEmpty() ? "" : prefix + "_") + color + "_bricks"),
                                 new ItemLike[0]
                              ),
                              RecipeCategory.BUILDING_BLOCKS,
                              ctx,
                              "createdeco",
                              true
                           );
                           recipeStonecuttingSlab(finalName, color, prefix, ctx, prov);
                        }
                     )
                     .simpleItem()
               );
            }
         }
      }

      return ret;
   }

   public static ArrayList<BlockBuilder<WallBlock, ?>> buildWall(CreateRegistrate reg, String color) {
      ArrayList<BlockBuilder<WallBlock, ?>> ret = new ArrayList<>();

      for (String prefix : TYPES) {
         if (!color.isEmpty() || !prefix.isEmpty()) {
            String name = (prefix.isEmpty() ? "" : prefix + "_") + color + "_brick_wall";
            if (!color.contains("red") || !prefix.isEmpty()) {
               String finalName = name;
               ret.add(
                  (BlockBuilder<WallBlock, ?>)reg.block(name, WallBlock::new)
                     .initialProperties(() -> Blocks.BRICKS)
                     .properties(props -> props.strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE))
                     .blockstate((ctx, prov) -> BlockStateGenerator.brickWall(ctx, prov, color))
                     .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
                     .tag(new TagKey[]{BlockTags.WALLS})
                     .lang(CAPITALS.get(TYPES.indexOf(prefix)) + color.substring(0, 1).toUpperCase() + color.substring(1) + " Brick Wall")
                     .defaultLoot()
                     .recipe(
                        (ctx, prov) -> {
                           prov.wall(
                              DataIngredient.items(
                                 (ItemLike)BlockRegistry.BRICKS
                                    .get(BlockRegistry.fromName(color))
                                    .get((prefix.isEmpty() ? "" : prefix + "_") + color + "_bricks"),
                                 new ItemLike[0]
                              ),
                              RecipeCategory.BUILDING_BLOCKS,
                              ctx
                           );
                           recipeStonecuttingWall(finalName, color, prefix, ctx, prov);
                        }
                     )
                     .item()
                     .tag(new TagKey[]{ItemTags.WALLS})
                     .model((ctx, prov) -> BlockStateGenerator.brickWallItem(ctx, prov, color))
                     .build()
               );
            }
         }
      }

      return ret;
   }

   public static <T extends Block> void recipeCrafting(String color, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ctx.get(), 4)
         .pattern("bbb")
         .pattern("bab")
         .pattern("bbb")
         .define('b', Items.BRICK)
         .define('a', (ItemLike)BRICK_STONES.get(color).getBaseBlock().get())
         .unlockedBy("has_item", TriggerInstance.hasItems(new ItemLike[]{(ItemLike)BRICK_STONES.get(color).getBaseBlock().get()}))
         .save(prov);
   }

   public static <T extends Block> void recipeCraftingMossy(String color, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      String original = color + "_bricks";
      DyeColor dye = BlockRegistry.fromName(color);
      ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ctx.get())
         .requires((ItemLike)(dye == null ? Blocks.BRICKS : (ItemLike)BlockRegistry.BRICKS.get(dye).get(original)))
         .requires(Blocks.VINE)
         .unlockedBy(
            "hasitem",
            TriggerInstance.hasItems(new ItemLike[]{(ItemLike)(dye == null ? Blocks.BRICKS : (ItemLike)BlockRegistry.BRICKS.get(dye).get(original))})
         )
         .save(prov, ctx.getName() + "_from_vine");
      ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ctx.get())
         .requires((ItemLike)(dye == null ? Blocks.BRICKS : (ItemLike)BlockRegistry.BRICKS.get(dye).get(original)))
         .requires(Blocks.MOSS_BLOCK)
         .unlockedBy(
            "hasitem",
            TriggerInstance.hasItems(new ItemLike[]{(ItemLike)(dye == null ? Blocks.BRICKS : (ItemLike)BlockRegistry.BRICKS.get(dye).get(original))})
         )
         .save(prov, ctx.getName() + "_from_moss_block");
   }

   public static <T extends Block> void recipeSmeltingCracked(String color, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov) {
      String original = color + "_bricks";
      DyeColor dye = BlockRegistry.fromName(color);
      prov.smeltingAndBlasting(
         DataIngredient.items((ItemLike)(dye == null ? Blocks.BRICKS : (ItemLike)BlockRegistry.BRICKS.get(dye).get(original)), new ItemLike[0]),
         RecipeCategory.BUILDING_BLOCKS,
         ctx,
         0.1F
      );
   }

   public static <T extends Block> void recipeStonecuttingBrick(
      String original, String color, String prefix, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov
   ) {
      recipeStonecutting(original, color, prefix, 1, 0, ctx, prov);
   }

   public static <T extends Block> void recipeStonecuttingStair(
      String original, String color, String prefix, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov
   ) {
      recipeStonecutting(original, color, prefix, 1, 1, ctx, prov);
   }

   public static <T extends Block> void recipeStonecuttingSlab(
      String original, String color, String prefix, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov
   ) {
      recipeStonecutting(original, color, prefix, 2, 2, ctx, prov);
   }

   public static <T extends Block> void recipeStonecuttingWall(
      String original, String color, String prefix, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov
   ) {
      recipeStonecutting(original, color, prefix, 1, 3, ctx, prov);
   }

   private static <T extends Block> void recipeStonecuttingMossy(
      String original, String color, String prefix, int amount, int type, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov
   ) {
   }

   private static <T extends Block> void recipeStonecuttingCracked(
      String original, String color, String prefix, int amount, int type, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov
   ) {
   }

   private static <T extends Block> void recipeStonecutting(
      String original, String color, String prefix, int amount, int type, DataGenContext<Block, T> ctx, RegistrateRecipeProvider prov
   ) {
      DyeColor dye = BlockRegistry.fromName(color);
      if (prefix.equals("mossy")) {
         recipeStonecuttingMossy("mossy_" + color + "_bricks", color, prefix, amount, type, ctx, prov);
      } else if (prefix.equals("cracked")) {
         recipeStonecuttingCracked("cracked_" + color + "_bricks", color, prefix, amount, type, ctx, prov);
      } else {
         for (String pref : TYPES) {
            String fix = pref.isEmpty() ? "" : pref + "_";
            String otherName = fix + color + "_bricks";
            if (!pref.equals(prefix) && !pref.equals("mossy") && !pref.equals("cracked")) {
               if (otherName.equals("red_bricks")) {
                  prov.stonecutting(DataIngredient.items(Blocks.BRICKS, new Block[0]), RecipeCategory.BUILDING_BLOCKS, ctx, amount);
               } else {
                  prov.stonecutting(
                     DataIngredient.items((ItemLike)BlockRegistry.BRICKS.get(dye).get(otherName), new ItemLike[0]), RecipeCategory.BUILDING_BLOCKS, ctx, amount
                  );
                  if (type == 1) {
                     String stairName = fix + color + "_brick_stairs";
                     prov.stonecutting(
                        DataIngredient.items((ItemLike)BlockRegistry.STAIRS.get(dye).get(stairName), new ItemLike[0]),
                        RecipeCategory.BUILDING_BLOCKS,
                        ctx,
                        amount
                     );
                  }

                  if (type == 2) {
                     String slabName = fix + color + "_brick_slab";
                     prov.stonecutting(
                        DataIngredient.items((ItemLike)BlockRegistry.SLABS.get(dye).get(slabName), new ItemLike[0]), RecipeCategory.BUILDING_BLOCKS, ctx, 1
                     );
                  }

                  if (type == 3) {
                     String wallName = fix + color + "_brick_wall";
                     prov.stonecutting(
                        DataIngredient.items((ItemLike)BlockRegistry.WALLS.get(dye).get(wallName), new ItemLike[0]), RecipeCategory.BUILDING_BLOCKS, ctx, 1
                     );
                  }
               }
            }
         }
      }
   }
}
