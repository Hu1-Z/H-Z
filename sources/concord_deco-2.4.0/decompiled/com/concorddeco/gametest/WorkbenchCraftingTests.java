package com.concorddeco.gametest;

import com.concorddeco.init.ModBlocks;
import com.concorddeco.platform.Ids;
import com.concorddeco.util.WorkbenchCrafting;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class WorkbenchCraftingTests {
   private static final ResourceLocation MARKING_BLOCK = Ids.of("concord_deco", "utility/example_block");

   private static ServerPlayer player(GameTestHelper helper) {
      ServerPlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "workbench-test"));
      player.getInventory().clearContent();
      return player;
   }

   private static int count(Inventory inventory, Item item) {
      return inventory.items.stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void craftsOnceAndPaysExactly(GameTestHelper helper) {
      ServerPlayer player = player(helper);
      helper.assertTrue(player.server.getRecipeManager().byKey(MARKING_BLOCK).isPresent(), "recipe not loaded");
      player.getInventory().add(new ItemStack(Items.STONE, 9));
      WorkbenchCrafting.craft(player, MARKING_BLOCK, 1);
      helper.assertTrue(count(player.getInventory(), ModBlocks.EXAMPLE_BLOCK.asItem()) == 1, "no block crafted");
      helper.assertTrue(count(player.getInventory(), Items.STONE) == 5, "wrong stone left");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void craftAllStopsWhenIngredientsRunOut(GameTestHelper helper) {
      ServerPlayer player = player(helper);
      player.getInventory().add(new ItemStack(Items.STONE, 9));
      WorkbenchCrafting.craft(player, MARKING_BLOCK, 64);
      helper.assertTrue(count(player.getInventory(), ModBlocks.EXAMPLE_BLOCK.asItem()) == 2, "expected 2 crafts");
      helper.assertTrue(count(player.getInventory(), Items.STONE) == 1, "expected 1 stone left");
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void neverPutsTheResultIntoArmourSlots(GameTestHelper helper) {
      ServerPlayer player = player(helper);
      Inventory inventory = player.getInventory();

      for (int slot = 0; slot < inventory.items.size(); slot++) {
         inventory.items.set(slot, new ItemStack(Items.DIRT, 64));
      }

      inventory.items.set(0, new ItemStack(Items.STONE, 8));
      WorkbenchCrafting.craft(player, MARKING_BLOCK, 1);
      helper.assertTrue(inventory.armor.stream().allMatch(ItemStack::isEmpty), "result went into an armour slot");
      helper.assertTrue(((ItemStack)inventory.offhand.get(0)).isEmpty(), "result went into the off hand");
      helper.assertTrue(count(inventory, Items.STONE) == 8, "ingredients spent without a result");
      helper.succeed();
   }
}
