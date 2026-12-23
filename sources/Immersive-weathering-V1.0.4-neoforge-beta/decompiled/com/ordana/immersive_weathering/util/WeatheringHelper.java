package com.ordana.immersive_weathering.util;

import com.google.common.base.Suppliers;
import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableBiMap.Builder;
import com.mojang.datafixers.util.Pair;
import com.ordana.immersive_weathering.blocks.LeafPileBlock;
import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.mixins.accessors.BiomeAccessor;
import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.reg.ModItems;
import com.ordana.immersive_weathering.reg.ModTags;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.set.BlockSetAPI;
import net.mehvahdjukaar.moonlight.api.set.leaves.LeavesTypeRegistry;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

public class WeatheringHelper {
   public static final Supplier<BiMap<Block, Block>> FLOWERY_BLOCKS = Suppliers.memoize(
      () -> {
         Builder<Block, Block> builder = ImmutableBiMap.builder()
            .put(Blocks.FLOWERING_AZALEA, Blocks.AZALEA)
            .put(Blocks.FLOWERING_AZALEA_LEAVES, Blocks.AZALEA_LEAVES)
            .put(
               (Block)ModBlocks.LEAF_PILES.get(LeavesTypeRegistry.getValue(ResourceLocation.parse("flowering_azalea"))),
               (Block)ModBlocks.LEAF_PILES.get(LeavesTypeRegistry.getValue(ResourceLocation.parse("azalea")))
            );
         addOptional(builder, "quark:flowering_azalea_hedge", "quark:azalea_hedge");
         addOptional(builder, "quark:flowering_azalea_leaf_carpet", "quark:azalea_leaf_carpet");
         return builder.build();
      }
   );
   public static final Supplier<Map<Block, LeafPileBlock>> LEAVES_TO_PILES = Suppliers.memoize(() -> {
      com.google.common.collect.ImmutableMap.Builder<Block, LeafPileBlock> b = ImmutableMap.builder();
      ModBlocks.LEAF_PILES.forEach((key, value) -> b.put(key.leaves, value));
      return b.build();
   });
   public static final Supplier<Map<Block, Block>> SOIL_TO_GRASSY = Suppliers.memoize(
      () -> ImmutableMap.builder()
         .put(ModBlocks.SANDY_DIRT.get(), ModBlocks.GRASSY_SANDY_DIRT.get())
         .put(ModBlocks.EARTHEN_CLAY.get(), ModBlocks.GRASSY_EARTHEN_CLAY.get())
         .put(ModBlocks.SILT.get(), ModBlocks.GRASSY_SILT.get())
         .put(ModBlocks.PERMAFROST.get(), ModBlocks.GRASSY_PERMAFROST.get())
         .put(Blocks.ROOTED_DIRT, ModBlocks.ROOTED_GRASS_BLOCK.get())
         .put(Blocks.DIRT, Blocks.GRASS_BLOCK)
         .build()
   );
   public static final Supplier<BiMap<Block, Block>> RAW_TO_STRIPPED = Suppliers.memoize(
      () -> {
         Builder<Block, Block> builder = ImmutableBiMap.builder()
            .put(Blocks.OAK_LOG, Blocks.STRIPPED_OAK_LOG)
            .put(Blocks.BIRCH_LOG, Blocks.STRIPPED_BIRCH_LOG)
            .put(Blocks.JUNGLE_LOG, Blocks.STRIPPED_JUNGLE_LOG)
            .put(Blocks.SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_LOG)
            .put(Blocks.ACACIA_LOG, Blocks.STRIPPED_ACACIA_LOG)
            .put(Blocks.DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_LOG)
            .put(Blocks.MANGROVE_LOG, Blocks.STRIPPED_MANGROVE_LOG)
            .put(Blocks.CHERRY_LOG, Blocks.STRIPPED_CHERRY_LOG)
            .put(Blocks.BAMBOO_BLOCK, Blocks.STRIPPED_BAMBOO_BLOCK)
            .put(Blocks.CRIMSON_STEM, Blocks.STRIPPED_CRIMSON_STEM)
            .put(Blocks.WARPED_STEM, Blocks.STRIPPED_WARPED_STEM)
            .put(Blocks.OAK_WOOD, Blocks.STRIPPED_OAK_WOOD)
            .put(Blocks.BIRCH_WOOD, Blocks.STRIPPED_BIRCH_WOOD)
            .put(Blocks.JUNGLE_WOOD, Blocks.STRIPPED_JUNGLE_WOOD)
            .put(Blocks.SPRUCE_WOOD, Blocks.STRIPPED_SPRUCE_WOOD)
            .put(Blocks.ACACIA_WOOD, Blocks.STRIPPED_ACACIA_WOOD)
            .put(Blocks.DARK_OAK_WOOD, Blocks.STRIPPED_DARK_OAK_WOOD)
            .put(Blocks.MANGROVE_WOOD, Blocks.STRIPPED_MANGROVE_WOOD)
            .put(Blocks.CHERRY_WOOD, Blocks.STRIPPED_CHERRY_WOOD)
            .put(Blocks.CRIMSON_HYPHAE, Blocks.STRIPPED_CRIMSON_HYPHAE)
            .put(Blocks.WARPED_HYPHAE, Blocks.STRIPPED_WARPED_HYPHAE);
         return builder.build();
      }
   );
   public static final Supplier<BiMap<Block, Block>> STRIPPED_TO_RAW = Suppliers.memoize(() -> RAW_TO_STRIPPED.get().inverse());
   public static final Supplier<BiMap<Block, Item>> WOOD_TO_BARK = Suppliers.memoize(
      () -> {
         Builder<Block, Item> builder = ImmutableBiMap.builder()
            .put(Blocks.OAK_LOG, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("oak"))))
            .put(Blocks.BIRCH_LOG, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("birch"))))
            .put(Blocks.JUNGLE_LOG, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("jungle"))))
            .put(Blocks.SPRUCE_LOG, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("spruce"))))
            .put(Blocks.ACACIA_LOG, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("acacia"))))
            .put(Blocks.DARK_OAK_LOG, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("dark_oak"))))
            .put(Blocks.MANGROVE_LOG, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("mangrove"))))
            .put(Blocks.CHERRY_LOG, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("cherry"))))
            .put(Blocks.BAMBOO_BLOCK, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("bamboo"))))
            .put(Blocks.CRIMSON_STEM, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("crimson"))))
            .put(Blocks.WARPED_STEM, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("warped"))))
            .put(Blocks.OAK_WOOD, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("oak"))))
            .put(Blocks.BIRCH_WOOD, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("birch"))))
            .put(Blocks.JUNGLE_WOOD, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("jungle"))))
            .put(Blocks.SPRUCE_WOOD, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("spruce"))))
            .put(Blocks.ACACIA_WOOD, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("acacia"))))
            .put(Blocks.DARK_OAK_WOOD, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("dark_oak"))))
            .put(Blocks.MANGROVE_WOOD, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("mangrove"))))
            .put(Blocks.CHERRY_WOOD, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("cherry"))))
            .put(Blocks.CRIMSON_HYPHAE, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("crimson"))))
            .put(Blocks.WARPED_HYPHAE, ModItems.BARK.get(WoodTypeRegistry.getValue(ResourceLocation.parse("warped"))));
         return builder.build();
      }
   );
   public static final Supplier<Map<TagKey<Block>, Block>> WOOD_TO_CHARRED = Suppliers.memoize(
      () -> ImmutableMap.builder()
         .put(BlockTags.WOODEN_FENCES, ModBlocks.CHARRED_FENCE.get())
         .put(BlockTags.FENCE_GATES, ModBlocks.CHARRED_FENCE_GATE.get())
         .put(BlockTags.WOODEN_SLABS, ModBlocks.CHARRED_SLAB.get())
         .put(BlockTags.WOODEN_STAIRS, ModBlocks.CHARRED_STAIRS.get())
         .put(BlockTags.PLANKS, ModBlocks.CHARRED_PLANKS.get())
         .put(BlockTags.LOGS_THAT_BURN, ModBlocks.CHARRED_LOG.get())
         .build()
   );

   public static void addOptional(Builder<Block, Block> map, String moddedId, String moddedId2) {
      Optional<Block> o1 = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(moddedId));
      Optional<Block> o2 = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(moddedId2));
      if (o1.isPresent() && o2.isPresent()) {
         map.put(o1.get(), o2.get());
      }
   }

   public static Optional<BlockState> getAzaleaGrowth(BlockState state) {
      return Optional.ofNullable((Block)FLOWERY_BLOCKS.get().inverse().get(state.getBlock())).map(block -> block.withPropertiesOf(state));
   }

   public static Optional<BlockState> getAzaleaSheared(BlockState state) {
      return Optional.ofNullable((Block)FLOWERY_BLOCKS.get().get(state.getBlock())).map(block -> block.withPropertiesOf(state));
   }

   public static Optional<Block> getFallenLeafPile(BlockState state) {
      Block b = state.getBlock();
      return CommonConfigs.LEAF_PILES_BLACKLIST.get().contains(BuiltInRegistries.BLOCK.getKey(b).toString())
         ? Optional.empty()
         : Optional.ofNullable((Block)LEAVES_TO_PILES.get().get(b));
   }

   @Nullable
   private static WoodType safeGetWoodType(Block block) {
      try {
         return (WoodType)BlockSetAPI.getBlockTypeOf(block, WoodType.class);
      } catch (IllegalStateException e) {
         return null;
      }
   }

   @Nullable
   public static Item getBarkToStrip(BlockState normalLog) {
      WoodType woodType = safeGetWoodType(normalLog.getBlock());
      if (woodType != null) {
         boolean log = false;
         String childKey = woodType.getChildKey(normalLog.getBlock());
         if ("log".equals(childKey) && woodType.getChild("stripped_log") != null || "wood".equals(childKey) && woodType.getChild("stripped_wood") != null) {
            log = true;
         }

         if (log) {
            String s = CommonConfigs.GENERIC_BARK.get();
            if (!s.isEmpty()) {
               Optional<Item> bark = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(s));
               if (bark.isPresent()) {
                  return bark.get();
               }
            }

            return woodType.getItemOfThis("immersive_weathering:bark");
         }
      }

      return null;
   }

   public static Optional<Pair<Item, Block>> getBarkForStrippedLog(BlockState stripped) {
      WoodType woodType = safeGetWoodType(stripped.getBlock());
      if (woodType != null) {
         Object log = null;
         if (woodType.getChild("stripped_log") == stripped.getBlock()) {
            log = woodType.getChild("log");
         } else if (woodType.getChild("stripped_wood") == stripped.getBlock()) {
            log = woodType.getChild("wood");
         }

         if (log instanceof Block unStripped) {
            String s = CommonConfigs.GENERIC_BARK.get();
            if (!s.isEmpty()) {
               Optional<Item> bark = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(s));
               if (bark.isPresent()) {
                  return Optional.of(Pair.of(bark.get(), unStripped));
               }
            } else {
               Item bark = woodType.getItemOfThis("immersive_weathering:bark");
               if (bark != null) {
                  return Optional.of(Pair.of(bark, unStripped));
               }
            }
         }
      }

      return Optional.empty();
   }

   public static Optional<Pair<Item, Block>> getWoodFromLog(BlockState sourceLog) {
      WoodType woodType = safeGetWoodType(sourceLog.getBlock());
      if (woodType != null) {
         Object log = null;
         if (woodType.getChild("log") == sourceLog.getBlock()) {
            log = woodType.getChild("wood");
         }

         if (log instanceof Block unStripped) {
            String s = CommonConfigs.GENERIC_BARK.get();
            if (!s.isEmpty()) {
               Optional<Item> bark = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(s));
               if (bark.isPresent()) {
                  return Optional.of(Pair.of(bark.get(), unStripped));
               }
            } else {
               Item bark = woodType.getItemOfThis("immersive_weathering:bark");
               if (bark != null) {
                  return Optional.of(Pair.of(bark, unStripped));
               }
            }
         }
      }

      return Optional.empty();
   }

   static Optional<Block> getGrassySoil(Block block) {
      return Optional.ofNullable(SOIL_TO_GRASSY.get().get(block));
   }

   public static Optional<BlockState> getGrassySoil(BlockState state) {
      return getGrassySoil(state.getBlock()).map(block -> block.withPropertiesOf(state));
   }

   public static Optional<Item> getBark(Block block) {
      return Optional.ofNullable((Item)WOOD_TO_BARK.get().get(block));
   }

   public static List<BlockPos> grabBlocksAroundRandomly(BlockPos centerPos, int radiusX, int radiusY, int radiusZ) {
      ArrayList<BlockPos> list = new ArrayList<>(BlockPos.withinManhattanStream(centerPos, radiusX, radiusY, radiusZ).map(BlockPos::new).toList());
      Collections.shuffle(list, new Random(Mth.getSeed(centerPos)));
      return list;
   }

   public static boolean hasEnoughBlocksAround(
      BlockPos centerPos, int radiusX, int radiusY, int radiusZ, Level level, Predicate<BlockState> blockPredicate, int requiredAmount
   ) {
      List<BlockPos> lis = grabBlocksAroundRandomly(centerPos, radiusX, radiusY, radiusZ);
      int count = 0;

      for (BlockPos pos : lis) {
         if (blockPredicate.test(level.getBlockState(pos))) {
            count++;
         }

         if (count >= requiredAmount) {
            return true;
         }
      }

      return false;
   }

   public static boolean hasEnoughBlocksAround(BlockPos centerPos, int radius, Level level, Predicate<BlockState> blockPredicate, int requiredAmount) {
      return hasEnoughBlocksAround(centerPos, radius, radius, radius, level, blockPredicate, requiredAmount);
   }

   public static boolean hasEnoughBlocksFacingMe(BlockPos centerPos, Level level, Predicate<BlockState> blockPredicate, int requiredAmount) {
      int count = 0;
      List<Direction> list = new ArrayList<>(List.of(Direction.values()));
      Collections.shuffle(list, new Random(Mth.getSeed(centerPos)));

      for (Direction dir : list) {
         BlockPos pos = centerPos.relative(dir);
         if (blockPredicate.test(level.getBlockState(pos))) {
            count++;
         }

         if (count >= requiredAmount) {
            return true;
         }
      }

      return false;
   }

   public static boolean isLog(BlockState state) {
      return state.is(BlockTags.LOGS)
         && (!state.hasProperty(RotatedPillarBlock.AXIS) || state.getValue(RotatedPillarBlock.AXIS) == Axis.Y)
         && !BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().contains("stripped");
   }

   public static boolean isIciclePos(BlockPos pos) {
      int rarity = CommonConfigs.ICICLE_RARITY.get();
      Random posRandom = new Random(Mth.getSeed(pos));
      return CommonConfigs.DISABLE_ICICLES.get() ? false : posRandom.nextInt(rarity) == 0;
   }

   public static boolean isRandomWeatheringPos(BlockPos pos) {
      Random posRandom = new Random(Mth.getSeed(pos));
      return posRandom.nextInt(6) == 0;
   }

   public static void onFireExpired(ServerLevel serverLevel, BlockPos pos, BlockState state) {
   }

   public static Optional<Block> getCharredBlock(TagKey<Block> block) {
      return Optional.ofNullable(WOOD_TO_CHARRED.get().get(block));
   }

   @Nullable
   public static BlockState getCharredState(BlockState state) {
      Block charred = null;
      if (state.is(BlockTags.WOODEN_FENCES)) {
         charred = ModBlocks.CHARRED_FENCE.get();
      } else if (state.is(BlockTags.FENCE_GATES)) {
         charred = ModBlocks.CHARRED_FENCE_GATE.get();
      } else if (state.is(BlockTags.WOODEN_SLABS)) {
         charred = ModBlocks.CHARRED_SLAB.get();
      } else if (state.is(BlockTags.WOODEN_STAIRS)) {
         charred = ModBlocks.CHARRED_STAIRS.get();
      } else if (state.is(BlockTags.PLANKS)) {
         charred = ModBlocks.CHARRED_PLANKS.get();
      } else if (state.is(BlockTags.LOGS_THAT_BURN)) {
         charred = ModBlocks.CHARRED_LOG.get();
      }

      return charred == null ? null : charred.withPropertiesOf(state);
   }

   public boolean ashStuff(BlockState state, Level level, BlockPos pos) {
      BlockState downState = level.getBlockState(pos.below());
      return !(level.random.nextFloat() > 0.2F) && downState.is(Blocks.GRASS_BLOCK)
         ? level.setBlockAndUpdate(pos.below(), Blocks.DIRT.defaultBlockState())
         : false;
   }

   public static float getTemp(Level level, BlockPos pos) {
      Biome biome = (Biome)level.getBiome(pos).value();
      return ((BiomeAccessor)biome).invokeGetTemperature(pos);
   }

   public static boolean isPosWet(Level level, Holder<Biome> biome, BlockPos pos) {
      return biome.is(ModTags.WET);
   }

   public static boolean isPosHot(Level level, Holder<Biome> biome, BlockPos pos) {
      return biome.is(ModTags.HOT);
   }

   public static void growHangingRoots(ServerLevel level, RandomSource random, BlockPos pos) {
      Direction dir = Direction.values()[1 + random.nextInt(5)].getOpposite();
      BlockPos targetPos = pos.relative(dir);
      BlockState targetState = level.getBlockState(targetPos);
      FluidState fluidState = level.getFluidState(targetPos);
      boolean bl = fluidState.is(Fluids.WATER);
      if (targetState.canBeReplaced()) {
         BlockState newState = dir == Direction.DOWN
            ? Blocks.HANGING_ROOTS.defaultBlockState()
            : (BlockState)ModBlocks.HANGING_ROOTS_WALL.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, dir);
         level.setBlockAndUpdate(targetPos, (BlockState)newState.setValue(BlockStateProperties.WATERLOGGED, bl));
      }
   }
}
