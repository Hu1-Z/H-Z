package com.concorddeco.gametest;

import com.concorddeco.camonet.CamoNetData;
import com.concorddeco.camonet.DrapedNet;
import com.concorddeco.init.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class DrapedNetTests {
   private static void click(GameTestHelper helper, Player player, ItemStack tool, BlockPos relative, boolean sneak) {
      click(helper, player, tool, relative, Direction.UP, sneak);
   }

   private static void click(GameTestHelper helper, Player player, ItemStack tool, BlockPos relative, Direction face, boolean sneak) {
      BlockPos pos = helper.absolutePos(relative);
      player.setShiftKeyDown(sneak);
      player.setItemInHand(InteractionHand.MAIN_HAND, tool);
      tool.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos).relative(face, 0.5), face, pos, false)));
   }

   private static CamoNetData fresh(GameTestHelper helper) {
      CamoNetData data = CamoNetData.get(helper.getLevel());
      clear(data);
      return data;
   }

   private static void clear(CamoNetData data) {
      data.nets().forEach(data::remove);
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void netComesDownWhenABlockUnderItBreaks(GameTestHelper helper) {
      for (int x = 1; x <= 5; x++) {
         for (int z = 1; z <= 5; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
         }
      }

      helper.setBlock(new BlockPos(3, 1, 3), Blocks.STONE);
      CamoNetData data = fresh(helper);
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      ItemStack tool = new ItemStack((ItemLike)ModItems.CAMO_NET_TOOL.get());
      click(helper, player, tool, new BlockPos(1, 0, 1), false);
      click(helper, player, tool, new BlockPos(5, 0, 5), false);
      data.broken(List.of(helper.absolutePos(new BlockPos(5, 5, 5))));
      helper.assertTrue(data.nets().size() == 1, "a block the net does not rest on brought it down");
      data.broken(List.of(helper.absolutePos(new BlockPos(3, 1, 3))));
      helper.assertTrue(data.nets().isEmpty(), "the net stayed up with a block under it broken");
      clear(data);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void netOverANetLiesOnIt(GameTestHelper helper) {
      for (int x = 1; x <= 5; x++) {
         for (int z = 1; z <= 5; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
         }
      }

      CamoNetData data = fresh(helper);
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      ItemStack tool = new ItemStack((ItemLike)ModItems.CAMO_NET_TOOL.get());
      click(helper, player, tool, new BlockPos(1, 0, 1), false);
      click(helper, player, tool, new BlockPos(5, 0, 5), false);
      click(helper, player, tool, new BlockPos(2, 0, 2), false);
      click(helper, player, tool, new BlockPos(4, 0, 4), false);
      DrapedNet lower = data.nets().get(data.nets().size() - 2);
      DrapedNet upper = data.nets().get(data.nets().size() - 1);

      for (int j = 0; j < upper.rows(); j++) {
         for (int i = 0; i < upper.columns(); i++) {
            double u = upper.u0() + i / 2.0;
            double v = upper.v0() + j / 2.0;
            helper.assertTrue(upper.height(i, j) > lower.heightAt(u, v) + 0.12F, "nets meet at " + u + ", " + v);
         }
      }

      clear(data);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void tautNetHangsBetweenPosts(GameTestHelper helper) {
      for (int y = 1; y <= 3; y++) {
         helper.setBlock(new BlockPos(1, y, 1), Blocks.OAK_FENCE);
         helper.setBlock(new BlockPos(5, y, 5), Blocks.OAK_FENCE);
      }

      CamoNetData data = fresh(helper);
      int before = data.nets().size();
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      ItemStack tool = new ItemStack((ItemLike)ModItems.TAUT_CAMO_NET_TOOL.get());
      click(helper, player, tool, new BlockPos(1, 3, 1), false);
      click(helper, player, tool, new BlockPos(5, 3, 5), false);
      helper.assertTrue(data.nets().size() == before + 1, "no taut net");
      DrapedNet net = data.nets().get(data.nets().size() - 1);
      float top = helper.absolutePos(new BlockPos(0, 4, 0)).getY();
      int middle = net.columns() / 2;
      helper.assertTrue(Math.abs(net.height(0, 0) - top) < 0.2F, "corner not at the post's top: " + net.height(0, 0));
      helper.assertTrue(
         net.height(middle, middle) < top && net.height(middle, middle) > top - 0.5F, "middle does not sag a little: " + net.height(middle, middle)
      );
      clear(data);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void netOnAWallEndsWithIt(GameTestHelper helper) {
      for (int x = 2; x <= 4; x++) {
         for (int y = 1; y <= 3; y++) {
            helper.setBlock(new BlockPos(x, y, 4), Blocks.STONE);
         }
      }

      CamoNetData data = fresh(helper);
      int before = data.nets().size();
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      ItemStack tool = new ItemStack((ItemLike)ModItems.CAMO_NET_TOOL.get());
      click(helper, player, tool, new BlockPos(2, 1, 4), Direction.SOUTH, false);
      click(helper, player, tool, new BlockPos(6, 3, 4), Direction.SOUTH, false);
      helper.assertTrue(data.nets().size() == before + 1, "no net laid on the wall");
      DrapedNet net = data.nets().get(data.nets().size() - 1);
      float face = helper.absolutePos(new BlockPos(0, 0, 5)).getZ();
      helper.assertTrue(net.face() == Direction.SOUTH && net.width() == 5 && net.depth() == 3, "net is " + net);
      helper.assertTrue(net.has(2, 2) && Math.abs(net.height(2, 2) - face) < 0.2F, "net not on the wall's face");
      helper.assertFalse(net.has(net.columns() - 1, 2), "net stretches on past the end of the wall");
      clear(data);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void netDrapesOverAPillarAndComesOffAgain(GameTestHelper helper) {
      for (int x = 1; x <= 7; x++) {
         for (int z = 1; z <= 7; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
         }
      }

      helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
      helper.setBlock(new BlockPos(4, 2, 4), Blocks.STONE);
      CamoNetData data = fresh(helper);
      int before = data.nets().size();
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      ItemStack tool = new ItemStack((ItemLike)ModItems.CAMO_NET_TOOL.get());
      click(helper, player, tool, new BlockPos(2, 0, 2), false);
      click(helper, player, tool, new BlockPos(6, 0, 6), false);
      helper.assertTrue(data.nets().size() == before + 1, "no net laid");
      DrapedNet net = data.nets().get(data.nets().size() - 1);
      int ground = helper.absolutePos(new BlockPos(0, 1, 0)).getY();
      int middle = 5;
      helper.assertTrue(net.width() == 5 && net.depth() == 5, "net is " + net.width() + " x " + net.depth());
      helper.assertTrue(net.height(middle, middle) > ground + 1.9F, "net not over the pillar: " + net.height(middle, middle));
      helper.assertTrue(Math.abs(net.height(0, 0) - ground) < 0.2F, "edge not on the ground: " + net.height(0, 0));
      float slope = net.height(middle - 2, middle);
      helper.assertTrue(slope > ground + 0.2F && slope < net.height(middle, middle), "net does not slope off the pillar");
      click(helper, player, tool, new BlockPos(4, 2, 4), true);
      helper.assertTrue(data.nets().size() == before, "net not taken away");
      clear(data);
      helper.succeed();
   }
}
