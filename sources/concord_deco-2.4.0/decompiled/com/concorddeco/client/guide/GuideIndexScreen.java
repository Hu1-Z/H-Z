package com.concorddeco.client.guide;

import com.concorddeco.init.Category;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.init.ModCreativeTabs;
import com.concorddeco.init.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class GuideIndexScreen extends Screen {
   private static final int CELL = 22;
   private static final int HEADER = 36;
   private static final int SIDEBAR = 104;
   private final List<ItemStack> all = new ArrayList<>();
   private final List<Category> categories = new ArrayList<>();
   private List<ItemStack> shown = List.of();
   @Nullable
   private Category selected;
   private int scroll;
   private EditBox search;
   @Nullable
   private static Category lastCategory;

   private GuideIndexScreen() {
      super(GuideLibrary.tr("index.title"));

      for (DecoBlock block : ModBlocks.all()) {
         this.all.add(new ItemStack(block));
      }

      for (ModItems.WorkbenchItem item : ModItems.WORKBENCH) {
         this.all.add(new ItemStack((ItemLike)item.item().get()));
      }

      for (Category category : Category.values()) {
         if (this.all.stream().anyMatch(stack -> ModCreativeTabs.categoryOf(stack) == category)) {
            this.categories.add(category);
         }
      }

      this.selected = lastCategory;
   }

   public static void open() {
      Minecraft.getInstance().setScreen(new GuideIndexScreen());
   }

   public boolean isPauseScreen() {
      return false;
   }

   protected void init() {
      String query = this.search == null ? "" : this.search.getValue();
      int width = Math.min(140, this.width / 3);
      this.search = new EditBox(this.font, this.width - 4 - 10 - width + 4, 15, width - 8, 10, GuideLibrary.tr("index.search"));
      this.search.setBordered(false);
      this.search.setTextColor(-854017);
      this.search.setHint(GuideLibrary.tr("index.search").copy().withStyle(style -> style.withColor(9416406)));
      this.search.setValue(query);
      this.search.setResponder(text -> this.refilter());
      this.addRenderableWidget(this.search);
      this.refilter();
   }

   private void refilter() {
      String query = this.search == null ? "" : this.search.getValue().trim().toLowerCase(Locale.ROOT);
      this.shown = this.all
         .stream()
         .filter(stack -> this.selected == null || ModCreativeTabs.categoryOf(stack) == this.selected)
         .filter(stack -> query.isEmpty() || stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(query))
         .toList();
      this.scroll = 0;
   }

   private int gridLeft() {
      return 122;
   }

   private int gridTop() {
      return 46;
   }

   private int columns() {
      return Math.max(1, (this.width - 4 - 12 - this.gridLeft()) / 22);
   }

   private int infoTop() {
      return this.height - 4 - 44;
   }

   private int visibleRows() {
      return Math.max(1, (this.infoTop() - 8 - this.gridTop()) / 22);
   }

   private int maxScroll() {
      int rows = (this.shown.size() + this.columns() - 1) / this.columns();
      return Math.max(0, rows - this.visibleRows());
   }

   private int entryAt(double mouseX, double mouseY) {
      int column = (int)Math.floor((mouseX - this.gridLeft()) / 22.0);
      int row = (int)Math.floor((mouseY - this.gridTop()) / 22.0);
      if (!(mouseX < this.gridLeft()) && column < this.columns() && !(mouseY < this.gridTop()) && row < this.visibleRows()) {
         int index = (row + this.scroll) * this.columns() + column;
         return index < this.shown.size() ? index : -1;
      } else {
         return -1;
      }
   }

   private int categoryAt(double mouseX, double mouseY) {
      int left = 12;
      if (!(mouseX < left) && !(mouseX > left + 104)) {
         int row = (int)Math.floor((mouseY - this.gridTop()) / this.categoryRow());
         if (!(mouseY < this.gridTop()) && row <= this.categories.size()) {
            return row == 0 ? -2 : row - 1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private int categoryRow() {
      int room = this.infoTop() - 8 - this.gridTop();
      return Mth.clamp(room / (this.categories.size() + 1), 11, 18);
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      GuideScreen.renderPaper(g, this.width, this.height);
      int left = 10;
      int right = this.width - 4 - 6;
      PoseStack pose = g.pose();
      pose.pushPose();
      pose.translate(left, 9.0F, 0.0F);
      pose.scale(1.4F, 1.4F, 1.0F);
      g.renderItem(new ItemStack((ItemLike)ModItems.GUIDE_BOOK.get()), 0, 0);
      pose.popPose();
      pose.pushPose();
      pose.translate(left + 30, 9.0F, 0.0F);
      pose.scale(1.2F, 1.2F, 1.0F);
      g.drawString(this.font, this.title, 0, 0, -854017, false);
      pose.popPose();
      g.drawString(this.font, GuideLibrary.tr("index.subtitle"), left + 30, 22, -5256986, false);
      g.fill(left, 34, right, 35, -1862270977);
      int searchWidth = Math.min(140, this.width / 3);
      int searchLeft = right - searchWidth;
      g.fill(searchLeft, 11, right, 27, this.search.isFocused() ? 822083583 : 419430399);
      GuideDraw.frame(g, searchLeft, 11, right, 27, this.search.isFocused() ? -854017 : -1862270977);
      this.renderCategories(g, mouseX, mouseY);
      int hovered = this.renderGrid(g, mouseX, mouseY);
      this.renderInfo(g, hovered >= 0 ? this.shown.get(hovered) : null);
      super.render(g, mouseX, mouseY, partialTick);
   }

   private void renderCategories(GuiGraphics g, int mouseX, int mouseY) {
      int left = 12;
      int y = this.gridTop();
      int hovered = this.categoryAt(mouseX, mouseY);
      g.fill(left + 104 + 2, y - 2, left + 104 + 3, this.infoTop() - 6, 1358954495);

      for (int row = -1; row < this.categories.size(); row++) {
         Category category = row < 0 ? null : this.categories.get(row);
         boolean current = category == this.selected;
         boolean over = hovered == (row < 0 ? -2 : row);
         Component label = category == null
            ? Component.translatable("category.concord_deco.all")
            : Component.translatable("category.concord_deco." + category.folder());
         int step = this.categoryRow();
         int ry = y + (row + 1) * step;
         int rowHeight = step - 1;
         if (current) {
            g.fill(left, ry, left + 104, ry + rowHeight, -854017);
         } else if (over) {
            g.fill(left, ry, left + 104, ry + rowHeight, 687865855);
         }

         if (category != null) {
            ItemStack icon = this.all.stream().filter(stack -> ModCreativeTabs.categoryOf(stack) == category).findFirst().orElse(ItemStack.EMPTY);
            PoseStack pose = g.pose();
            pose.pushPose();
            float iconScale = Math.min(0.875F, (rowHeight - 1) / 16.0F);
            pose.translate(left + 2, ry + (rowHeight - 16.0F * iconScale) / 2.0F, 0.0F);
            pose.scale(iconScale, iconScale, 1.0F);
            g.renderItem(icon, 0, 0);
            pose.popPose();
         }

         String text = this.font.plainSubstrByWidth(label.getString(), 80);
         g.drawString(this.font, text, left + 20, ry + (rowHeight - 8) / 2 + 1, current ? -15848110 : (over ? -854017 : -5256986), false);
      }
   }

   private int renderGrid(GuiGraphics g, int mouseX, int mouseY) {
      int hovered = this.entryAt(mouseX, mouseY);
      int columns = this.columns();
      int first = this.scroll * columns;
      int last = Math.min(this.shown.size(), first + this.visibleRows() * columns);

      for (int i = first; i < last; i++) {
         int x = this.gridLeft() + (i - first) % columns * 22;
         int y = this.gridTop() + (i - first) / columns * 22;
         boolean over = i == hovered;
         g.fill(x + 1, y + 1, x + 22 - 1, y + 22 - 1, over ? 1090519039 : 352321535);
         GuideDraw.frame(g, x, y, x + 22, y + 22, over ? -854017 : 1358954495);
         if (over) {
            GuideDraw.cornerMarks(g, x, y, x + 22, y + 22, -854017);
         }

         g.renderItem(this.shown.get(i), x + 3, y + 3);
      }

      if (this.shown.isEmpty()) {
         Component empty = GuideLibrary.tr("index.empty");
         g.drawString(this.font, empty, this.gridLeft(), this.gridTop() + 6, -5256986, false);
      }

      int max = this.maxScroll();
      if (max > 0) {
         int trackTop = this.gridTop();
         int trackBottom = this.gridTop() + this.visibleRows() * 22;
         int x = this.width - 4 - 9;
         g.fill(x, trackTop, x + 1, trackBottom, 1358954495);
         int knob = Math.max(10, (trackBottom - trackTop) * this.visibleRows() / (this.visibleRows() + max));
         int knobTop = trackTop + (trackBottom - trackTop - knob) * this.scroll / max;
         g.fill(x - 1, knobTop, x + 2, knobTop + knob, -854017);
      }

      return hovered;
   }

   private void renderInfo(GuiGraphics g, @Nullable ItemStack stack) {
      int left = 12;
      int right = this.width - 4 - 8;
      int top = this.infoTop();
      int bottom = this.height - 4 - 6;
      GuideDraw.panel(g, left, top, right, bottom, stack == null ? -5256986 : -7275, 1.0F);
      if (stack == null) {
         List<FormattedCharSequence> lines = this.font.split(GuideLibrary.tr("index.hint"), right - left - 16);

         for (int i = 0; i < Math.min(3, lines.size()); i++) {
            g.drawString(this.font, lines.get(i), left + 9, top + 7 + i * 10, -5256986, false);
         }
      } else {
         g.renderItem(stack, left + 7, top + 6);
         g.drawString(this.font, stack.getHoverName(), left + 28, top + 7, -854017, false);
         DecoBlock block = DecoBlock.of(stack.getItem());
         String key = block != null ? block.tooltipKey() : stack.getDescriptionId() + ".tooltip";
         List<FormattedCharSequence> lines = this.font.split(Component.translatable(key), right - left - 36);

         for (int i = 0; i < Math.min(2, lines.size()); i++) {
            g.drawString(this.font, lines.get(i), left + 28, top + 18 + i * 10, -5256986, false);
         }

         Component open = GuideLibrary.tr("index.open");
         g.drawString(this.font, open, right - 8 - this.font.width(open), top + 7, -7275, false);
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         int entry = this.entryAt(mouseX, mouseY);
         if (entry >= 0) {
            GuideScreen.pageTurn();
            Minecraft.getInstance().setScreen(new GuideScreen(this, this.shown.get(entry)));
            return true;
         }

         int category = this.categoryAt(mouseX, mouseY);
         if (category != -1) {
            this.selected = category == -2 ? null : this.categories.get(category);
            lastCategory = this.selected;
            GuideScreen.pageTurn();
            this.refilter();
            return true;
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
      this.scroll = Mth.clamp(this.scroll - (int)Math.signum(delta), 0, this.maxScroll());
      return true;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return this.search.isFocused() && keyCode != 256
         ? this.search.keyPressed(keyCode, scanCode, modifiers) || this.search.canConsumeInput()
         : super.keyPressed(keyCode, scanCode, modifiers);
   }
}
