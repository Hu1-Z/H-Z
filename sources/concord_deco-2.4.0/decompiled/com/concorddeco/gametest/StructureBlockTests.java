package com.concorddeco.gametest;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.HatchBlock;
import com.concorddeco.block.RowBlock;
import com.concorddeco.block.VerticalSlabBlock;
import com.concorddeco.block.VerticalStairBlock;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlocks;
import com.google.common.collect.UnmodifiableIterator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class StructureBlockTests {
   private static final String EMPTY = "empty";
   private static final BlockPos ANCHOR = new BlockPos(4, 1, 4);

   private static void place(GameTestHelper helper, Player player, DecoBlock block, BlockPos relative) {
      helper.setBlock(relative.below(), Blocks.STONE);
      BlockPos target = helper.absolutePos(relative);
      player.setYRot(180.0F);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(block));
      BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(target.below()), Direction.UP, target.below(), false);
      player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
   }

   private static List<BlockPos> cells(GameTestHelper helper, DecoBlock block, BlockPos relative) {
      DecoStructureBlock structure = (DecoStructureBlock)block.get();
      Direction facing = (Direction)helper.getBlockState(relative).getValue(DecoStructureBlock.FACING);
      BlockPos anchor = helper.absolutePos(relative);
      return IntStream.range(0, structure.decoShape().cellCount()).mapToObj(cell -> structure.cellPos(anchor, facing, cell)).toList();
   }

   private static int dropped(GameTestHelper helper, Item item) {
      AABB area = new AABB(helper.absolutePos(ANCHOR)).inflate(6.0);
      return helper.getLevel()
         .getEntities(EntityType.ITEM, area, Entity::isAlive)
         .stream()
         .filter(entity -> entity.getItem().is(item))
         .mapToInt(entity -> entity.getItem().getCount())
         .sum();
   }

   private static void assertAllCells(GameTestHelper helper, DecoBlock block, List<BlockPos> cells) {
      DecoStructureBlock structure = (DecoStructureBlock)block.get();

      for (int i = 0; i < cells.size(); i++) {
         BlockState state = helper.getLevel().getBlockState(cells.get(i));
         helper.assertTrue(state.is(structure) && structure.cellOf(state) == i, block.name() + " cell " + i + " at " + cells.get(i) + " is " + state);
      }
   }

   private static void assertNoCells(GameTestHelper helper, List<BlockPos> cells) {
      for (BlockPos cell : cells) {
         helper.assertTrue(helper.getLevel().getBlockState(cell).isAir(), "cell left behind at " + cell);
      }
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void flagReservesAllSixCells(GameTestHelper helper) {
      place(helper, helper.makeMockPlayer(GameType.SURVIVAL), ModBlocks.US_FLAG, ANCHOR);
      List<BlockPos> cells = cells(helper, ModBlocks.US_FLAG, ANCHOR);
      helper.assertTrue(cells.size() == 6, "a flag spans 6 cells, got " + cells.size());
      assertAllCells(helper, ModBlocks.US_FLAG, cells);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void breakingAnyCellRemovesTheWholeFlagAndDropsOne(GameTestHelper helper) {
      place(helper, helper.makeMockPlayer(GameType.SURVIVAL), ModBlocks.US_FLAG, ANCHOR);
      List<BlockPos> cells = cells(helper, ModBlocks.US_FLAG, ANCHOR);
      helper.getLevel().destroyBlock(cells.get(cells.size() - 1), true);
      assertNoCells(helper, cells);
      int drops = dropped(helper, ModBlocks.US_FLAG.asItem());
      helper.assertTrue(drops == 1, "expected exactly one flag, got " + drops);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void creativeBreakOfAnOuterCellDropsNothing(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.CREATIVE);
      place(helper, player, ModBlocks.US_FLAG, ANCHOR);
      List<BlockPos> cells = cells(helper, ModBlocks.US_FLAG, ANCHOR);
      BlockPos outer = cells.get(cells.size() - 1);
      BlockState state = helper.getLevel().getBlockState(outer);
      state.getBlock().playerWillDestroy(helper.getLevel(), outer, state, player);
      helper.getLevel().removeBlock(outer, false);
      assertNoCells(helper, cells);
      helper.assertTrue(dropped(helper, ModBlocks.US_FLAG.asItem()) == 0, "creative break dropped an item");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void placementIsRefusedWhenACellIsTaken(GameTestHelper helper) {
      helper.setBlock(ANCHOR.above(), Blocks.STONE);
      place(helper, helper.makeMockPlayer(GameType.SURVIVAL), ModBlocks.US_FLAG, ANCHOR);
      helper.assertBlockNotPresent(ModBlocks.US_FLAG.get(), ANCHOR);
      helper.assertBlockPresent(Blocks.STONE, ANCHOR.above());
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void explosionNeverDuplicatesTheItem(GameTestHelper helper) {
      place(helper, helper.makeMockPlayer(GameType.SURVIVAL), ModBlocks.US_FLAG, ANCHOR);
      List<BlockPos> cells = cells(helper, ModBlocks.US_FLAG, ANCHOR);
      Vec3 centre = Vec3.atCenterOf(helper.absolutePos(ANCHOR.above()));
      helper.getLevel().explode(null, centre.x, centre.y, centre.z, 3.0F, ExplosionInteraction.TNT);
      assertNoCells(helper, cells);
      int drops = dropped(helper, ModBlocks.US_FLAG.asItem());
      helper.assertTrue(drops <= 1, "explosion dropped " + drops + " flags");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void breakingTheFarEndOfACrateSpillsItsContents(GameTestHelper helper) {
      place(helper, helper.makeMockPlayer(GameType.SURVIVAL), ModBlocks.BOX_1, ANCHOR);
      List<BlockPos> cells = cells(helper, ModBlocks.BOX_1, ANCHOR);
      helper.assertTrue(cells.size() == 2, "box_1 spans 2 cells, got " + cells.size());
      if (helper.getLevel().getBlockEntity(cells.get(0)) instanceof Container container) {
         helper.assertTrue(container.getContainerSize() == 54, "box_1 holds 54, got " + container.getContainerSize());
         container.setItem(0, new ItemStack(Items.DIAMOND, 3));
         helper.getLevel().destroyBlock(cells.get(1), true);
         assertNoCells(helper, cells);
         helper.assertTrue(dropped(helper, ModBlocks.BOX_1.asItem()) == 1, "crate not dropped once");
         helper.assertTrue(dropped(helper, Items.DIAMOND) == 3, "contents not spilled");
         helper.succeed();
      } else {
         helper.fail("box_1 anchor has no inventory");
      }
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void hedgehogsCannotBeClimbedOrSqueezedThrough(GameTestHelper helper) {
      for (DecoBlock hedgehog : List.of(ModBlocks.EZH_1, ModBlocks.EZH_2_GECK)) {
         place(helper, helper.makeMockPlayer(GameType.SURVIVAL), hedgehog, ANCHOR);
         List<BlockPos> cells = cells(helper, hedgehog, ANCHOR);

         for (BlockPos cell : cells) {
            AABB collision = helper.getLevel().getBlockState(cell).getCollisionShape(helper.getLevel(), cell).bounds();
            helper.assertTrue(
               collision.maxY >= 1.5 && collision.minX <= 0.0 && collision.maxX >= 1.0 && collision.minZ <= 0.0 && collision.maxZ >= 1.0,
               hedgehog.name() + " cell " + cell + " collides as " + collision
            );
            AABB player = new AABB(cell).deflate(0.2, 0.0, 0.2).setMaxY(cell.getY() + 1.8);
            helper.assertFalse(helper.getLevel().noCollision(player), "a player fits into " + cell);
         }

         helper.getLevel().destroyBlock(cells.get(0), false);
      }

      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void everyMultiCellBlockCanBePlacedAndBroken(GameTestHelper helper) {
      BlockPos anchor = ANCHOR;

      for (DecoBlock block : ModBlocks.all()) {
         if (block.get() instanceof DecoStructureBlock structure && structure.decoShape().cellCount() != 1) {
            place(helper, helper.makeMockPlayer(GameType.SURVIVAL), block, anchor);
            List<BlockPos> cells = cells(helper, block, anchor);
            assertAllCells(helper, block, cells);
            helper.getLevel().destroyBlock(cells.get(0), false);
            assertNoCells(helper, cells);
         }
      }

      helper.succeed();
   }

   private static void placeOnTop(GameTestHelper helper, Player player, DecoBlock block, BlockPos relative) {
      BlockPos target = helper.absolutePos(relative);
      double top = helper.getBlockState(relative).getShape(helper.getLevel(), target).max(Axis.Y);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(block));
      BlockHitResult hit = new BlockHitResult(new Vec3(target.getX() + 0.5, target.getY() + top, target.getZ() + 0.5), Direction.UP, target, false);
      player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void smallCratesStackInOneCellAndDropEveryOne(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      DecoStructureBlock box = (DecoStructureBlock)ModBlocks.GRENADE_BOX.get();
      place(helper, player, ModBlocks.GRENADE_BOX, ANCHOR);
      placeOnTop(helper, player, ModBlocks.GRENADE_BOX, ANCHOR);
      helper.assertTrue(box.countOf(helper.getBlockState(ANCHOR)) == 2, "second box should join the first, got " + helper.getBlockState(ANCHOR));
      placeOnTop(helper, player, ModBlocks.GRENADE_BOX, ANCHOR);
      helper.assertTrue(box.countOf(helper.getBlockState(ANCHOR)) == 2, "a full stack must not grow");
      helper.assertBlockPresent(box, ANCHOR.above());
      Container inventory = (Container)helper.getBlockEntity(ANCHOR);
      helper.assertTrue(
         inventory.getContainerSize() == 2 * ModBlocks.GRENADE_BOX.containerSize(), "two boxes hold twice as much, got " + inventory.getContainerSize()
      );
      helper.getLevel().destroyBlock(helper.absolutePos(ANCHOR), true);
      int drops = dropped(helper, ModBlocks.GRENADE_BOX.asItem());
      helper.assertTrue(drops == 2, "a stack of two drops two, got " + drops);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void largeCratesStackAcrossBothCells(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      DecoStructureBlock crate = (DecoStructureBlock)ModBlocks.BOX_1.get();
      place(helper, player, ModBlocks.BOX_1, ANCHOR);
      List<BlockPos> cells = cells(helper, ModBlocks.BOX_1, ANCHOR);
      placeOnTop(helper, player, ModBlocks.BOX_1, cells.get(1).subtract(helper.absolutePos(BlockPos.ZERO)));
      assertAllCells(helper, ModBlocks.BOX_1, cells);

      for (BlockPos cell : cells) {
         helper.assertTrue(
            crate.countOf(helper.getLevel().getBlockState(cell)) == 2, "every cell should hold two crates: " + helper.getLevel().getBlockState(cell)
         );
      }

      Container inventory = (Container)helper.getBlockEntity(ANCHOR);
      helper.assertTrue(
         inventory.getContainerSize() == 2 * ModBlocks.BOX_1.containerSize(), "two crates hold twice as much, got " + inventory.getContainerSize()
      );
      inventory.setItem(inventory.getContainerSize() - 1, new ItemStack(Items.DIAMOND));
      helper.getLevel().destroyBlock(cells.get(1), true);
      assertNoCells(helper, cells);
      int crates = dropped(helper, ModBlocks.BOX_1.asItem());
      helper.assertTrue(crates == 2, "a stack of two drops two, got " + crates);
      helper.assertTrue(dropped(helper, Items.DIAMOND) == 1, "the second crate's contents were lost");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void barrelStandsStraightUnlessPlacedSneaking(GameTestHelper helper) {
      DecoStructureBlock barrel = (DecoStructureBlock)ModBlocks.BOCHKA.get();
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ModBlocks.BOCHKA, ANCHOR);
      BlockState state = helper.getBlockState(ANCHOR);
      helper.assertTrue(
         state.getValue(DecoStructureBlock.FACING) == Direction.SOUTH
            && barrel.turnOf(state) == 0.0F
            && (Integer)state.getValue(DecoStructureBlock.OFFSET_X) == 2
            && (Integer)state.getValue(DecoStructureBlock.OFFSET_Z) == 2,
         "placed normally the barrel faces the player in the middle: " + state
      );
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void scatteredBarrelNeverLeavesItsCell(GameTestHelper helper) {
      DecoStructureBlock barrel = (DecoStructureBlock)ModBlocks.BOCHKA.get();
      BlockPos pos = helper.absolutePos(ANCHOR);
      UnmodifiableIterator player = barrel.getStateDefinition().getPossibleStates().iterator();

      while (player.hasNext()) {
         BlockState state = (BlockState)player.next();
         AABB box = state.getShape(helper.getLevel(), pos).bounds();
         helper.assertTrue(box.minX >= 0.0 && box.minZ >= 0.0 && box.maxX <= 1.0 && box.maxZ <= 1.0, "hit box of " + state + " leaves its cell: " + box);
      }

      Player playerx = helper.makeMockPlayer(GameType.SURVIVAL);
      playerx.setShiftKeyDown(true);
      Set<BlockState> placed = new HashSet<>();

      for (int i = 0; i < 6; i++) {
         BlockPos spot = ANCHOR.offset(i - 3, 0, 2);
         place(helper, playerx, ModBlocks.BOCHKA, spot);
         placed.add(helper.getBlockState(spot));
      }

      helper.assertTrue(placed.size() > 1, "six barrels all landed the same way: " + placed);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void loopholesJoinIntoOneEmbrasure(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ModBlocks.LOOPHOLE, ANCHOR);
      helper.assertBlockProperty(ANCHOR, RowBlock.JOIN, RowBlock.Join.NONE);
      place(helper, player, ModBlocks.LOOPHOLE, ANCHOR.west());
      place(helper, player, ModBlocks.LOOPHOLE, ANCHOR.east());
      helper.assertBlockProperty(ANCHOR.west(), RowBlock.JOIN, RowBlock.Join.RIGHT);
      helper.assertBlockProperty(ANCHOR, RowBlock.JOIN, RowBlock.Join.BOTH);
      helper.assertBlockProperty(ANCHOR.east(), RowBlock.JOIN, RowBlock.Join.LEFT);
      player.setYRot(90.0F);
      helper.setBlock(ANCHOR.east(2).below(), Blocks.STONE);
      BlockPos across = helper.absolutePos(ANCHOR.east(2));
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.LOOPHOLE));
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(across.below()), Direction.UP, across.below(), false)));
      helper.assertBlockProperty(ANCHOR.east(2), RowBlock.JOIN, RowBlock.Join.NONE);
      helper.assertBlockProperty(ANCHOR.east(), RowBlock.JOIN, RowBlock.Join.LEFT);
      helper.getLevel().destroyBlock(helper.absolutePos(ANCHOR.east(2)), false);
      helper.setBlock(ANCHOR.east().north().below(), Blocks.STONE);
      BlockPos behind = helper.absolutePos(ANCHOR.east().north());
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.LOOPHOLE));
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(behind.below()), Direction.UP, behind.below(), false)));
      helper.assertBlockProperty(ANCHOR.east(), RowBlock.JOIN, RowBlock.Join.LEFT_BACK);
      helper.assertBlockProperty(ANCHOR.east().north(), RowBlock.JOIN, RowBlock.Join.LEFT);
      helper.assertBlockProperty(ANCHOR, RowBlock.JOIN, RowBlock.Join.BOTH);
      helper.getLevel().destroyBlock(helper.absolutePos(ANCHOR), true);
      helper.assertBlockProperty(ANCHOR.west(), RowBlock.JOIN, RowBlock.Join.NONE);
      helper.assertBlockProperty(ANCHOR.east(), RowBlock.JOIN, RowBlock.Join.NONE);
      helper.assertBlockProperty(ANCHOR.east().north(), RowBlock.JOIN, RowBlock.Join.NONE);
      helper.assertTrue(dropped(helper, ModBlocks.LOOPHOLE.asItem()) == 1, "loophole not dropped once");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void twoVerticalSlabsMakeAFullBlockAndDropTwo(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ModBlocks.REINFORCED_CONCRETE_VERTICAL_SLAB, ANCHOR);
      helper.assertBlockProperty(ANCHOR, VerticalSlabBlock.DOUBLE, false);
      helper.assertTrue(
         helper.getBlockState(ANCHOR).getShape(helper.getLevel(), helper.absolutePos(ANCHOR)).bounds().getZsize() <= 0.5,
         "a single vertical slab is half a block thick"
      );
      place(helper, player, ModBlocks.REINFORCED_CONCRETE_VERTICAL_SLAB, ANCHOR);
      helper.assertBlockProperty(ANCHOR, VerticalSlabBlock.DOUBLE, true);
      helper.getLevel().destroyBlock(helper.absolutePos(ANCHOR), true);
      int drops = dropped(helper, ModBlocks.REINFORCED_CONCRETE_VERTICAL_SLAB.asItem());
      helper.assertTrue(drops == 2, "a full block of vertical slabs drops 2, got " + drops);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void verticalSlabStandsAgainstTheClickedBlock(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      BlockPos wall = ANCHOR.north();
      helper.setBlock(wall, Blocks.STONE);
      BlockPos target = helper.absolutePos(wall);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.REINFORCED_CONCRETE_VERTICAL_SLAB));
      player.getMainHandItem()
         .useOn(
            new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target).add(0.0, 0.0, 0.5), Direction.SOUTH, target, false))
         );
      helper.assertBlockProperty(ANCHOR, VerticalSlabBlock.FACING, Direction.NORTH);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void verticalStairsOpenTowardsThePlayer(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      Vec3 centre = Vec3.atBottomCenterOf(helper.absolutePos(ANCHOR));
      player.setPos(centre.x + 1.5, centre.y, centre.z + 1.5);
      helper.setBlock(ANCHOR.below(), Blocks.STONE);
      BlockPos below = helper.absolutePos(ANCHOR.below());
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.REINFORCED_CONCRETE_VERTICAL_STAIRS));
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below), Direction.UP, below, false)));
      helper.assertBlockProperty(ANCHOR, VerticalStairBlock.FACING, Direction.EAST);
      BlockState state = helper.getBlockState(ANCHOR);
      AABB open = new AABB(0.6, 0.1, 0.6, 0.9, 0.9, 0.9);
      helper.assertTrue(
         state.getShape(helper.getLevel(), helper.absolutePos(ANCHOR)).toAabbs().stream().noneMatch(box -> box.intersects(open)),
         "the south east quarter should be open"
      );
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void aDoubleSlabDropsTwo(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ModBlocks.REINFORCED_CONCRETE_SLAB, ANCHOR);
      BlockPos pos = helper.absolutePos(ANCHOR);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.REINFORCED_CONCRETE_SLAB));
      player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
      helper.assertBlockProperty(ANCHOR, SlabBlock.TYPE, SlabType.DOUBLE);
      helper.getLevel().destroyBlock(pos, true);
      int drops = dropped(helper, ModBlocks.REINFORCED_CONCRETE_SLAB.asItem());
      helper.assertTrue(drops == 2, "a double slab drops 2, got " + drops);
      helper.succeed();
   }

   private static void placeHatchOn(GameTestHelper helper, Player player, BlockPos relative, Direction face, double y) {
      BlockPos target = helper.absolutePos(relative);
      Vec3 hit = Vec3.atCenterOf(target).add(face.getStepX() * 0.5, y - 0.5 + face.getStepY() * 0.5, face.getStepZ() * 0.5);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.REINFORCED_HATCH));
      player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, target, false)));
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void hatchOpensByHandAndLetsYouThrough(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ModBlocks.REINFORCED_HATCH, ANCHOR);
      helper.assertBlockProperty(ANCHOR, HatchBlock.MOUNT, HatchBlock.Mount.FLOOR);
      helper.assertBlockProperty(ANCHOR, HatchBlock.OPEN, false);
      BlockPos pos = helper.absolutePos(ANCHOR);
      AABB middle = new AABB(0.4, 0.0, 0.4, 0.6, 0.2, 0.6);
      BooleanSupplier covered = () -> helper.getBlockState(ANCHOR)
         .getCollisionShape(helper.getLevel(), pos)
         .toAabbs()
         .stream()
         .anyMatch(box -> box.intersects(middle));
      helper.assertTrue(covered.getAsBoolean(), "a closed hatch covers its middle");
      helper.useBlock(ANCHOR, player);
      helper.assertBlockProperty(ANCHOR, HatchBlock.OPEN, true);
      helper.assertTrue(!covered.getAsBoolean(), "an open hatch leaves its middle free to climb through");
      helper.useBlock(ANCHOR, player);
      helper.assertBlockProperty(ANCHOR, HatchBlock.OPEN, false);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void hatchOpensWithRedstone(GameTestHelper helper) {
      place(helper, helper.makeMockPlayer(GameType.SURVIVAL), ModBlocks.REINFORCED_HATCH, ANCHOR);
      helper.setBlock(ANCHOR.east(), Blocks.REDSTONE_BLOCK);
      helper.assertBlockProperty(ANCHOR, HatchBlock.OPEN, true);
      helper.setBlock(ANCHOR.east(), Blocks.AIR);
      helper.assertBlockProperty(ANCHOR, HatchBlock.OPEN, false);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void hatchMountsOnEveryFace(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      BlockPos wall = ANCHOR.south();
      helper.setBlock(wall, Blocks.STONE);
      placeHatchOn(helper, player, wall, Direction.NORTH, 0.25);
      helper.assertBlockProperty(ANCHOR, HatchBlock.MOUNT, HatchBlock.Mount.FLOOR);
      helper.setBlock(ANCHOR, Blocks.AIR);
      placeHatchOn(helper, player, wall, Direction.NORTH, 0.75);
      helper.assertBlockProperty(ANCHOR, HatchBlock.MOUNT, HatchBlock.Mount.ROOF);
      helper.setBlock(ANCHOR, Blocks.AIR);
      player.setShiftKeyDown(true);
      placeHatchOn(helper, player, wall, Direction.NORTH, 0.5);
      helper.assertBlockProperty(ANCHOR, HatchBlock.MOUNT, HatchBlock.Mount.WALL);
      helper.assertBlockProperty(ANCHOR, HatchBlock.FACING, Direction.NORTH);
      AABB box = helper.getBlockState(ANCHOR).getShape(helper.getLevel(), helper.absolutePos(ANCHOR)).bounds();
      helper.assertTrue(box.maxZ > 0.99 && box.minZ > 0.7, "an upright hatch stands against the wall: " + box);
      helper.setBlock(ANCHOR, Blocks.AIR);
      player.setShiftKeyDown(false);
      BlockPos ceiling = ANCHOR.above();
      helper.setBlock(ceiling, Blocks.STONE);
      placeHatchOn(helper, player, ceiling, Direction.DOWN, 0.0);
      helper.assertBlockProperty(ANCHOR, HatchBlock.MOUNT, HatchBlock.Mount.CEILING);
      box = helper.getBlockState(ANCHOR).getShape(helper.getLevel(), helper.absolutePos(ANCHOR)).bounds();
      helper.assertTrue(box.maxY > 0.99 && box.minY > 0.7, "a ceiling hatch hangs at the top: " + box);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void stereotrubaNeedsThreeBlocksOfHeight(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      helper.setBlock(ANCHOR.above(2), Blocks.STONE);
      place(helper, player, ModBlocks.STEREOTRUBA, ANCHOR);
      helper.assertBlockNotPresent(ModBlocks.STEREOTRUBA.get(), ANCHOR);
      helper.assertBlockNotPresent(ModBlocks.STEREOTRUBA.get(), ANCHOR.above());
      helper.setBlock(ANCHOR.above(2), Blocks.AIR);
      place(helper, player, ModBlocks.STEREOTRUBA, ANCHOR);
      helper.assertBlockPresent(ModBlocks.STEREOTRUBA.get(), ANCHOR);
      helper.succeed();
   }
}
