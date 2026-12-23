package net.geforcemods.securitycraft.screen.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class IngredientDisplay implements Renderable {
   private static final int DISPLAY_LENGTH = 20;
   private final int x;
   private final int y;
   private ItemStack[] stacks;
   private int currentRenderingStack = 0;
   private float ticksToChange = 20.0F;

   public IngredientDisplay(int x, int y) {
      this.x = x;
      this.y = y;
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      if (this.stacks != null && this.stacks.length != 0) {
         guiGraphics.renderItem(this.stacks[this.currentRenderingStack], this.x, this.y);
      }
   }

   public void tick() {
      if (!Screen.hasShiftDown() && --this.ticksToChange <= 0.0F) {
         this.changeRenderingStack(1.0);
         this.ticksToChange = 20.0F;
      }
   }

   public void setIngredient(Ingredient ingredient) {
      this.stacks = ingredient.getItems();
      this.currentRenderingStack = 0;
      this.ticksToChange = 20.0F;
   }

   public ItemStack getCurrentStack() {
      return this.currentRenderingStack >= 0 && this.currentRenderingStack < this.stacks.length && this.stacks.length != 0
         ? this.stacks[this.currentRenderingStack]
         : ItemStack.EMPTY;
   }

   public void changeRenderingStack(double direction) {
      this.currentRenderingStack = (int)(this.currentRenderingStack + Math.signum(direction));
      if (this.currentRenderingStack < 0) {
         this.currentRenderingStack = this.stacks.length - 1;
      } else if (this.currentRenderingStack >= this.stacks.length) {
         this.currentRenderingStack = 0;
      }
   }
}
