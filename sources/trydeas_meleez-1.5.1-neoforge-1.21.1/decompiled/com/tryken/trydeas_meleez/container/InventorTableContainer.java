package com.tryken.trydeas_meleez.container;

import com.tryken.trydeas_meleez.recipe.GuiRecipeLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class InventorTableContainer extends AbstractContainerMenu {
   private final Player player;

   public InventorTableContainer(int id, Inventory playerInventory) {
      super((MenuType)ModMenuTypes.INVENTOR_TABLE_CONTAINER.get(), id);
      this.player = playerInventory.player;
      int invisibleY = 9999;

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, invisibleY + i * 18));
         }
      }

      for (int k = 0; k < 9; k++) {
         this.addSlot(new Slot(playerInventory, k, 8 + k * 18, invisibleY + 58));
      }
   }

   public void onCraftButtonPressed(ResourceLocation itemToCraftId) {
      if (!this.player.level().isClientSide()) {
         GuiRecipeLoader.RecipeDefinition recipe = GuiRecipeLoader.getRecipeByItemId(itemToCraftId);
         if (recipe == null) {
            this.player.sendSystemMessage(Component.translatable("console.trydeas_meleez.no_recipe_found"));
         } else {
            boolean hasIngredients = GuiRecipeLoader.playerHasIngredients(this.player, recipe);
            if (!this.player.isCreative() && !hasIngredients) {
               this.player.sendSystemMessage(Component.translatable("console.trydeas_meleez.no_ingredients"));
            } else {
               double damageRatio = 0.0;
               if (!this.player.isCreative()) {
                  damageRatio = GuiRecipeLoader.consumeIngredientsAndGetDamageRatio(this.player, recipe);
               }

               Item resultItem = (Item)BuiltInRegistries.ITEM.get(itemToCraftId);
               if (resultItem != null && resultItem != Items.AIR) {
                  ItemStack resultStack = new ItemStack(resultItem, Math.max(1, recipe.resultCount()));
                  if (damageRatio > 0.0 && resultStack.isDamageableItem() && resultStack.getMaxDamage() > 0) {
                     int newDamage = (int)Math.round(damageRatio * resultStack.getMaxDamage());
                     newDamage = Math.min(resultStack.getMaxDamage() - 1, Math.max(1, newDamage));
                     resultStack.setDamageValue(newDamage);
                  }

                  if (!this.player.getInventory().add(resultStack)) {
                     this.player.drop(resultStack, false);
                  }
               }
            }
         }
      }
   }

   public boolean stillValid(Player playerIn) {
      return true;
   }

   public ItemStack quickMoveStack(Player playerIn, int index) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack itemstack1 = slot.getItem();
         itemstack = itemstack1.copy();
         if (index >= 36 && !this.moveItemStackTo(itemstack1, 0, 36, false)) {
            return ItemStack.EMPTY;
         }

         if (itemstack1.isEmpty()) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }
      }

      return itemstack;
   }
}
