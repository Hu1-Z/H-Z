package com.concorddeco.gametest;

import com.concorddeco.block.CamoNetBlock;
import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.PaintableBlock;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.menu.PaintWorkbenchMenu;
import com.concorddeco.platform.Interactions;
import com.concorddeco.platform.ItemData;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class PaintTests {
   private static final String EMPTY = "empty";
   private static final BlockPos ANCHOR = new BlockPos(4, 1, 4);

   private static void placeWith(GameTestHelper helper, Player player, ItemStack stack, BlockPos relative) {
      helper.setBlock(relative.below(), Blocks.STONE);
      BlockPos target = helper.absolutePos(relative);
      player.setYRot(180.0F);
      player.setItemInHand(InteractionHand.MAIN_HAND, stack);
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target.below()), Direction.UP, target.below(), false)));
   }

   private static PaintWorkbenchMenu openWorkbench(GameTestHelper helper, Player player) {
      placeWith(helper, player, new ItemStack(ModBlocks.VRSTK_PAINT), ANCHOR);
      helper.assertBlockPresent(ModBlocks.VRSTK_PAINT.get(), ANCHOR);
      return new PaintWorkbenchMenu(0, player.getInventory(), helper.absolutePos(ANCHOR));
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void crateIsWeatheredForFree(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      PaintWorkbenchMenu menu = openWorkbench(helper, player);
      menu.getSlot(0).set(new ItemStack(ModBlocks.BOX_1, 2));
      menu.getSlot(1).set(new ItemStack(Items.RED_DYE));
      helper.assertTrue(menu.getSlot(2).getItem().is(ModBlocks.BOX_1_OLD.asItem()), "no old crate offered for a crate");
      menu.clicked(2, 0, ClickType.QUICK_MOVE, player);
      helper.assertTrue(
         player.getInventory().countItem(ModBlocks.BOX_1_OLD.asItem()) == 2,
         "both crates not weathered: " + player.getInventory().countItem(ModBlocks.BOX_1_OLD.asItem())
      );
      helper.assertTrue(menu.getSlot(0).getItem().isEmpty(), "crates left over");
      helper.assertTrue(menu.getSlot(1).getItem().getCount() == 1, "weathering used the dye");
      helper.assertTrue(menu.getSlot(2).getItem().isEmpty(), "result left without input");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void borderPostIsPaintedOnePartAtATime(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      PaintWorkbenchMenu menu = openWorkbench(helper, player);
      menu.getSlot(0).set(new ItemStack(ModBlocks.BORDER_STOLB));
      menu.getSlot(1).set(new ItemStack(Items.RED_DYE, 2));
      menu.clickMenuButton(player, PaintableBlock.Part.DARK.ordinal());
      ItemStack offered = menu.getSlot(2).getItem();
      helper.assertTrue(
         PaintableBlock.colorOf(offered, PaintableBlock.Part.DARK) == DyeColor.RED
            && PaintableBlock.colorOf(offered, PaintableBlock.Part.LIGHT) == DyeColor.WHITE,
         "dark part not painted alone"
      );
      menu.clickMenuButton(player, PaintableBlock.Part.LIGHT.ordinal());
      offered = menu.getSlot(2).getItem();
      helper.assertTrue(
         PaintableBlock.colorOf(offered, PaintableBlock.Part.LIGHT) == DyeColor.RED
            && PaintableBlock.colorOf(offered, PaintableBlock.Part.DARK) == DyeColor.BLACK,
         "light part not painted alone"
      );
      menu.clicked(2, 0, ClickType.QUICK_MOVE, player);
      helper.assertTrue(menu.getSlot(0).getItem().isEmpty(), "post not used");
      helper.assertTrue(menu.getSlot(1).getItem().getCount() == 1, "painting did not use exactly one dye");
      menu.getSlot(0).set(PaintableBlock.painted(new ItemStack(ModBlocks.BORDER_STOLB), PaintableBlock.Part.LIGHT, DyeColor.RED));
      helper.assertTrue(menu.getSlot(2).getItem().isEmpty(), "offered to paint a part its own colour");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void paintedPostKeepsItsColours(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      ItemStack painted = PaintableBlock.painted(
         PaintableBlock.painted(new ItemStack(ModBlocks.BORDER_STOLB), PaintableBlock.Part.LIGHT, DyeColor.RED), PaintableBlock.Part.DARK, DyeColor.GREEN
      );
      placeWith(helper, player, painted, ANCHOR);

      for (BlockPos cell : new BlockPos[]{ANCHOR, ANCHOR.above()}) {
         BlockState state = helper.getBlockState(cell);
         helper.assertTrue(state.is(ModBlocks.BORDER_STOLB.get()), "no post at " + cell);
         helper.assertTrue(
            state.getValue(PaintableBlock.LIGHT) == DyeColor.RED && state.getValue(PaintableBlock.DARK) == DyeColor.GREEN,
            "cell " + cell + " lost its colours: " + state
         );
      }

      helper.getLevel().destroyBlock(helper.absolutePos(ANCHOR.above()), true);
      helper.assertBlockNotPresent(ModBlocks.BORDER_STOLB.get(), ANCHOR);
      AABB area = new AABB(helper.absolutePos(ANCHOR)).inflate(4.0);
      List<ItemStack> drops = helper.getLevel()
         .getEntities(EntityType.ITEM, area, Entity::isAlive)
         .stream()
         .<ItemStack>map(ItemEntity::getItem)
         .filter(stack -> stack.is(ModBlocks.BORDER_STOLB.asItem()))
         .toList();
      helper.assertTrue(drops.size() == 1 && drops.get(0).getCount() == 1, "post not dropped once: " + drops);
      helper.assertTrue(
         PaintableBlock.colorOf(drops.get(0), PaintableBlock.Part.LIGHT) == DyeColor.RED
            && PaintableBlock.colorOf(drops.get(0), PaintableBlock.Part.DARK) == DyeColor.GREEN,
         "drop lost its colours"
      );
      ItemStack plain = PaintableBlock.painted(
         PaintableBlock.painted(painted, PaintableBlock.Part.LIGHT, DyeColor.WHITE), PaintableBlock.Part.DARK, DyeColor.BLACK
      );
      helper.assertTrue(ItemData.read(plain) == null, "unpainted post kept a tag: " + ItemData.read(plain));
      helper.assertTrue(((DecoStructureBlock)ModBlocks.BORDER_STOLB.get()).decoShape().cellCount() == 2, "border post is not 2 cells tall");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void camoNetIsRepaintedForAnotherTerrain(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      PaintWorkbenchMenu menu = openWorkbench(helper, player);
      menu.getSlot(0).set(new ItemStack(ModBlocks.CAMO_NET_STANDARD, 2));
      menu.getSlot(1).set(new ItemStack(Items.YELLOW_DYE, 3));
      helper.assertTrue(menu.getSlot(2).getItem().is(ModBlocks.CAMO_NET_DESERT.asItem()), "yellow dye does not make a desert net");
      menu.clicked(2, 0, ClickType.QUICK_MOVE, player);
      helper.assertTrue(player.getInventory().countItem(ModBlocks.CAMO_NET_DESERT.asItem()) == 2, "nets not repainted");
      helper.assertTrue(menu.getSlot(1).getItem().getCount() == 1, "repainting did not use one dye a net");
      menu.getSlot(0).set(new ItemStack(ModBlocks.CAMO_NET_DESERT));
      helper.assertTrue(menu.getSlot(2).getItem().isEmpty(), "offered the same net");
      menu.getSlot(1).set(new ItemStack(Items.PURPLE_DYE));
      helper.assertTrue(menu.getSlot(2).getItem().isEmpty(), "purple dye made a net");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void camoNetPatternGoesRoundWithAnEmptyHand(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      placeWith(helper, player, new ItemStack(ModBlocks.CAMO_NET_TAIGA), ANCHOR);
      BlockPos pos = helper.absolutePos(ANCHOR);
      player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      int[] expected = new int[]{2, 3, 1};
      helper.assertTrue((Integer)helper.getBlockState(ANCHOR).getValue(CamoNetBlock.PATTERN) == 1, "net placed with a pattern other than the first");

      for (int pattern : expected) {
         Interactions.use(
            helper.getLevel().getBlockState(pos),
            helper.getLevel(),
            player,
            InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false)
         );
         helper.assertTrue(
            (Integer)helper.getBlockState(ANCHOR).getValue(CamoNetBlock.PATTERN) == pattern,
            "expected pattern " + pattern + ", got " + helper.getBlockState(ANCHOR)
         );
      }

      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
      Interactions.use(
         helper.getLevel().getBlockState(pos),
         helper.getLevel(),
         player,
         InteractionHand.MAIN_HAND,
         new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false)
      );
      helper.assertTrue((Integer)helper.getBlockState(ANCHOR).getValue(CamoNetBlock.PATTERN) == 1, "pattern changed with an item in hand");
      helper.succeed();
   }
}
