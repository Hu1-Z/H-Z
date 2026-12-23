package com.tryken.trydeas_meleez.compat.jei;

import com.tryken.trydeas_meleez.block.ModBlocks;
import com.tryken.trydeas_meleez.recipe.GuiRecipeLoader;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class InventorTableRecipeCategory implements IRecipeCategory<GuiRecipeLoader.RecipeDefinition> {
   public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "inventor_crafting");
   public static final RecipeType<GuiRecipeLoader.RecipeDefinition> RECIPE_TYPE = new RecipeType(UID, GuiRecipeLoader.RecipeDefinition.class);
   private final IDrawable background;
   private final IDrawable icon;
   private final IDrawable craftingArrow;
   private final IGuiHelper guiHelper;

   public InventorTableRecipeCategory(IGuiHelper guiHelper) {
      this.guiHelper = guiHelper;
      this.background = guiHelper.createBlankDrawable(170, 50);
      this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack((ItemLike)ModBlocks.INVENTOR_TABLE.get()));
      this.craftingArrow = guiHelper.createDrawable(ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png"), 79, 35, 24, 17);
   }

   public RecipeType<GuiRecipeLoader.RecipeDefinition> getRecipeType() {
      return RECIPE_TYPE;
   }

   public Component getTitle() {
      return Component.translatable("block.trydeas_meleez.inventor_table");
   }

   public IDrawable getBackground() {
      return this.background;
   }

   public IDrawable getIcon() {
      return this.icon;
   }

   public void setRecipe(IRecipeLayoutBuilder builder, GuiRecipeLoader.RecipeDefinition recipe, IFocusGroup focuses) {
      boolean singleRow = recipe.ingredients().size() <= 4;
      int startY = singleRow ? 16 : 8;
      int startX = 20;
      int slotIndex = 0;

      for (GuiRecipeLoader.RecipeIngredient ingredient : recipe.ingredients()) {
         int x = startX + slotIndex % 4 * 18;
         int y = startY + slotIndex / 4 * 18;
         List<ItemStack> itemsWithCount = Arrays.stream(ingredient.ingredient().getItems()).map(stack -> {
            ItemStack copy = stack.copy();
            copy.setCount(ingredient.count());
            return copy;
         }).collect(Collectors.toList());
         ((IRecipeSlotBuilder)builder.addSlot(RecipeIngredientRole.INPUT, x, y).addItemStacks(itemsWithCount))
            .setBackground(this.guiHelper.getSlotDrawable(), -1, -1);
         slotIndex++;
      }

      Item resultItem = (Item)BuiltInRegistries.ITEM.get(recipe.resultId());
      ((IRecipeSlotBuilder)builder.addSlot(RecipeIngredientRole.OUTPUT, 134, 16).addItemStack(new ItemStack(resultItem)))
         .setBackground(this.guiHelper.getSlotDrawable(), -1, -1);
   }

   public void draw(GuiRecipeLoader.RecipeDefinition recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
      this.craftingArrow.draw(guiGraphics, 98, 15);
   }
}
