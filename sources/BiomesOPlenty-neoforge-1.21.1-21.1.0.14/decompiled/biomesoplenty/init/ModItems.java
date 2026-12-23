package biomesoplenty.init;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.api.block.BOPFluids;
import biomesoplenty.api.item.BOPItems;
import biomesoplenty.entity.BoatBOP;
import biomesoplenty.item.BoatItemBOP;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.Item.Properties;

public class ModItems {
   public static void setup(BiConsumer<ResourceLocation, Item> func) {
      registerItems(func);
      ModVanillaCompat.setup();
   }

   private static void registerItems(BiConsumer<ResourceLocation, Item> func) {
      registerBlockItems(func);
      BOPItems.BOP_ICON = register(func, new Item(new Properties()), "bop_icon");
      BOPItems.ROSE_QUARTZ_CHUNK = register(func, new Item(new Properties()), "rose_quartz_chunk");
      BOPItems.MUSIC_DISC_WANDERER = register(
         func, new Item(new Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(ModJukeboxSongs.WANDERER)), "music_disc_wanderer"
      );
      BOPItems.BLOOD_BUCKET = register(func, new BucketItem(BOPFluids.BLOOD, new Properties().craftRemainder(Items.BUCKET).stacksTo(1)), "blood_bucket");
      BOPItems.LIQUID_NULL_BUCKET = register(
         func, new BucketItem(BOPFluids.LIQUID_NULL, new Properties().craftRemainder(Items.BUCKET).stacksTo(1)), "liquid_null_bucket"
      );
      BOPItems.FIR_SIGN = register(func, new SignItem(new Properties().stacksTo(16), BOPBlocks.FIR_SIGN, BOPBlocks.FIR_WALL_SIGN), "fir_sign");
      BOPItems.FIR_HANGING_SIGN = register(
         func, new HangingSignItem(BOPBlocks.FIR_HANGING_SIGN, BOPBlocks.FIR_WALL_HANGING_SIGN, new Properties().stacksTo(16)), "fir_hanging_sign"
      );
      BOPItems.PINE_SIGN = register(func, new SignItem(new Properties().stacksTo(16), BOPBlocks.PINE_SIGN, BOPBlocks.PINE_WALL_SIGN), "pine_sign");
      BOPItems.PINE_HANGING_SIGN = register(
         func, new HangingSignItem(BOPBlocks.PINE_HANGING_SIGN, BOPBlocks.PINE_WALL_HANGING_SIGN, new Properties().stacksTo(16)), "pine_hanging_sign"
      );
      BOPItems.MAPLE_SIGN = register(func, new SignItem(new Properties().stacksTo(16), BOPBlocks.MAPLE_SIGN, BOPBlocks.MAPLE_WALL_SIGN), "maple_sign");
      BOPItems.MAPLE_HANGING_SIGN = register(
         func, new HangingSignItem(BOPBlocks.MAPLE_HANGING_SIGN, BOPBlocks.MAPLE_WALL_HANGING_SIGN, new Properties().stacksTo(16)), "maple_hanging_sign"
      );
      BOPItems.REDWOOD_SIGN = register(func, new SignItem(new Properties().stacksTo(16), BOPBlocks.REDWOOD_SIGN, BOPBlocks.REDWOOD_WALL_SIGN), "redwood_sign");
      BOPItems.REDWOOD_HANGING_SIGN = register(
         func, new HangingSignItem(BOPBlocks.REDWOOD_HANGING_SIGN, BOPBlocks.REDWOOD_WALL_HANGING_SIGN, new Properties().stacksTo(16)), "redwood_hanging_sign"
      );
      BOPItems.MAHOGANY_SIGN = register(
         func, new SignItem(new Properties().stacksTo(16), BOPBlocks.MAHOGANY_SIGN, BOPBlocks.MAHOGANY_WALL_SIGN), "mahogany_sign"
      );
      BOPItems.MAHOGANY_HANGING_SIGN = register(
         func,
         new HangingSignItem(BOPBlocks.MAHOGANY_HANGING_SIGN, BOPBlocks.MAHOGANY_WALL_HANGING_SIGN, new Properties().stacksTo(16)),
         "mahogany_hanging_sign"
      );
      BOPItems.JACARANDA_SIGN = register(
         func, new SignItem(new Properties().stacksTo(16), BOPBlocks.JACARANDA_SIGN, BOPBlocks.JACARANDA_WALL_SIGN), "jacaranda_sign"
      );
      BOPItems.JACARANDA_HANGING_SIGN = register(
         func,
         new HangingSignItem(BOPBlocks.JACARANDA_HANGING_SIGN, BOPBlocks.JACARANDA_WALL_HANGING_SIGN, new Properties().stacksTo(16)),
         "jacaranda_hanging_sign"
      );
      BOPItems.PALM_SIGN = register(func, new SignItem(new Properties().stacksTo(16), BOPBlocks.PALM_SIGN, BOPBlocks.PALM_WALL_SIGN), "palm_sign");
      BOPItems.PALM_HANGING_SIGN = register(
         func, new HangingSignItem(BOPBlocks.PALM_HANGING_SIGN, BOPBlocks.PALM_WALL_HANGING_SIGN, new Properties().stacksTo(16)), "palm_hanging_sign"
      );
      BOPItems.WILLOW_SIGN = register(func, new SignItem(new Properties().stacksTo(16), BOPBlocks.WILLOW_SIGN, BOPBlocks.WILLOW_WALL_SIGN), "willow_sign");
      BOPItems.WILLOW_HANGING_SIGN = register(
         func, new HangingSignItem(BOPBlocks.WILLOW_HANGING_SIGN, BOPBlocks.WILLOW_WALL_HANGING_SIGN, new Properties().stacksTo(16)), "willow_hanging_sign"
      );
      BOPItems.DEAD_SIGN = register(func, new SignItem(new Properties().stacksTo(16), BOPBlocks.DEAD_SIGN, BOPBlocks.DEAD_WALL_SIGN), "dead_sign");
      BOPItems.DEAD_HANGING_SIGN = register(
         func, new HangingSignItem(BOPBlocks.DEAD_HANGING_SIGN, BOPBlocks.DEAD_WALL_HANGING_SIGN, new Properties().stacksTo(16)), "dead_hanging_sign"
      );
      BOPItems.MAGIC_SIGN = register(func, new SignItem(new Properties().stacksTo(16), BOPBlocks.MAGIC_SIGN, BOPBlocks.MAGIC_WALL_SIGN), "magic_sign");
      BOPItems.MAGIC_HANGING_SIGN = register(
         func, new HangingSignItem(BOPBlocks.MAGIC_HANGING_SIGN, BOPBlocks.MAGIC_WALL_HANGING_SIGN, new Properties().stacksTo(16)), "magic_hanging_sign"
      );
      BOPItems.UMBRAN_SIGN = register(func, new SignItem(new Properties().stacksTo(16), BOPBlocks.UMBRAN_SIGN, BOPBlocks.UMBRAN_WALL_SIGN), "umbran_sign");
      BOPItems.UMBRAN_HANGING_SIGN = register(
         func, new HangingSignItem(BOPBlocks.UMBRAN_HANGING_SIGN, BOPBlocks.UMBRAN_WALL_HANGING_SIGN, new Properties().stacksTo(16)), "umbran_hanging_sign"
      );
      BOPItems.HELLBARK_SIGN = register(
         func, new SignItem(new Properties().stacksTo(16), BOPBlocks.HELLBARK_SIGN, BOPBlocks.HELLBARK_WALL_SIGN), "hellbark_sign"
      );
      BOPItems.HELLBARK_HANGING_SIGN = register(
         func,
         new HangingSignItem(BOPBlocks.HELLBARK_HANGING_SIGN, BOPBlocks.HELLBARK_WALL_HANGING_SIGN, new Properties().stacksTo(16)),
         "hellbark_hanging_sign"
      );
      BOPItems.EMPYREAL_SIGN = register(
         func, new SignItem(new Properties().stacksTo(16), BOPBlocks.EMPYREAL_SIGN, BOPBlocks.EMPYREAL_WALL_SIGN), "empyreal_sign"
      );
      BOPItems.EMPYREAL_HANGING_SIGN = register(
         func,
         new HangingSignItem(BOPBlocks.EMPYREAL_HANGING_SIGN, BOPBlocks.EMPYREAL_WALL_HANGING_SIGN, new Properties().stacksTo(16)),
         "empyreal_hanging_sign"
      );
      BOPItems.FIR_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.FIR, new Properties().stacksTo(1)), "fir_boat");
      BOPItems.FIR_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.FIR, new Properties().stacksTo(1)), "fir_chest_boat");
      BOPItems.PINE_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.PINE, new Properties().stacksTo(1)), "pine_boat");
      BOPItems.PINE_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.PINE, new Properties().stacksTo(1)), "pine_chest_boat");
      BOPItems.MAPLE_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.MAPLE, new Properties().stacksTo(1)), "maple_boat");
      BOPItems.MAPLE_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.MAPLE, new Properties().stacksTo(1)), "maple_chest_boat");
      BOPItems.REDWOOD_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.REDWOOD, new Properties().stacksTo(1)), "redwood_boat");
      BOPItems.REDWOOD_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.REDWOOD, new Properties().stacksTo(1)), "redwood_chest_boat");
      BOPItems.MAHOGANY_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.MAHOGANY, new Properties().stacksTo(1)), "mahogany_boat");
      BOPItems.MAHOGANY_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.MAHOGANY, new Properties().stacksTo(1)), "mahogany_chest_boat");
      BOPItems.JACARANDA_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.JACARANDA, new Properties().stacksTo(1)), "jacaranda_boat");
      BOPItems.JACARANDA_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.JACARANDA, new Properties().stacksTo(1)), "jacaranda_chest_boat");
      BOPItems.PALM_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.PALM, new Properties().stacksTo(1)), "palm_boat");
      BOPItems.PALM_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.PALM, new Properties().stacksTo(1)), "palm_chest_boat");
      BOPItems.WILLOW_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.WILLOW, new Properties().stacksTo(1)), "willow_boat");
      BOPItems.WILLOW_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.WILLOW, new Properties().stacksTo(1)), "willow_chest_boat");
      BOPItems.DEAD_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.DEAD, new Properties().stacksTo(1)), "dead_boat");
      BOPItems.DEAD_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.DEAD, new Properties().stacksTo(1)), "dead_chest_boat");
      BOPItems.MAGIC_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.MAGIC, new Properties().stacksTo(1)), "magic_boat");
      BOPItems.MAGIC_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.MAGIC, new Properties().stacksTo(1)), "magic_chest_boat");
      BOPItems.UMBRAN_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.UMBRAN, new Properties().stacksTo(1)), "umbran_boat");
      BOPItems.UMBRAN_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.UMBRAN, new Properties().stacksTo(1)), "umbran_chest_boat");
      BOPItems.HELLBARK_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.HELLBARK, new Properties().stacksTo(1)), "hellbark_boat");
      BOPItems.HELLBARK_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.HELLBARK, new Properties().stacksTo(1)), "hellbark_chest_boat");
      BOPItems.EMPYREAL_BOAT = register(func, new BoatItemBOP(false, BoatBOP.ModelType.EMPYREAL, new Properties().stacksTo(1)), "empyreal_boat");
      BOPItems.EMPYREAL_CHEST_BOAT = register(func, new BoatItemBOP(true, BoatBOP.ModelType.EMPYREAL, new Properties().stacksTo(1)), "empyreal_chest_boat");
   }

   public static void registerBlockItems(BiConsumer<ResourceLocation, Item> func) {
      BOPItems.BLOOD = register(func, "blood", new BlockItem(BOPBlocks.BLOOD, new Properties()));
      BOPItems.LIQUID_NULL = register(func, "liquid_null", new BlockItem(BOPBlocks.LIQUID_NULL, new Properties()));
      BOPItems.WHITE_SAND = register(func, "white_sand", new BlockItem(BOPBlocks.WHITE_SAND, new Properties()));
      BOPItems.WHITE_SANDSTONE = register(func, "white_sandstone", new BlockItem(BOPBlocks.WHITE_SANDSTONE, new Properties()));
      BOPItems.WHITE_SANDSTONE_STAIRS = register(func, "white_sandstone_stairs", new BlockItem(BOPBlocks.WHITE_SANDSTONE_STAIRS, new Properties()));
      BOPItems.WHITE_SANDSTONE_SLAB = register(func, "white_sandstone_slab", new BlockItem(BOPBlocks.WHITE_SANDSTONE_SLAB, new Properties()));
      BOPItems.WHITE_SANDSTONE_WALL = register(func, "white_sandstone_wall", new BlockItem(BOPBlocks.WHITE_SANDSTONE_WALL, new Properties()));
      BOPItems.SMOOTH_WHITE_SANDSTONE = register(func, "smooth_white_sandstone", new BlockItem(BOPBlocks.SMOOTH_WHITE_SANDSTONE, new Properties()));
      BOPItems.SMOOTH_WHITE_SANDSTONE_STAIRS = register(
         func, "smooth_white_sandstone_stairs", new BlockItem(BOPBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS, new Properties())
      );
      BOPItems.SMOOTH_WHITE_SANDSTONE_SLAB = register(
         func, "smooth_white_sandstone_slab", new BlockItem(BOPBlocks.SMOOTH_WHITE_SANDSTONE_SLAB, new Properties())
      );
      BOPItems.CUT_WHITE_SANDSTONE = register(func, "cut_white_sandstone", new BlockItem(BOPBlocks.CUT_WHITE_SANDSTONE, new Properties()));
      BOPItems.CUT_WHITE_SANDSTONE_SLAB = register(func, "cut_white_sandstone_slab", new BlockItem(BOPBlocks.CUT_WHITE_SANDSTONE_SLAB, new Properties()));
      BOPItems.CHISELED_WHITE_SANDSTONE = register(func, "chiseled_white_sandstone", new BlockItem(BOPBlocks.CHISELED_WHITE_SANDSTONE, new Properties()));
      BOPItems.ORANGE_SAND = register(func, "orange_sand", new BlockItem(BOPBlocks.ORANGE_SAND, new Properties()));
      BOPItems.ORANGE_SANDSTONE = register(func, "orange_sandstone", new BlockItem(BOPBlocks.ORANGE_SANDSTONE, new Properties()));
      BOPItems.ORANGE_SANDSTONE_STAIRS = register(func, "orange_sandstone_stairs", new BlockItem(BOPBlocks.ORANGE_SANDSTONE_STAIRS, new Properties()));
      BOPItems.ORANGE_SANDSTONE_SLAB = register(func, "orange_sandstone_slab", new BlockItem(BOPBlocks.ORANGE_SANDSTONE_SLAB, new Properties()));
      BOPItems.ORANGE_SANDSTONE_WALL = register(func, "orange_sandstone_wall", new BlockItem(BOPBlocks.ORANGE_SANDSTONE_WALL, new Properties()));
      BOPItems.SMOOTH_ORANGE_SANDSTONE = register(func, "smooth_orange_sandstone", new BlockItem(BOPBlocks.SMOOTH_ORANGE_SANDSTONE, new Properties()));
      BOPItems.SMOOTH_ORANGE_SANDSTONE_STAIRS = register(
         func, "smooth_orange_sandstone_stairs", new BlockItem(BOPBlocks.SMOOTH_ORANGE_SANDSTONE_STAIRS, new Properties())
      );
      BOPItems.SMOOTH_ORANGE_SANDSTONE_SLAB = register(
         func, "smooth_orange_sandstone_slab", new BlockItem(BOPBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB, new Properties())
      );
      BOPItems.CUT_ORANGE_SANDSTONE = register(func, "cut_orange_sandstone", new BlockItem(BOPBlocks.CUT_ORANGE_SANDSTONE, new Properties()));
      BOPItems.CUT_ORANGE_SANDSTONE_SLAB = register(func, "cut_orange_sandstone_slab", new BlockItem(BOPBlocks.CUT_ORANGE_SANDSTONE_SLAB, new Properties()));
      BOPItems.CHISELED_ORANGE_SANDSTONE = register(func, "chiseled_orange_sandstone", new BlockItem(BOPBlocks.CHISELED_ORANGE_SANDSTONE, new Properties()));
      BOPItems.MOSSY_BLACK_SAND = register(func, "mossy_black_sand", new BlockItem(BOPBlocks.MOSSY_BLACK_SAND, new Properties()));
      BOPItems.BLACK_SAND = register(func, "black_sand", new BlockItem(BOPBlocks.BLACK_SAND, new Properties()));
      BOPItems.BLACK_SANDSTONE = register(func, "black_sandstone", new BlockItem(BOPBlocks.BLACK_SANDSTONE, new Properties()));
      BOPItems.BLACK_SANDSTONE_STAIRS = register(func, "black_sandstone_stairs", new BlockItem(BOPBlocks.BLACK_SANDSTONE_STAIRS, new Properties()));
      BOPItems.BLACK_SANDSTONE_SLAB = register(func, "black_sandstone_slab", new BlockItem(BOPBlocks.BLACK_SANDSTONE_SLAB, new Properties()));
      BOPItems.BLACK_SANDSTONE_WALL = register(func, "black_sandstone_wall", new BlockItem(BOPBlocks.BLACK_SANDSTONE_WALL, new Properties()));
      BOPItems.SMOOTH_BLACK_SANDSTONE = register(func, "smooth_black_sandstone", new BlockItem(BOPBlocks.SMOOTH_BLACK_SANDSTONE, new Properties()));
      BOPItems.SMOOTH_BLACK_SANDSTONE_STAIRS = register(
         func, "smooth_black_sandstone_stairs", new BlockItem(BOPBlocks.SMOOTH_BLACK_SANDSTONE_STAIRS, new Properties())
      );
      BOPItems.SMOOTH_BLACK_SANDSTONE_SLAB = register(
         func, "smooth_black_sandstone_slab", new BlockItem(BOPBlocks.SMOOTH_BLACK_SANDSTONE_SLAB, new Properties())
      );
      BOPItems.CUT_BLACK_SANDSTONE = register(func, "cut_black_sandstone", new BlockItem(BOPBlocks.CUT_BLACK_SANDSTONE, new Properties()));
      BOPItems.CUT_BLACK_SANDSTONE_SLAB = register(func, "cut_black_sandstone_slab", new BlockItem(BOPBlocks.CUT_BLACK_SANDSTONE_SLAB, new Properties()));
      BOPItems.CHISELED_BLACK_SANDSTONE = register(func, "chiseled_black_sandstone", new BlockItem(BOPBlocks.CHISELED_BLACK_SANDSTONE, new Properties()));
      BOPItems.THERMAL_CALCITE = register(func, "thermal_calcite", new BlockItem(BOPBlocks.THERMAL_CALCITE, new Properties()));
      BOPItems.THERMAL_CALCITE_VENT = register(func, "thermal_calcite_vent", new BlockItem(BOPBlocks.THERMAL_CALCITE_VENT, new Properties()));
      BOPItems.DRIED_SALT = register(func, "dried_salt", new BlockItem(BOPBlocks.DRIED_SALT, new Properties()));
      BOPItems.FLESH = register(func, "flesh", new BlockItem(BOPBlocks.FLESH, new Properties()));
      BOPItems.POROUS_FLESH = register(func, "porous_flesh", new BlockItem(BOPBlocks.POROUS_FLESH, new Properties()));
      BOPItems.FLESH_TENDONS = register(func, "flesh_tendons", new BlockItem(BOPBlocks.FLESH_TENDONS, new Properties()));
      BOPItems.FLESH_TENDONS_STRAND = register(func, "flesh_tendons_strand", new BlockItem(BOPBlocks.FLESH_TENDONS_STRAND, new Properties()));
      BOPItems.EYEBULB = register(func, "eyebulb", new BlockItem(BOPBlocks.EYEBULB, new Properties()));
      BOPItems.HAIR = register(func, "hair", new BlockItem(BOPBlocks.HAIR, new Properties()));
      BOPItems.PUS_BUBBLE = register(func, "pus_bubble", new BlockItem(BOPBlocks.PUS_BUBBLE, new Properties()));
      BOPItems.BRIMSTONE = register(func, "brimstone", new BlockItem(BOPBlocks.BRIMSTONE, new Properties()));
      BOPItems.BRIMSTONE_BRICKS = register(func, "brimstone_bricks", new BlockItem(BOPBlocks.BRIMSTONE_BRICKS, new Properties()));
      BOPItems.BRIMSTONE_BRICK_STAIRS = register(func, "brimstone_brick_stairs", new BlockItem(BOPBlocks.BRIMSTONE_BRICK_STAIRS, new Properties()));
      BOPItems.BRIMSTONE_BRICK_SLAB = register(func, "brimstone_brick_slab", new BlockItem(BOPBlocks.BRIMSTONE_BRICK_SLAB, new Properties()));
      BOPItems.BRIMSTONE_BRICK_WALL = register(func, "brimstone_brick_wall", new BlockItem(BOPBlocks.BRIMSTONE_BRICK_WALL, new Properties()));
      BOPItems.CHISELED_BRIMSTONE_BRICKS = register(func, "chiseled_brimstone_bricks", new BlockItem(BOPBlocks.CHISELED_BRIMSTONE_BRICKS, new Properties()));
      BOPItems.BRIMSTONE_FUMAROLE = register(func, "brimstone_fumarole", new BlockItem(BOPBlocks.BRIMSTONE_FUMAROLE, new Properties()));
      BOPItems.BRIMSTONE_CLUSTER = register(func, "brimstone_cluster", new BlockItem(BOPBlocks.BRIMSTONE_CLUSTER, new Properties()));
      BOPItems.BRIMSTONE_BUD = register(func, "brimstone_bud", new BlockItem(BOPBlocks.BRIMSTONE_BUD, new Properties()));
      BOPItems.BLACKSTONE_SPINES = register(func, "blackstone_spines", new BlockItem(BOPBlocks.BLACKSTONE_SPINES, new Properties()));
      BOPItems.BLACKSTONE_BULB = register(func, "blackstone_bulb", new BlockItem(BOPBlocks.BLACKSTONE_BULB, new Properties()));
      BOPItems.ROSE_QUARTZ_BLOCK = register(func, "rose_quartz_block", new BlockItem(BOPBlocks.ROSE_QUARTZ_BLOCK, new Properties()));
      BOPItems.ROSE_QUARTZ_CLUSTER = register(func, "rose_quartz_cluster", new BlockItem(BOPBlocks.ROSE_QUARTZ_CLUSTER, new Properties()));
      BOPItems.LARGE_ROSE_QUARTZ_BUD = register(func, "large_rose_quartz_bud", new BlockItem(BOPBlocks.LARGE_ROSE_QUARTZ_BUD, new Properties()));
      BOPItems.MEDIUM_ROSE_QUARTZ_BUD = register(func, "medium_rose_quartz_bud", new BlockItem(BOPBlocks.MEDIUM_ROSE_QUARTZ_BUD, new Properties()));
      BOPItems.SMALL_ROSE_QUARTZ_BUD = register(func, "small_rose_quartz_bud", new BlockItem(BOPBlocks.SMALL_ROSE_QUARTZ_BUD, new Properties()));
      BOPItems.BARNACLES = register(func, "barnacles", new BlockItem(BOPBlocks.BARNACLES, new Properties()));
      BOPItems.WISPJELLY = register(func, "wispjelly", new BlockItem(BOPBlocks.WISPJELLY, new Properties()));
      BOPItems.ALGAL_END_STONE = register(func, "algal_end_stone", new BlockItem(BOPBlocks.ALGAL_END_STONE, new Properties()));
      BOPItems.UNMAPPED_END_STONE = register(func, "unmapped_end_stone", new BlockItem(BOPBlocks.UNMAPPED_END_STONE, new Properties()));
      BOPItems.NULL_END_STONE = register(func, "null_end_stone", new BlockItem(BOPBlocks.NULL_END_STONE, new Properties()));
      BOPItems.NULL_BLOCK = register(func, "null_block", new BlockItem(BOPBlocks.NULL_BLOCK, new Properties()));
      BOPItems.NULL_LEAVES = register(func, "null_leaves", new BlockItem(BOPBlocks.NULL_LEAVES, new Properties()));
      BOPItems.NULL_PLANT = register(func, "null_plant", new BlockItem(BOPBlocks.NULL_PLANT, new Properties()));
      BOPItems.ANOMALY = register(func, "anomaly", new BlockItem(BOPBlocks.ANOMALY, new Properties()));
      BOPItems.TOADSTOOL = register(func, "toadstool", new BlockItem(BOPBlocks.TOADSTOOL, new Properties()));
      BOPItems.TOADSTOOL_BLOCK = register(func, "toadstool_block", new BlockItem(BOPBlocks.TOADSTOOL_BLOCK, new Properties()));
      BOPItems.GLOWSHROOM = register(func, "glowshroom", new BlockItem(BOPBlocks.GLOWSHROOM, new Properties()));
      BOPItems.GLOWSHROOM_BLOCK = register(func, "glowshroom_block", new BlockItem(BOPBlocks.GLOWSHROOM_BLOCK, new Properties()));
      BOPItems.GLOWING_MOSS_BLOCK = register(func, "glowing_moss_block", new BlockItem(BOPBlocks.GLOWING_MOSS_BLOCK, new Properties()));
      BOPItems.GLOWING_MOSS_CARPET = register(func, "glowing_moss_carpet", new BlockItem(BOPBlocks.GLOWING_MOSS_CARPET, new Properties()));
      BOPItems.GLOWWORM_SILK = register(func, "glowworm_silk", new BlockItem(BOPBlocks.GLOWWORM_SILK, new Properties()));
      BOPItems.GLOWWORM_SILK_STRAND = register(func, "glowworm_silk_strand", new BlockItem(BOPBlocks.GLOWWORM_SILK_STRAND, new Properties()));
      BOPItems.SPIDER_EGG = register(func, "spider_egg", new BlockItem(BOPBlocks.SPIDER_EGG, new Properties()));
      BOPItems.HANGING_COBWEB = register(func, "hanging_cobweb", new BlockItem(BOPBlocks.HANGING_COBWEB, new Properties()));
      BOPItems.HANGING_COBWEB_STRAND = register(func, "hanging_cobweb_strand", new BlockItem(BOPBlocks.HANGING_COBWEB_STRAND, new Properties()));
      BOPItems.STRINGY_COBWEB = register(func, "stringy_cobweb", new BlockItem(BOPBlocks.STRINGY_COBWEB, new Properties()));
      BOPItems.WEBBING = register(func, "webbing", new BlockItem(BOPBlocks.WEBBING, new Properties()));
      BOPItems.ORIGIN_GRASS_BLOCK = register(func, "origin_grass_block", new BlockItem(BOPBlocks.ORIGIN_GRASS_BLOCK, new Properties()));
      BOPItems.ORIGIN_SAPLING = register(func, "origin_sapling", new BlockItem(BOPBlocks.ORIGIN_SAPLING, new Properties()));
      BOPItems.ORIGIN_LEAVES = register(func, "origin_leaves", new BlockItem(BOPBlocks.ORIGIN_LEAVES, new Properties()));
      BOPItems.FLOWERING_OAK_SAPLING = register(func, "flowering_oak_sapling", new BlockItem(BOPBlocks.FLOWERING_OAK_SAPLING, new Properties()));
      BOPItems.FLOWERING_OAK_LEAVES = register(func, "flowering_oak_leaves", new BlockItem(BOPBlocks.FLOWERING_OAK_LEAVES, new Properties()));
      BOPItems.CYPRESS_SAPLING = register(func, "cypress_sapling", new BlockItem(BOPBlocks.CYPRESS_SAPLING, new Properties()));
      BOPItems.CYPRESS_LEAVES = register(func, "cypress_leaves", new BlockItem(BOPBlocks.CYPRESS_LEAVES, new Properties()));
      BOPItems.SNOWBLOSSOM_SAPLING = register(func, "snowblossom_sapling", new BlockItem(BOPBlocks.SNOWBLOSSOM_SAPLING, new Properties()));
      BOPItems.SNOWBLOSSOM_LEAVES = register(func, "snowblossom_leaves", new BlockItem(BOPBlocks.SNOWBLOSSOM_LEAVES, new Properties()));
      BOPItems.RAINBOW_BIRCH_SAPLING = register(func, "rainbow_birch_sapling", new BlockItem(BOPBlocks.RAINBOW_BIRCH_SAPLING, new Properties()));
      BOPItems.RAINBOW_BIRCH_LEAVES = register(func, "rainbow_birch_leaves", new BlockItem(BOPBlocks.RAINBOW_BIRCH_LEAVES, new Properties()));
      BOPItems.FIR_SAPLING = register(func, "fir_sapling", new BlockItem(BOPBlocks.FIR_SAPLING, new Properties()));
      BOPItems.FIR_LEAVES = register(func, "fir_leaves", new BlockItem(BOPBlocks.FIR_LEAVES, new Properties()));
      BOPItems.FIR_LOG = register(func, "fir_log", new BlockItem(BOPBlocks.FIR_LOG, new Properties()));
      BOPItems.FIR_WOOD = register(func, "fir_wood", new BlockItem(BOPBlocks.FIR_WOOD, new Properties()));
      BOPItems.STRIPPED_FIR_LOG = register(func, "stripped_fir_log", new BlockItem(BOPBlocks.STRIPPED_FIR_LOG, new Properties()));
      BOPItems.STRIPPED_FIR_WOOD = register(func, "stripped_fir_wood", new BlockItem(BOPBlocks.STRIPPED_FIR_WOOD, new Properties()));
      BOPItems.FIR_PLANKS = register(func, "fir_planks", new BlockItem(BOPBlocks.FIR_PLANKS, new Properties()));
      BOPItems.FIR_STAIRS = register(func, "fir_stairs", new BlockItem(BOPBlocks.FIR_STAIRS, new Properties()));
      BOPItems.FIR_SLAB = register(func, "fir_slab", new BlockItem(BOPBlocks.FIR_SLAB, new Properties()));
      BOPItems.FIR_FENCE = register(func, "fir_fence", new BlockItem(BOPBlocks.FIR_FENCE, new Properties()));
      BOPItems.FIR_FENCE_GATE = register(func, "fir_fence_gate", new BlockItem(BOPBlocks.FIR_FENCE_GATE, new Properties()));
      BOPItems.FIR_DOOR = register(func, "fir_door", new BlockItem(BOPBlocks.FIR_DOOR, new Properties()));
      BOPItems.FIR_TRAPDOOR = register(func, "fir_trapdoor", new BlockItem(BOPBlocks.FIR_TRAPDOOR, new Properties()));
      BOPItems.FIR_PRESSURE_PLATE = register(func, "fir_pressure_plate", new BlockItem(BOPBlocks.FIR_PRESSURE_PLATE, new Properties()));
      BOPItems.FIR_BUTTON = register(func, "fir_button", new BlockItem(BOPBlocks.FIR_BUTTON, new Properties()));
      BOPItems.PINE_SAPLING = register(func, "pine_sapling", new BlockItem(BOPBlocks.PINE_SAPLING, new Properties()));
      BOPItems.PINE_LEAVES = register(func, "pine_leaves", new BlockItem(BOPBlocks.PINE_LEAVES, new Properties()));
      BOPItems.PINE_LOG = register(func, "pine_log", new BlockItem(BOPBlocks.PINE_LOG, new Properties()));
      BOPItems.PINE_WOOD = register(func, "pine_wood", new BlockItem(BOPBlocks.PINE_WOOD, new Properties()));
      BOPItems.STRIPPED_PINE_LOG = register(func, "stripped_pine_log", new BlockItem(BOPBlocks.STRIPPED_PINE_LOG, new Properties()));
      BOPItems.STRIPPED_PINE_WOOD = register(func, "stripped_pine_wood", new BlockItem(BOPBlocks.STRIPPED_PINE_WOOD, new Properties()));
      BOPItems.PINE_PLANKS = register(func, "pine_planks", new BlockItem(BOPBlocks.PINE_PLANKS, new Properties()));
      BOPItems.PINE_STAIRS = register(func, "pine_stairs", new BlockItem(BOPBlocks.PINE_STAIRS, new Properties()));
      BOPItems.PINE_SLAB = register(func, "pine_slab", new BlockItem(BOPBlocks.PINE_SLAB, new Properties()));
      BOPItems.PINE_FENCE = register(func, "pine_fence", new BlockItem(BOPBlocks.PINE_FENCE, new Properties()));
      BOPItems.PINE_FENCE_GATE = register(func, "pine_fence_gate", new BlockItem(BOPBlocks.PINE_FENCE_GATE, new Properties()));
      BOPItems.PINE_DOOR = register(func, "pine_door", new BlockItem(BOPBlocks.PINE_DOOR, new Properties()));
      BOPItems.PINE_TRAPDOOR = register(func, "pine_trapdoor", new BlockItem(BOPBlocks.PINE_TRAPDOOR, new Properties()));
      BOPItems.PINE_PRESSURE_PLATE = register(func, "pine_pressure_plate", new BlockItem(BOPBlocks.PINE_PRESSURE_PLATE, new Properties()));
      BOPItems.PINE_BUTTON = register(func, "pine_button", new BlockItem(BOPBlocks.PINE_BUTTON, new Properties()));
      BOPItems.RED_MAPLE_SAPLING = register(func, "red_maple_sapling", new BlockItem(BOPBlocks.RED_MAPLE_SAPLING, new Properties()));
      BOPItems.RED_MAPLE_LEAF_PILE = register(func, "red_maple_leaf_pile", new BlockItem(BOPBlocks.RED_MAPLE_LEAF_PILE, new Properties()));
      BOPItems.RED_MAPLE_LEAVES = register(func, "red_maple_leaves", new BlockItem(BOPBlocks.RED_MAPLE_LEAVES, new Properties()));
      BOPItems.ORANGE_MAPLE_SAPLING = register(func, "orange_maple_sapling", new BlockItem(BOPBlocks.ORANGE_MAPLE_SAPLING, new Properties()));
      BOPItems.ORANGE_MAPLE_LEAF_PILE = register(func, "orange_maple_leaf_pile", new BlockItem(BOPBlocks.ORANGE_MAPLE_LEAF_PILE, new Properties()));
      BOPItems.ORANGE_MAPLE_LEAVES = register(func, "orange_maple_leaves", new BlockItem(BOPBlocks.ORANGE_MAPLE_LEAVES, new Properties()));
      BOPItems.YELLOW_MAPLE_SAPLING = register(func, "yellow_maple_sapling", new BlockItem(BOPBlocks.YELLOW_MAPLE_SAPLING, new Properties()));
      BOPItems.YELLOW_MAPLE_LEAF_PILE = register(func, "yellow_maple_leaf_pile", new BlockItem(BOPBlocks.YELLOW_MAPLE_LEAF_PILE, new Properties()));
      BOPItems.YELLOW_MAPLE_LEAVES = register(func, "yellow_maple_leaves", new BlockItem(BOPBlocks.YELLOW_MAPLE_LEAVES, new Properties()));
      BOPItems.MAPLE_LOG = register(func, "maple_log", new BlockItem(BOPBlocks.MAPLE_LOG, new Properties()));
      BOPItems.MAPLE_WOOD = register(func, "maple_wood", new BlockItem(BOPBlocks.MAPLE_WOOD, new Properties()));
      BOPItems.STRIPPED_MAPLE_LOG = register(func, "stripped_maple_log", new BlockItem(BOPBlocks.STRIPPED_MAPLE_LOG, new Properties()));
      BOPItems.STRIPPED_MAPLE_WOOD = register(func, "stripped_maple_wood", new BlockItem(BOPBlocks.STRIPPED_MAPLE_WOOD, new Properties()));
      BOPItems.MAPLE_PLANKS = register(func, "maple_planks", new BlockItem(BOPBlocks.MAPLE_PLANKS, new Properties()));
      BOPItems.MAPLE_STAIRS = register(func, "maple_stairs", new BlockItem(BOPBlocks.MAPLE_STAIRS, new Properties()));
      BOPItems.MAPLE_SLAB = register(func, "maple_slab", new BlockItem(BOPBlocks.MAPLE_SLAB, new Properties()));
      BOPItems.MAPLE_FENCE = register(func, "maple_fence", new BlockItem(BOPBlocks.MAPLE_FENCE, new Properties()));
      BOPItems.MAPLE_FENCE_GATE = register(func, "maple_fence_gate", new BlockItem(BOPBlocks.MAPLE_FENCE_GATE, new Properties()));
      BOPItems.MAPLE_DOOR = register(func, "maple_door", new BlockItem(BOPBlocks.MAPLE_DOOR, new Properties()));
      BOPItems.MAPLE_TRAPDOOR = register(func, "maple_trapdoor", new BlockItem(BOPBlocks.MAPLE_TRAPDOOR, new Properties()));
      BOPItems.MAPLE_PRESSURE_PLATE = register(func, "maple_pressure_plate", new BlockItem(BOPBlocks.MAPLE_PRESSURE_PLATE, new Properties()));
      BOPItems.MAPLE_BUTTON = register(func, "maple_button", new BlockItem(BOPBlocks.MAPLE_BUTTON, new Properties()));
      BOPItems.REDWOOD_SAPLING = register(func, "redwood_sapling", new BlockItem(BOPBlocks.REDWOOD_SAPLING, new Properties()));
      BOPItems.REDWOOD_LEAVES = register(func, "redwood_leaves", new BlockItem(BOPBlocks.REDWOOD_LEAVES, new Properties()));
      BOPItems.REDWOOD_LOG = register(func, "redwood_log", new BlockItem(BOPBlocks.REDWOOD_LOG, new Properties()));
      BOPItems.REDWOOD_WOOD = register(func, "redwood_wood", new BlockItem(BOPBlocks.REDWOOD_WOOD, new Properties()));
      BOPItems.STRIPPED_REDWOOD_LOG = register(func, "stripped_redwood_log", new BlockItem(BOPBlocks.STRIPPED_REDWOOD_LOG, new Properties()));
      BOPItems.STRIPPED_REDWOOD_WOOD = register(func, "stripped_redwood_wood", new BlockItem(BOPBlocks.STRIPPED_REDWOOD_WOOD, new Properties()));
      BOPItems.REDWOOD_PLANKS = register(func, "redwood_planks", new BlockItem(BOPBlocks.REDWOOD_PLANKS, new Properties()));
      BOPItems.REDWOOD_STAIRS = register(func, "redwood_stairs", new BlockItem(BOPBlocks.REDWOOD_STAIRS, new Properties()));
      BOPItems.REDWOOD_SLAB = register(func, "redwood_slab", new BlockItem(BOPBlocks.REDWOOD_SLAB, new Properties()));
      BOPItems.REDWOOD_FENCE = register(func, "redwood_fence", new BlockItem(BOPBlocks.REDWOOD_FENCE, new Properties()));
      BOPItems.REDWOOD_FENCE_GATE = register(func, "redwood_fence_gate", new BlockItem(BOPBlocks.REDWOOD_FENCE_GATE, new Properties()));
      BOPItems.REDWOOD_DOOR = register(func, "redwood_door", new BlockItem(BOPBlocks.REDWOOD_DOOR, new Properties()));
      BOPItems.REDWOOD_TRAPDOOR = register(func, "redwood_trapdoor", new BlockItem(BOPBlocks.REDWOOD_TRAPDOOR, new Properties()));
      BOPItems.REDWOOD_PRESSURE_PLATE = register(func, "redwood_pressure_plate", new BlockItem(BOPBlocks.REDWOOD_PRESSURE_PLATE, new Properties()));
      BOPItems.REDWOOD_BUTTON = register(func, "redwood_button", new BlockItem(BOPBlocks.REDWOOD_BUTTON, new Properties()));
      BOPItems.MAHOGANY_SAPLING = register(func, "mahogany_sapling", new BlockItem(BOPBlocks.MAHOGANY_SAPLING, new Properties()));
      BOPItems.MAHOGANY_LEAVES = register(func, "mahogany_leaves", new BlockItem(BOPBlocks.MAHOGANY_LEAVES, new Properties()));
      BOPItems.MAHOGANY_LOG = register(func, "mahogany_log", new BlockItem(BOPBlocks.MAHOGANY_LOG, new Properties()));
      BOPItems.MAHOGANY_WOOD = register(func, "mahogany_wood", new BlockItem(BOPBlocks.MAHOGANY_WOOD, new Properties()));
      BOPItems.STRIPPED_MAHOGANY_LOG = register(func, "stripped_mahogany_log", new BlockItem(BOPBlocks.STRIPPED_MAHOGANY_LOG, new Properties()));
      BOPItems.STRIPPED_MAHOGANY_WOOD = register(func, "stripped_mahogany_wood", new BlockItem(BOPBlocks.STRIPPED_MAHOGANY_WOOD, new Properties()));
      BOPItems.MAHOGANY_PLANKS = register(func, "mahogany_planks", new BlockItem(BOPBlocks.MAHOGANY_PLANKS, new Properties()));
      BOPItems.MAHOGANY_STAIRS = register(func, "mahogany_stairs", new BlockItem(BOPBlocks.MAHOGANY_STAIRS, new Properties()));
      BOPItems.MAHOGANY_SLAB = register(func, "mahogany_slab", new BlockItem(BOPBlocks.MAHOGANY_SLAB, new Properties()));
      BOPItems.MAHOGANY_FENCE = register(func, "mahogany_fence", new BlockItem(BOPBlocks.MAHOGANY_FENCE, new Properties()));
      BOPItems.MAHOGANY_FENCE_GATE = register(func, "mahogany_fence_gate", new BlockItem(BOPBlocks.MAHOGANY_FENCE_GATE, new Properties()));
      BOPItems.MAHOGANY_DOOR = register(func, "mahogany_door", new BlockItem(BOPBlocks.MAHOGANY_DOOR, new Properties()));
      BOPItems.MAHOGANY_TRAPDOOR = register(func, "mahogany_trapdoor", new BlockItem(BOPBlocks.MAHOGANY_TRAPDOOR, new Properties()));
      BOPItems.MAHOGANY_PRESSURE_PLATE = register(func, "mahogany_pressure_plate", new BlockItem(BOPBlocks.MAHOGANY_PRESSURE_PLATE, new Properties()));
      BOPItems.MAHOGANY_BUTTON = register(func, "mahogany_button", new BlockItem(BOPBlocks.MAHOGANY_BUTTON, new Properties()));
      BOPItems.JACARANDA_SAPLING = register(func, "jacaranda_sapling", new BlockItem(BOPBlocks.JACARANDA_SAPLING, new Properties()));
      BOPItems.JACARANDA_LEAVES = register(func, "jacaranda_leaves", new BlockItem(BOPBlocks.JACARANDA_LEAVES, new Properties()));
      BOPItems.JACARANDA_LOG = register(func, "jacaranda_log", new BlockItem(BOPBlocks.JACARANDA_LOG, new Properties()));
      BOPItems.JACARANDA_WOOD = register(func, "jacaranda_wood", new BlockItem(BOPBlocks.JACARANDA_WOOD, new Properties()));
      BOPItems.STRIPPED_JACARANDA_LOG = register(func, "stripped_jacaranda_log", new BlockItem(BOPBlocks.STRIPPED_JACARANDA_LOG, new Properties()));
      BOPItems.STRIPPED_JACARANDA_WOOD = register(func, "stripped_jacaranda_wood", new BlockItem(BOPBlocks.STRIPPED_JACARANDA_WOOD, new Properties()));
      BOPItems.JACARANDA_PLANKS = register(func, "jacaranda_planks", new BlockItem(BOPBlocks.JACARANDA_PLANKS, new Properties()));
      BOPItems.JACARANDA_STAIRS = register(func, "jacaranda_stairs", new BlockItem(BOPBlocks.JACARANDA_STAIRS, new Properties()));
      BOPItems.JACARANDA_SLAB = register(func, "jacaranda_slab", new BlockItem(BOPBlocks.JACARANDA_SLAB, new Properties()));
      BOPItems.JACARANDA_FENCE = register(func, "jacaranda_fence", new BlockItem(BOPBlocks.JACARANDA_FENCE, new Properties()));
      BOPItems.JACARANDA_FENCE_GATE = register(func, "jacaranda_fence_gate", new BlockItem(BOPBlocks.JACARANDA_FENCE_GATE, new Properties()));
      BOPItems.JACARANDA_DOOR = register(func, "jacaranda_door", new BlockItem(BOPBlocks.JACARANDA_DOOR, new Properties()));
      BOPItems.JACARANDA_TRAPDOOR = register(func, "jacaranda_trapdoor", new BlockItem(BOPBlocks.JACARANDA_TRAPDOOR, new Properties()));
      BOPItems.JACARANDA_PRESSURE_PLATE = register(func, "jacaranda_pressure_plate", new BlockItem(BOPBlocks.JACARANDA_PRESSURE_PLATE, new Properties()));
      BOPItems.JACARANDA_BUTTON = register(func, "jacaranda_button", new BlockItem(BOPBlocks.JACARANDA_BUTTON, new Properties()));
      BOPItems.PALM_SAPLING = register(func, "palm_sapling", new BlockItem(BOPBlocks.PALM_SAPLING, new Properties()));
      BOPItems.PALM_LEAVES = register(func, "palm_leaves", new BlockItem(BOPBlocks.PALM_LEAVES, new Properties()));
      BOPItems.PALM_LOG = register(func, "palm_log", new BlockItem(BOPBlocks.PALM_LOG, new Properties()));
      BOPItems.PALM_WOOD = register(func, "palm_wood", new BlockItem(BOPBlocks.PALM_WOOD, new Properties()));
      BOPItems.STRIPPED_PALM_LOG = register(func, "stripped_palm_log", new BlockItem(BOPBlocks.STRIPPED_PALM_LOG, new Properties()));
      BOPItems.STRIPPED_PALM_WOOD = register(func, "stripped_palm_wood", new BlockItem(BOPBlocks.STRIPPED_PALM_WOOD, new Properties()));
      BOPItems.PALM_PLANKS = register(func, "palm_planks", new BlockItem(BOPBlocks.PALM_PLANKS, new Properties()));
      BOPItems.PALM_STAIRS = register(func, "palm_stairs", new BlockItem(BOPBlocks.PALM_STAIRS, new Properties()));
      BOPItems.PALM_SLAB = register(func, "palm_slab", new BlockItem(BOPBlocks.PALM_SLAB, new Properties()));
      BOPItems.PALM_FENCE = register(func, "palm_fence", new BlockItem(BOPBlocks.PALM_FENCE, new Properties()));
      BOPItems.PALM_FENCE_GATE = register(func, "palm_fence_gate", new BlockItem(BOPBlocks.PALM_FENCE_GATE, new Properties()));
      BOPItems.PALM_DOOR = register(func, "palm_door", new BlockItem(BOPBlocks.PALM_DOOR, new Properties()));
      BOPItems.PALM_TRAPDOOR = register(func, "palm_trapdoor", new BlockItem(BOPBlocks.PALM_TRAPDOOR, new Properties()));
      BOPItems.PALM_PRESSURE_PLATE = register(func, "palm_pressure_plate", new BlockItem(BOPBlocks.PALM_PRESSURE_PLATE, new Properties()));
      BOPItems.PALM_BUTTON = register(func, "palm_button", new BlockItem(BOPBlocks.PALM_BUTTON, new Properties()));
      BOPItems.WILLOW_SAPLING = register(func, "willow_sapling", new BlockItem(BOPBlocks.WILLOW_SAPLING, new Properties()));
      BOPItems.WILLOW_VINE = register(func, "willow_vine", new BlockItem(BOPBlocks.WILLOW_VINE, new Properties()));
      BOPItems.SPANISH_MOSS = register(func, "spanish_moss", new BlockItem(BOPBlocks.SPANISH_MOSS, new Properties()));
      BOPItems.SPANISH_MOSS_PLANT = register(func, "spanish_moss_plant", new BlockItem(BOPBlocks.SPANISH_MOSS_PLANT, new Properties()));
      BOPItems.WILLOW_LEAVES = register(func, "willow_leaves", new BlockItem(BOPBlocks.WILLOW_LEAVES, new Properties()));
      BOPItems.WILLOW_LOG = register(func, "willow_log", new BlockItem(BOPBlocks.WILLOW_LOG, new Properties()));
      BOPItems.WILLOW_WOOD = register(func, "willow_wood", new BlockItem(BOPBlocks.WILLOW_WOOD, new Properties()));
      BOPItems.STRIPPED_WILLOW_LOG = register(func, "stripped_willow_log", new BlockItem(BOPBlocks.STRIPPED_WILLOW_LOG, new Properties()));
      BOPItems.STRIPPED_WILLOW_WOOD = register(func, "stripped_willow_wood", new BlockItem(BOPBlocks.STRIPPED_WILLOW_WOOD, new Properties()));
      BOPItems.WILLOW_PLANKS = register(func, "willow_planks", new BlockItem(BOPBlocks.WILLOW_PLANKS, new Properties()));
      BOPItems.WILLOW_STAIRS = register(func, "willow_stairs", new BlockItem(BOPBlocks.WILLOW_STAIRS, new Properties()));
      BOPItems.WILLOW_SLAB = register(func, "willow_slab", new BlockItem(BOPBlocks.WILLOW_SLAB, new Properties()));
      BOPItems.WILLOW_FENCE = register(func, "willow_fence", new BlockItem(BOPBlocks.WILLOW_FENCE, new Properties()));
      BOPItems.WILLOW_FENCE_GATE = register(func, "willow_fence_gate", new BlockItem(BOPBlocks.WILLOW_FENCE_GATE, new Properties()));
      BOPItems.WILLOW_DOOR = register(func, "willow_door", new BlockItem(BOPBlocks.WILLOW_DOOR, new Properties()));
      BOPItems.WILLOW_TRAPDOOR = register(func, "willow_trapdoor", new BlockItem(BOPBlocks.WILLOW_TRAPDOOR, new Properties()));
      BOPItems.WILLOW_PRESSURE_PLATE = register(func, "willow_pressure_plate", new BlockItem(BOPBlocks.WILLOW_PRESSURE_PLATE, new Properties()));
      BOPItems.WILLOW_BUTTON = register(func, "willow_button", new BlockItem(BOPBlocks.WILLOW_BUTTON, new Properties()));
      BOPItems.DEAD_SAPLING = register(func, "dead_sapling", new BlockItem(BOPBlocks.DEAD_SAPLING, new Properties()));
      BOPItems.DEAD_BRANCH = register(func, "dead_branch", new BlockItem(BOPBlocks.DEAD_BRANCH, new Properties()));
      BOPItems.DEAD_LEAVES = register(func, "dead_leaves", new BlockItem(BOPBlocks.DEAD_LEAVES, new Properties()));
      BOPItems.DEAD_LOG = register(func, "dead_log", new BlockItem(BOPBlocks.DEAD_LOG, new Properties()));
      BOPItems.DEAD_WOOD = register(func, "dead_wood", new BlockItem(BOPBlocks.DEAD_WOOD, new Properties()));
      BOPItems.STRIPPED_DEAD_LOG = register(func, "stripped_dead_log", new BlockItem(BOPBlocks.STRIPPED_DEAD_LOG, new Properties()));
      BOPItems.STRIPPED_DEAD_WOOD = register(func, "stripped_dead_wood", new BlockItem(BOPBlocks.STRIPPED_DEAD_WOOD, new Properties()));
      BOPItems.DEAD_PLANKS = register(func, "dead_planks", new BlockItem(BOPBlocks.DEAD_PLANKS, new Properties()));
      BOPItems.DEAD_STAIRS = register(func, "dead_stairs", new BlockItem(BOPBlocks.DEAD_STAIRS, new Properties()));
      BOPItems.DEAD_SLAB = register(func, "dead_slab", new BlockItem(BOPBlocks.DEAD_SLAB, new Properties()));
      BOPItems.DEAD_FENCE = register(func, "dead_fence", new BlockItem(BOPBlocks.DEAD_FENCE, new Properties()));
      BOPItems.DEAD_FENCE_GATE = register(func, "dead_fence_gate", new BlockItem(BOPBlocks.DEAD_FENCE_GATE, new Properties()));
      BOPItems.DEAD_DOOR = register(func, "dead_door", new BlockItem(BOPBlocks.DEAD_DOOR, new Properties()));
      BOPItems.DEAD_TRAPDOOR = register(func, "dead_trapdoor", new BlockItem(BOPBlocks.DEAD_TRAPDOOR, new Properties()));
      BOPItems.DEAD_PRESSURE_PLATE = register(func, "dead_pressure_plate", new BlockItem(BOPBlocks.DEAD_PRESSURE_PLATE, new Properties()));
      BOPItems.DEAD_BUTTON = register(func, "dead_button", new BlockItem(BOPBlocks.DEAD_BUTTON, new Properties()));
      BOPItems.MAGIC_SAPLING = register(func, "magic_sapling", new BlockItem(BOPBlocks.MAGIC_SAPLING, new Properties()));
      BOPItems.MAGIC_LEAVES = register(func, "magic_leaves", new BlockItem(BOPBlocks.MAGIC_LEAVES, new Properties()));
      BOPItems.MAGIC_LOG = register(func, "magic_log", new BlockItem(BOPBlocks.MAGIC_LOG, new Properties()));
      BOPItems.MAGIC_WOOD = register(func, "magic_wood", new BlockItem(BOPBlocks.MAGIC_WOOD, new Properties()));
      BOPItems.STRIPPED_MAGIC_LOG = register(func, "stripped_magic_log", new BlockItem(BOPBlocks.STRIPPED_MAGIC_LOG, new Properties()));
      BOPItems.STRIPPED_MAGIC_WOOD = register(func, "stripped_magic_wood", new BlockItem(BOPBlocks.STRIPPED_MAGIC_WOOD, new Properties()));
      BOPItems.MAGIC_PLANKS = register(func, "magic_planks", new BlockItem(BOPBlocks.MAGIC_PLANKS, new Properties()));
      BOPItems.MAGIC_STAIRS = register(func, "magic_stairs", new BlockItem(BOPBlocks.MAGIC_STAIRS, new Properties()));
      BOPItems.MAGIC_SLAB = register(func, "magic_slab", new BlockItem(BOPBlocks.MAGIC_SLAB, new Properties()));
      BOPItems.MAGIC_FENCE = register(func, "magic_fence", new BlockItem(BOPBlocks.MAGIC_FENCE, new Properties()));
      BOPItems.MAGIC_FENCE_GATE = register(func, "magic_fence_gate", new BlockItem(BOPBlocks.MAGIC_FENCE_GATE, new Properties()));
      BOPItems.MAGIC_DOOR = register(func, "magic_door", new BlockItem(BOPBlocks.MAGIC_DOOR, new Properties()));
      BOPItems.MAGIC_TRAPDOOR = register(func, "magic_trapdoor", new BlockItem(BOPBlocks.MAGIC_TRAPDOOR, new Properties()));
      BOPItems.MAGIC_PRESSURE_PLATE = register(func, "magic_pressure_plate", new BlockItem(BOPBlocks.MAGIC_PRESSURE_PLATE, new Properties()));
      BOPItems.MAGIC_BUTTON = register(func, "magic_button", new BlockItem(BOPBlocks.MAGIC_BUTTON, new Properties()));
      BOPItems.UMBRAN_SAPLING = register(func, "umbran_sapling", new BlockItem(BOPBlocks.UMBRAN_SAPLING, new Properties()));
      BOPItems.UMBRAN_LEAVES = register(func, "umbran_leaves", new BlockItem(BOPBlocks.UMBRAN_LEAVES, new Properties()));
      BOPItems.UMBRAN_LOG = register(func, "umbran_log", new BlockItem(BOPBlocks.UMBRAN_LOG, new Properties()));
      BOPItems.UMBRAN_WOOD = register(func, "umbran_wood", new BlockItem(BOPBlocks.UMBRAN_WOOD, new Properties()));
      BOPItems.STRIPPED_UMBRAN_LOG = register(func, "stripped_umbran_log", new BlockItem(BOPBlocks.STRIPPED_UMBRAN_LOG, new Properties()));
      BOPItems.STRIPPED_UMBRAN_WOOD = register(func, "stripped_umbran_wood", new BlockItem(BOPBlocks.STRIPPED_UMBRAN_WOOD, new Properties()));
      BOPItems.UMBRAN_PLANKS = register(func, "umbran_planks", new BlockItem(BOPBlocks.UMBRAN_PLANKS, new Properties()));
      BOPItems.UMBRAN_STAIRS = register(func, "umbran_stairs", new BlockItem(BOPBlocks.UMBRAN_STAIRS, new Properties()));
      BOPItems.UMBRAN_SLAB = register(func, "umbran_slab", new BlockItem(BOPBlocks.UMBRAN_SLAB, new Properties()));
      BOPItems.UMBRAN_FENCE = register(func, "umbran_fence", new BlockItem(BOPBlocks.UMBRAN_FENCE, new Properties()));
      BOPItems.UMBRAN_FENCE_GATE = register(func, "umbran_fence_gate", new BlockItem(BOPBlocks.UMBRAN_FENCE_GATE, new Properties()));
      BOPItems.UMBRAN_DOOR = register(func, "umbran_door", new BlockItem(BOPBlocks.UMBRAN_DOOR, new Properties()));
      BOPItems.UMBRAN_TRAPDOOR = register(func, "umbran_trapdoor", new BlockItem(BOPBlocks.UMBRAN_TRAPDOOR, new Properties()));
      BOPItems.UMBRAN_PRESSURE_PLATE = register(func, "umbran_pressure_plate", new BlockItem(BOPBlocks.UMBRAN_PRESSURE_PLATE, new Properties()));
      BOPItems.UMBRAN_BUTTON = register(func, "umbran_button", new BlockItem(BOPBlocks.UMBRAN_BUTTON, new Properties()));
      BOPItems.HELLBARK_SAPLING = register(func, "hellbark_sapling", new BlockItem(BOPBlocks.HELLBARK_SAPLING, new Properties()));
      BOPItems.HELLBARK_LEAVES = register(func, "hellbark_leaves", new BlockItem(BOPBlocks.HELLBARK_LEAVES, new Properties()));
      BOPItems.HELLBARK_LOG = register(func, "hellbark_log", new BlockItem(BOPBlocks.HELLBARK_LOG, new Properties()));
      BOPItems.HELLBARK_WOOD = register(func, "hellbark_wood", new BlockItem(BOPBlocks.HELLBARK_WOOD, new Properties()));
      BOPItems.STRIPPED_HELLBARK_LOG = register(func, "stripped_hellbark_log", new BlockItem(BOPBlocks.STRIPPED_HELLBARK_LOG, new Properties()));
      BOPItems.STRIPPED_HELLBARK_WOOD = register(func, "stripped_hellbark_wood", new BlockItem(BOPBlocks.STRIPPED_HELLBARK_WOOD, new Properties()));
      BOPItems.HELLBARK_PLANKS = register(func, "hellbark_planks", new BlockItem(BOPBlocks.HELLBARK_PLANKS, new Properties()));
      BOPItems.HELLBARK_STAIRS = register(func, "hellbark_stairs", new BlockItem(BOPBlocks.HELLBARK_STAIRS, new Properties()));
      BOPItems.HELLBARK_SLAB = register(func, "hellbark_slab", new BlockItem(BOPBlocks.HELLBARK_SLAB, new Properties()));
      BOPItems.HELLBARK_FENCE = register(func, "hellbark_fence", new BlockItem(BOPBlocks.HELLBARK_FENCE, new Properties()));
      BOPItems.HELLBARK_FENCE_GATE = register(func, "hellbark_fence_gate", new BlockItem(BOPBlocks.HELLBARK_FENCE_GATE, new Properties()));
      BOPItems.HELLBARK_DOOR = register(func, "hellbark_door", new BlockItem(BOPBlocks.HELLBARK_DOOR, new Properties()));
      BOPItems.HELLBARK_TRAPDOOR = register(func, "hellbark_trapdoor", new BlockItem(BOPBlocks.HELLBARK_TRAPDOOR, new Properties()));
      BOPItems.HELLBARK_PRESSURE_PLATE = register(func, "hellbark_pressure_plate", new BlockItem(BOPBlocks.HELLBARK_PRESSURE_PLATE, new Properties()));
      BOPItems.HELLBARK_BUTTON = register(func, "hellbark_button", new BlockItem(BOPBlocks.HELLBARK_BUTTON, new Properties()));
      BOPItems.EMPYREAL_SAPLING = register(func, "empyreal_sapling", new BlockItem(BOPBlocks.EMPYREAL_SAPLING, new Properties()));
      BOPItems.EMPYREAL_LEAVES = register(func, "empyreal_leaves", new BlockItem(BOPBlocks.EMPYREAL_LEAVES, new Properties()));
      BOPItems.EMPYREAL_LOG = register(func, "empyreal_log", new BlockItem(BOPBlocks.EMPYREAL_LOG, new Properties()));
      BOPItems.EMPYREAL_WOOD = register(func, "empyreal_wood", new BlockItem(BOPBlocks.EMPYREAL_WOOD, new Properties()));
      BOPItems.STRIPPED_EMPYREAL_LOG = register(func, "stripped_empyreal_log", new BlockItem(BOPBlocks.STRIPPED_EMPYREAL_LOG, new Properties()));
      BOPItems.STRIPPED_EMPYREAL_WOOD = register(func, "stripped_empyreal_wood", new BlockItem(BOPBlocks.STRIPPED_EMPYREAL_WOOD, new Properties()));
      BOPItems.EMPYREAL_PLANKS = register(func, "empyreal_planks", new BlockItem(BOPBlocks.EMPYREAL_PLANKS, new Properties()));
      BOPItems.EMPYREAL_STAIRS = register(func, "empyreal_stairs", new BlockItem(BOPBlocks.EMPYREAL_STAIRS, new Properties()));
      BOPItems.EMPYREAL_SLAB = register(func, "empyreal_slab", new BlockItem(BOPBlocks.EMPYREAL_SLAB, new Properties()));
      BOPItems.EMPYREAL_FENCE = register(func, "empyreal_fence", new BlockItem(BOPBlocks.EMPYREAL_FENCE, new Properties()));
      BOPItems.EMPYREAL_FENCE_GATE = register(func, "empyreal_fence_gate", new BlockItem(BOPBlocks.EMPYREAL_FENCE_GATE, new Properties()));
      BOPItems.EMPYREAL_DOOR = register(func, "empyreal_door", new BlockItem(BOPBlocks.EMPYREAL_DOOR, new Properties()));
      BOPItems.EMPYREAL_TRAPDOOR = register(func, "empyreal_trapdoor", new BlockItem(BOPBlocks.EMPYREAL_TRAPDOOR, new Properties()));
      BOPItems.EMPYREAL_PRESSURE_PLATE = register(func, "empyreal_pressure_plate", new BlockItem(BOPBlocks.EMPYREAL_PRESSURE_PLATE, new Properties()));
      BOPItems.EMPYREAL_BUTTON = register(func, "empyreal_button", new BlockItem(BOPBlocks.EMPYREAL_BUTTON, new Properties()));
      BOPItems.ROSE = register(func, "rose", new BlockItem(BOPBlocks.ROSE, new Properties()));
      BOPItems.VIOLET = register(func, "violet", new BlockItem(BOPBlocks.VIOLET, new Properties()));
      BOPItems.LAVENDER = register(func, "lavender", new BlockItem(BOPBlocks.LAVENDER, new Properties()));
      BOPItems.TALL_LAVENDER = register(func, "tall_lavender", new BlockItem(BOPBlocks.TALL_LAVENDER, new Properties()));
      BOPItems.WHITE_LAVENDER = register(func, "white_lavender", new BlockItem(BOPBlocks.WHITE_LAVENDER, new Properties()));
      BOPItems.TALL_WHITE_LAVENDER = register(func, "tall_white_lavender", new BlockItem(BOPBlocks.TALL_WHITE_LAVENDER, new Properties()));
      BOPItems.BLUE_HYDRANGEA = register(func, "blue_hydrangea", new BlockItem(BOPBlocks.BLUE_HYDRANGEA, new Properties()));
      BOPItems.WILDFLOWER = register(func, "wildflower", new BlockItem(BOPBlocks.WILDFLOWER, new Properties()));
      BOPItems.GOLDENROD = register(func, "goldenrod", new BlockItem(BOPBlocks.GOLDENROD, new Properties()));
      BOPItems.ORANGE_COSMOS = register(func, "orange_cosmos", new BlockItem(BOPBlocks.ORANGE_COSMOS, new Properties()));
      BOPItems.PINK_DAFFODIL = register(func, "pink_daffodil", new BlockItem(BOPBlocks.PINK_DAFFODIL, new Properties()));
      BOPItems.PINK_HIBISCUS = register(func, "pink_hibiscus", new BlockItem(BOPBlocks.PINK_HIBISCUS, new Properties()));
      BOPItems.WHITE_PETALS = register(func, "white_petals", new BlockItem(BOPBlocks.WHITE_PETALS, new Properties()));
      BOPItems.ICY_IRIS = register(func, "icy_iris", new BlockItem(BOPBlocks.ICY_IRIS, new Properties()));
      BOPItems.GLOWFLOWER = register(func, "glowflower", new BlockItem(BOPBlocks.GLOWFLOWER, new Properties()));
      BOPItems.WILTED_LILY = register(func, "wilted_lily", new BlockItem(BOPBlocks.WILTED_LILY, new Properties()));
      BOPItems.BURNING_BLOSSOM = register(func, "burning_blossom", new BlockItem(BOPBlocks.BURNING_BLOSSOM, new Properties()));
      BOPItems.ENDBLOOM = register(func, "endbloom", new BlockItem(BOPBlocks.ENDBLOOM, new Properties()));
      BOPItems.SPROUT = register(func, "sprout", new BlockItem(BOPBlocks.SPROUT, new Properties()));
      BOPItems.BUSH = register(func, "bush", new BlockItem(BOPBlocks.BUSH, new Properties()));
      BOPItems.HIGH_GRASS = register(func, "high_grass", new BlockItem(BOPBlocks.HIGH_GRASS, new Properties()));
      BOPItems.HIGH_GRASS_PLANT = register(func, "high_grass_plant", new BlockItem(BOPBlocks.HIGH_GRASS_PLANT, new Properties()));
      BOPItems.CLOVER = register(func, "clover", new BlockItem(BOPBlocks.CLOVER, new Properties()));
      BOPItems.HUGE_CLOVER_PETAL = register(func, "huge_clover_petal", new BlockItem(BOPBlocks.HUGE_CLOVER_PETAL, new Properties()));
      BOPItems.HUGE_LILY_PAD = register(func, "huge_lily_pad", new PlaceOnWaterBlockItem(BOPBlocks.HUGE_LILY_PAD, new Properties()));
      BOPItems.WATERLILY = register(func, "waterlily", new PlaceOnWaterBlockItem(BOPBlocks.WATERLILY, new Properties()));
      BOPItems.DUNE_GRASS = register(func, "dune_grass", new BlockItem(BOPBlocks.DUNE_GRASS, new Properties()));
      BOPItems.DESERT_GRASS = register(func, "desert_grass", new BlockItem(BOPBlocks.DESERT_GRASS, new Properties()));
      BOPItems.DEAD_GRASS = register(func, "dead_grass", new BlockItem(BOPBlocks.DEAD_GRASS, new Properties()));
      BOPItems.TUNDRA_SHRUB = register(func, "tundra_shrub", new BlockItem(BOPBlocks.TUNDRA_SHRUB, new Properties()));
      BOPItems.ENDERPHYTE = register(func, "enderphyte", new BlockItem(BOPBlocks.ENDERPHYTE, new Properties()));
      BOPItems.LUMALOOP = register(func, "lumaloop", new BlockItem(BOPBlocks.LUMALOOP, new Properties()));
      BOPItems.LUMALOOP_PLANT = register(func, "lumaloop_plant", new BlockItem(BOPBlocks.LUMALOOP_PLANT, new Properties()));
      BOPItems.BARLEY = register(func, "barley", new BlockItem(BOPBlocks.BARLEY, new Properties()));
      BOPItems.SEA_OATS = register(func, "sea_oats", new BlockItem(BOPBlocks.SEA_OATS, new Properties()));
      BOPItems.CATTAIL = register(func, "cattail", new BlockItem(BOPBlocks.CATTAIL, new Properties()));
      BOPItems.REED = register(func, "reed", new BlockItem(BOPBlocks.REED, new Properties()));
      BOPItems.WATERGRASS = register(func, "watergrass", new BlockItem(BOPBlocks.WATERGRASS, new Properties()));
      BOPItems.TINY_CACTUS = register(func, "tiny_cactus", new BlockItem(BOPBlocks.TINY_CACTUS, new Properties()));
      BOPItems.BRAMBLE = register(func, "bramble", new BlockItem(BOPBlocks.BRAMBLE, new Properties()));
      BOPItems.BRAMBLE_LEAVES = register(func, "bramble_leaves", new BlockItem(BOPBlocks.BRAMBLE_LEAVES, new Properties()));
      BOPItems.POTTED_ORIGIN_SAPLING = register(func, "potted_origin_sapling", new BlockItem(BOPBlocks.POTTED_ORIGIN_SAPLING, new Properties()));
      BOPItems.POTTED_FLOWERING_OAK_SAPLING = register(
         func, "potted_flowering_oak_sapling", new BlockItem(BOPBlocks.POTTED_FLOWERING_OAK_SAPLING, new Properties())
      );
      BOPItems.POTTED_CYPRESS_SAPLING = register(func, "potted_cypress_sapling", new BlockItem(BOPBlocks.POTTED_CYPRESS_SAPLING, new Properties()));
      BOPItems.POTTED_SNOWBLOSSOM_SAPLING = register(func, "potted_snowblossom_sapling", new BlockItem(BOPBlocks.POTTED_SNOWBLOSSOM_SAPLING, new Properties()));
      BOPItems.POTTED_RAINBOW_BIRCH_SAPLING = register(
         func, "potted_rainbow_birch_sapling", new BlockItem(BOPBlocks.POTTED_RAINBOW_BIRCH_SAPLING, new Properties())
      );
      BOPItems.POTTED_FIR_SAPLING = register(func, "potted_fir_sapling", new BlockItem(BOPBlocks.POTTED_FIR_SAPLING, new Properties()));
      BOPItems.POTTED_PINE_SAPLING = register(func, "potted_pine_sapling", new BlockItem(BOPBlocks.POTTED_PINE_SAPLING, new Properties()));
      BOPItems.POTTED_RED_MAPLE_SAPLING = register(func, "potted_red_maple_sapling", new BlockItem(BOPBlocks.POTTED_RED_MAPLE_SAPLING, new Properties()));
      BOPItems.POTTED_ORANGE_MAPLE_SAPLING = register(
         func, "potted_orange_maple_sapling", new BlockItem(BOPBlocks.POTTED_ORANGE_MAPLE_SAPLING, new Properties())
      );
      BOPItems.POTTED_YELLOW_MAPLE_SAPLING = register(
         func, "potted_yellow_maple_sapling", new BlockItem(BOPBlocks.POTTED_YELLOW_MAPLE_SAPLING, new Properties())
      );
      BOPItems.POTTED_REDWOOD_SAPLING = register(func, "potted_redwood_sapling", new BlockItem(BOPBlocks.POTTED_REDWOOD_SAPLING, new Properties()));
      BOPItems.POTTED_MAHOGANY_SAPLING = register(func, "potted_mahogany_sapling", new BlockItem(BOPBlocks.POTTED_MAHOGANY_SAPLING, new Properties()));
      BOPItems.POTTED_JACARANDA_SAPLING = register(func, "potted_jacaranda_sapling", new BlockItem(BOPBlocks.POTTED_JACARANDA_SAPLING, new Properties()));
      BOPItems.POTTED_PALM_SAPLING = register(func, "potted_palm_sapling", new BlockItem(BOPBlocks.POTTED_PALM_SAPLING, new Properties()));
      BOPItems.POTTED_WILLOW_SAPLING = register(func, "potted_willow_sapling", new BlockItem(BOPBlocks.POTTED_WILLOW_SAPLING, new Properties()));
      BOPItems.POTTED_DEAD_SAPLING = register(func, "potted_dead_sapling", new BlockItem(BOPBlocks.POTTED_DEAD_SAPLING, new Properties()));
      BOPItems.POTTED_MAGIC_SAPLING = register(func, "potted_magic_sapling", new BlockItem(BOPBlocks.POTTED_MAGIC_SAPLING, new Properties()));
      BOPItems.POTTED_UMBRAN_SAPLING = register(func, "potted_umbran_sapling", new BlockItem(BOPBlocks.POTTED_UMBRAN_SAPLING, new Properties()));
      BOPItems.POTTED_HELLBARK_SAPLING = register(func, "potted_hellbark_sapling", new BlockItem(BOPBlocks.POTTED_HELLBARK_SAPLING, new Properties()));
      BOPItems.POTTED_EMPYREAL_SAPLING = register(func, "potted_empyreal_sapling", new BlockItem(BOPBlocks.POTTED_EMPYREAL_SAPLING, new Properties()));
      BOPItems.POTTED_ROSE = register(func, "potted_rose", new BlockItem(BOPBlocks.POTTED_ROSE, new Properties()));
      BOPItems.POTTED_VIOLET = register(func, "potted_violet", new BlockItem(BOPBlocks.POTTED_VIOLET, new Properties()));
      BOPItems.POTTED_LAVENDER = register(func, "potted_lavender", new BlockItem(BOPBlocks.POTTED_LAVENDER, new Properties()));
      BOPItems.POTTED_WHITE_LAVENDER = register(func, "potted_white_lavender", new BlockItem(BOPBlocks.POTTED_WHITE_LAVENDER, new Properties()));
      BOPItems.POTTED_ORANGE_COSMOS = register(func, "potted_orange_cosmos", new BlockItem(BOPBlocks.POTTED_ORANGE_COSMOS, new Properties()));
      BOPItems.POTTED_PINK_DAFFODIL = register(func, "potted_pink_daffodil", new BlockItem(BOPBlocks.POTTED_PINK_DAFFODIL, new Properties()));
      BOPItems.POTTED_PINK_HIBISCUS = register(func, "potted_pink_hibiscus", new BlockItem(BOPBlocks.POTTED_PINK_HIBISCUS, new Properties()));
      BOPItems.POTTED_GLOWFLOWER = register(func, "potted_glowflower", new BlockItem(BOPBlocks.POTTED_GLOWFLOWER, new Properties()));
      BOPItems.POTTED_WILTED_LILY = register(func, "potted_wilted_lily", new BlockItem(BOPBlocks.POTTED_WILTED_LILY, new Properties()));
      BOPItems.POTTED_BURNING_BLOSSOM = register(func, "potted_burning_blossom", new BlockItem(BOPBlocks.POTTED_BURNING_BLOSSOM, new Properties()));
      BOPItems.POTTED_ENDBLOOM = register(func, "potted_endbloom", new BlockItem(BOPBlocks.POTTED_ENDBLOOM, new Properties()));
      BOPItems.POTTED_SPROUT = register(func, "potted_sprout", new BlockItem(BOPBlocks.POTTED_SPROUT, new Properties()));
      BOPItems.POTTED_TINY_CACTUS = register(func, "potted_tiny_cactus", new BlockItem(BOPBlocks.POTTED_TINY_CACTUS, new Properties()));
      BOPItems.POTTED_TOADSTOOL = register(func, "potted_toadstool", new BlockItem(BOPBlocks.POTTED_TOADSTOOL, new Properties()));
      BOPItems.POTTED_GLOWSHROOM = register(func, "potted_glowshroom", new BlockItem(BOPBlocks.POTTED_GLOWSHROOM, new Properties()));
   }

   private static Item register(BiConsumer<ResourceLocation, Item> func, Item item, String name) {
      return register(func, name, item);
   }

   private static Item register(BiConsumer<ResourceLocation, Item> func, String name, Item item) {
      func.accept(ResourceLocation.fromNamespaceAndPath("biomesoplenty", name), item);
      return item;
   }
}
