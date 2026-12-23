package bin.cnpcplus.craftingview;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class RecipePanelRenderer {
   private static final int PADDING = 4;
   private static final int COLLAPSE_BTN_W = 12;
   private static final int SEARCH_FIELD_H = 12;
   private static final int RECIPE_ROW_H = 16;
   private static final int GRID_CELL = 16;
   private static final int COLOR_BG = -869454547;
   private static final int COLOR_BORDER = -11184811;
   private static final int COLOR_ROW_SEL = -2002081025;
   private static final int COLOR_ROW_HOV = 1157627903;
   private static final int COLOR_TEXT = -1;
   private static final int COLOR_TEXT_DIM = -5592406;
   private static final int COLOR_PLUS_BTN = -13408717;
   private static final int COLOR_PLUS_HOV = -12277180;
   private static final int COLOR_CRAFTABLE = -13378253;
   private static final int COLOR_OVERLAY_BG = -266330080;
   private static final int HEADER_HEIGHT = 40;

   private RecipePanelRenderer() {
   }

   public static void render(GuiGraphics gr, Screen screen, RecipePanel panel, int mouseX, int mouseY, int guiLeft, int guiTop) {
      Minecraft mc = Minecraft.getInstance();
      Font font = mc.font;
      int px = panel.getPanelX(guiLeft);
      int py = guiTop;
      if (panel.isCollapsed()) {
         drawCollapsedTab(gr, guiLeft - 12 - 8, py, mouseX, mouseY, font);
      } else {
         int pw = 110;
         List<RecipeView> visible = panel.getVisible();
         RecipeView sel = panel.getSelectedRecipe();
         int ph = calcPanelHeight(panel);
         fill(gr, px, py, px + pw, py + ph, -869454547);
         drawBorder(gr, px, py, pw, ph);
         int cx = px + 4;
         int cy = py + 4;
         drawCollapseButton(gr, px + pw - 12 - 2, py + 2, mouseX, mouseY, font);
         cy = drawHeader(gr, cx, px, cy, pw, panel, mouseX, mouseY, font);
         ItemStack tooltipStack = null;
         int listTop = cy;

         for (int i = 0; i < visible.size(); i++) {
            RecipeView recipe = visible.get(i);
            boolean selected = recipe.equals(sel);
            ItemStack rowTip = drawRecipeRow(gr, cx, px, cy, pw, recipe, selected, mouseX, mouseY, font, mc, panel);
            if (rowTip != null) {
               tooltipStack = rowTip;
            }

            cy += 16;
         }

         if (panel.getFilteredSize() > panel.getScrollOffset() + panel.getVisiblePerPage()) {
            gr.drawString(font, "▼", px + pw / 2 - 3, cy, -5592406, false);
         }

         int selIdx = panel.getSelectedVisibleIndex();
         if (selIdx >= 0 && sel != null) {
            int rowY = listTop + selIdx * 16;
            int gridSize = panel.isAnvil() ? 4 : 3;
            ItemStack overlayTip = drawIngredientOverlay(gr, px, pw, rowY, sel, gridSize, mouseX, mouseY, font, screen.height, mc);
            int oh = 14 + gridSize * 17 + 4;
            int oy = overlayY(rowY, screen.height, oh);
            boolean overOverlay = mouseX >= px && mouseX < px + pw && mouseY >= oy && mouseY < oy + oh;
            if (overOverlay) {
               tooltipStack = overlayTip;
            }
         }

         if (tooltipStack != null && !tooltipStack.isEmpty()) {
            gr.renderTooltip(font, tooltipStack, mouseX, mouseY);
         }
      }
   }

   private static int drawHeader(GuiGraphics gr, int cx, int px, int cy, int pw, RecipePanel panel, int mouseX, int mouseY, Font font) {
      String titleKey = panel.isAnvil() ? "cnpcplus.craftingview.title.anvil" : "cnpcplus.craftingview.title.workbench";
      gr.drawString(font, Component.translatable(titleKey).getString(), cx, cy, -1, false);
      cy += 10;
      panel.searchField.setX(cx);
      panel.searchField.setY(cy);
      panel.searchField.setWidth(pw - 8);
      panel.searchField.setHint(Component.translatable("cnpcplus.craftingview.search"));
      panel.searchField.render(gr, mouseX, mouseY, 0.0F);
      cy += 15;
      fill(gr, px, cy, px + pw, cy + 1, -11184811);
      cy += 4;
      if (panel.getScrollOffset() > 0) {
         gr.drawString(font, "▲", px + pw / 2 - 3, cy, -5592406, false);
      }

      return cy + 7;
   }

   private static ItemStack drawRecipeRow(
      GuiGraphics gr, int cx, int px, int ry, int pw, RecipeView recipe, boolean selected, int mouseX, int mouseY, Font font, Minecraft mc, RecipePanel panel
   ) {
      boolean hovered = mouseX >= cx && mouseX < px + pw - 4 && mouseY >= ry && mouseY < ry + 16;
      if (selected) {
         fill(gr, cx, ry, px + pw - 4, ry + 16, -2002081025);
      } else if (hovered) {
         fill(gr, cx, ry, px + pw - 4, ry + 16, 1157627903);
      }

      ItemStack result = recipe.getRecipeOutput();
      ItemStack tooltipStack = null;
      if (result != null && !result.isEmpty()) {
         gr.renderItem(result, cx, ry);
         gr.renderItemDecorations(font, result, cx, ry);
         if (mouseX >= cx && mouseX < cx + 16 && mouseY >= ry && mouseY < ry + 16) {
            tooltipStack = result;
         }
      }

      String displayName = result != null && !result.isEmpty() ? result.getHoverName().getString() : (recipe.name != null ? recipe.name : "");
      gr.drawString(font, font.plainSubstrByWidth(displayName, pw - 8 - 18 - 14), cx + 18, ry + 4, -1, false);
      int btnX = px + pw - 4 - 12;
      boolean btnHov = mouseX >= btnX && mouseX < btnX + 10 && mouseY >= ry + 3 && mouseY < ry + 13;
      fill(gr, btnX, ry + 3, btnX + 10, ry + 13, btnHov ? -12277180 : -13408717);
      gr.drawString(font, "+", btnX + 2, ry + 4, -1, false);
      if (panel.isCraftable(recipe)) {
         int greenX = btnX + 11;
         fill(gr, greenX, ry + 4, greenX + 2, ry + 12, -13378253);
      }

      return tooltipStack;
   }

   private static ItemStack drawIngredientOverlay(
      GuiGraphics gr, int px, int pw, int rowY, RecipeView recipe, int gridSize, int mouseX, int mouseY, Font font, int screenHeight, Minecraft mc
   ) {
      int oh = 14 + gridSize * 17 + 4;
      gr.pose().pushPose();
      gr.pose().translate(0.0F, 0.0F, 200.0F);
      int oy = overlayY(rowY, screenHeight, oh);
      int ox = px;
      fill(gr, ox, oy, ox + pw, oy + oh, -266330080);
      drawBorder(gr, ox, oy, pw, oh);
      int cx = ox + 4;
      int cy = oy + 4;
      gr.drawString(font, Component.translatable("cnpcplus.craftingview.preview").getString(), cx, cy, -5592406, false);
      cy += 10;
      ItemStack tooltipStack = null;

      for (int row = 0; row < gridSize; row++) {
         for (int col = 0; col < gridSize; col++) {
            int gx = cx + col * 17;
            int gy = cy + row * 17;
            fill(gr, gx, gy, gx + 16, gy + 16, -13421773);
            int recipeRow = row - recipe.offsetY;
            int recipeCol = col - recipe.offsetX;
            ItemStack ing = recipeRow >= 0 && recipeCol >= 0 && recipeRow < recipe.recipeHeight && recipeCol < recipe.recipeWidth
               ? recipe.getCraftingItem(recipeRow * recipe.recipeWidth + recipeCol)
               : ItemStack.EMPTY;
            if (ing != null && !ing.isEmpty()) {
               gr.renderItem(ing, gx, gy);
               gr.renderItemDecorations(font, ing, gx, gy);
               if (mouseX >= gx && mouseX < gx + 16 && mouseY >= gy && mouseY < gy + 16) {
                  tooltipStack = ing;
               }
            }
         }
      }

      gr.pose().popPose();
      return tooltipStack;
   }

   public static int calcGridSize(RecipeView recipe) {
      return recipe.recipeWidth + recipe.offsetX <= 3 && recipe.recipeHeight + recipe.offsetY <= 3 ? 3 : 4;
   }

   private static int calcPanelHeight(RecipePanel panel) {
      int h = 40;
      h += panel.getVisible().size() * 16;
      if (panel.getFilteredSize() > panel.getScrollOffset() + panel.getVisiblePerPage()) {
         h += 10;
      }

      return h + 4;
   }

   private static void drawCollapsedTab(GuiGraphics gr, int x, int y, int mouseX, int mouseY, Font font) {
      boolean hov = mouseX >= x && mouseX < x + 12 + 4 && mouseY >= y && mouseY < y + 20;
      fill(gr, x, y, x + 12 + 4, y + 20, hov ? -867941308 : -869454547);
      drawBorder(gr, x, y, 16, 20);
      gr.drawString(font, ">", x + 3, y + 6, -1, false);
   }

   private static void drawCollapseButton(GuiGraphics gr, int x, int y, int mouseX, int mouseY, Font font) {
      boolean hov = mouseX >= x && mouseX < x + 12 && mouseY >= y && mouseY < y + 12;
      fill(gr, x, y, x + 12, y + 12, hov ? -866822827 : -869059789);
      gr.drawString(font, "<", x + 2, y + 2, -1, false);
   }

   private static void drawBorder(GuiGraphics gr, int x, int y, int w, int h) {
      fill(gr, x, y, x + w, y + 1, -11184811);
      fill(gr, x, y + h - 1, x + w, y + h, -11184811);
      fill(gr, x, y, x + 1, y + h, -11184811);
      fill(gr, x + w - 1, y, x + w, y + h, -11184811);
   }

   private static void fill(GuiGraphics gr, int x1, int y1, int x2, int y2, int color) {
      gr.fill(x1, y1, x2, y2, color);
   }

   private static int overlayY(int rowY, int screenHeight, int overlayH) {
      int oy = rowY + 16;
      if (oy + overlayH > screenHeight) {
         oy = rowY - overlayH;
      }

      if (oy < 0) {
         oy = 0;
      }

      return oy;
   }

   public static boolean isCollapseButtonHit(RecipePanel panel, int guiLeft, int guiTop, int mx, int my) {
      if (panel.isCollapsed()) {
         int x = guiLeft - 12 - 8;
         return mx >= x && mx < x + 12 + 4 && my >= guiTop && my < guiTop + 20;
      } else {
         int px = panel.getPanelX(guiLeft);
         int x = px + 110 - 12 - 2;
         int y = guiTop + 2;
         return mx >= x && mx < x + 12 && my >= y && my < y + 12;
      }
   }

   public static int getRecipeRowHit(RecipePanel panel, int guiLeft, int guiTop, int mx, int my) {
      int px = panel.getPanelX(guiLeft);
      int cx = px + 4;
      int visibleCount = panel.getVisible().size();

      for (int i = 0; i < visibleCount; i++) {
         int ry = guiTop + 40 + i * 16;
         if (mx >= cx && mx < px + 110 - 4 && my >= ry && my < ry + 16) {
            return i;
         }
      }

      return -1;
   }

   public static boolean isPlusButtonHit(RecipePanel panel, int guiLeft, int guiTop, int mx, int my, int rowIndex) {
      int px = panel.getPanelX(guiLeft);
      int ry = guiTop + 40 + rowIndex * 16;
      int btnX = px + 110 - 4 - 12;
      return mx >= btnX && mx < btnX + 10 && my >= ry + 3 && my < ry + 13;
   }

   public static boolean isOverlayHit(RecipePanel panel, int guiLeft, int guiTop, int mx, int my) {
      if (panel.isCollapsed()) {
         return false;
      }

      int selIdx = panel.getSelectedVisibleIndex();
      if (selIdx < 0) {
         return false;
      }

      RecipeView sel = panel.getSelectedRecipe();
      if (sel == null) {
         return false;
      }

      int px = panel.getPanelX(guiLeft);
      int rowY = guiTop + 40 + selIdx * 16;
      Screen screen = Minecraft.getInstance().screen;
      int screenHeight = screen != null ? screen.height : 240;
      int gridSize = panel.isAnvil() ? 4 : 3;
      int oh = 14 + gridSize * 17 + 4;
      int oy = overlayY(rowY, screenHeight, oh);
      return mx >= px && mx < px + 110 && my >= oy && my < oy + oh;
   }

   public static boolean isPanelHit(RecipePanel panel, int guiLeft, int guiTop, int mx, int my) {
      if (panel.isCollapsed()) {
         int x = guiLeft - 4 - 12;
         return mx >= x && mx < x + 12 + 4 && my >= guiTop && my < guiTop + 20;
      }

      int px = panel.getPanelX(guiLeft);
      int ph = calcPanelHeight(panel);
      int maxH = ph;
      int selIdx = panel.getSelectedVisibleIndex();
      if (selIdx >= 0) {
         RecipeView sel = panel.getSelectedRecipe();
         if (sel != null) {
            Screen screen = Minecraft.getInstance().screen;
            int screenHeight = screen != null ? screen.height : 240;
            int gridSize = panel.isAnvil() ? 4 : 3;
            int oh = 14 + gridSize * 17 + 4;
            int rowY = guiTop + 40 + selIdx * 16;
            int oy = overlayY(rowY, screenHeight, oh);
            maxH = Math.max(maxH, oy + oh - guiTop);
         }
      }

      return mx >= px && mx < px + 110 && my >= guiTop && my < guiTop + maxH;
   }
}
