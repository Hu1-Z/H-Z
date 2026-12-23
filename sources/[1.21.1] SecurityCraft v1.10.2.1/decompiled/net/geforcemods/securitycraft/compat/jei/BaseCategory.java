package net.geforcemods.securitycraft.compat.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public abstract class BaseCategory implements IRecipeCategory<ReinforcerRecipe> {
   protected static final Component OUTPUT_TEXT = Utils.localize("gui.securitycraft:blockReinforcer.output");
   private final IDrawable background;
   private final IDrawable icon;
   private final int width = 126;
   private final int height = 18;

   protected BaseCategory(IGuiHelper helper) {
      this.background = helper.createDrawable(SecurityCraft.resLoc("textures/gui/container/universal_block_reinforcer.png"), 25, 19, 126, 18);
      this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack((ItemLike)SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL_3.get()));
   }

   public void draw(ReinforcerRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
      Font font = Minecraft.getInstance().font;
      this.background.draw(guiGraphics);
      guiGraphics.drawString(font, OUTPUT_TEXT, 103 - font.width(OUTPUT_TEXT), 5, 4210752, false);
   }

   public IDrawable getIcon() {
      return this.icon;
   }

   public int getWidth() {
      return 126;
   }

   public int getHeight() {
      return 18;
   }
}
