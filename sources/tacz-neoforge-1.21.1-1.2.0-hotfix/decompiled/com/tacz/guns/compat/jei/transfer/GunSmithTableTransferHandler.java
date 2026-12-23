package com.tacz.guns.compat.jei.transfer;

import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.inventory.GunSmithTableMenu;
import java.util.Optional;
import javax.annotation.Nullable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeHolder;

public class GunSmithTableTransferHandler implements IRecipeTransferHandler<GunSmithTableMenu, RecipeHolder<GunSmithTableRecipe>> {
   private final RecipeType<RecipeHolder<GunSmithTableRecipe>> recipeType;
   private final IRecipeTransferHandlerHelper transferHelper;

   public GunSmithTableTransferHandler(RecipeType<RecipeHolder<GunSmithTableRecipe>> recipeType, IRecipeTransferHandlerHelper transferHelper) {
      this.recipeType = recipeType;
      this.transferHelper = transferHelper;
   }

   public Class<GunSmithTableMenu> getContainerClass() {
      return GunSmithTableMenu.class;
   }

   public Optional<MenuType<GunSmithTableMenu>> getMenuType() {
      return Optional.of(GunSmithTableMenu.TYPE);
   }

   public RecipeType<RecipeHolder<GunSmithTableRecipe>> getRecipeType() {
      return this.recipeType;
   }

   @Nullable
   public IRecipeTransferError transferRecipe(
      GunSmithTableMenu container,
      RecipeHolder<GunSmithTableRecipe> recipe,
      IRecipeSlotsView recipeSlots,
      Player player,
      boolean maxTransfer,
      boolean doTransfer
   ) {
      if (!container.canSelectRecipe(recipe.id(), player.level().getRecipeManager())) {
         return this.transferHelper.createUserErrorWithTooltip(Component.translatable("jei.tacz.gun_smith_table.recipe_unavailable"));
      }

      if (doTransfer) {
         container.requestRecipeSelection(recipe.id());
      }

      return null;
   }
}
