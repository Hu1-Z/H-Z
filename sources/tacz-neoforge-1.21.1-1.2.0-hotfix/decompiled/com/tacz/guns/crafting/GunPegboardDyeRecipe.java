package com.tacz.guns.crafting;

import com.tacz.guns.init.ModRecipe;
import com.tacz.guns.item.GunPegboardItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class GunPegboardDyeRecipe extends CustomRecipe {
   public GunPegboardDyeRecipe(CraftingBookCategory category) {
      super(category);
   }

   public boolean matches(CraftingInput container, Level level) {
      boolean pegboard = false;
      boolean dye = false;

      for (int slot = 0; slot < container.size(); slot++) {
         ItemStack stack = container.getItem(slot);
         if (!stack.isEmpty()) {
            if (stack.getItem() instanceof GunPegboardItem) {
               if (pegboard) {
                  return false;
               }

               pegboard = true;
            } else {
               if (!(stack.getItem() instanceof DyeItem)) {
                  return false;
               }

               dye = true;
            }
         }
      }

      return pegboard && dye;
   }

   public ItemStack assemble(CraftingInput container, Provider registryAccess) {
      ItemStack pegboard = ItemStack.EMPTY;
      List<DyeItem> dyes = new ArrayList<>();

      for (int slot = 0; slot < container.size(); slot++) {
         ItemStack stack = container.getItem(slot);
         if (!stack.isEmpty()) {
            if (stack.getItem() instanceof GunPegboardItem && pegboard.isEmpty()) {
               pegboard = stack;
            } else {
               if (!(stack.getItem() instanceof DyeItem dye)) {
                  return ItemStack.EMPTY;
               }

               dyes.add(dye);
            }
         }
      }

      return !pegboard.isEmpty() && !dyes.isEmpty() ? DyedItemColor.applyDyes(pegboard, dyes) : ItemStack.EMPTY;
   }

   public boolean canCraftInDimensions(int width, int height) {
      return width * height >= 2;
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipe.GUN_PEGBOARD_DYE_RECIPE_SERIALIZER.get();
   }
}
