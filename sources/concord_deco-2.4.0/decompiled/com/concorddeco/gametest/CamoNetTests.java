package com.concorddeco.gametest;

import com.concorddeco.block.CamoNetBlock;
import com.concorddeco.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class CamoNetTests {
   private static final BlockPos CELL = new BlockPos(4, 1, 4);

   private static void put(GameTestHelper helper, Player player, BlockPos against, Direction face) {
      BlockPos pos = helper.absolutePos(against);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.CAMO_NET_STANDARD.asItem()));
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos).relative(face, 0.5), face, pos, false)));
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void netsGoOnAnyFaceAndLetEverythingThrough(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      helper.setBlock(CELL.below(), Blocks.STONE);
      helper.setBlock(CELL.north(), Blocks.STONE);
      put(helper, player, CELL.below(), Direction.UP);
      helper.assertBlockProperty(CELL, (Property)CamoNetBlock.FACES.get(Direction.DOWN), true);
      put(helper, player, CELL.north(), Direction.SOUTH);
      helper.assertBlockProperty(CELL, (Property)CamoNetBlock.FACES.get(Direction.NORTH), true);
      helper.assertBlockProperty(CELL, (Property)CamoNetBlock.FACES.get(Direction.DOWN), true);
      BlockPos pos = helper.absolutePos(CELL);
      helper.assertTrue(helper.getLevel().getBlockState(pos).getCollisionShape(helper.getLevel(), pos, CollisionContext.empty()).isEmpty(), "a net collides");
      helper.assertTrue(helper.getLevel().noCollision(new AABB(pos)), "something in the cell blocks the way");
      helper.getLevel().destroyBlock(pos, true);
      int dropped = helper.getLevel()
         .getEntities(EntityType.ITEM, new AABB(pos).inflate(2.0), item -> item.getItem().is(ModBlocks.CAMO_NET_STANDARD.asItem()))
         .stream()
         .mapToInt(item -> item.getItem().getCount())
         .sum();
      helper.assertTrue(dropped == 2, dropped + " nets dropped, expected 2");
      helper.succeed();
   }
}
