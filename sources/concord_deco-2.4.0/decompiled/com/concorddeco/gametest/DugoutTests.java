package com.concorddeco.gametest;

import com.concorddeco.clutter.ClutterData;
import com.concorddeco.clutter.Decal;
import com.concorddeco.dugout.DugoutData;
import com.concorddeco.dugout.Lining;
import com.concorddeco.init.ModItems;
import com.concorddeco.item.DugoutToolItem;
import com.concorddeco.item.RoomToolItem;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class DugoutTests {
   private static final String EMPTY = "empty";

   private static void trench(GameTestHelper helper) {
      Set<BlockPos> area = new HashSet<>();
      BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 0, 1)), helper.absolutePos(new BlockPos(8, 4, 6))).forEach(pos -> area.add(pos.immutable()));
      DugoutData.get(helper.getLevel()).clear(area);
      ClutterData.get(helper.getLevel()).clear(area);

      for (int x = 1; x <= 7; x++) {
         for (int z = 2; z <= 5; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.DIRT);

            for (int y = 1; y <= 4; y++) {
               boolean trench = x >= 2 && x <= 6 && (z == 3 || z == 4) && y <= 2;
               boolean wall = !trench && y <= 2;
               boolean roof = y == 3 && x >= 2 && x <= 4 && (z == 3 || z == 4);
               helper.setBlock(new BlockPos(x, y, z), !wall && !roof ? Blocks.AIR : Blocks.DIRT);
            }
         }
      }
   }

   private static void click(GameTestHelper helper, Player player, BlockPos floorCell) {
      BlockPos floor = helper.absolutePos(floorCell.below());
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0.0, 0.5, 0.0), Direction.UP, floor, false)));
   }

   private static Player holding(GameTestHelper helper, ItemStack stack) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      player.setItemInHand(InteractionHand.MAIN_HAND, stack);
      return player;
   }

   private static Lining at(GameTestHelper helper, BlockPos relative) {
      return DugoutData.get(helper.getLevel()).at(helper.absolutePos(relative));
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void fitsOutTheRoofedPartUpToTheSky(GameTestHelper helper) {
      trench(helper);
      Player player = holding(helper, new ItemStack((ItemLike)ModItems.DUGOUT_TOOL.get()));
      BlockPos inside = new BlockPos(3, 1, 3);
      click(helper, player, inside);
      RoomToolItem.Selection selection = DugoutToolItem.selection(player.getMainHandItem());
      helper.assertTrue(selection != null && selection.size() == 12, "the twelve roofed cells are picked out");
      helper.assertTrue(at(helper, inside) == null, "picking out does not fit out yet");
      click(helper, player, inside);

      for (int x = 2; x <= 6; x++) {
         for (int y = 1; y <= 2; y++) {
            for (int z = 3; z <= 4; z++) {
               boolean roofed = x <= 4;
               helper.assertTrue(at(helper, new BlockPos(x, y, z)) != null == roofed, "lined only under the roof: " + x + " " + y + " " + z);
            }
         }
      }

      Lining corner = at(helper, new BlockPos(2, 2, 3));
      helper.assertTrue(corner.lined(Direction.NORTH) && corner.lined(Direction.WEST) && corner.lined(Direction.UP), "walls and ceiling lined");
      helper.assertTrue(at(helper, new BlockPos(2, 1, 3)).lined(Direction.DOWN), "a floor in the bottom cells");
      helper.assertTrue(at(helper, new BlockPos(4, 2, 4)).opensTo(Direction.EAST), "canvas hangs into the open end");
      helper.assertTrue(DugoutToolItem.selection(player.getMainHandItem()) == null, "the selection is used up");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void theOpenSkyIsNoDugout(GameTestHelper helper) {
      trench(helper);
      Player player = holding(helper, new ItemStack((ItemLike)ModItems.DUGOUT_TOOL.get()));
      click(helper, player, new BlockPos(6, 1, 3));
      helper.assertTrue(DugoutToolItem.selection(player.getMainHandItem()) == null, "nothing to pick under the sky");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void sneakClickStripsAndBreakingAWallTakesItsLining(GameTestHelper helper) {
      trench(helper);
      Player player = holding(helper, new ItemStack((ItemLike)ModItems.DUGOUT_TOOL.get()));
      BlockPos inside = new BlockPos(3, 1, 3);
      click(helper, player, inside);
      click(helper, player, inside);
      BlockPos corner = new BlockPos(2, 2, 3);
      BlockPos wall = new BlockPos(2, 2, 2);
      helper.setBlock(wall, Blocks.AIR);
      DugoutData.get(helper.getLevel()).broken(helper.absolutePos(wall));
      helper.assertTrue(!at(helper, corner).lined(Direction.NORTH), "the broken wall's lining is gone");
      helper.assertTrue(at(helper, corner).lined(Direction.WEST) && at(helper, corner).lined(Direction.UP), "the rest stays");
      DugoutData.get(helper.getLevel()).broken(helper.absolutePos(new BlockPos(3, 1, 2)));
      helper.assertTrue(!at(helper, inside).lined(Direction.NORTH) && at(helper, inside).lined(Direction.DOWN), "the floor stays");
      helper.setBlock(wall, Blocks.DIRT);
      player.setShiftKeyDown(true);
      click(helper, player, inside);
      helper.assertTrue(at(helper, inside) == null && at(helper, new BlockPos(2, 2, 4)) == null, "stripped");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void anOpenDugoutCanBeCluttered(GameTestHelper helper) {
      trench(helper);
      Player digger = holding(helper, new ItemStack((ItemLike)ModItems.DUGOUT_TOOL.get()));
      BlockPos inside = new BlockPos(3, 1, 3);
      click(helper, digger, inside);
      click(helper, digger, inside);
      Player tidier = holding(helper, new ItemStack((ItemLike)ModItems.CLUTTER_TOOL.get()));
      click(helper, tidier, inside);
      click(helper, tidier, inside);
      BlockPos centre = helper.absolutePos(new BlockPos(4, 2, 4));
      Set<ChunkPos> chunks = new HashSet<>();
      BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 0, 1)), helper.absolutePos(new BlockPos(8, 4, 6)))
         .forEach(pos -> chunks.add(new ChunkPos(pos)));
      List<Decal> decals = chunks.stream()
         .flatMap(chunk -> ClutterData.get(helper.getLevel()).in(chunk).stream())
         .filter(decal -> decal.anchor().closerThan(centre, 6.0))
         .toList();
      helper.assertTrue(!decals.isEmpty(), "the dugout is cluttered though it is open at one end");
      helper.assertTrue(
         decals.stream()
            .allMatch(
               decal -> at(
                     helper,
                     new BlockPos(
                        decal.anchor().getX() - helper.absolutePos(BlockPos.ZERO).getX(),
                        decal.anchor().getY() - helper.absolutePos(BlockPos.ZERO).getY(),
                        decal.anchor().getZ() - helper.absolutePos(BlockPos.ZERO).getZ()
                     )
                  )
                  != null
            ),
         "only under the roof, where the dugout is"
      );
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void somethingPutInsideLeavesTheDugoutAsItIs(GameTestHelper helper) {
      trench(helper);
      Player player = holding(helper, new ItemStack((ItemLike)ModItems.DUGOUT_TOOL.get()));
      BlockPos inside = new BlockPos(3, 1, 3);
      click(helper, player, inside);
      click(helper, player, inside);
      Lining before = at(helper, inside);
      helper.getLevel().setBlockAndUpdate(helper.absolutePos(inside), Blocks.BARREL.defaultBlockState());
      NeoForge.EVENT_BUS
         .post(
            new EntityPlaceEvent(
               BlockSnapshot.create(helper.getLevel().dimension(), helper.getLevel(), helper.absolutePos(inside)), Blocks.AIR.defaultBlockState(), player
            )
         );
      helper.assertTrue(before.equals(at(helper, inside)), "the lining stays round what was put in");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void theLiningCannotBeWalkedThrough(GameTestHelper helper) {
      trench(helper);
      Player player = holding(helper, new ItemStack((ItemLike)ModItems.DUGOUT_TOOL.get()));
      BlockPos inside = new BlockPos(3, 1, 3);
      click(helper, player, inside);
      click(helper, player, inside);
      Zombie zombie = (Zombie)helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 3));
      zombie.setPos(Vec3.atBottomCenterOf(helper.absolutePos(inside)).add(0.0, 0.2, 0.0));
      helper.runAfterDelay(10L, () -> {
         double floor = helper.absolutePos(inside).getY() + 0.0625;
         helper.assertTrue(zombie.getY() > floor - 0.001 && zombie.getY() < floor + 0.6, "it stands on the floor planks: " + zombie.getY());

         for (int i = 0; i < 20; i++) {
            zombie.move(MoverType.SELF, new Vec3(0.0, 0.0, -0.2));
         }

         double wall = helper.absolutePos(inside).getZ() + at(helper, inside).depth(Direction.NORTH);
         helper.assertTrue(zombie.getBoundingBox().minZ > wall - 0.001, "it stops at the lining: " + zombie.getBoundingBox().minZ + " against " + wall);
         helper.succeed();
      });
   }
}
