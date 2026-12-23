package biomesoplenty.init;

import biomesoplenty.api.block.BOPBlockSetTypes;
import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.api.block.BOPFluids;
import biomesoplenty.api.block.BOPWoodTypes;
import biomesoplenty.api.sound.BOPSounds;
import biomesoplenty.block.AlgalEndStoneBlock;
import biomesoplenty.block.AnomalyBlock;
import biomesoplenty.block.BarnaclesBlock;
import biomesoplenty.block.BlackstoneDecorationBlock;
import biomesoplenty.block.BloodBlock;
import biomesoplenty.block.BrambleBlock;
import biomesoplenty.block.BrambleLeavesBlock;
import biomesoplenty.block.BrimstoneBudBlock;
import biomesoplenty.block.BrimstoneClusterBlock;
import biomesoplenty.block.BrimstoneFumaroleBlock;
import biomesoplenty.block.CeilingHangingSignBlockBOP;
import biomesoplenty.block.CloverBlock;
import biomesoplenty.block.DeadBranchBlock;
import biomesoplenty.block.DoublePlantBlockBOP;
import biomesoplenty.block.DoubleWaterPlantBlock;
import biomesoplenty.block.DoubleWatersidePlantBlock;
import biomesoplenty.block.DriedSaltBlock;
import biomesoplenty.block.EyebulbBlock;
import biomesoplenty.block.FleshBlock;
import biomesoplenty.block.FleshTendonsBlock;
import biomesoplenty.block.FleshTendonsBottomBlock;
import biomesoplenty.block.FlowerBlockBOP;
import biomesoplenty.block.FoliageBlockBOP;
import biomesoplenty.block.GlowingMossBlock;
import biomesoplenty.block.GlowwormSilkBlock;
import biomesoplenty.block.GlowwormSilkBottomBlock;
import biomesoplenty.block.HairBlock;
import biomesoplenty.block.HangingCobwebBlock;
import biomesoplenty.block.HangingCobwebBottomBlock;
import biomesoplenty.block.HighGrassBlock;
import biomesoplenty.block.HighGrassPlantBlock;
import biomesoplenty.block.HugeCloverPetalBlock;
import biomesoplenty.block.HugeLilyPadBlock;
import biomesoplenty.block.JacarandaLeavesBlock;
import biomesoplenty.block.LeafPileBlock;
import biomesoplenty.block.LumaloopBlock;
import biomesoplenty.block.LumaloopPlantBlock;
import biomesoplenty.block.MagicLeavesBlock;
import biomesoplenty.block.MushroomBlockBOP;
import biomesoplenty.block.NullBlock;
import biomesoplenty.block.NullLeavesBlock;
import biomesoplenty.block.NullPlantBlock;
import biomesoplenty.block.OrangeMapleLeavesBlock;
import biomesoplenty.block.OriginGrassBlock;
import biomesoplenty.block.OvergrownSandBlock;
import biomesoplenty.block.PusBubbleBlock;
import biomesoplenty.block.RedMapleLeavesBlock;
import biomesoplenty.block.SandBlockBOP;
import biomesoplenty.block.SaplingBlockBOP;
import biomesoplenty.block.SeaOatsBlock;
import biomesoplenty.block.SnowblossomLeavesBlock;
import biomesoplenty.block.SpanishMossBlock;
import biomesoplenty.block.SpanishMossBottomBlock;
import biomesoplenty.block.SpiderEggBlock;
import biomesoplenty.block.StandingSignBlockBOP;
import biomesoplenty.block.StringyCobwebBlock;
import biomesoplenty.block.TallFlowerBlockBOP;
import biomesoplenty.block.ThermalCalciteBlock;
import biomesoplenty.block.ThermalCalciteVentBlock;
import biomesoplenty.block.TinyCactusBlock;
import biomesoplenty.block.WallHangingSignBlockBOP;
import biomesoplenty.block.WallSignBlockBOP;
import biomesoplenty.block.WaterlilyBlockBOP;
import biomesoplenty.block.WebbingBlock;
import biomesoplenty.block.WildflowerBlock;
import biomesoplenty.block.WillowLeavesBlock;
import biomesoplenty.block.WispjellyBlock;
import biomesoplenty.block.YellowMapleLeavesBlock;
import biomesoplenty.block.trees.BOPTreeGrowers;
import biomesoplenty.worldgen.BOPSurfaceRuleData;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import terrablender.api.SurfaceRuleManager;
import terrablender.api.SurfaceRuleManager.RuleCategory;

public class ModBlocks {
   public static void setup(BiConsumer<ResourceLocation, Block> func) {
      registerBlocks(func);
      registerSurfaceRules();
   }

   private static void registerSurfaceRules() {
      SurfaceRuleManager.addSurfaceRules(RuleCategory.OVERWORLD, "biomesoplenty", BOPSurfaceRuleData.overworld());
      SurfaceRuleManager.addSurfaceRules(RuleCategory.NETHER, "biomesoplenty", BOPSurfaceRuleData.nether());
      SurfaceRuleManager.addSurfaceRules(RuleCategory.END, "biomesoplenty", BOPSurfaceRuleData.end());
   }

   private static void registerBlocks(BiConsumer<ResourceLocation, Block> func) {
      BOPBlocks.BLOOD = register(
         func,
         new BloodBlock(
            BOPFluids.FLOWING_BLOOD,
            Properties.of()
               .replaceable()
               .pushReaction(PushReaction.DESTROY)
               .liquid()
               .noCollission()
               .randomTicks()
               .noLootTable()
               .mapColor(MapColor.CRIMSON_NYLIUM)
               .sound(SoundType.EMPTY)
               .strength(100.0F)
         ),
         "blood"
      );
      BOPBlocks.LIQUID_NULL = register(
         func,
         new BloodBlock(
            BOPFluids.FLOWING_LIQUID_NULL,
            Properties.of()
               .replaceable()
               .pushReaction(PushReaction.DESTROY)
               .liquid()
               .noCollission()
               .randomTicks()
               .noLootTable()
               .sound(SoundType.EMPTY)
               .strength(100.0F)
         ),
         "liquid_null"
      );
      BOPBlocks.WHITE_SAND = register(
         func,
         new SandBlockBOP(
            new ColorRGBA(15987172), Properties.of().instrument(NoteBlockInstrument.SNARE).mapColor(MapColor.QUARTZ).strength(0.5F).sound(SoundType.SAND)
         ),
         "white_sand"
      );
      BOPBlocks.WHITE_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(0.8F)),
         "white_sandstone"
      );
      BOPBlocks.WHITE_SANDSTONE_STAIRS = register(
         func, new StairBlock(BOPBlocks.WHITE_SANDSTONE.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.WHITE_SANDSTONE)), "white_sandstone_stairs"
      );
      BOPBlocks.WHITE_SANDSTONE_SLAB = register(func, new SlabBlock(Properties.ofFullCopy(BOPBlocks.WHITE_SANDSTONE)), "white_sandstone_slab");
      BOPBlocks.WHITE_SANDSTONE_WALL = register(func, new WallBlock(Properties.ofFullCopy(BOPBlocks.WHITE_SANDSTONE).forceSolidOn()), "white_sandstone_wall");
      BOPBlocks.SMOOTH_WHITE_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(2.0F, 6.0F)),
         "smooth_white_sandstone"
      );
      BOPBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS = register(
         func,
         new StairBlock(BOPBlocks.WHITE_SANDSTONE.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.SMOOTH_WHITE_SANDSTONE)),
         "smooth_white_sandstone_stairs"
      );
      BOPBlocks.SMOOTH_WHITE_SANDSTONE_SLAB = register(
         func, new SlabBlock(Properties.ofFullCopy(BOPBlocks.SMOOTH_WHITE_SANDSTONE)), "smooth_white_sandstone_slab"
      );
      BOPBlocks.CUT_WHITE_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(0.8F)),
         "cut_white_sandstone"
      );
      BOPBlocks.CUT_WHITE_SANDSTONE_SLAB = register(func, new SlabBlock(Properties.ofFullCopy(BOPBlocks.CUT_WHITE_SANDSTONE)), "cut_white_sandstone_slab");
      BOPBlocks.CHISELED_WHITE_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(0.8F)),
         "chiseled_white_sandstone"
      );
      BOPBlocks.ORANGE_SAND = register(
         func,
         new SandBlockBOP(
            new ColorRGBA(13408865), Properties.of().instrument(NoteBlockInstrument.SNARE).mapColor(MapColor.COLOR_ORANGE).strength(0.5F).sound(SoundType.SAND)
         ),
         "orange_sand"
      );
      BOPBlocks.ORANGE_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(0.8F)),
         "orange_sandstone"
      );
      BOPBlocks.ORANGE_SANDSTONE_STAIRS = register(
         func, new StairBlock(BOPBlocks.ORANGE_SANDSTONE.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.ORANGE_SANDSTONE)), "orange_sandstone_stairs"
      );
      BOPBlocks.ORANGE_SANDSTONE_SLAB = register(func, new SlabBlock(Properties.ofFullCopy(BOPBlocks.ORANGE_SANDSTONE)), "orange_sandstone_slab");
      BOPBlocks.ORANGE_SANDSTONE_WALL = register(func, new WallBlock(Properties.ofFullCopy(BOPBlocks.ORANGE_SANDSTONE).forceSolidOn()), "orange_sandstone_wall");
      BOPBlocks.SMOOTH_ORANGE_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(2.0F, 6.0F)),
         "smooth_orange_sandstone"
      );
      BOPBlocks.SMOOTH_ORANGE_SANDSTONE_STAIRS = register(
         func,
         new StairBlock(BOPBlocks.ORANGE_SANDSTONE.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.SMOOTH_ORANGE_SANDSTONE)),
         "smooth_orange_sandstone_stairs"
      );
      BOPBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB = register(
         func, new SlabBlock(Properties.ofFullCopy(BOPBlocks.SMOOTH_ORANGE_SANDSTONE)), "smooth_orange_sandstone_slab"
      );
      BOPBlocks.CUT_ORANGE_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(0.8F)),
         "cut_orange_sandstone"
      );
      BOPBlocks.CUT_ORANGE_SANDSTONE_SLAB = register(func, new SlabBlock(Properties.ofFullCopy(BOPBlocks.CUT_ORANGE_SANDSTONE)), "cut_orange_sandstone_slab");
      BOPBlocks.CHISELED_ORANGE_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(0.8F)),
         "chiseled_orange_sandstone"
      );
      BOPBlocks.MOSSY_BLACK_SAND = register(
         func,
         new OvergrownSandBlock(
            new ColorRGBA(2960431),
            Properties.of().instrument(NoteBlockInstrument.SNARE).mapColor(MapColor.COLOR_GREEN).strength(0.5F).randomTicks().sound(SoundType.MOSS)
         ),
         "mossy_black_sand"
      );
      BOPBlocks.BLACK_SAND = register(
         func,
         new SandBlockBOP(
            new ColorRGBA(2960431), Properties.of().instrument(NoteBlockInstrument.SNARE).mapColor(MapColor.COLOR_BLACK).strength(0.5F).sound(SoundType.SAND)
         ),
         "black_sand"
      );
      BOPBlocks.BLACK_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(0.8F)),
         "black_sandstone"
      );
      BOPBlocks.BLACK_SANDSTONE_STAIRS = register(
         func, new StairBlock(BOPBlocks.BLACK_SANDSTONE.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.BLACK_SANDSTONE)), "black_sandstone_stairs"
      );
      BOPBlocks.BLACK_SANDSTONE_SLAB = register(func, new SlabBlock(Properties.ofFullCopy(BOPBlocks.BLACK_SANDSTONE)), "black_sandstone_slab");
      BOPBlocks.BLACK_SANDSTONE_WALL = register(func, new WallBlock(Properties.ofFullCopy(BOPBlocks.BLACK_SANDSTONE).forceSolidOn()), "black_sandstone_wall");
      BOPBlocks.SMOOTH_BLACK_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(2.0F, 6.0F)),
         "smooth_black_sandstone"
      );
      BOPBlocks.SMOOTH_BLACK_SANDSTONE_STAIRS = register(
         func,
         new StairBlock(BOPBlocks.BLACK_SANDSTONE.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.SMOOTH_BLACK_SANDSTONE)),
         "smooth_black_sandstone_stairs"
      );
      BOPBlocks.SMOOTH_BLACK_SANDSTONE_SLAB = register(
         func, new SlabBlock(Properties.ofFullCopy(BOPBlocks.SMOOTH_BLACK_SANDSTONE)), "smooth_black_sandstone_slab"
      );
      BOPBlocks.CUT_BLACK_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(0.8F)),
         "cut_black_sandstone"
      );
      BOPBlocks.CUT_BLACK_SANDSTONE_SLAB = register(func, new SlabBlock(Properties.ofFullCopy(BOPBlocks.CUT_BLACK_SANDSTONE)), "cut_black_sandstone_slab");
      BOPBlocks.CHISELED_BLACK_SANDSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(0.8F)),
         "chiseled_black_sandstone"
      );
      MapColor tc1 = MapColor.GOLD;
      MapColor tc2 = MapColor.COLOR_YELLOW;
      MapColor tc3 = MapColor.COLOR_ORANGE;
      MapColor tc4 = MapColor.TERRACOTTA_ORANGE;
      MapColor tc5 = MapColor.TERRACOTTA_RED;
      BOPBlocks.THERMAL_CALCITE = register(
         func,
         new ThermalCalciteBlock(
            Properties.of()
               .mapColor(
                  blockState -> blockState.getValue(ThermalCalciteBlock.DISTANCE) == 1
                     ? tc1
                     : (
                        blockState.getValue(ThermalCalciteBlock.DISTANCE) == 2
                           ? tc2
                           : (
                              blockState.getValue(ThermalCalciteBlock.DISTANCE) == 3
                                 ? tc3
                                 : (blockState.getValue(ThermalCalciteBlock.DISTANCE) == 4 ? tc4 : tc5)
                           )
                     )
               )
               .instrument(NoteBlockInstrument.BASEDRUM)
               .sound(SoundType.CALCITE)
               .requiresCorrectToolForDrops()
               .strength(0.75F)
         ),
         "thermal_calcite"
      );
      BOPBlocks.THERMAL_CALCITE_VENT = register(
         func,
         new ThermalCalciteVentBlock(
            Properties.of()
               .mapColor(
                  blockState -> blockState.getValue(ThermalCalciteBlock.DISTANCE) == 1
                     ? tc1
                     : (
                        blockState.getValue(ThermalCalciteBlock.DISTANCE) == 2
                           ? tc2
                           : (
                              blockState.getValue(ThermalCalciteBlock.DISTANCE) == 3
                                 ? tc3
                                 : (blockState.getValue(ThermalCalciteBlock.DISTANCE) == 4 ? tc4 : tc5)
                           )
                     )
               )
               .instrument(NoteBlockInstrument.BASEDRUM)
               .sound(SoundType.CALCITE)
               .requiresCorrectToolForDrops()
               .strength(0.75F)
         ),
         "thermal_calcite_vent"
      );
      BOPBlocks.DRIED_SALT = register(
         func,
         new DriedSaltBlock(
            Properties.of()
               .mapColor(MapColor.WOOD)
               .strength(1.0F)
               .sound(
                  new SoundType(
                     1.0F, 0.5F, SoundEvents.GRAVEL_BREAK, SoundEvents.GRAVEL_STEP, SoundEvents.GRAVEL_PLACE, SoundEvents.GRAVEL_HIT, SoundEvents.GRAVEL_FALL
                  )
               )
         ),
         "dried_salt"
      );
      BOPBlocks.FLESH = register(
         func,
         new FleshBlock(
            Properties.of()
               .randomTicks()
               .mapColor(MapColor.TERRACOTTA_RED)
               .strength(0.4F)
               .sound(
                  new SoundType(
                     1.0F,
                     0.5F,
                     SoundEvents.CORAL_BLOCK_BREAK,
                     SoundEvents.CORAL_BLOCK_STEP,
                     SoundEvents.CORAL_BLOCK_PLACE,
                     SoundEvents.CORAL_BLOCK_HIT,
                     SoundEvents.CORAL_BLOCK_FALL
                  )
               )
         ),
         "flesh"
      );
      BOPBlocks.POROUS_FLESH = register(
         func,
         new FleshBlock(
            Properties.of()
               .randomTicks()
               .mapColor(MapColor.TERRACOTTA_RED)
               .strength(0.4F)
               .sound(
                  new SoundType(
                     1.0F,
                     0.5F,
                     SoundEvents.CORAL_BLOCK_BREAK,
                     SoundEvents.CORAL_BLOCK_STEP,
                     SoundEvents.CORAL_BLOCK_PLACE,
                     SoundEvents.CORAL_BLOCK_HIT,
                     SoundEvents.CORAL_BLOCK_FALL
                  )
               )
         ),
         "porous_flesh"
      );
      BOPBlocks.FLESH_TENDONS = register(
         func,
         new FleshTendonsBottomBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_RED)
               .noCollission()
               .strength(0.2F)
               .sound(
                  new SoundType(
                     1.0F,
                     0.5F,
                     SoundEvents.CORAL_BLOCK_BREAK,
                     SoundEvents.CORAL_BLOCK_STEP,
                     SoundEvents.CORAL_BLOCK_PLACE,
                     SoundEvents.CORAL_BLOCK_HIT,
                     SoundEvents.CORAL_BLOCK_FALL
                  )
               )
         ),
         "flesh_tendons"
      );
      BOPBlocks.FLESH_TENDONS_STRAND = register(
         func,
         new FleshTendonsBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_RED)
               .noCollission()
               .strength(0.2F)
               .sound(
                  new SoundType(
                     1.0F,
                     0.5F,
                     SoundEvents.CORAL_BLOCK_BREAK,
                     SoundEvents.CORAL_BLOCK_STEP,
                     SoundEvents.CORAL_BLOCK_PLACE,
                     SoundEvents.CORAL_BLOCK_HIT,
                     SoundEvents.CORAL_BLOCK_FALL
                  )
               )
         ),
         "flesh_tendons_strand"
      );
      BOPBlocks.EYEBULB = register(
         func,
         new EyebulbBlock(
            Properties.of()
               .mapColor(MapColor.TERRACOTTA_RED)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .strength(0.2F)
               .sound(
                  new SoundType(
                     1.0F,
                     0.5F,
                     SoundEvents.CORAL_BLOCK_BREAK,
                     SoundEvents.CORAL_BLOCK_STEP,
                     SoundEvents.CORAL_BLOCK_PLACE,
                     SoundEvents.CORAL_BLOCK_HIT,
                     SoundEvents.CORAL_BLOCK_FALL
                  )
               )
               .offsetType(OffsetType.NONE)
         ),
         "eyebulb"
      );
      BOPBlocks.HAIR = register(
         func,
         new HairBlock(
            Properties.of()
               .mapColor(MapColor.RAW_IRON)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.WOOL)
               .offsetType(OffsetType.XYZ)
         ),
         "hair"
      );
      BOPBlocks.PUS_BUBBLE = register(
         func,
         new PusBubbleBlock(
            Properties.of()
               .mapColor(MapColor.TERRACOTTA_PINK)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(
                  new SoundType(
                     1.0F,
                     1.0F,
                     BOPSounds.PUS_BUBBLE_POP,
                     BOPSounds.PUS_BUBBLE_POP,
                     SoundEvents.CORAL_BLOCK_PLACE,
                     BOPSounds.PUS_BUBBLE_POP,
                     BOPSounds.PUS_BUBBLE_POP
                  )
               )
         ),
         "pus_bubble"
      );
      BOPBlocks.BRIMSTONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_YELLOW).requiresCorrectToolForDrops().strength(0.5F)),
         "brimstone"
      );
      BOPBlocks.BRIMSTONE_BRICKS = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_YELLOW).requiresCorrectToolForDrops().strength(1.0F, 3.0F)),
         "brimstone_bricks"
      );
      BOPBlocks.BRIMSTONE_BRICK_STAIRS = register(
         func, new StairBlock(BOPBlocks.BRIMSTONE_BRICKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.BRIMSTONE_BRICKS)), "brimstone_brick_stairs"
      );
      BOPBlocks.BRIMSTONE_BRICK_SLAB = register(func, new SlabBlock(Properties.ofFullCopy(BOPBlocks.BRIMSTONE_BRICKS)), "brimstone_brick_slab");
      BOPBlocks.BRIMSTONE_BRICK_WALL = register(func, new WallBlock(Properties.ofFullCopy(BOPBlocks.BRIMSTONE_BRICKS).forceSolidOn()), "brimstone_brick_wall");
      BOPBlocks.CHISELED_BRIMSTONE_BRICKS = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_YELLOW).requiresCorrectToolForDrops().strength(1.0F, 3.0F)),
         "chiseled_brimstone_bricks"
      );
      BOPBlocks.BRIMSTONE_FUMAROLE = register(func, new BrimstoneFumaroleBlock(Properties.ofFullCopy(BOPBlocks.BRIMSTONE)), "brimstone_fumarole");
      BOPBlocks.BRIMSTONE_CLUSTER = register(
         func,
         new BrimstoneClusterBlock(
            Properties.of()
               .mapColor(MapColor.COLOR_YELLOW)
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .sound(SoundType.STONE)
               .offsetType(OffsetType.NONE)
         ),
         "brimstone_cluster"
      );
      BOPBlocks.BRIMSTONE_BUD = register(
         func,
         new BrimstoneBudBlock(
            Properties.of()
               .mapColor(MapColor.COLOR_YELLOW)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .strength(0.2F)
               .sound(SoundType.STONE)
               .offsetType(OffsetType.XZ)
         ),
         "brimstone_bud"
      );
      BOPBlocks.BLACKSTONE_SPINES = register(
         func,
         new BlackstoneDecorationBlock(
            Properties.of()
               .mapColor(MapColor.COLOR_BLACK)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .strength(0.2F)
               .sound(SoundType.STONE)
               .offsetType(OffsetType.XZ)
         ),
         "blackstone_spines"
      );
      BOPBlocks.BLACKSTONE_BULB = register(
         func,
         new BlackstoneDecorationBlock(
            Properties.of()
               .mapColor(MapColor.COLOR_BLACK)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .strength(0.2F)
               .sound(SoundType.STONE)
               .offsetType(OffsetType.XZ)
               .lightLevel(state -> 2)
               .emissiveRendering((state, world, pos) -> true)
         ),
         "blackstone_bulb"
      );
      BOPBlocks.ROSE_QUARTZ_BLOCK = register(
         func,
         new AmethystBlock(
            Properties.of().mapColor(MapColor.CRIMSON_STEM).strength(1.5F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops().lightLevel(state -> 10)
         ),
         "rose_quartz_block"
      );
      BOPBlocks.ROSE_QUARTZ_CLUSTER = register(
         func,
         new AmethystClusterBlock(
            7.0F,
            3.0F,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .forceSolidOn()
               .mapColor(MapColor.CRIMSON_STEM)
               .noOcclusion()
               .randomTicks()
               .sound(SoundType.AMETHYST_CLUSTER)
               .strength(1.5F)
               .lightLevel(state -> 8)
         ),
         "rose_quartz_cluster"
      );
      BOPBlocks.LARGE_ROSE_QUARTZ_BUD = register(
         func,
         new AmethystClusterBlock(
            5.0F,
            3.0F,
            Properties.ofFullCopy(BOPBlocks.ROSE_QUARTZ_CLUSTER)
               .pushReaction(PushReaction.DESTROY)
               .forceSolidOn()
               .sound(SoundType.MEDIUM_AMETHYST_BUD)
               .lightLevel(state -> 7)
         ),
         "large_rose_quartz_bud"
      );
      BOPBlocks.MEDIUM_ROSE_QUARTZ_BUD = register(
         func,
         new AmethystClusterBlock(
            4.0F,
            3.0F,
            Properties.ofFullCopy(BOPBlocks.ROSE_QUARTZ_CLUSTER)
               .pushReaction(PushReaction.DESTROY)
               .forceSolidOn()
               .sound(SoundType.LARGE_AMETHYST_BUD)
               .lightLevel(state -> 6)
         ),
         "medium_rose_quartz_bud"
      );
      BOPBlocks.SMALL_ROSE_QUARTZ_BUD = register(
         func,
         new AmethystClusterBlock(
            3.0F,
            4.0F,
            Properties.ofFullCopy(BOPBlocks.ROSE_QUARTZ_CLUSTER)
               .pushReaction(PushReaction.DESTROY)
               .forceSolidOn()
               .sound(SoundType.SMALL_AMETHYST_BUD)
               .lightLevel(state -> 5)
         ),
         "small_rose_quartz_bud"
      );
      BOPBlocks.BARNACLES = register(
         func,
         new BarnaclesBlock(
            Properties.of().mapColor(MapColor.CLAY).pushReaction(PushReaction.DESTROY).replaceable().noCollission().sound(SoundType.CORAL_BLOCK)
         ),
         "barnacles"
      );
      BOPBlocks.WISPJELLY = register(
         func,
         new WispjellyBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .mapColor(MapColor.GLOW_LICHEN)
               .noOcclusion()
               .noCollission()
               .sound(SoundType.CORAL_BLOCK)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .strength(0.2F)
               .lightLevel(state -> 1)
               .emissiveRendering((state, world, pos) -> true)
         ),
         "wispjelly"
      );
      BOPBlocks.ALGAL_END_STONE = register(
         func,
         new AlgalEndStoneBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASEDRUM)
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .randomTicks()
               .requiresCorrectToolForDrops()
               .strength(3.0F, 9.0F)
         ),
         "algal_end_stone"
      );
      BOPBlocks.UNMAPPED_END_STONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.SAND).requiresCorrectToolForDrops().strength(3.0F, 9.0F)),
         "unmapped_end_stone"
      );
      BOPBlocks.NULL_END_STONE = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.SAND).requiresCorrectToolForDrops().strength(1.5F, 4.5F)),
         "null_end_stone"
      );
      BOPBlocks.NULL_BLOCK = register(func, new NullBlock(Properties.of()), "null_block");
      BOPBlocks.NULL_LEAVES = register(
         func,
         new NullLeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .randomTicks()
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .isRedstoneConductor(ModBlocks::never)
         ),
         "null_leaves"
      );
      BOPBlocks.NULL_PLANT = register(
         func,
         new NullPlantBlock(Properties.of().pushReaction(PushReaction.DESTROY).replaceable().noCollission().instabreak().offsetType(OffsetType.XZ)),
         "null_plant"
      );
      BOPBlocks.ANOMALY = register(func, new AnomalyBlock(Properties.of().lightLevel(state -> 5)), "anomaly");
      BOPBlocks.TOADSTOOL = register(
         func,
         new MushroomBlockBOP(
            Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.COLOR_ORANGE).noCollission().instabreak().sound(SoundType.GRASS)
         ),
         "toadstool"
      );
      BOPBlocks.TOADSTOOL_BLOCK = register(
         func,
         new HugeMushroomBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_ORANGE).strength(0.2F).sound(SoundType.WOOD)
         ),
         "toadstool_block"
      );
      BOPBlocks.GLOWSHROOM = register(
         func,
         new MushroomBlockBOP(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.DIAMOND)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .lightLevel(state -> 6)
               .emissiveRendering((state, world, pos) -> true)
         ),
         "glowshroom"
      );
      BOPBlocks.GLOWSHROOM_BLOCK = register(
         func,
         new HugeMushroomBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.DIAMOND)
               .strength(0.2F)
               .sound(SoundType.WOOD)
               .lightLevel(state -> 10)
               .emissiveRendering((state, world, pos) -> true)
         ),
         "glowshroom_block"
      );
      BOPBlocks.GLOWING_MOSS_BLOCK = register(
         func,
         new GlowingMossBlock(
            Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.DIAMOND).strength(0.1F).sound(SoundType.MOSS).lightLevel(state -> 6)
         ),
         "glowing_moss_block"
      );
      BOPBlocks.GLOWING_MOSS_CARPET = register(
         func,
         new CarpetBlock(
            Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.DIAMOND).strength(0.1F).sound(SoundType.MOSS_CARPET).lightLevel(state -> 6)
         ),
         "glowing_moss_carpet"
      );
      BOPBlocks.GLOWWORM_SILK = register(
         func,
         new GlowwormSilkBottomBlock(
            Properties.of()
               .mapColor(MapColor.DIAMOND)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.WOOL)
               .lightLevel(state -> 2)
               .emissiveRendering((state, world, pos) -> true)
         ),
         "glowworm_silk"
      );
      BOPBlocks.GLOWWORM_SILK_STRAND = register(
         func,
         new GlowwormSilkBlock(
            Properties.of()
               .mapColor(MapColor.DIAMOND)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.WOOL)
               .lightLevel(state -> 2)
               .emissiveRendering((state, world, pos) -> true)
         ),
         "glowworm_silk_strand"
      );
      BOPBlocks.SPIDER_EGG = register(
         func,
         new SpiderEggBlock(
            Properties.of().strength(0.1F).mapColor(MapColor.WOOL).pushReaction(PushReaction.DESTROY).sound(SoundType.COBWEB).lightLevel(state -> 5)
         ),
         "spider_egg"
      );
      BOPBlocks.HANGING_COBWEB = register(
         func,
         new HangingCobwebBottomBlock(
            Properties.of()
               .mapColor(MapColor.WOOL)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.COBWEB)
         ),
         "hanging_cobweb"
      );
      BOPBlocks.HANGING_COBWEB_STRAND = register(
         func,
         new HangingCobwebBlock(
            Properties.of()
               .mapColor(MapColor.WOOL)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.COBWEB)
         ),
         "hanging_cobweb_strand"
      );
      BOPBlocks.STRINGY_COBWEB = register(
         func,
         new StringyCobwebBlock(
            Properties.of()
               .noLootTable()
               .mapColor(MapColor.WOOL)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.COBWEB)
         ),
         "stringy_cobweb"
      );
      BOPBlocks.WEBBING = register(
         func,
         new WebbingBlock(
            Properties.of()
               .mapColor(MapColor.WOOL)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.COBWEB)
         ),
         "webbing"
      );
      BOPBlocks.ORIGIN_GRASS_BLOCK = register(
         func,
         new OriginGrassBlock(Properties.of().randomTicks().mapColor(MapColor.GRASS).strength(0.6F).randomTicks().sound(SoundType.GRASS)),
         "origin_grass_block"
      );
      BOPBlocks.ORIGIN_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.ORIGIN,
            Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "origin_sapling"
      );
      BOPBlocks.ORIGIN_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.EMERALD)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "origin_leaves"
      );
      BOPBlocks.FLOWERING_OAK_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.FLOWERING_OAK,
            Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "flowering_oak_sapling"
      );
      BOPBlocks.FLOWERING_OAK_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "flowering_oak_leaves"
      );
      BOPBlocks.CYPRESS_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.CYPRESS,
            Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "cypress_sapling"
      );
      BOPBlocks.CYPRESS_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.PLANT)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "cypress_leaves"
      );
      BOPBlocks.SNOWBLOSSOM_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.SNOWBLOSSOM,
            Properties.of()
               .mapColor(MapColor.SNOW)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .randomTicks()
               .instabreak()
               .sound(SoundType.CHERRY_SAPLING)
         ),
         "snowblossom_sapling"
      );
      BOPBlocks.SNOWBLOSSOM_LEAVES = register(
         func,
         new SnowblossomLeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.SNOW)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.CHERRY_LEAVES)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "snowblossom_leaves"
      );
      BOPBlocks.RAINBOW_BIRCH_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.RAINBOW_BIRCH,
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .randomTicks()
               .instabreak()
               .sound(SoundType.GRASS)
               .lightLevel(state -> 5)
         ),
         "rainbow_birch_sapling"
      );
      BOPBlocks.RAINBOW_BIRCH_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
               .lightLevel(state -> 8)
         ),
         "rainbow_birch_leaves"
      );
      BOPBlocks.FIR_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.FIR,
            Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "fir_sapling"
      );
      BOPBlocks.FIR_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "fir_leaves"
      );
      BOPBlocks.FIR_LOG = register(func, log(MapColor.TERRACOTTA_WHITE, MapColor.TERRACOTTA_LIGHT_GRAY, SoundType.WOOD), "fir_log");
      BOPBlocks.FIR_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).strength(2.0F).sound(SoundType.WOOD)
         ),
         "fir_wood"
      );
      BOPBlocks.STRIPPED_FIR_LOG = register(func, log(MapColor.TERRACOTTA_WHITE, MapColor.TERRACOTTA_WHITE, SoundType.WOOD), "stripped_fir_log");
      BOPBlocks.STRIPPED_FIR_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.0F).sound(SoundType.WOOD)
         ),
         "stripped_fir_wood"
      );
      BOPBlocks.FIR_PLANKS = register(
         func,
         new Block(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.0F, 3.0F).sound(SoundType.WOOD)
         ),
         "fir_planks"
      );
      BOPBlocks.FIR_STAIRS = register(func, new StairBlock(BOPBlocks.FIR_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.FIR_PLANKS)), "fir_stairs");
      BOPBlocks.FIR_SLAB = register(
         func,
         new SlabBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.0F, 3.0F).sound(SoundType.WOOD)
         ),
         "fir_slab"
      );
      BOPBlocks.FIR_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "fir_fence"
      );
      BOPBlocks.FIR_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.FIR,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "fir_fence_gate"
      );
      BOPBlocks.FIR_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.FIR,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "fir_door"
      );
      BOPBlocks.FIR_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.FIR,
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_WHITE).strength(3.0F).noOcclusion()
         ),
         "fir_trapdoor"
      );
      BOPBlocks.FIR_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.FIR,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "fir_pressure_plate"
      );
      BOPBlocks.FIR_BUTTON = register(
         func, new ButtonBlock(BOPBlockSetTypes.FIR, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)), "fir_button"
      );
      BOPBlocks.FIR_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.FIR
         ),
         "fir_sign"
      );
      BOPBlocks.FIR_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.FIR_SIGN),
            BOPWoodTypes.FIR
         ),
         "fir_wall_sign"
      );
      BOPBlocks.FIR_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.FIR
         ),
         "fir_hanging_sign"
      );
      BOPBlocks.FIR_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.FIR_HANGING_SIGN),
            BOPWoodTypes.FIR
         ),
         "fir_wall_hanging_sign"
      );
      BOPBlocks.PINE_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.PINE,
            Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "pine_sapling"
      );
      BOPBlocks.PINE_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "pine_leaves"
      );
      BOPBlocks.PINE_LOG = register(func, log(MapColor.TERRACOTTA_LIGHT_GREEN, MapColor.DIRT, SoundType.WOOD), "pine_log");
      BOPBlocks.PINE_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(2.0F).sound(SoundType.WOOD)
         ),
         "pine_wood"
      );
      BOPBlocks.STRIPPED_PINE_LOG = register(func, log(MapColor.TERRACOTTA_LIGHT_GREEN, MapColor.TERRACOTTA_LIGHT_GREEN, SoundType.WOOD), "stripped_pine_log");
      BOPBlocks.STRIPPED_PINE_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GREEN).strength(2.0F).sound(SoundType.WOOD)
         ),
         "stripped_pine_wood"
      );
      BOPBlocks.PINE_PLANKS = register(
         func,
         new Block(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "pine_planks"
      );
      BOPBlocks.PINE_STAIRS = register(
         func, new StairBlock(BOPBlocks.PINE_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.PINE_PLANKS)), "pine_stairs"
      );
      BOPBlocks.PINE_SLAB = register(
         func,
         new SlabBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "pine_slab"
      );
      BOPBlocks.PINE_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "pine_fence"
      );
      BOPBlocks.PINE_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.PINE,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "pine_fence_gate"
      );
      BOPBlocks.PINE_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.PINE,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "pine_door"
      );
      BOPBlocks.PINE_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.PINE,
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GREEN).strength(3.0F).noOcclusion()
         ),
         "pine_trapdoor"
      );
      BOPBlocks.PINE_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.PINE,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "pine_pressure_plate"
      );
      BOPBlocks.PINE_BUTTON = register(
         func, new ButtonBlock(BOPBlockSetTypes.PINE, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)), "pine_button"
      );
      BOPBlocks.PINE_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.PINE
         ),
         "pine_sign"
      );
      BOPBlocks.PINE_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.PINE_SIGN),
            BOPWoodTypes.PINE
         ),
         "pine_wall_sign"
      );
      BOPBlocks.PINE_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.PINE
         ),
         "pine_hanging_sign"
      );
      BOPBlocks.PINE_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.PINE_HANGING_SIGN),
            BOPWoodTypes.PINE
         ),
         "pine_wall_hanging_sign"
      );
      BOPBlocks.RED_MAPLE_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.RED_MAPLE,
            Properties.of()
               .mapColor(MapColor.COLOR_RED)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .randomTicks()
               .instabreak()
               .sound(SoundType.CHERRY_SAPLING)
         ),
         "red_maple_sapling"
      );
      BOPBlocks.RED_MAPLE_LEAF_PILE = register(
         func,
         new LeafPileBlock(
            Properties.of()
               .noOcclusion()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.COLOR_RED)
               .replaceable()
               .noCollission()
               .instabreak()
               .sound(SoundType.CHERRY_LEAVES)
         ),
         "red_maple_leaf_pile"
      );
      BOPBlocks.RED_MAPLE_LEAVES = register(
         func,
         new RedMapleLeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.COLOR_RED)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.CHERRY_LEAVES)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "red_maple_leaves"
      );
      BOPBlocks.ORANGE_MAPLE_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.ORANGE_MAPLE,
            Properties.of()
               .mapColor(MapColor.TERRACOTTA_ORANGE)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .randomTicks()
               .instabreak()
               .sound(SoundType.CHERRY_SAPLING)
         ),
         "orange_maple_sapling"
      );
      BOPBlocks.ORANGE_MAPLE_LEAF_PILE = register(
         func,
         new LeafPileBlock(
            Properties.of()
               .noOcclusion()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_ORANGE)
               .replaceable()
               .noCollission()
               .instabreak()
               .sound(SoundType.CHERRY_LEAVES)
         ),
         "orange_maple_leaf_pile"
      );
      BOPBlocks.ORANGE_MAPLE_LEAVES = register(
         func,
         new OrangeMapleLeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_ORANGE)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.CHERRY_LEAVES)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "orange_maple_leaves"
      );
      BOPBlocks.YELLOW_MAPLE_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.YELLOW_MAPLE,
            Properties.of()
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .randomTicks()
               .instabreak()
               .sound(SoundType.CHERRY_SAPLING)
         ),
         "yellow_maple_sapling"
      );
      BOPBlocks.YELLOW_MAPLE_LEAF_PILE = register(
         func,
         new LeafPileBlock(
            Properties.of()
               .noOcclusion()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .replaceable()
               .noCollission()
               .instabreak()
               .sound(SoundType.CHERRY_LEAVES)
         ),
         "yellow_maple_leaf_pile"
      );
      BOPBlocks.YELLOW_MAPLE_LEAVES = register(
         func,
         new YellowMapleLeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.CHERRY_LEAVES)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "yellow_maple_leaves"
      );
      BOPBlocks.MAPLE_LOG = register(func, log(MapColor.DIRT, MapColor.TERRACOTTA_BROWN, SoundType.CHERRY_WOOD), "maple_log");
      BOPBlocks.MAPLE_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_BROWN)
               .strength(2.0F)
               .sound(SoundType.CHERRY_WOOD)
         ),
         "maple_wood"
      );
      BOPBlocks.STRIPPED_MAPLE_LOG = register(func, log(MapColor.DIRT, MapColor.DIRT, SoundType.CHERRY_WOOD), "stripped_maple_log");
      BOPBlocks.STRIPPED_MAPLE_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(2.0F).sound(SoundType.CHERRY_WOOD)
         ),
         "stripped_maple_wood"
      );
      BOPBlocks.MAPLE_PLANKS = register(
         func,
         new Block(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD)
         ),
         "maple_planks"
      );
      BOPBlocks.MAPLE_STAIRS = register(
         func, new StairBlock(BOPBlocks.MAPLE_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.MAPLE_PLANKS)), "maple_stairs"
      );
      BOPBlocks.MAPLE_SLAB = register(
         func,
         new SlabBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD)
         ),
         "maple_slab"
      );
      BOPBlocks.MAPLE_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.CHERRY_WOOD)
         ),
         "maple_fence"
      );
      BOPBlocks.MAPLE_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.MAPLE,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "maple_fence_gate"
      );
      BOPBlocks.MAPLE_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.MAPLE,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "maple_door"
      );
      BOPBlocks.MAPLE_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.MAPLE, Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(3.0F).noOcclusion()
         ),
         "maple_trapdoor"
      );
      BOPBlocks.MAPLE_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.MAPLE,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "maple_pressure_plate"
      );
      BOPBlocks.MAPLE_BUTTON = register(
         func, new ButtonBlock(BOPBlockSetTypes.MAPLE, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)), "maple_button"
      );
      BOPBlocks.MAPLE_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.MAPLE
         ),
         "maple_sign"
      );
      BOPBlocks.MAPLE_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.MAPLE_SIGN),
            BOPWoodTypes.MAPLE
         ),
         "maple_wall_sign"
      );
      BOPBlocks.MAPLE_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.MAPLE
         ),
         "maple_hanging_sign"
      );
      BOPBlocks.MAPLE_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.MAPLE_HANGING_SIGN),
            BOPWoodTypes.MAPLE
         ),
         "maple_wall_hanging_sign"
      );
      BOPBlocks.REDWOOD_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.REDWOOD,
            Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "redwood_sapling"
      );
      BOPBlocks.REDWOOD_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "redwood_leaves"
      );
      BOPBlocks.REDWOOD_LOG = register(func, log(MapColor.CRIMSON_NYLIUM, MapColor.TERRACOTTA_ORANGE, SoundType.WOOD), "redwood_log");
      BOPBlocks.REDWOOD_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_ORANGE).strength(2.0F).sound(SoundType.WOOD)
         ),
         "redwood_wood"
      );
      BOPBlocks.STRIPPED_REDWOOD_LOG = register(func, log(MapColor.CRIMSON_NYLIUM, MapColor.CRIMSON_NYLIUM, SoundType.WOOD), "stripped_redwood_log");
      BOPBlocks.STRIPPED_REDWOOD_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.CRIMSON_NYLIUM).strength(2.0F).sound(SoundType.WOOD)
         ),
         "stripped_redwood_wood"
      );
      BOPBlocks.REDWOOD_PLANKS = register(
         func,
         new Block(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.CRIMSON_NYLIUM).strength(2.0F, 3.0F).sound(SoundType.WOOD)
         ),
         "redwood_planks"
      );
      BOPBlocks.REDWOOD_STAIRS = register(
         func, new StairBlock(BOPBlocks.REDWOOD_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.REDWOOD_PLANKS)), "redwood_stairs"
      );
      BOPBlocks.REDWOOD_SLAB = register(
         func,
         new SlabBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.CRIMSON_NYLIUM).strength(2.0F, 3.0F).sound(SoundType.WOOD)
         ),
         "redwood_slab"
      );
      BOPBlocks.REDWOOD_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "redwood_fence"
      );
      BOPBlocks.REDWOOD_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.REDWOOD,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "redwood_fence_gate"
      );
      BOPBlocks.REDWOOD_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.REDWOOD,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "redwood_door"
      );
      BOPBlocks.REDWOOD_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.REDWOOD,
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.CRIMSON_NYLIUM).strength(3.0F).noOcclusion()
         ),
         "redwood_trapdoor"
      );
      BOPBlocks.REDWOOD_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.REDWOOD,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "redwood_pressure_plate"
      );
      BOPBlocks.REDWOOD_BUTTON = register(
         func,
         new ButtonBlock(BOPBlockSetTypes.REDWOOD, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)),
         "redwood_button"
      );
      BOPBlocks.REDWOOD_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.REDWOOD
         ),
         "redwood_sign"
      );
      BOPBlocks.REDWOOD_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.REDWOOD_SIGN),
            BOPWoodTypes.REDWOOD
         ),
         "redwood_wall_sign"
      );
      BOPBlocks.REDWOOD_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.REDWOOD
         ),
         "redwood_hanging_sign"
      );
      BOPBlocks.REDWOOD_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.REDWOOD_HANGING_SIGN),
            BOPWoodTypes.REDWOOD
         ),
         "redwood_wall_hanging_sign"
      );
      BOPBlocks.MAHOGANY_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.MAHOGANY,
            Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "mahogany_sapling"
      );
      BOPBlocks.MAHOGANY_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "mahogany_leaves"
      );
      BOPBlocks.MAHOGANY_LOG = register(func, log(MapColor.TERRACOTTA_MAGENTA, MapColor.DIRT, SoundType.WOOD), "mahogany_log");
      BOPBlocks.MAHOGANY_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(2.0F).sound(SoundType.WOOD)
         ),
         "mahogany_wood"
      );
      BOPBlocks.STRIPPED_MAHOGANY_LOG = register(func, log(MapColor.TERRACOTTA_MAGENTA, MapColor.TERRACOTTA_MAGENTA, SoundType.WOOD), "stripped_mahogany_log");
      BOPBlocks.STRIPPED_MAHOGANY_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_MAGENTA).strength(2.0F).sound(SoundType.WOOD)
         ),
         "stripped_mahogany_wood"
      );
      BOPBlocks.MAHOGANY_PLANKS = register(
         func,
         new Block(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_MAGENTA)
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "mahogany_planks"
      );
      BOPBlocks.MAHOGANY_STAIRS = register(
         func, new StairBlock(BOPBlocks.MAHOGANY_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.MAHOGANY_PLANKS)), "mahogany_stairs"
      );
      BOPBlocks.MAHOGANY_SLAB = register(
         func,
         new SlabBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_MAGENTA)
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "mahogany_slab"
      );
      BOPBlocks.MAHOGANY_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "mahogany_fence"
      );
      BOPBlocks.MAHOGANY_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.MAHOGANY,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "mahogany_fence_gate"
      );
      BOPBlocks.MAHOGANY_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.MAHOGANY,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "mahogany_door"
      );
      BOPBlocks.MAHOGANY_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.MAHOGANY,
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_MAGENTA).strength(3.0F).noOcclusion()
         ),
         "mahogany_trapdoor"
      );
      BOPBlocks.MAHOGANY_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.MAHOGANY,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "mahogany_pressure_plate"
      );
      BOPBlocks.MAHOGANY_BUTTON = register(
         func,
         new ButtonBlock(BOPBlockSetTypes.MAHOGANY, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)),
         "mahogany_button"
      );
      BOPBlocks.MAHOGANY_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.MAHOGANY
         ),
         "mahogany_sign"
      );
      BOPBlocks.MAHOGANY_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.MAHOGANY_SIGN),
            BOPWoodTypes.MAHOGANY
         ),
         "mahogany_wall_sign"
      );
      BOPBlocks.MAHOGANY_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.MAHOGANY
         ),
         "mahogany_hanging_sign"
      );
      BOPBlocks.MAHOGANY_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.MAHOGANY_HANGING_SIGN),
            BOPWoodTypes.MAHOGANY
         ),
         "mahogany_wall_hanging_sign"
      );
      BOPBlocks.JACARANDA_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.JACARANDA,
            Properties.of()
               .mapColor(MapColor.COLOR_PURPLE)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .randomTicks()
               .instabreak()
               .sound(SoundType.CHERRY_SAPLING)
         ),
         "jacaranda_sapling"
      );
      BOPBlocks.JACARANDA_LEAVES = register(
         func,
         new JacarandaLeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.COLOR_PURPLE)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.CHERRY_LEAVES)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "jacaranda_leaves"
      );
      BOPBlocks.JACARANDA_LOG = register(func, log(MapColor.QUARTZ, MapColor.TERRACOTTA_LIGHT_GRAY, SoundType.CHERRY_WOOD), "jacaranda_log");
      BOPBlocks.JACARANDA_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
               .strength(2.0F)
               .sound(SoundType.CHERRY_WOOD)
         ),
         "jacaranda_wood"
      );
      BOPBlocks.STRIPPED_JACARANDA_LOG = register(func, log(MapColor.QUARTZ, MapColor.QUARTZ, SoundType.CHERRY_WOOD), "stripped_jacaranda_log");
      BOPBlocks.STRIPPED_JACARANDA_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.QUARTZ).strength(2.0F).sound(SoundType.CHERRY_WOOD)
         ),
         "stripped_jacaranda_wood"
      );
      BOPBlocks.JACARANDA_PLANKS = register(
         func,
         new Block(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.QUARTZ).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD)
         ),
         "jacaranda_planks"
      );
      BOPBlocks.JACARANDA_STAIRS = register(
         func, new StairBlock(BOPBlocks.JACARANDA_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.JACARANDA_PLANKS)), "jacaranda_stairs"
      );
      BOPBlocks.JACARANDA_SLAB = register(
         func,
         new SlabBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.QUARTZ).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD)
         ),
         "jacaranda_slab"
      );
      BOPBlocks.JACARANDA_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.CHERRY_WOOD)
         ),
         "jacaranda_fence"
      );
      BOPBlocks.JACARANDA_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.JACARANDA,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "jacaranda_fence_gate"
      );
      BOPBlocks.JACARANDA_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.JACARANDA,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "jacaranda_door"
      );
      BOPBlocks.JACARANDA_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.JACARANDA,
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.QUARTZ).strength(3.0F).noOcclusion()
         ),
         "jacaranda_trapdoor"
      );
      BOPBlocks.JACARANDA_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.JACARANDA,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "jacaranda_pressure_plate"
      );
      BOPBlocks.JACARANDA_BUTTON = register(
         func,
         new ButtonBlock(BOPBlockSetTypes.JACARANDA, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)),
         "jacaranda_button"
      );
      BOPBlocks.JACARANDA_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.JACARANDA
         ),
         "jacaranda_sign"
      );
      BOPBlocks.JACARANDA_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.JACARANDA_SIGN),
            BOPWoodTypes.JACARANDA
         ),
         "jacaranda_wall_sign"
      );
      BOPBlocks.JACARANDA_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.JACARANDA
         ),
         "jacaranda_hanging_sign"
      );
      BOPBlocks.JACARANDA_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.JACARANDA_HANGING_SIGN),
            BOPWoodTypes.JACARANDA
         ),
         "jacaranda_wall_hanging_sign"
      );
      BOPBlocks.PALM_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.PALM,
            Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "palm_sapling"
      );
      BOPBlocks.PALM_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "palm_leaves"
      );
      BOPBlocks.PALM_LOG = register(func, log(MapColor.TERRACOTTA_YELLOW, MapColor.PODZOL, SoundType.WOOD), "palm_log");
      BOPBlocks.PALM_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.PODZOL).strength(2.0F).sound(SoundType.WOOD)
         ),
         "palm_wood"
      );
      BOPBlocks.STRIPPED_PALM_LOG = register(func, log(MapColor.TERRACOTTA_YELLOW, MapColor.TERRACOTTA_YELLOW, SoundType.WOOD), "stripped_palm_log");
      BOPBlocks.STRIPPED_PALM_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_YELLOW).strength(2.0F).sound(SoundType.WOOD)
         ),
         "stripped_palm_wood"
      );
      BOPBlocks.PALM_PLANKS = register(
         func,
         new Block(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "palm_planks"
      );
      BOPBlocks.PALM_STAIRS = register(
         func, new StairBlock(BOPBlocks.PALM_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.PALM_PLANKS)), "palm_stairs"
      );
      BOPBlocks.PALM_SLAB = register(
         func,
         new SlabBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "palm_slab"
      );
      BOPBlocks.PALM_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "palm_fence"
      );
      BOPBlocks.PALM_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.PALM,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "palm_fence_gate"
      );
      BOPBlocks.PALM_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.PALM,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "palm_door"
      );
      BOPBlocks.PALM_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.PALM,
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_YELLOW).strength(3.0F).noOcclusion()
         ),
         "palm_trapdoor"
      );
      BOPBlocks.PALM_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.PALM,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "palm_pressure_plate"
      );
      BOPBlocks.PALM_BUTTON = register(
         func, new ButtonBlock(BOPBlockSetTypes.PALM, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)), "palm_button"
      );
      BOPBlocks.PALM_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.PALM
         ),
         "palm_sign"
      );
      BOPBlocks.PALM_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.PALM_SIGN),
            BOPWoodTypes.PALM
         ),
         "palm_wall_sign"
      );
      BOPBlocks.PALM_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.PALM
         ),
         "palm_hanging_sign"
      );
      BOPBlocks.PALM_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.PALM_HANGING_SIGN),
            BOPWoodTypes.PALM
         ),
         "palm_wall_hanging_sign"
      );
      BOPBlocks.WILLOW_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.WILLOW,
            Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "willow_sapling"
      );
      BOPBlocks.WILLOW_VINE = register(
         func,
         new VineBlock(
            Properties.of()
               .randomTicks()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .strength(0.2F)
               .sound(SoundType.GRASS)
         ),
         "willow_vine"
      );
      BOPBlocks.SPANISH_MOSS = register(
         func,
         new SpanishMossBottomBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .randomTicks()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
         ),
         "spanish_moss"
      );
      BOPBlocks.SPANISH_MOSS_PLANT = register(
         func,
         new SpanishMossBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
         ),
         "spanish_moss_plant"
      );
      BOPBlocks.WILLOW_LEAVES = register(
         func,
         new WillowLeavesBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "willow_leaves"
      );
      BOPBlocks.WILLOW_LOG = register(func, log(MapColor.TERRACOTTA_LIGHT_GREEN, MapColor.TERRACOTTA_LIGHT_GREEN, SoundType.WOOD), "willow_log");
      BOPBlocks.WILLOW_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GREEN).strength(2.0F).sound(SoundType.WOOD)
         ),
         "willow_wood"
      );
      BOPBlocks.STRIPPED_WILLOW_LOG = register(
         func, log(MapColor.TERRACOTTA_LIGHT_GREEN, MapColor.TERRACOTTA_LIGHT_GREEN, SoundType.WOOD), "stripped_willow_log"
      );
      BOPBlocks.STRIPPED_WILLOW_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GREEN).strength(2.0F).sound(SoundType.WOOD)
         ),
         "stripped_willow_wood"
      );
      BOPBlocks.WILLOW_PLANKS = register(
         func,
         new Block(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "willow_planks"
      );
      BOPBlocks.WILLOW_STAIRS = register(
         func, new StairBlock(BOPBlocks.WILLOW_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.WILLOW_PLANKS)), "willow_stairs"
      );
      BOPBlocks.WILLOW_SLAB = register(
         func,
         new SlabBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "willow_slab"
      );
      BOPBlocks.WILLOW_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "willow_fence"
      );
      BOPBlocks.WILLOW_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.WILLOW,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "willow_fence_gate"
      );
      BOPBlocks.WILLOW_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.WILLOW,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "willow_door"
      );
      BOPBlocks.WILLOW_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.WILLOW,
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GREEN).strength(3.0F).noOcclusion()
         ),
         "willow_trapdoor"
      );
      BOPBlocks.WILLOW_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.WILLOW,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "willow_pressure_plate"
      );
      BOPBlocks.WILLOW_BUTTON = register(
         func, new ButtonBlock(BOPBlockSetTypes.WILLOW, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)), "willow_button"
      );
      BOPBlocks.WILLOW_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.WILLOW
         ),
         "willow_sign"
      );
      BOPBlocks.WILLOW_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.WILLOW_SIGN),
            BOPWoodTypes.WILLOW
         ),
         "willow_wall_sign"
      );
      BOPBlocks.WILLOW_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.WILLOW
         ),
         "willow_hanging_sign"
      );
      BOPBlocks.WILLOW_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.WILLOW_HANGING_SIGN),
            BOPWoodTypes.WILLOW
         ),
         "willow_wall_hanging_sign"
      );
      BOPBlocks.DEAD_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.DEAD,
            Properties.of().mapColor(MapColor.WOOD).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "dead_sapling"
      );
      BOPBlocks.DEAD_BRANCH = register(
         func,
         new DeadBranchBlock(
            Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.COLOR_GRAY).ignitedByLava().noCollission().instabreak().sound(SoundType.WOOD)
         ),
         "dead_branch"
      );
      BOPBlocks.DEAD_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.WOOD)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "dead_leaves"
      );
      BOPBlocks.DEAD_LOG = register(func, log(MapColor.STONE, MapColor.COLOR_GRAY, SoundType.WOOD), "dead_log");
      BOPBlocks.DEAD_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_GRAY).strength(2.0F).sound(SoundType.WOOD)
         ),
         "dead_wood"
      );
      BOPBlocks.STRIPPED_DEAD_LOG = register(func, log(MapColor.STONE, MapColor.STONE, SoundType.WOOD), "stripped_dead_log");
      BOPBlocks.STRIPPED_DEAD_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.STONE).strength(2.0F).sound(SoundType.WOOD)
         ),
         "stripped_dead_wood"
      );
      BOPBlocks.DEAD_PLANKS = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.STONE).strength(2.0F, 3.0F).sound(SoundType.WOOD)),
         "dead_planks"
      );
      BOPBlocks.DEAD_STAIRS = register(
         func, new StairBlock(BOPBlocks.DEAD_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.DEAD_PLANKS)), "dead_stairs"
      );
      BOPBlocks.DEAD_SLAB = register(
         func,
         new SlabBlock(Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.STONE).strength(2.0F, 3.0F).sound(SoundType.WOOD)),
         "dead_slab"
      );
      BOPBlocks.DEAD_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.WOOD)
         ),
         "dead_fence"
      );
      BOPBlocks.DEAD_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.DEAD,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "dead_fence_gate"
      );
      BOPBlocks.DEAD_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.DEAD,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "dead_door"
      );
      BOPBlocks.DEAD_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.DEAD, Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.STONE).strength(3.0F).noOcclusion()
         ),
         "dead_trapdoor"
      );
      BOPBlocks.DEAD_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.DEAD,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "dead_pressure_plate"
      );
      BOPBlocks.DEAD_BUTTON = register(
         func, new ButtonBlock(BOPBlockSetTypes.DEAD, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)), "dead_button"
      );
      BOPBlocks.DEAD_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.DEAD
         ),
         "dead_sign"
      );
      BOPBlocks.DEAD_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.DEAD_SIGN),
            BOPWoodTypes.DEAD
         ),
         "dead_wall_sign"
      );
      BOPBlocks.DEAD_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.DEAD
         ),
         "dead_hanging_sign"
      );
      BOPBlocks.DEAD_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.DEAD_HANGING_SIGN),
            BOPWoodTypes.DEAD
         ),
         "dead_wall_hanging_sign"
      );
      BOPBlocks.MAGIC_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.MAGIC,
            Properties.of()
               .mapColor(MapColor.COLOR_CYAN)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .randomTicks()
               .instabreak()
               .sound(SoundType.CHERRY_SAPLING)
         ),
         "magic_sapling"
      );
      BOPBlocks.MAGIC_LEAVES = register(
         func,
         new MagicLeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.COLOR_CYAN)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.CHERRY_LEAVES)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "magic_leaves"
      );
      BOPBlocks.MAGIC_LOG = register(func, log(MapColor.COLOR_BLUE, MapColor.TERRACOTTA_LIGHT_BLUE, SoundType.CHERRY_WOOD), "magic_log");
      BOPBlocks.MAGIC_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_LIGHT_BLUE)
               .strength(2.0F)
               .sound(SoundType.CHERRY_WOOD)
         ),
         "magic_wood"
      );
      BOPBlocks.STRIPPED_MAGIC_LOG = register(func, log(MapColor.COLOR_BLUE, MapColor.COLOR_BLUE, SoundType.CHERRY_WOOD), "stripped_magic_log");
      BOPBlocks.STRIPPED_MAGIC_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_BLUE).strength(2.0F).sound(SoundType.CHERRY_WOOD)
         ),
         "stripped_magic_wood"
      );
      BOPBlocks.MAGIC_PLANKS = register(
         func,
         new Block(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.COLOR_BLUE)
               .strength(2.0F, 3.0F)
               .sound(SoundType.CHERRY_WOOD)
         ),
         "magic_planks"
      );
      BOPBlocks.MAGIC_STAIRS = register(
         func, new StairBlock(BOPBlocks.MAGIC_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.MAGIC_PLANKS)), "magic_stairs"
      );
      BOPBlocks.MAGIC_SLAB = register(
         func,
         new SlabBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.COLOR_BLUE)
               .strength(2.0F, 3.0F)
               .sound(SoundType.CHERRY_WOOD)
         ),
         "magic_slab"
      );
      BOPBlocks.MAGIC_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.CHERRY_WOOD)
         ),
         "magic_fence"
      );
      BOPBlocks.MAGIC_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.MAGIC,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "magic_fence_gate"
      );
      BOPBlocks.MAGIC_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.MAGIC,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "magic_door"
      );
      BOPBlocks.MAGIC_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.MAGIC,
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_BLUE).strength(3.0F).noOcclusion()
         ),
         "magic_trapdoor"
      );
      BOPBlocks.MAGIC_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.MAGIC,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "magic_pressure_plate"
      );
      BOPBlocks.MAGIC_BUTTON = register(
         func, new ButtonBlock(BOPBlockSetTypes.MAGIC, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)), "magic_button"
      );
      BOPBlocks.MAGIC_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .noCollission()
               .forceSolidOn()
               .strength(1.0F),
            BOPWoodTypes.MAGIC
         ),
         "magic_sign"
      );
      BOPBlocks.MAGIC_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .noCollission()
               .forceSolidOn()
               .strength(1.0F)
               .dropsLike(BOPBlocks.MAGIC_SIGN),
            BOPWoodTypes.MAGIC
         ),
         "magic_wall_sign"
      );
      BOPBlocks.MAGIC_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.MAGIC
         ),
         "magic_hanging_sign"
      );
      BOPBlocks.MAGIC_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.MAGIC_HANGING_SIGN),
            BOPWoodTypes.MAGIC
         ),
         "magic_wall_hanging_sign"
      );
      BOPBlocks.UMBRAN_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.UMBRAN,
            Properties.of()
               .mapColor(MapColor.TERRACOTTA_BLUE)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .randomTicks()
               .instabreak()
               .sound(SoundType.GRASS)
         ),
         "umbran_sapling"
      );
      BOPBlocks.UMBRAN_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_BLUE)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "umbran_leaves"
      );
      BOPBlocks.UMBRAN_LOG = register(func, log(MapColor.TERRACOTTA_BLUE, MapColor.TERRACOTTA_BLUE, SoundType.NETHER_WOOD), "umbran_log");
      BOPBlocks.UMBRAN_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_BLUE).strength(2.0F).sound(SoundType.NETHER_WOOD)
         ),
         "umbran_wood"
      );
      BOPBlocks.STRIPPED_UMBRAN_LOG = register(func, log(MapColor.TERRACOTTA_BLUE, MapColor.TERRACOTTA_BLUE, SoundType.NETHER_WOOD), "stripped_umbran_log");
      BOPBlocks.STRIPPED_UMBRAN_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_BLUE).strength(2.0F).sound(SoundType.NETHER_WOOD)
         ),
         "stripped_umbran_wood"
      );
      BOPBlocks.UMBRAN_PLANKS = register(
         func,
         new Block(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_BLUE)
               .strength(2.0F, 3.0F)
               .sound(SoundType.NETHER_WOOD)
         ),
         "umbran_planks"
      );
      BOPBlocks.UMBRAN_STAIRS = register(
         func, new StairBlock(BOPBlocks.UMBRAN_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.UMBRAN_PLANKS)), "umbran_stairs"
      );
      BOPBlocks.UMBRAN_SLAB = register(
         func,
         new SlabBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.TERRACOTTA_BLUE)
               .strength(2.0F, 3.0F)
               .sound(SoundType.NETHER_WOOD)
         ),
         "umbran_slab"
      );
      BOPBlocks.UMBRAN_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.NETHER_WOOD)
         ),
         "umbran_fence"
      );
      BOPBlocks.UMBRAN_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.UMBRAN,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "umbran_fence_gate"
      );
      BOPBlocks.UMBRAN_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.UMBRAN,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "umbran_door"
      );
      BOPBlocks.UMBRAN_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.UMBRAN,
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_BLUE).strength(3.0F).noOcclusion()
         ),
         "umbran_trapdoor"
      );
      BOPBlocks.UMBRAN_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.UMBRAN,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "umbran_pressure_plate"
      );
      BOPBlocks.UMBRAN_BUTTON = register(
         func, new ButtonBlock(BOPBlockSetTypes.UMBRAN, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)), "umbran_button"
      );
      BOPBlocks.UMBRAN_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.UMBRAN
         ),
         "umbran_sign"
      );
      BOPBlocks.UMBRAN_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.UMBRAN_SIGN),
            BOPWoodTypes.UMBRAN
         ),
         "umbran_wall_sign"
      );
      BOPBlocks.UMBRAN_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.UMBRAN
         ),
         "umbran_hanging_sign"
      );
      BOPBlocks.UMBRAN_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.UMBRAN_HANGING_SIGN),
            BOPWoodTypes.UMBRAN
         ),
         "umbran_wall_hanging_sign"
      );
      BOPBlocks.HELLBARK_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.HELLBARK,
            Properties.of()
               .mapColor(MapColor.TERRACOTTA_PURPLE)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .randomTicks()
               .instabreak()
               .sound(SoundType.GRASS)
         ),
         "hellbark_sapling"
      );
      BOPBlocks.HELLBARK_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_PURPLE)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .isRedstoneConductor(ModBlocks::never)
         ),
         "hellbark_leaves"
      );
      BOPBlocks.HELLBARK_LOG = register(func, logNonIgniting(MapColor.TERRACOTTA_GRAY, MapColor.COLOR_LIGHT_GRAY, SoundType.NETHER_WOOD), "hellbark_log");
      BOPBlocks.HELLBARK_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.COLOR_LIGHT_GRAY).strength(2.0F).sound(SoundType.NETHER_WOOD)
         ),
         "hellbark_wood"
      );
      BOPBlocks.STRIPPED_HELLBARK_LOG = register(
         func, logNonIgniting(MapColor.TERRACOTTA_GRAY, MapColor.TERRACOTTA_GRAY, SoundType.NETHER_WOOD), "stripped_hellbark_log"
      );
      BOPBlocks.STRIPPED_HELLBARK_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.TERRACOTTA_GRAY).strength(2.0F).sound(SoundType.NETHER_WOOD)
         ),
         "stripped_hellbark_wood"
      );
      BOPBlocks.HELLBARK_PLANKS = register(
         func,
         new Block(Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.TERRACOTTA_GRAY).strength(2.0F, 3.0F).sound(SoundType.NETHER_WOOD)),
         "hellbark_planks"
      );
      BOPBlocks.HELLBARK_STAIRS = register(
         func, new StairBlock(BOPBlocks.HELLBARK_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.HELLBARK_PLANKS)), "hellbark_stairs"
      );
      BOPBlocks.HELLBARK_SLAB = register(
         func,
         new SlabBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.TERRACOTTA_GRAY).strength(2.0F, 3.0F).sound(SoundType.NETHER_WOOD)
         ),
         "hellbark_slab"
      );
      BOPBlocks.HELLBARK_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .forceSolidOn()
               .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.NETHER_WOOD)
         ),
         "hellbark_fence"
      );
      BOPBlocks.HELLBARK_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.HELLBARK,
            Properties.of().instrument(NoteBlockInstrument.BASS).forceSolidOn().mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor()).strength(2.0F, 3.0F)
         ),
         "hellbark_fence_gate"
      );
      BOPBlocks.HELLBARK_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.HELLBARK,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "hellbark_door"
      );
      BOPBlocks.HELLBARK_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.HELLBARK, Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.TERRACOTTA_GRAY).strength(3.0F).noOcclusion()
         ),
         "hellbark_trapdoor"
      );
      BOPBlocks.HELLBARK_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.HELLBARK,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .forceSolidOn()
               .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "hellbark_pressure_plate"
      );
      BOPBlocks.HELLBARK_BUTTON = register(
         func,
         new ButtonBlock(BOPBlockSetTypes.HELLBARK, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)),
         "hellbark_button"
      );
      BOPBlocks.HELLBARK_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.HELLBARK
         ),
         "hellbark_sign"
      );
      BOPBlocks.HELLBARK_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.HELLBARK_SIGN),
            BOPWoodTypes.HELLBARK
         ),
         "hellbark_wall_sign"
      );
      BOPBlocks.HELLBARK_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.HELLBARK
         ),
         "hellbark_hanging_sign"
      );
      BOPBlocks.HELLBARK_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.HELLBARK_HANGING_SIGN),
            BOPWoodTypes.HELLBARK
         ),
         "hellbark_wall_hanging_sign"
      );
      BOPBlocks.EMPYREAL_SAPLING = register(
         func,
         new SaplingBlockBOP(
            BOPTreeGrowers.EMPYREAL,
            Properties.of().mapColor(MapColor.SAND).pushReaction(PushReaction.DESTROY).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
         ),
         "empyreal_sapling"
      );
      BOPBlocks.EMPYREAL_LEAVES = register(
         func,
         new LeavesBlock(
            Properties.of()
               .mapColor(MapColor.SAND)
               .pushReaction(PushReaction.DESTROY)
               .strength(0.2F)
               .randomTicks()
               .sound(SoundType.GRASS)
               .noOcclusion()
               .isValidSpawn(ModBlocks::ocelotOrParrot)
               .isSuffocating(ModBlocks::never)
               .isViewBlocking(ModBlocks::never)
               .ignitedByLava()
               .isRedstoneConductor(ModBlocks::never)
         ),
         "empyreal_leaves"
      );
      BOPBlocks.EMPYREAL_LOG = register(func, log(MapColor.COLOR_PURPLE, MapColor.QUARTZ, SoundType.NETHER_WOOD), "empyreal_log");
      BOPBlocks.EMPYREAL_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.QUARTZ).strength(2.0F).sound(SoundType.NETHER_WOOD)
         ),
         "empyreal_wood"
      );
      BOPBlocks.STRIPPED_EMPYREAL_LOG = register(func, log(MapColor.COLOR_PURPLE, MapColor.COLOR_PURPLE, SoundType.NETHER_WOOD), "stripped_empyreal_log");
      BOPBlocks.STRIPPED_EMPYREAL_WOOD = register(
         func,
         new RotatedPillarBlock(
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_PURPLE).strength(2.0F).sound(SoundType.NETHER_WOOD)
         ),
         "stripped_empyreal_wood"
      );
      BOPBlocks.EMPYREAL_PLANKS = register(
         func,
         new Block(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.COLOR_PURPLE)
               .strength(2.0F, 3.0F)
               .sound(SoundType.NETHER_WOOD)
         ),
         "empyreal_planks"
      );
      BOPBlocks.EMPYREAL_STAIRS = register(
         func, new StairBlock(BOPBlocks.EMPYREAL_PLANKS.defaultBlockState(), Properties.ofFullCopy(BOPBlocks.EMPYREAL_PLANKS)), "empyreal_stairs"
      );
      BOPBlocks.EMPYREAL_SLAB = register(
         func,
         new SlabBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(MapColor.COLOR_PURPLE)
               .strength(2.0F, 3.0F)
               .sound(SoundType.NETHER_WOOD)
         ),
         "empyreal_slab"
      );
      BOPBlocks.EMPYREAL_FENCE = register(
         func,
         new FenceBlock(
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
               .sound(SoundType.NETHER_WOOD)
         ),
         "empyreal_fence"
      );
      BOPBlocks.EMPYREAL_FENCE_GATE = register(
         func,
         new FenceGateBlock(
            BOPWoodTypes.EMPYREAL,
            Properties.of()
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
               .strength(2.0F, 3.0F)
         ),
         "empyreal_fence_gate"
      );
      BOPBlocks.EMPYREAL_DOOR = register(
         func,
         new DoorBlock(
            BOPBlockSetTypes.EMPYREAL,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
               .strength(3.0F)
               .noOcclusion()
         ),
         "empyreal_door"
      );
      BOPBlocks.EMPYREAL_TRAPDOOR = register(
         func,
         new TrapDoorBlock(
            BOPBlockSetTypes.EMPYREAL,
            Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_PURPLE).strength(3.0F).noOcclusion()
         ),
         "empyreal_trapdoor"
      );
      BOPBlocks.EMPYREAL_PRESSURE_PLATE = register(
         func,
         new PressurePlateBlock(
            BOPBlockSetTypes.EMPYREAL,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
               .noCollission()
               .strength(0.5F)
         ),
         "empyreal_pressure_plate"
      );
      BOPBlocks.EMPYREAL_BUTTON = register(
         func,
         new ButtonBlock(BOPBlockSetTypes.EMPYREAL, 30, Properties.of().pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F)),
         "empyreal_button"
      );
      BOPBlocks.EMPYREAL_SIGN = register(
         func,
         new StandingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.EMPYREAL
         ),
         "empyreal_sign"
      );
      BOPBlocks.EMPYREAL_WALL_SIGN = register(
         func,
         new WallSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.EMPYREAL_SIGN),
            BOPWoodTypes.EMPYREAL
         ),
         "empyreal_wall_sign"
      );
      BOPBlocks.EMPYREAL_HANGING_SIGN = register(
         func,
         new CeilingHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F),
            BOPWoodTypes.EMPYREAL
         ),
         "empyreal_hanging_sign"
      );
      BOPBlocks.EMPYREAL_WALL_HANGING_SIGN = register(
         func,
         new WallHangingSignBlockBOP(
            Properties.of()
               .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
               .instrument(NoteBlockInstrument.BASS)
               .ignitedByLava()
               .forceSolidOn()
               .noCollission()
               .strength(1.0F)
               .dropsLike(BOPBlocks.EMPYREAL_HANGING_SIGN),
            BOPWoodTypes.EMPYREAL
         ),
         "empyreal_wall_hanging_sign"
      );
      BOPBlocks.ROSE = register(
         func,
         new FlowerBlockBOP(
            MobEffects.MOVEMENT_SPEED,
            7,
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "rose"
      );
      BOPBlocks.VIOLET = register(
         func,
         new FlowerBlockBOP(
            MobEffects.CONFUSION,
            10,
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "violet"
      );
      BOPBlocks.LAVENDER = register(
         func,
         new FlowerBlockBOP(
            MobEffects.HEALTH_BOOST,
            5,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.COLOR_MAGENTA)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "lavender"
      );
      BOPBlocks.TALL_LAVENDER = register(
         func,
         new TallFlowerBlockBOP(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "tall_lavender"
      );
      BOPBlocks.WHITE_LAVENDER = register(
         func,
         new FlowerBlockBOP(
            MobEffects.HEALTH_BOOST,
            5,
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.SNOW)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "white_lavender"
      );
      BOPBlocks.TALL_WHITE_LAVENDER = register(
         func,
         new TallFlowerBlockBOP(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "tall_white_lavender"
      );
      BOPBlocks.BLUE_HYDRANGEA = register(
         func,
         new TallFlowerBlockBOP(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "blue_hydrangea"
      );
      BOPBlocks.GOLDENROD = register(
         func,
         new TallFlowerBlockBOP(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "goldenrod"
      );
      BOPBlocks.ORANGE_COSMOS = register(
         func,
         new FlowerBlockBOP(
            MobEffects.ABSORPTION,
            7,
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "orange_cosmos"
      );
      BOPBlocks.PINK_DAFFODIL = register(
         func,
         new FlowerBlockBOP(
            MobEffects.INVISIBILITY,
            7,
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "pink_daffodil"
      );
      BOPBlocks.PINK_HIBISCUS = register(
         func,
         new FlowerBlockBOP(
            MobEffects.REGENERATION,
            5,
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "pink_hibiscus"
      );
      BOPBlocks.WILDFLOWER = register(
         func,
         new WildflowerBlock(Properties.of().mapColor(MapColor.PLANT).noCollission().sound(SoundType.PINK_PETALS).pushReaction(PushReaction.DESTROY)),
         "wildflower"
      );
      BOPBlocks.WHITE_PETALS = register(
         func,
         new PinkPetalsBlock(Properties.of().mapColor(MapColor.PLANT).noCollission().sound(SoundType.PINK_PETALS).pushReaction(PushReaction.DESTROY)),
         "white_petals"
      );
      BOPBlocks.ICY_IRIS = register(
         func,
         new TallFlowerBlockBOP(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "icy_iris"
      );
      BOPBlocks.GLOWFLOWER = register(
         func,
         new FlowerBlockBOP(
            MobEffects.GLOWING,
            10,
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
               .lightLevel(state -> 9)
         ),
         "glowflower"
      );
      BOPBlocks.WILTED_LILY = register(
         func,
         new FlowerBlockBOP(
            MobEffects.UNLUCK,
            5,
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "wilted_lily"
      );
      BOPBlocks.BURNING_BLOSSOM = register(
         func,
         new FlowerBlockBOP(
            MobEffects.FIRE_RESISTANCE,
            7,
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
               .lightLevel(state -> 7)
         ),
         "burning_blossom"
      );
      BOPBlocks.ENDBLOOM = register(
         func,
         new FlowerBlockBOP(
            MobEffects.WATER_BREATHING,
            5,
            Properties.of()
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .pushReaction(PushReaction.DESTROY)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "endbloom"
      );
      BOPBlocks.SPROUT = register(
         func,
         new FoliageBlockBOP(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XYZ)
         ),
         "sprout"
      );
      BOPBlocks.BUSH = register(
         func,
         new FoliageBlockBOP(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XYZ)
         ),
         "bush"
      );
      BOPBlocks.HIGH_GRASS = register(
         func,
         new HighGrassBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .randomTicks()
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "high_grass"
      );
      BOPBlocks.HIGH_GRASS_PLANT = register(
         func,
         new HighGrassPlantBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "high_grass_plant"
      );
      BOPBlocks.CLOVER = register(
         func,
         new CloverBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .sound(SoundType.PINK_PETALS)
               .pushReaction(PushReaction.DESTROY)
         ),
         "clover"
      );
      BOPBlocks.HUGE_CLOVER_PETAL = register(
         func,
         new HugeCloverPetalBlock(
            Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).ignitedByLava().instabreak().sound(SoundType.PINK_PETALS)
         ),
         "huge_clover_petal"
      );
      BOPBlocks.HUGE_LILY_PAD = register(
         func,
         new HugeLilyPadBlock(Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).instabreak().sound(SoundType.LILY_PAD).noOcclusion()),
         "huge_lily_pad"
      );
      BOPBlocks.WATERLILY = register(
         func,
         new WaterlilyBlockBOP(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.COLOR_PINK)
               .noOcclusion()
               .noCollission()
               .instabreak()
               .sound(SoundType.LILY_PAD)
               .offsetType(OffsetType.XZ)
         ),
         "waterlily"
      );
      BOPBlocks.DUNE_GRASS = register(
         func,
         new FoliageBlockBOP(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XYZ)
         ),
         "dune_grass"
      );
      BOPBlocks.DESERT_GRASS = register(
         func,
         new FoliageBlockBOP(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_ORANGE)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XYZ)
         ),
         "desert_grass"
      );
      BOPBlocks.DEAD_GRASS = register(
         func,
         new FoliageBlockBOP(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.WOOD)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XYZ)
         ),
         "dead_grass"
      );
      BOPBlocks.TUNDRA_SHRUB = register(
         func,
         new FoliageBlockBOP(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.PLANT)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "tundra_shrub"
      );
      BOPBlocks.ENDERPHYTE = register(
         func,
         new FoliageBlockBOP(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XYZ)
         ),
         "enderphyte"
      );
      BOPBlocks.LUMALOOP = register(
         func,
         new LumaloopBlock(
            Properties.of()
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .pushReaction(PushReaction.DESTROY)
               .randomTicks()
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .lightLevel(LumaloopBlock.lightLevel(10))
               .offsetType(OffsetType.XZ)
         ),
         "lumaloop"
      );
      BOPBlocks.LUMALOOP_PLANT = register(
         func,
         new LumaloopPlantBlock(
            Properties.of()
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .pushReaction(PushReaction.DESTROY)
               .replaceable()
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .lightLevel(LumaloopPlantBlock.lightLevel(10))
               .offsetType(OffsetType.XZ)
         ),
         "lumaloop_plant"
      );
      BOPBlocks.BARLEY = register(
         func,
         new DoublePlantBlockBOP(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.TERRACOTTA_YELLOW)
               .ignitedByLava()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "barley"
      );
      BOPBlocks.SEA_OATS = register(
         func,
         new SeaOatsBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.SAND)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "sea_oats"
      );
      BOPBlocks.CATTAIL = register(
         func,
         new DoubleWatersidePlantBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.DIRT)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "cattail"
      );
      BOPBlocks.REED = register(
         func,
         new DoubleWaterPlantBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.DIRT)
               .replaceable()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "reed"
      );
      BOPBlocks.WATERGRASS = register(
         func,
         new DoubleWaterPlantBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.PLANT)
               .replaceable()
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .offsetType(OffsetType.XZ)
         ),
         "watergrass"
      );
      BOPBlocks.TINY_CACTUS = register(
         func,
         new TinyCactusBlock(
            Properties.of()
               .pushReaction(PushReaction.DESTROY)
               .mapColor(MapColor.PLANT)
               .noCollission()
               .instabreak()
               .sound(SoundType.WOOL)
               .offsetType(OffsetType.XZ)
         ),
         "tiny_cactus"
      );
      BOPBlocks.BRAMBLE = register(
         func, new BrambleBlock(Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.NETHER).strength(0.4F).sound(SoundType.WOOD)), "bramble"
      );
      BOPBlocks.BRAMBLE_LEAVES = register(
         func,
         new BrambleLeavesBlock(Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).mapColor(MapColor.PLANT).instabreak().sound(SoundType.GRASS)),
         "bramble_leaves"
      );
      BOPBlocks.POTTED_ORIGIN_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.ORIGIN_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_origin_sapling"
      );
      BOPBlocks.POTTED_FLOWERING_OAK_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.FLOWERING_OAK_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_flowering_oak_sapling"
      );
      BOPBlocks.POTTED_CYPRESS_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.CYPRESS_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_cypress_sapling"
      );
      BOPBlocks.POTTED_SNOWBLOSSOM_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.SNOWBLOSSOM_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_snowblossom_sapling"
      );
      BOPBlocks.POTTED_RAINBOW_BIRCH_SAPLING = register(
         func,
         new FlowerPotBlock(
            BOPBlocks.RAINBOW_BIRCH_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak().lightLevel(state -> 5)
         ),
         "potted_rainbow_birch_sapling"
      );
      BOPBlocks.POTTED_FIR_SAPLING = register(
         func, new FlowerPotBlock(BOPBlocks.FIR_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_fir_sapling"
      );
      BOPBlocks.POTTED_PINE_SAPLING = register(
         func, new FlowerPotBlock(BOPBlocks.PINE_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_pine_sapling"
      );
      BOPBlocks.POTTED_RED_MAPLE_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.RED_MAPLE_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_red_maple_sapling"
      );
      BOPBlocks.POTTED_ORANGE_MAPLE_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.ORANGE_MAPLE_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_orange_maple_sapling"
      );
      BOPBlocks.POTTED_YELLOW_MAPLE_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.YELLOW_MAPLE_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_yellow_maple_sapling"
      );
      BOPBlocks.POTTED_REDWOOD_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.REDWOOD_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_redwood_sapling"
      );
      BOPBlocks.POTTED_MAHOGANY_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.MAHOGANY_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_mahogany_sapling"
      );
      BOPBlocks.POTTED_JACARANDA_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.JACARANDA_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_jacaranda_sapling"
      );
      BOPBlocks.POTTED_PALM_SAPLING = register(
         func, new FlowerPotBlock(BOPBlocks.PALM_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_palm_sapling"
      );
      BOPBlocks.POTTED_WILLOW_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.WILLOW_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_willow_sapling"
      );
      BOPBlocks.POTTED_DEAD_SAPLING = register(
         func, new FlowerPotBlock(BOPBlocks.DEAD_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_dead_sapling"
      );
      BOPBlocks.POTTED_MAGIC_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.MAGIC_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_magic_sapling"
      );
      BOPBlocks.POTTED_UMBRAN_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.UMBRAN_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_umbran_sapling"
      );
      BOPBlocks.POTTED_HELLBARK_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.HELLBARK_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_hellbark_sapling"
      );
      BOPBlocks.POTTED_EMPYREAL_SAPLING = register(
         func,
         new FlowerPotBlock(BOPBlocks.EMPYREAL_SAPLING, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_empyreal_sapling"
      );
      BOPBlocks.POTTED_ROSE = register(
         func, new FlowerPotBlock(BOPBlocks.ROSE, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_rose"
      );
      BOPBlocks.POTTED_VIOLET = register(
         func, new FlowerPotBlock(BOPBlocks.VIOLET, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_violet"
      );
      BOPBlocks.POTTED_LAVENDER = register(
         func, new FlowerPotBlock(BOPBlocks.LAVENDER, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_lavender"
      );
      BOPBlocks.POTTED_WHITE_LAVENDER = register(
         func,
         new FlowerPotBlock(BOPBlocks.WHITE_LAVENDER, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_white_lavender"
      );
      BOPBlocks.POTTED_ORANGE_COSMOS = register(
         func,
         new FlowerPotBlock(BOPBlocks.ORANGE_COSMOS, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_orange_cosmos"
      );
      BOPBlocks.POTTED_PINK_DAFFODIL = register(
         func,
         new FlowerPotBlock(BOPBlocks.PINK_DAFFODIL, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_pink_daffodil"
      );
      BOPBlocks.POTTED_PINK_HIBISCUS = register(
         func,
         new FlowerPotBlock(BOPBlocks.PINK_HIBISCUS, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()),
         "potted_pink_hibiscus"
      );
      BOPBlocks.POTTED_GLOWFLOWER = register(
         func,
         new FlowerPotBlock(BOPBlocks.GLOWFLOWER, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak().lightLevel(state -> 9)),
         "potted_glowflower"
      );
      BOPBlocks.POTTED_WILTED_LILY = register(
         func, new FlowerPotBlock(BOPBlocks.WILTED_LILY, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_wilted_lily"
      );
      BOPBlocks.POTTED_BURNING_BLOSSOM = register(
         func,
         new FlowerPotBlock(BOPBlocks.BURNING_BLOSSOM, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak().lightLevel(state -> 7)),
         "potted_burning_blossom"
      );
      BOPBlocks.POTTED_ENDBLOOM = register(
         func, new FlowerPotBlock(BOPBlocks.ENDBLOOM, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_endbloom"
      );
      BOPBlocks.POTTED_SPROUT = register(
         func, new FlowerPotBlock(BOPBlocks.SPROUT, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_sprout"
      );
      BOPBlocks.POTTED_TINY_CACTUS = register(
         func, new FlowerPotBlock(BOPBlocks.TINY_CACTUS, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_tiny_cactus"
      );
      BOPBlocks.POTTED_TOADSTOOL = register(
         func, new FlowerPotBlock(BOPBlocks.TOADSTOOL, Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()), "potted_toadstool"
      );
      BOPBlocks.POTTED_GLOWSHROOM = register(
         func,
         new FlowerPotBlock(
            BOPBlocks.GLOWSHROOM,
            Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak().lightLevel(state -> 6).emissiveRendering((state, world, pos) -> true)
         ),
         "potted_glowshroom"
      );
   }

   private static RotatedPillarBlock log(MapColor MapColor, MapColor MapColor2, SoundType soundType) {
      return new RotatedPillarBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(blockState -> blockState.getValue(RotatedPillarBlock.AXIS) == Axis.Y ? MapColor : MapColor2)
            .strength(2.0F)
            .sound(soundType)
      );
   }

   private static RotatedPillarBlock logNonIgniting(MapColor MapColor, MapColor MapColor2, SoundType soundType) {
      return new RotatedPillarBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .mapColor(blockState -> blockState.getValue(RotatedPillarBlock.AXIS) == Axis.Y ? MapColor : MapColor2)
            .strength(2.0F)
            .sound(soundType)
      );
   }

   private static Block register(BiConsumer<ResourceLocation, Block> func, Block block, String name) {
      func.accept(ResourceLocation.fromNamespaceAndPath("biomesoplenty", name), block);
      return block;
   }

   private static Item register(BiConsumer<ResourceLocation, Item> func, String name, Item item) {
      func.accept(ResourceLocation.fromNamespaceAndPath("biomesoplenty", name), item);
      return item;
   }

   private static Boolean always(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
      return true;
   }

   private static Boolean never(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
      return false;
   }

   private static Boolean ocelotOrParrot(BlockState p_50822_, BlockGetter p_50823_, BlockPos p_50824_, EntityType<?> p_50825_) {
      return p_50825_ == EntityType.OCELOT || p_50825_ == EntityType.PARROT;
   }
}
