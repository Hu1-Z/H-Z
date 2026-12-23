package noppes.npcs.controllers.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import noppes.npcs.NBTTags;
import noppes.npcs.NoppesUtilPlayer;
import noppes.npcs.api.handler.data.IRecipe;
import noppes.npcs.controllers.RecipeController;

public class RecipeCarpentry extends ShapedRecipe implements IRecipe {
   public Availability availability = new Availability();
   public boolean isGlobal = false;
   public boolean ignoreDamage = false;
   public boolean ignoreNBT = false;
   public boolean savesRecipe = true;
   public String name;

   public RecipeCarpentry(int width, int height, NonNullList<Ingredient> recipe, ItemStack result) {
      super("customnpcs", CraftingBookCategory.MISC, new ShapedRecipePattern(width, height, recipe, Optional.empty()), result);
   }

   public RecipeCarpentry(String name) {
      super("customnpcs", CraftingBookCategory.MISC, new ShapedRecipePattern(0, 0, NonNullList.create(), Optional.empty()), ItemStack.EMPTY);
      this.name = name;
   }

   public static RecipeCarpentry load(CompoundTag compound, Provider provider) {
      RecipeCarpentry recipe = new RecipeCarpentry(
         compound.getInt("Width"),
         compound.getInt("Height"),
         NBTTags.getIngredientList(provider, compound.getList("Materials", 10)),
         ItemStack.parseOptional(provider, compound.getCompound("Item"))
      );
      recipe.availability.load(provider, compound.getCompound("Availability"));
      recipe.ignoreDamage = compound.getBoolean("IgnoreDamage");
      recipe.ignoreNBT = compound.getBoolean("IgnoreNBT");
      recipe.isGlobal = compound.getBoolean("Global");
      return recipe;
   }

   public CompoundTag writeNBT(Provider provider) {
      CompoundTag compound = new CompoundTag();
      compound.putInt("Width", this.getWidth());
      compound.putInt("Height", this.getHeight());
      if (this.getResult() != null && !this.getResult().isEmpty()) {
         compound.put("Item", this.getResult().save(provider, new CompoundTag()));
      }

      compound.put("Materials", NBTTags.nbtIngredientList(provider, this.getIngredients()));
      compound.put("Availability", this.availability.save(provider, new CompoundTag()));
      compound.putString("Name", this.name);
      compound.putBoolean("Global", this.isGlobal);
      compound.putBoolean("IgnoreDamage", this.ignoreDamage);
      compound.putBoolean("IgnoreNBT", this.ignoreNBT);
      return compound;
   }

   public static RecipeCarpentry createRecipe(RecipeCarpentry recipe, ItemStack par1ItemStack, Object... limbSwingAmountArrayOfObj) {
      String var3 = "";
      int var4 = 0;
      int var5 = 0;
      int var6 = 0;
      if (limbSwingAmountArrayOfObj[var4] instanceof String[]) {
         String[] var7 = (String[])limbSwingAmountArrayOfObj[var4++];
         String[] var8 = var7;
         int var9 = var7.length;

         for (int var10 = 0; var10 < var9; var10++) {
            String var11 = var8[var10];
            var6++;
            var5 = var11.length();
            var3 = var3 + var11;
         }
      } else {
         while (limbSwingAmountArrayOfObj[var4] instanceof String) {
            String var13 = (String)limbSwingAmountArrayOfObj[var4++];
            var6++;
            var5 = var13.length();
            var3 = var3 + var13;
         }
      }

      HashMap var14 = new HashMap();

      while (var4 < limbSwingAmountArrayOfObj.length) {
         Character var16 = (Character)limbSwingAmountArrayOfObj[var4];
         ItemStack var17 = ItemStack.EMPTY;
         if (limbSwingAmountArrayOfObj[var4 + 1] instanceof Item) {
            var17 = new ItemStack((Item)limbSwingAmountArrayOfObj[var4 + 1]);
         } else if (limbSwingAmountArrayOfObj[var4 + 1] instanceof Block) {
            var17 = new ItemStack((Block)limbSwingAmountArrayOfObj[var4 + 1], 1);
         } else if (limbSwingAmountArrayOfObj[var4 + 1] instanceof ItemStack) {
            var17 = (ItemStack)limbSwingAmountArrayOfObj[var4 + 1];
         }

         var14.put(var16, var17);
         var4 += 2;
      }

      NonNullList<Ingredient> ingredients = NonNullList.create();

      for (int var9 = 0; var9 < var5 * var6; var9++) {
         char var18 = var3.charAt(var9);
         if (var14.containsKey(var18)) {
            ingredients.add(var9, Ingredient.of(new ItemStack[]{((ItemStack)var14.get(var18)).copy()}));
         } else {
            ingredients.add(var9, Ingredient.EMPTY);
         }
      }

      RecipeCarpentry newrecipe = new RecipeCarpentry(var5, var6, ingredients, par1ItemStack);
      newrecipe.copy(recipe);
      if (var5 == 4 || var6 == 4) {
         newrecipe.isGlobal = false;
      }

      return newrecipe;
   }

   public boolean matches(CraftingInput inventoryCrafting, Level world) {
      for (int i = 0; i <= 4 - this.getWidth(); i++) {
         for (int j = 0; j <= 4 - this.getHeight(); j++) {
            if (this.checkMatch(inventoryCrafting, i, j, true)) {
               return true;
            }

            if (this.checkMatch(inventoryCrafting, i, j, false)) {
               return true;
            }
         }
      }

      return false;
   }

   public ItemStack getResultItem(Provider registries) {
      return this.getResult().isEmpty() ? ItemStack.EMPTY : this.getResult().copy();
   }

   private boolean checkMatch(CraftingInput inventoryCrafting, int limbSwingAmount, int par3, boolean par4) {
      for (int i = 0; i < 4; i++) {
         for (int j = 0; j < 4; j++) {
            int var7 = i - limbSwingAmount;
            int var8 = j - par3;
            Ingredient ingredient = Ingredient.EMPTY;
            if (var7 >= 0 && var8 >= 0 && var7 < this.getWidth() && var8 < this.getHeight()) {
               if (par4) {
                  ingredient = (Ingredient)this.getIngredients().get(this.getWidth() - var7 - 1 + var8 * this.getWidth());
               } else {
                  ingredient = (Ingredient)this.getIngredients().get(var7 + var8 * this.getWidth());
               }
            }

            ItemStack var10 = ItemStack.EMPTY;
            if (!var10.isEmpty() || ingredient.getItems().length == 0) {
               return false;
            }

            ItemStack var9 = ingredient.getItems()[0];
            if ((!var10.isEmpty() || !var9.isEmpty()) && !NoppesUtilPlayer.compareItems(var9, var10, this.ignoreDamage, this.ignoreNBT)) {
               return false;
            }
         }
      }

      return true;
   }

   public NonNullList<ItemStack> getRemainingItems(CraftingInput inventoryCrafting) {
      NonNullList<ItemStack> list = NonNullList.withSize(inventoryCrafting.size(), ItemStack.EMPTY);

      for (int i = 0; i < list.size(); i++) {
         ItemStack itemstack = inventoryCrafting.getItem(i);
         if (itemstack.getItem().hasCraftingRemainingItem()) {
            list.set(i, new ItemStack(itemstack.getItem().getCraftingRemainingItem()));
         } else {
            list.set(i, ItemStack.EMPTY);
         }
      }

      return list;
   }

   public boolean isSpecial() {
      return false;
   }

   public void copy(RecipeCarpentry recipe) {
      this.availability = recipe.availability;
      this.isGlobal = recipe.isGlobal;
      this.ignoreDamage = recipe.ignoreDamage;
      this.ignoreNBT = recipe.ignoreNBT;
   }

   public ItemStack getCraftingItem(int i) {
      if (i >= this.getIngredients().size()) {
         return ItemStack.EMPTY;
      }

      Ingredient ingredients = (Ingredient)this.getIngredients().get(i);
      return ingredients.getItems().length == 0 ? ItemStack.EMPTY : ingredients.getItems()[0];
   }

   public boolean isValid() {
      if (this.getIngredients().size() != 0 && !this.getResult().isEmpty()) {
         for (Ingredient ingredient : this.getIngredients()) {
            if (ingredient.getItems().length > 0) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public ItemStack getResult() {
      return this.getResult();
   }

   @Override
   public boolean isGlobal() {
      return this.isGlobal;
   }

   @Override
   public void setIsGlobal(boolean bo) {
      this.isGlobal = bo;
   }

   @Override
   public boolean getIgnoreNBT() {
      return this.ignoreNBT;
   }

   @Override
   public void setIgnoreNBT(boolean bo) {
      this.ignoreNBT = bo;
   }

   @Override
   public boolean getIgnoreDamage() {
      return this.ignoreDamage;
   }

   @Override
   public void setIgnoreDamage(boolean bo) {
      this.ignoreDamage = bo;
   }

   @Override
   public void save() {
      RecipeController.instance.saveRecipe(this);
   }

   @Override
   public void delete() {
   }

   @Override
   public int getWidth() {
      return this.getWidth();
   }

   @Override
   public int getHeight() {
      return this.getHeight();
   }

   @Override
   public ItemStack[] getRecipe() {
      List<ItemStack> list = new ArrayList<>();

      for (Ingredient ingredient : this.getIngredients()) {
         if (ingredient.getItems().length > 0) {
            list.add(ingredient.getItems()[0]);
         }
      }

      return list.toArray(new ItemStack[list.size()]);
   }

   @Override
   public void saves(boolean bo) {
      this.savesRecipe = bo;
   }

   @Override
   public boolean saves() {
      return this.savesRecipe;
   }
}
