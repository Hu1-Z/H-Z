package com.concorddeco.gametest;

import com.concorddeco.block.FieldKitchenBlock;
import com.concorddeco.block.entity.FieldKitchenBlockEntity;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.menu.FieldKitchenMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.SimpleContainerData;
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
public class FieldKitchenTests {
   private static final String EMPTY = "empty";
   private static final BlockPos ANCHOR = new BlockPos(4, 1, 4);

   private static FieldKitchenBlockEntity place(GameTestHelper helper, Player player) {
      for (int x = -2; x <= 2; x++) {
         helper.setBlock(ANCHOR.below().east(x), Blocks.STONE);
      }

      BlockPos target = helper.absolutePos(ANCHOR);
      player.setYRot(180.0F);
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.FIELD_KITCHEN));
      player.getMainHandItem()
         .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target.below()), Direction.UP, target.below(), false)));
      if (helper.getLevel().getBlockEntity(target) instanceof FieldKitchenBlockEntity kitchen) {
         return kitchen;
      } else {
         throw new IllegalStateException("no field kitchen at the anchor");
      }
   }

   @GameTest(skyAccess = true, template = "empty", timeoutTicks = 400)
   public static void tenPortionsAreSmokedTogether(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      FieldKitchenBlockEntity kitchen = place(helper, player);

      for (int slot = 0; slot < 10; slot++) {
         kitchen.setItem(slot, new ItemStack(slot % 2 == 0 ? Items.BEEF : Items.CHICKEN));
      }

      kitchen.setItem(10, new ItemStack(Items.COAL, 2));
      helper.runAfterDelay(5L, () -> {
         helper.assertBlockProperty(ANCHOR, FieldKitchenBlock.LIT, true);
         helper.assertBlockProperty(ANCHOR.above(), FieldKitchenBlock.LIT, true);
         helper.assertTrue(kitchen.getItem(10).getCount() == 1, "fuel not burnt once");
      });
      helper.runAfterDelay(150L, () -> helper.assertTrue(kitchen.getItem(0).is(Items.BEEF), "smoked as fast as a smoker"));
      helper.runAfterDelay(
         210L,
         () -> {
            for (int slotx = 0; slotx < 10; slotx++) {
               ItemStack smoked = kitchen.getItem(slotx);
               helper.assertTrue(
                  smoked.is(slotx % 2 == 0 ? Items.COOKED_BEEF : Items.COOKED_CHICKEN) && smoked.getCount() == 1, "slot " + slotx + " holds " + smoked
               );
            }

            helper.succeed();
         }
      );
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void aPortionToASlot(GameTestHelper helper) {
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      FieldKitchenBlockEntity kitchen = place(helper, player);
      FieldKitchenMenu menu = new FieldKitchenMenu(0, player.getInventory(), kitchen, new SimpleContainerData(4));
      player.getInventory().setItem(0, new ItemStack(Items.BEEF, 12));
      menu.clicked(38, 0, ClickType.QUICK_MOVE, player);

      for (int slot = 0; slot < 10; slot++) {
         helper.assertTrue(kitchen.getItem(slot).is(Items.BEEF) && kitchen.getItem(slot).getCount() == 1, "slot " + slot + " holds " + kitchen.getItem(slot));
      }

      helper.assertTrue(player.getInventory().getItem(0).getCount() == 2, "beef not left over");
      player.getInventory().setItem(1, new ItemStack(Items.COAL, 5));
      menu.clicked(39, 0, ClickType.QUICK_MOVE, player);
      helper.assertTrue(kitchen.getItem(10).is(Items.COAL), "coal not in the fuel slot");
      helper.assertTrue(!kitchen.canPlaceItem(0, new ItemStack(Items.STONE)), "stone can be smoked");
      helper.assertTrue(!kitchen.canPlaceItemThroughFace(0, new ItemStack(Items.BEEF), Direction.UP), "a hopper may add to a filled slot");
      helper.succeed();
   }
}
