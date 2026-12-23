package com.concorddeco.client.guide;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

final class GuidePopups {
   static final int GRID_WIDTH = 162;
   static final int NOTEBOOK_WIDTH = 120;
   static final int NOTEBOOK_HEIGHT = 74;

   private GuidePopups() {
   }

   private static void popItem(GuiGraphics g, Font font, ItemStack stack, int x, int y, float shown, boolean count) {
      PoseStack pose = g.pose();
      pose.pushPose();
      pose.translate(x + 8, y + 8, 0.0F);
      float scale = GuideDraw.easeOutBack(shown);
      pose.scale(scale, scale, 1.0F);
      pose.translate(-8.0F, -8.0F, 0.0F);
      g.renderItem(stack, 0, 0);
      if (count) {
         g.renderItemDecorations(font, stack, 0, 0);
      }

      pose.popPose();
   }

   static GuideScene.Painter chest(int rows, List<ItemStack> items) {
      return (g, font, x, y, age, alpha) -> {
         for (int row = 0; row < rows; row++) {
            for (int column = 0; column < 9; column++) {
               GuideDraw.slot(g, x + column * 18, y + row * 18, alpha);
            }
         }

         if (!(alpha < 0.4F)) {
            for (int i = 0; i < items.size() && i < rows * 9; i++) {
               float shown = GuideDraw.clamp01((age - 8.0F - i * 2.5F) / 4.0F);
               if (shown <= 0.0F) {
                  break;
               }

               int slot = (i * 7 + 3) % (rows * 9);
               popItem(g, font, items.get(i), x + slot % 9 * 18 + 1, y + slot / 9 * 18 + 1, shown, true);
            }
         }
      };
   }

   static GuideScene.Painter recipe(List<Ingredient> ingredients, int width, ItemStack result) {
      int height = Math.max(1, (ingredients.size() + width - 1) / width);
      return (g, font, x, y, age, alpha) -> {
         for (int i = 0; i < width * height; i++) {
            int sx = x + i % width * 18;
            int sy = y + i / width * 18;
            GuideDraw.slot(g, sx, sy, alpha);
            if (i < ingredients.size() && !(alpha < 0.4F)) {
               ItemStack[] options = ingredients.get(i).getItems();
               float shown = GuideDraw.clamp01((age - 6.0F - i * 2.0F) / 4.0F);
               if (options.length > 0 && shown > 0.0F) {
                  popItem(g, font, options[(int)(age / 20.0F) % options.length], sx + 1, sy + 1, shown, false);
               }
            }
         }

         int arrowX = x + width * 18 + 6;
         int midY = y + height * 9;
         float grow = GuideDraw.easeInOut((age - 8.0F - ingredients.size() * 2.0F) / 10.0F);
         GuideDraw.dashed(g, arrowX, midY + 0.5F, arrowX + 22, midY + 0.5F, 1.0F, 2.0F, 0.0F, GuideDraw.fade(1627389951, alpha));
         GuideDraw.line(g, arrowX, midY + 0.5F, arrowX + 22.0F * grow, midY + 0.5F, 1.5F, GuideDraw.fade(-854017, alpha));
         if (grow >= 1.0F) {
            GuideDraw.arrowHead(g, arrowX, midY + 0.5F, arrowX + 23, midY + 0.5F, 5.0F, GuideDraw.fade(-854017, alpha));
         }

         int resultX = arrowX + 30;
         int resultY = midY - 13;
         g.fill(resultX + 1, resultY + 1, resultX + 25, resultY + 25, GuideDraw.fade(grow >= 1.0F ? 1090519039 : 419430399, alpha));
         GuideDraw.frame(g, resultX, resultY, resultX + 26, resultY + 26, GuideDraw.fade(-854017, alpha));
         GuideDraw.cornerMarks(g, resultX, resultY, resultX + 26, resultY + 26, GuideDraw.fade(-854017, alpha * 0.6F));
         if (grow >= 1.0F && alpha > 0.4F) {
            float pop = GuideDraw.clamp01((age - 18.0F - ingredients.size() * 2.0F) / 6.0F);
            popItem(g, font, result, resultX + 5, resultY + 5, pop, true);
         }
      };
   }

   static int recipeWidth(int columns) {
      return columns * 18 + 6 + 30 + 26;
   }

   static GuideScene.Painter notebook(int targetX, int targetY, int targetZ) {
      String[] values = new String[]{String.valueOf(targetX), String.valueOf(targetY), String.valueOf(targetZ)};
      String[] axes = new String[]{"X", "Y", "Z"};
      return (g, font, x, y, age, alpha) -> {
         g.fill(x, y, x + 120, y + 74, GuideDraw.fade(-922403, alpha));

         for (int line = 0; line < 6; line++) {
            g.fill(x + 4, y + 12 + line * 11, x + 120 - 4, y + 13 + line * 11, GuideDraw.fade(-3549466, alpha));
         }

         g.fill(x + 14, y, x + 15, y + 74, GuideDraw.fade(-2053719, alpha));
         int typed = (int)Math.max(0.0F, (age - 8.0F) / 2.5F);

         for (int i = 0; i < 3; i++) {
            int rowY = y + 6 + i * 16;
            GuideDraw.text(g, font, Component.literal(axes[i]), x + 20, rowY + 3, -11904400, alpha);
            g.fill(x + 32, rowY, x + 110, rowY + 13, GuideDraw.fade(-522, alpha));
            GuideDraw.frame(g, x + 32, rowY, x + 110, rowY + 13, GuideDraw.fade(-7363652, alpha));
            int chars = Mth.clamp(typed, 0, values[i].length());
            boolean writing = typed >= 0 && typed < values[i].length();
            typed -= values[i].length() + 2;
            String shown = values[i].substring(0, chars);
            GuideDraw.text(g, font, Component.literal(shown), x + 35, rowY + 3, -14796193, alpha);
            if (writing && ((int)(age / 5.0F) & 1) == 0) {
               int caret = x + 35 + font.width(shown);
               g.fill(caret, rowY + 2, caret + 1, rowY + 11, GuideDraw.fade(-14796193, alpha));
            }
         }

         boolean done = typed > 4;
         g.fill(x + 32, y + 56, x + 110, y + 70, GuideDraw.fade(done ? -13669456 : -7363652, alpha));
         Component save = Component.translatable("guide.concord_deco.popup.notebook.save");
         GuideDraw.text(g, font, save, x + 71 - font.width(save) / 2, y + 59, -1, alpha);
      };
   }

   static GuideScene.Painter catalogue(List<ItemStack> tabs, List<ItemStack> entries) {
      return (g, font, x, y, age, alpha) -> {
         for (int i = 0; i < tabs.size(); i++) {
            boolean active = i == (int)(age / 25.0F) % tabs.size();
            int tx = x + i * 20;
            g.fill(tx + 1, y + 1, tx + 18, y + 18, GuideDraw.fade(active ? 1090519039 : 352321535, alpha));
            GuideDraw.frame(g, tx, y, tx + 19, y + 19, GuideDraw.fade(active ? -854017 : 1627389951, alpha));
            if (alpha > 0.4F) {
               g.renderItem(tabs.get(i), tx + 1, y + 1);
            }
         }

         int columns = 7;
         int highlighted = (int)(age / 8.0F) % Math.max(1, entries.size());

         for (int i = 0; i < entries.size(); i++) {
            int sx = x + i % columns * 18;
            int sy = y + 24 + i / columns * 18;
            GuideDraw.slot(g, sx, sy, alpha);
            if (i == highlighted) {
               GuideDraw.frame(g, sx, sy, sx + 18, sy + 18, GuideDraw.fade(-7275, alpha));
            }

            if (alpha > 0.4F && age > 4.0F + i) {
               g.renderItem(entries.get(i), sx + 1, sy + 1);
            }
         }

         if (!entries.isEmpty() && alpha > 0.4F) {
            int px = x + columns * 18 + 8;
            int py = y + 24;
            g.fill(px + 1, py + 1, px + 53, py + 53, GuideDraw.fade(419430399, alpha));
            GuideDraw.frame(g, px, py, px + 54, py + 54, GuideDraw.fade(-854017, alpha));
            GuideDraw.cornerMarks(g, px, py, px + 54, py + 54, GuideDraw.fade(-854017, alpha * 0.5F));
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(px + 27, py + 27 + Mth.sin(age * 0.15F) * 2.0F, 0.0F);
            pose.scale(2.4F, 2.4F, 1.0F);
            pose.translate(-8.0F, -8.0F, 0.0F);
            g.renderItem(entries.get(highlighted), 0, 0);
            pose.popPose();
            Component label = Component.literal("3D");
            GuideDraw.text(g, font, label, px + 54 - font.width(label) - 3, py + 3, -5256986, alpha);
         }
      };
   }

   static int catalogueWidth() {
      return 188;
   }

   static int catalogueHeight(int entries) {
      return 24 + Math.max(54, (entries + 6) / 7 * 18);
   }

   static GuideScene.Painter lines(List<Component> lines, int color) {
      return (g, font, x, y, age, alpha) -> {
         for (int i = 0; i < lines.size(); i++) {
            float shown = GuideDraw.clamp01((age - 4.0F - i * 4.0F) / 6.0F);
            GuideDraw.text(g, font, lines.get(i), x + Math.round((1.0F - shown) * 6.0F), y + i * 11, color, alpha * shown);
         }
      };
   }

   static int linesWidth(Font font, List<Component> lines) {
      int width = 0;

      for (Component line : lines) {
         width = Math.max(width, font.width(line) + 8);
      }

      return width;
   }
}
