package com.concorddeco.gametest;

import com.concorddeco.block.NakatBlock;
import com.concorddeco.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class NakatTests {
   private static final String EMPTY = "empty";
   private static final BlockPos ANCHOR = new BlockPos(4, 1, 4);

   private static void place(GameTestHelper helper, Player player, BlockPos support, Direction face) {
      helper.setBlock(support, Blocks.STONE);
      BlockPos target = helper.absolutePos(support);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.NAKAT));
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target).relative(face, 0.5), face, target, false)));
   }

   private static long drops(GameTestHelper helper) {
      return helper.getLevel()
         .getEntities(EntityType.ITEM, new AABB(helper.absolutePos(ANCHOR)).inflate(8.0), Entity::isAlive)
         .stream()
         .filter(item -> item.getItem().is(ModBlocks.NAKAT.asItem()))
         .count();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void nakatRestsAgainstTheFaceItIsPlacedOn(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ANCHOR.below(), Direction.UP);
      helper.assertBlockProperty(ANCHOR, NakatBlock.FACING, Direction.DOWN);
      helper.assertBlockProperty(ANCHOR, NakatBlock.LAYERS, 3);
      BlockPos wall = ANCHOR.east(3);
      place(helper, player, wall, Direction.WEST);
      helper.assertBlockProperty(wall.west(), NakatBlock.FACING, Direction.EAST);
      BlockPos at = helper.absolutePos(wall.west());
      helper.getLevel().setBlock(at, (BlockState)helper.getLevel().getBlockState(at).setValue(NakatBlock.LAYERS, 1), 3);
      AABB box = helper.getLevel().getBlockState(at).getShape(helper.getLevel(), at).bounds();
      helper.assertTrue(box.minX > 0.6 && box.maxX == 1.0 && box.maxY == 1.0, "upright roof in the wrong place: " + box);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty", timeoutTicks = 200)
   public static void eachExplosionStripsALayer(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ANCHOR.below(), Direction.UP);
      Vec3 blast = Vec3.atCenterOf(helper.absolutePos(ANCHOR.east(2)));

      for (int layers = 2; layers >= 0; layers--) {
         helper.getLevel().explode(null, blast.x, blast.y, blast.z, 4.0F, ExplosionInteraction.TNT);
         if (layers > 0) {
            helper.assertBlockProperty(ANCHOR, NakatBlock.LAYERS, layers);
         } else {
            helper.assertBlockNotPresent(ModBlocks.NAKAT.get(), ANCHOR);
         }
      }

      helper.assertTrue(drops(helper) == 0L, "a blast dropped a log roof");
      place(helper, player, ANCHOR.below(), Direction.UP);
      BlockPos at = helper.absolutePos(ANCHOR);
      helper.getLevel().setBlock(at, (BlockState)helper.getLevel().getBlockState(at).setValue(NakatBlock.LAYERS, 2), 3);
      helper.getLevel().destroyBlock(at, true);
      helper.assertTrue(drops(helper) == 0L, "a damaged roof dropped an item");
      place(helper, player, ANCHOR.below(), Direction.UP);
      helper.getLevel().destroyBlock(at, true);
      helper.assertTrue(drops(helper) == 1L, "a whole roof did not drop itself");
      helper.succeed();
   }
}
