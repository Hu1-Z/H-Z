package com.concorddeco.gametest;

import com.concorddeco.block.DoorCollision;
import com.concorddeco.block.ReinforcedDoorBlock;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.init.ModItems;
import com.concorddeco.platform.Interactions;
import java.util.Comparator;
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
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class DoorTests {
   private static final String EMPTY = "empty";
   private static final BlockPos ANCHOR = new BlockPos(4, 1, 4);

   private static void place(GameTestHelper helper, Player player, DecoBlock block, BlockPos relative) {
      helper.setBlock(relative.below(), Blocks.STONE);
      BlockPos target = helper.absolutePos(relative);
      player.setYRot(180.0F);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(block));
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target.below()), Direction.UP, target.below(), false)));
   }

   private static void use(GameTestHelper helper, Player player, Direction side, ItemStack held) {
      BlockPos anchor = helper.absolutePos(ANCHOR);
      player.setPos(Vec3.atBottomCenterOf(anchor.relative(side, 2)));
      player.setItemInHand(InteractionHand.MAIN_HAND, held);
      Interactions.use(
         helper.getLevel().getBlockState(anchor),
         helper.getLevel(),
         player,
         InteractionHand.MAIN_HAND,
         new BlockHitResult(Vec3.atCenterOf(anchor), side, anchor, false)
      );
   }

   private static boolean isOpen(GameTestHelper helper, BlockPos relative) {
      return (Boolean)helper.getBlockState(relative).getValue(ReinforcedDoorBlock.OPEN);
   }

   @GameTest(skyAccess = true, template = "empty", timeoutTicks = 200)
   public static void doorOpensOnlyFromTheSideWithAValve(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ModBlocks.REINFORCED_DOOR, ANCHOR);
      helper.assertBlockPresent(ModBlocks.REINFORCED_DOOR.get(), ANCHOR.above());
      use(helper, player, Direction.SOUTH, ItemStack.EMPTY);
      helper.assertFalse(isOpen(helper, ANCHOR), "opened without a valve");
      ItemStack valve = new ItemStack((ItemLike)ModItems.DOOR_VALVE.get(), 2);
      use(helper, player, Direction.SOUTH, valve);
      helper.assertTrue((Boolean)helper.getBlockState(ANCHOR).getValue(ReinforcedDoorBlock.VALVE_FRONT), "valve not fitted");
      helper.assertFalse((Boolean)helper.getBlockState(ANCHOR).getValue(ReinforcedDoorBlock.VALVE_BACK), "valve on the far side");
      helper.assertTrue(valve.getCount() == 1, "fitting did not use one valve");
      helper.assertTrue((Boolean)helper.getBlockState(ANCHOR.above()).getValue(ReinforcedDoorBlock.VALVE_FRONT), "valve not on every cell");
      use(helper, player, Direction.NORTH, ItemStack.EMPTY);
      helper.assertFalse(isOpen(helper, ANCHOR), "opened from the side without a valve");
      BlockState closed = helper.getBlockState(ANCHOR);
      use(helper, player, Direction.SOUTH, ItemStack.EMPTY);
      helper.assertTrue(isOpen(helper, ANCHOR) && isOpen(helper, ANCHOR.above()), "not every cell opened");
      BlockPos anchor = helper.absolutePos(ANCHOR);
      helper.assertFalse(
         helper.getLevel()
            .getBlockState(anchor)
            .getCollisionShape(helper.getLevel(), anchor, CollisionContext.empty())
            .equals(closed.getCollisionShape(helper.getLevel(), anchor, CollisionContext.empty())),
         "open door collides like a closed one"
      );
      AABB walker = new AABB(anchor)
         .setMinX(anchor.getX() + 0.2)
         .setMaxX(anchor.getX() + 0.8)
         .setMinY(anchor.getY())
         .setMaxY(anchor.getY() + 1.8)
         .inflate(0.0, 0.0, 1.0);
      helper.assertTrue(helper.getLevel().noCollision(walker), "a standing player cannot get through the open door");
      helper.assertTrue(helper.getLevel().getBlockState(anchor).is(ModBlocks.REINFORCED_DOOR.get()), "door gone");
      use(helper, player, Direction.SOUTH, ItemStack.EMPTY);
      helper.assertTrue(isOpen(helper, ANCHOR), "closed again before it had finished opening");
      helper.runAfterDelay(61L, () -> {
         use(helper, player, Direction.SOUTH, ItemStack.EMPTY);
         helper.assertFalse(isOpen(helper, ANCHOR), "did not close");
         AABB doorway = new AABB(anchor).setMinX(anchor.getX() + 0.2).setMaxX(anchor.getX() + 0.8).setMaxY(anchor.getY() + 1.8).inflate(0.0, 0.0, 1.0);
         helper.assertFalse(helper.getLevel().noCollision(doorway), "a closed door lets a player through");
         player.setShiftKeyDown(true);
         use(helper, player, Direction.SOUTH, ItemStack.EMPTY);
         player.setShiftKeyDown(false);
         helper.assertFalse((Boolean)helper.getBlockState(ANCHOR).getValue(ReinforcedDoorBlock.VALVE_FRONT), "valve not taken off");
         helper.assertTrue(player.getInventory().countItem(ModItems.DOOR_VALVE.get()) >= 1, "valve not given back");
         helper.succeed();
      });
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void openLargeDoorLeafIsSolidFarOutOfItsFrame(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ModBlocks.REINFORCED_DOOR_LARGE, ANCHOR);
      helper.assertBlockPresent(ModBlocks.REINFORCED_DOOR_LARGE.get(), ANCHOR.above(2));
      BlockPos anchor = helper.absolutePos(ANCHOR);
      ReinforcedDoorBlock door = (ReinforcedDoorBlock)ModBlocks.REINFORCED_DOOR_LARGE.get();
      AABB far = door.openLeafBoxes(helper.getLevel().getBlockState(anchor), anchor)
         .stream()
         .max(Comparator.comparingDouble(box -> box.getCenter().distanceTo(Vec3.atCenterOf(anchor))))
         .orElseThrow();
      Vec3 tipPoint = far.getCenter();
      AABB tip = AABB.ofSize(tipPoint, 0.2, 0.2, 0.2);
      helper.assertTrue(DoorCollision.withLeaves(helper.getLevel(), player, tip, List.of()).isEmpty(), "a closed door's leaf collides where it would swing");
      use(helper, player, Direction.SOUTH, new ItemStack((ItemLike)ModItems.DOOR_VALVE.get()));
      use(helper, player, Direction.SOUTH, ItemStack.EMPTY);
      helper.assertTrue(isOpen(helper, ANCHOR), "large door did not open");
      helper.assertFalse(DoorCollision.withLeaves(helper.getLevel(), player, tip, List.of()).isEmpty(), "the open leaf is not solid at its tip, " + tipPoint);
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void explosionsLeaveFortificationsStanding(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      place(helper, player, ModBlocks.REINFORCED_DOOR, ANCHOR);
      helper.setBlock(ANCHOR.east(), ModBlocks.LOOPHOLE.get().defaultBlockState());
      helper.setBlock(ANCHOR.west(), ModBlocks.REINFORCED_CONCRETE.get());
      helper.setBlock(ANCHOR.south(), Blocks.STONE);
      Vec3 blast = Vec3.atCenterOf(helper.absolutePos(ANCHOR.south(2)));
      helper.getLevel().explode(null, blast.x, blast.y, blast.z, 4.0F, ExplosionInteraction.TNT);
      helper.assertBlockNotPresent(Blocks.STONE, ANCHOR.south());
      helper.assertBlockPresent(ModBlocks.REINFORCED_DOOR.get(), ANCHOR);
      helper.assertBlockPresent(ModBlocks.REINFORCED_DOOR.get(), ANCHOR.above());
      helper.assertBlockPresent(ModBlocks.LOOPHOLE.get(), ANCHOR.east());
      helper.assertBlockPresent(ModBlocks.REINFORCED_CONCRETE.get(), ANCHOR.west());
      helper.succeed();
   }
}
