package com.concorddeco.gametest;

import com.concorddeco.block.DugoutCandleBlock;
import com.concorddeco.block.KeroseneLampBlock;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.platform.Interactions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class LampTests {
   private static final String EMPTY = "empty";
   private static final BlockPos ANCHOR = new BlockPos(4, 1, 4);

   private static void place(GameTestHelper helper, Player player, DecoBlock block) {
      helper.setBlock(ANCHOR.below(), Blocks.STONE);
      BlockPos target = helper.absolutePos(ANCHOR);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(block));
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target.below()), Direction.UP, target.below(), false)));
   }

   private static void use(GameTestHelper helper, Player player, ItemStack held, boolean sneaking) {
      BlockPos pos = helper.absolutePos(ANCHOR);
      player.setItemInHand(InteractionHand.MAIN_HAND, held);
      player.setShiftKeyDown(sneaking);
      Interactions.use(
         helper.getLevel().getBlockState(pos),
         helper.getLevel(),
         player,
         InteractionHand.MAIN_HAND,
         new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false)
      );
      player.setShiftKeyDown(false);
   }

   private static int light(GameTestHelper helper) {
      return helper.getBlockState(ANCHOR).getLightEmission(helper.getLevel(), helper.absolutePos(ANCHOR));
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void lampTurnsOffAndItsWickTurns(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ModBlocks.KEROSENE_LAMP);
      helper.assertBlockProperty(ANCHOR, KeroseneLampBlock.LIT, true);
      helper.assertTrue(light(helper) == 12, "a new lamp gives 12, got " + light(helper));
      use(helper, player, ItemStack.EMPTY, false);
      helper.assertBlockProperty(ANCHOR, KeroseneLampBlock.LIT, false);
      helper.assertTrue(light(helper) == 0, "a lamp put out still gives light");
      use(helper, player, ItemStack.EMPTY, false);
      helper.assertBlockProperty(ANCHOR, KeroseneLampBlock.LIT, true);
      int[] steps = new int[]{4, 1, 2, 3};

      for (int wick : steps) {
         use(helper, player, ItemStack.EMPTY, true);
         helper.assertBlockProperty(ANCHOR, KeroseneLampBlock.WICK, wick);
         helper.assertTrue(light(helper) == 3 + 3 * wick, "wick " + wick + " gives " + light(helper));
      }

      helper.assertBlockProperty(ANCHOR, KeroseneLampBlock.LIT, true);
      use(helper, player, new ItemStack(Items.STICK), false);
      helper.assertBlockProperty(ANCHOR, KeroseneLampBlock.LIT, true);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void candleBurnsAndIsBlownOut(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ModBlocks.DUGOUT_CANDLE);
      helper.assertBlockProperty(ANCHOR, DugoutCandleBlock.LIT, true);
      helper.assertTrue(light(helper) == 12, "a new candle gives " + light(helper));
      use(helper, player, ItemStack.EMPTY, false);
      helper.assertBlockProperty(ANCHOR, DugoutCandleBlock.LIT, false);
      helper.assertTrue(light(helper) == 0, "a candle blown out still gives light");
      use(helper, player, ItemStack.EMPTY, false);
      helper.assertBlockProperty(ANCHOR, DugoutCandleBlock.LIT, true);
      helper.succeed();
   }
}
