package com.concorddeco.client;

import com.concorddeco.init.Category;
import com.concorddeco.init.ModCreativeTabs;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class CreativeTabLayout {
   private static final int COLUMNS = 9;
   private static final int VISIBLE_ROWS = 5;
   private static final int GRID_SLOTS = 45;
   private static final int SLOT_LEFT = 9;
   private static final int SLOT_TOP = 18;
   private static final int PITCH = 18;
   private static final int SEAM = -1326123788;
   private static final int LABEL = 4210752;
   private static final int TITLE_RIGHT = 170;
   private static final List<Category> CATEGORIES = new ArrayList<>();

   private CreativeTabLayout() {
   }

   public static boolean applies(CreativeModeTab tab) {
      return tab == ModCreativeTabs.CONCORD_DECO_TAB.get();
   }

   public static void arrange(List<ItemStack> items) {
      CATEGORIES.clear();

      for (ItemStack stack : items) {
         CATEGORIES.add(ModCreativeTabs.categoryOf(stack));
      }
   }

   public static void drawBackground(GuiGraphics graphics, int left, int top, float scroll) {
      int first = topRow(scroll) * 9;

      for (int slot = 0; slot < 45; slot++) {
         Category category = categoryAt(first + slot);
         if (category != null) {
            int x = left + 9 + slot % 9 * 18;
            int y = top + 18 + slot / 9 * 18;
            graphics.fill(x, y, x + 16, y + 16, tint(category));
            if (slot % 9 < 8 && differs(category, first + slot + 1)) {
               graphics.fill(x + 16, y - 1, x + 18, y + 17, -1326123788);
            }

            if (slot / 9 < 4 && differs(category, first + slot + 9)) {
               graphics.fill(x - 1, y + 16, x + 17, y + 18, -1326123788);
            }
         }
      }
   }

   public static void drawLabel(GuiGraphics graphics, Font font, float scroll, int hoveredSlot) {
      int first = topRow(scroll) * 9;
      Category category = hoveredSlot >= 0 && hoveredSlot < 45 ? categoryAt(first + hoveredSlot) : null;

      for (int slot = 0; category == null && slot < 45 && first + slot < CATEGORIES.size(); slot++) {
         category = categoryAt(first + slot);
      }

      if (category != null) {
         Component label = Component.translatable("category.concord_deco." + category.folder());
         int right = 170;
         graphics.drawString(font, label, right - font.width(label), 6, 4210752, false);
         graphics.fill(right - font.width(label) - 8, 7, right - font.width(label) - 3, 12, 0xFF000000 | tint(category));
      }
   }

   private static int topRow(float scroll) {
      int rows = (CATEGORIES.size() + 9 - 1) / 9;
      int hiddenRows = Math.max(rows - 5, 0);
      return Math.max((int)(scroll * hiddenRows + 0.5), 0);
   }

   @Nullable
   private static Category categoryAt(int index) {
      return index >= 0 && index < CATEGORIES.size() ? CATEGORIES.get(index) : null;
   }

   private static boolean differs(Category category, int index) {
      return index < CATEGORIES.size() && categoryAt(index) != category;
   }

   private static int tint(Category category) {
      int rgb = switch (category) {
         case FLAGS -> 12603466;
         case SIGNS -> 13213760;
         case CRATES -> 10119738;
         case AMMO -> 9079354;
         case SUPPLIES -> 5937738;
         case FURNITURE -> 3840650;
         case FORTIFICATIONS -> 6978186;
         case BUILDING -> 10130826;
         case OPTICS -> 4878512;
         case DECOR -> 9067176;
         case PAINTINGS -> 11569722;
         case UTILITY -> 8026746;
      };
      return 1207959552 | rgb;
   }
}
