package com.concorddeco.gametest;

import com.concorddeco.clutter.Cavity;
import com.concorddeco.clutter.ClutterData;
import com.concorddeco.clutter.Decal;
import com.concorddeco.init.ModItems;
import com.concorddeco.item.ClutterToolItem;
import com.concorddeco.item.RoomToolItem;
import com.concorddeco.platform.ItemData;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class ClutterTests {
   private static final String EMPTY = "empty";
   private static final BlockPos LOW = new BlockPos(3, 1, 3);
   private static final BlockPos HIGH = new BlockPos(5, 3, 5);

   private static void box(GameTestHelper helper) {
      Set<BlockPos> area = new HashSet<>();
      BlockPos.betweenClosed(helper.absolutePos(new BlockPos(1, 0, 1)), helper.absolutePos(new BlockPos(7, 4, 7))).forEach(pos -> area.add(pos.immutable()));
      ClutterData.get(helper.getLevel()).clear(area);

      for (int x = 2; x <= 6; x++) {
         for (int y = 0; y <= 4; y++) {
            for (int z = 2; z <= 6; z++) {
               boolean inside = x >= 3 && x <= 5 && y >= 1 && y <= 3 && z >= 3 && z <= 5;
               helper.setBlock(new BlockPos(x, y, z), inside ? Blocks.AIR : Blocks.STONE);
            }
         }
      }
   }

   private static void click(GameTestHelper helper, Player player) {
      BlockPos floor = helper.absolutePos(new BlockPos(4, 0, 4));
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0.0, 0.5, 0.0), Direction.UP, floor, false)));
   }

   private static List<Decal> decals(GameTestHelper helper) {
      BlockPos centre = helper.absolutePos(new BlockPos(4, 2, 4));
      Set<ChunkPos> chunks = new HashSet<>();
      BlockPos.betweenClosed(helper.absolutePos(new BlockPos(1, 0, 1)), helper.absolutePos(new BlockPos(7, 4, 7)))
         .forEach(pos -> chunks.add(new ChunkPos(pos)));
      return chunks.stream()
         .flatMap(chunk -> ClutterData.get(helper.getLevel()).in(chunk).stream())
         .filter(decal -> decal.anchor().closerThan(centre, 4.0))
         .toList();
   }

   private static boolean inside(GameTestHelper helper, BlockPos absolute) {
      BlockPos low = helper.absolutePos(LOW);
      BlockPos high = helper.absolutePos(HIGH);
      return absolute.getX() >= low.getX()
         && absolute.getX() <= high.getX()
         && absolute.getY() >= low.getY()
         && absolute.getY() <= high.getY()
         && absolute.getZ() >= low.getZ()
         && absolute.getZ() <= high.getZ();
   }

   private static Player toolInHand(GameTestHelper helper, int density) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      ItemStack tool = new ItemStack((ItemLike)ModItems.CLUTTER_TOOL.get());
      ItemData.edit(tool, stored -> stored.putInt("Density", density));
      player.setItemInHand(InteractionHand.MAIN_HAND, tool);
      return player;
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void firstClickPicksTheRoomSecondClutters(GameTestHelper helper) {
      box(helper);
      Player player = toolInHand(helper, 2);
      click(helper, player);
      RoomToolItem.Selection selection = ClutterToolItem.selection(player.getMainHandItem());
      helper.assertTrue(selection != null && selection.size() == 27, "the 27 cell room is picked out");
      helper.assertTrue(decals(helper).isEmpty(), "picking out does not clutter yet");
      click(helper, player);
      List<Decal> decals = decals(helper);
      helper.assertTrue(!decals.isEmpty(), "the room is cluttered");
      helper.assertTrue(decals.stream().allMatch(decal -> inside(helper, decal.anchor())), "only inside the room");
      helper.assertTrue(ClutterToolItem.selection(player.getMainHandItem()) == null, "the selection is used up");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void sneakClickClearsTheRoom(GameTestHelper helper) {
      box(helper);
      Player player = toolInHand(helper, 2);
      click(helper, player);
      click(helper, player);
      helper.assertTrue(!decals(helper).isEmpty(), "cluttered first");
      player.setShiftKeyDown(true);
      click(helper, player);
      helper.assertTrue(decals(helper).isEmpty(), "cleared");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void somethingPutInACellTakesItsClutterAway(GameTestHelper helper) {
      box(helper);
      Player player = toolInHand(helper, 2);
      click(helper, player);
      click(helper, player);
      BlockPos taken = decals(helper).get(0).anchor();
      ClutterData.get(helper.getLevel()).filled(taken);
      helper.assertTrue(decals(helper).stream().noneMatch(decal -> decal.anchor().equals(taken)), "nothing hangs where a block now stands");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void openGroundIsNotARoom(GameTestHelper helper) {
      helper.assertTrue(Cavity.find(helper.getLevel(), helper.absolutePos(new BlockPos(4, 3, 4))) == null, "the open air above the test floor is no room");
      helper.succeed();
   }
}
