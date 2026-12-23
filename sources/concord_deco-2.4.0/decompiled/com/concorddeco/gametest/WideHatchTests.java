package com.concorddeco.gametest;

import com.concorddeco.block.HatchBlock;
import com.concorddeco.block.RowBlock;
import com.concorddeco.block.WideHatchBlock;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.platform.Interactions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class WideHatchTests {
   private static final String EMPTY = "empty";
   private static final BlockPos ANCHOR = new BlockPos(4, 1, 4);

   private static void place(GameTestHelper helper, Player player, BlockPos pos, float yRot) {
      helper.setBlock(pos.below(), Blocks.STONE);
      BlockPos target = helper.absolutePos(pos);
      player.setYRot(yRot);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.REINFORCED_HATCH));
      player.getMainHandItem()
         .useOn(
            new UseOnContext(
               player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target.below()).add(0.0, 0.5, 0.0), Direction.UP, target.below(), false)
            )
         );
   }

   private static void use(GameTestHelper helper, Player player, BlockPos pos) {
      BlockPos at = helper.absolutePos(pos);
      player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      Interactions.use(
         helper.getLevel().getBlockState(at),
         helper.getLevel(),
         player,
         InteractionHand.MAIN_HAND,
         new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)
      );
   }

   private static void assertOpen(GameTestHelper helper, boolean open, BlockPos... pieces) {
      for (BlockPos piece : pieces) {
         helper.assertBlockProperty(piece, HatchBlock.OPEN, open);
      }
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void piecesInARowAreOneHatch(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ANCHOR, 180.0F);
      helper.assertBlockProperty(ANCHOR, WideHatchBlock.JOIN, RowBlock.Join.NONE);
      place(helper, player, ANCHOR.west(), 180.0F);
      place(helper, player, ANCHOR.east(), 180.0F);
      helper.assertBlockProperty(ANCHOR.west(), WideHatchBlock.JOIN, RowBlock.Join.RIGHT);
      helper.assertBlockProperty(ANCHOR, WideHatchBlock.JOIN, RowBlock.Join.BOTH);
      helper.assertBlockProperty(ANCHOR.east(), WideHatchBlock.JOIN, RowBlock.Join.LEFT);
      use(helper, player, ANCHOR.east());
      assertOpen(helper, true, ANCHOR.west(), ANCHOR, ANCHOR.east());
      use(helper, player, ANCHOR.west());
      assertOpen(helper, false, ANCHOR.west(), ANCHOR, ANCHOR.east());
      helper.setBlock(ANCHOR.west(2), Blocks.REDSTONE_BLOCK);
      assertOpen(helper, true, ANCHOR.west(), ANCHOR, ANCHOR.east());
      helper.setBlock(ANCHOR.west(2), Blocks.AIR);
      assertOpen(helper, false, ANCHOR.west(), ANCHOR, ANCHOR.east());
      place(helper, player, ANCHOR.east(2), 0.0F);
      helper.assertBlockProperty(ANCHOR.east(2), WideHatchBlock.JOIN, RowBlock.Join.NONE);
      helper.assertBlockProperty(ANCHOR.east(), WideHatchBlock.JOIN, RowBlock.Join.LEFT);
      helper.getLevel().destroyBlock(helper.absolutePos(ANCHOR), false);
      helper.assertBlockProperty(ANCHOR.west(), WideHatchBlock.JOIN, RowBlock.Join.NONE);
      helper.assertBlockProperty(ANCHOR.east(), WideHatchBlock.JOIN, RowBlock.Join.NONE);
      use(helper, player, ANCHOR.east());
      assertOpen(helper, true, ANCHOR.east());
      assertOpen(helper, false, ANCHOR.west());
      helper.succeed();
   }
}
