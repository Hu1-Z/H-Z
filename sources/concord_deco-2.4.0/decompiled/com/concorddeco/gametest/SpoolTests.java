package com.concorddeco.gametest;

import com.concorddeco.init.ModBlocks;
import com.concorddeco.init.ModItems;
import com.concorddeco.platform.Recipes;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("concord_deco")
@PrefixGameTestTemplate(false)
public class SpoolTests {
   private static CraftingContainer grid(ItemStack... stacks) {
      AbstractContainerMenu menu = new AbstractContainerMenu(null, -1) {
         public ItemStack quickMoveStack(Player player, int slot) {
            return ItemStack.EMPTY;
         }

         public boolean stillValid(Player player) {
            return true;
         }
      };
      CraftingContainer grid = new TransientCraftingContainer(menu, 2, 2);

      for (int slot = 0; slot < stacks.length; slot++) {
         grid.setItem(slot, stacks[slot]);
      }

      return grid;
   }

   private static Optional<CraftingRecipe> recipe(GameTestHelper helper, CraftingContainer grid) {
      return Recipes.findCrafting(helper.getLevel(), grid);
   }

   private static ItemStack coil() {
      return new ItemStack((ItemLike)ModItems.BARBED_WIRE.get());
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void fourWholeCoilsMakeASpool(GameTestHelper helper) {
      CraftingContainer grid = grid(coil(), coil(), coil(), coil());
      Optional<CraftingRecipe> recipe = recipe(helper, grid);
      helper.assertTrue(recipe.isPresent(), "no recipe for four coils");
      helper.assertTrue(
         Recipes.assemble(recipe.get(), grid, helper.getLevel().registryAccess()).is(ModBlocks.BARBED_WIRE_SPOOL.asItem()), "four coils do not make a spool"
      );
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void aUsedCoilMakesNoSpool(GameTestHelper helper) {
      ItemStack used = coil();
      used.setDamageValue(1);
      CraftingContainer grid = grid(coil(), coil(), coil(), used);
      helper.assertTrue(
         recipe(helper, grid)
            .map(found -> !Recipes.assemble(found, grid, helper.getLevel().registryAccess()).is(ModBlocks.BARBED_WIRE_SPOOL.asItem()))
            .orElse(true),
         "a used coil went on a spool"
      );
      helper.succeed();
   }

   @GameTest(skyAccess = true, template = "empty")
   public static void aSpoolUnwindsIntoFourFullCoils(GameTestHelper helper) {
      CraftingContainer grid = grid(new ItemStack(ModBlocks.BARBED_WIRE_SPOOL.asItem()));
      Optional<CraftingRecipe> recipe = recipe(helper, grid);
      helper.assertTrue(recipe.isPresent(), "no recipe for a spool");
      ItemStack result = Recipes.assemble(recipe.get(), grid, helper.getLevel().registryAccess());
      Player player = helper.makeMockPlayer(GameType.SURVIVAL);
      CommonHooks.setCraftingPlayer(player);
      NonNullList<ItemStack> left = Recipes.remaining(recipe.get(), grid);
      CommonHooks.setCraftingPlayer(null);
      int given = player.getInventory().countItem(ModItems.BARBED_WIRE.get());
      int coils = (result.is(ModItems.BARBED_WIRE.get()) ? result.getCount() : 0) + given;

      for (ItemStack stack : left) {
         helper.assertTrue(stack.isEmpty() || stack.is(ModItems.BARBED_WIRE.get()) && stack.getCount() == 1 && !stack.isDamaged(), "left in the grid: " + stack);
         coils += stack.getCount();
      }

      helper.assertTrue(result.getCount() == 1, "result is a stack of " + result.getCount());
      helper.assertTrue(coils == 4, "unwound into " + coils + " coils");
      helper.succeed();
   }
}
