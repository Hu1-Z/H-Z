package net.mehvahdjukaar.moonlight.api.client.gui.widget;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import net.mehvahdjukaar.moonlight.api.client.gui.AnchoredPopup;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.mehvahdjukaar.moonlight.api.client.gui.misc.ConfigGuiColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class DropdownWidget extends AbstractWidget {
   private static final int MAX_VISIBLE = 8;
   private final List<String> options;
   @Nullable
   private final Function<String, ItemStack> iconGetter;
   private final Map<String, ItemStack> iconCache = new HashMap<>();
   private final int itemHeight;
   private String value;
   private final Consumer<String> onChange;
   private final EditBox searchBox;
   private final DropdownWidget.ListPopup popup;

   public DropdownWidget(int width, int height, List<String> options, @Nullable Function<String, ItemStack> icon, String value, Consumer<String> onChange) {
      super(0, 0, width, height, Component.literal(value));
      this.options = options;
      this.iconGetter = icon;
      this.value = value;
      this.onChange = onChange;
      this.itemHeight = icon != null ? 18 : 14;
      this.popup = new DropdownWidget.ListPopup();
      this.searchBox = new EditBox(font(), 0, 0, width, height, Component.empty());
      this.searchBox.setBordered(false);
      this.searchBox.setTextColor(14737632);
      this.searchBox.setResponder(this.popup::filter);
   }

   public void setValue(String v) {
      this.value = v;
   }

   public String getValue() {
      return this.value;
   }

   private static Font font() {
      return Minecraft.getInstance().font;
   }

   private ItemStack iconFor(String id) {
      return this.iconCache.computeIfAbsent(id, this.iconGetter);
   }

   private int valueAreaWidth() {
      return this.getWidth() - this.getHeight();
   }

   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      int x = this.getX();
      int y = this.getY();
      int w = this.getWidth();
      int h = this.getHeight();
      boolean open = this.popup.isOpen();
      int border = !open && !this.isFocused() ? -6250336 : -1;
      Font font = font();
      graphics.fill(x, y, x + w, y + h, -16777216);
      int arrowBox = h;
      int sepX = x + w - arrowBox;
      if (open) {
         this.searchBox.setPosition(x + 4, y + (h - 9) / 2 + 1);
         this.searchBox.setWidth(sepX - 2 - (x + 4));
         this.searchBox.setHeight(9);
         this.searchBox.render(graphics, mouseX, mouseY, partialTick);
      } else {
         int textX = x + 4;
         if (this.iconGetter != null) {
            graphics.renderFakeItem(this.iconFor(this.value), x + 2, y + (h - 16) / 2);
            textX = x + 2 + 18;
         }

         GuiHelper.renderScrollingText(graphics, font, Component.literal(this.value), textX, sepX - 2, y, h, 14737632);
      }

      graphics.fill(sepX, y, sepX + 1, y + h, border);
      graphics.drawCenteredString(font, open ? "▲" : "▼", sepX + arrowBox / 2, y + (h - 9) / 2 + 1, ConfigGuiColors.TEXT);
      graphics.renderOutline(x, y, w, h, border);
   }

   public void onClick(double mouseX, double mouseY) {
      if (this.popup.isOpen()) {
         this.popup.close();
      } else {
         this.popup.open();
      }
   }

   private void select(String v) {
      GuiHelper.playClickSound();
      this.value = v;
      this.onChange.accept(v);
   }

   protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
   }

   private class ListPopup extends AnchoredPopup {
      private List<String> filtered = DropdownWidget.this.options;
      private int scrollOffset;

      ListPopup() {
         super(DropdownWidget.this, 0, 0);
      }

      @Override
      protected void onOpened() {
         this.filtered = DropdownWidget.this.options;
         DropdownWidget.this.searchBox.setValue("");
         DropdownWidget.this.searchBox.setHint(Component.literal(DropdownWidget.this.value));
         DropdownWidget.this.searchBox.setFocused(true);
         this.layout();
         int selected = this.filtered.indexOf(DropdownWidget.this.value);
         this.scrollOffset = selected < 0 ? 0 : Mth.clamp(selected - this.visibleCount() + 1, 0, this.maxScroll());
      }

      @Override
      public void onPopupClosed() {
         super.onPopupClosed();
         DropdownWidget.this.searchBox.setFocused(false);
      }

      private void filter(String query) {
         String q = query.trim().toLowerCase(Locale.ROOT);
         this.filtered = q.isEmpty()
            ? DropdownWidget.this.options
            : DropdownWidget.this.options.stream().filter(o -> o.toLowerCase(Locale.ROOT).contains(q)).toList();
         this.scrollOffset = 0;
         this.layout();
      }

      private void layout() {
         this.width = DropdownWidget.this.getWidth();
         int desired = Mth.clamp(this.filtered.size(), 1, 8);
         int screenH = Minecraft.getInstance().getWindow().getGuiScaledHeight();
         int fitBelow = Math.max(1, (screenH - 2 - DropdownWidget.this.getY() - DropdownWidget.this.getHeight()) / DropdownWidget.this.itemHeight);
         int fitAbove = Math.max(1, (DropdownWidget.this.getY() - 2) / DropdownWidget.this.itemHeight);
         int visible = desired > fitBelow && desired > fitAbove ? Math.max(fitBelow, fitAbove) : desired;
         this.height = visible * DropdownWidget.this.itemHeight;
      }

      private int visibleCount() {
         return this.height / DropdownWidget.this.itemHeight;
      }

      private int maxScroll() {
         return Math.max(0, this.filtered.size() - this.visibleCount());
      }

      @Override
      protected void renderContent(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
         Font font = DropdownWidget.font();
         if (this.filtered.isEmpty()) {
            graphics.drawString(
               font,
               Component.translatable("gui.moonlight.config.no_matches"),
               x + 4,
               y + (DropdownWidget.this.itemHeight - 9) / 2 + 1,
               ConfigGuiColors.DESCRIPTION
            );
         }

         int visible = this.visibleCount();
         boolean hasScrollbar = this.filtered.size() > visible;
         int textRight = x + this.width - (hasScrollbar ? 6 : 4);

         for (int i = 0; i < visible; i++) {
            int idx = this.scrollOffset + i;
            if (idx >= this.filtered.size()) {
               break;
            }

            String opt = this.filtered.get(idx);
            int iy = y + i * DropdownWidget.this.itemHeight;
            boolean hover = GuiHelper.isMouseOver(mouseX, mouseY, x, iy, this.width, DropdownWidget.this.itemHeight);
            if (hover) {
               graphics.fill(x + 1, iy, x + this.width - 1, iy + DropdownWidget.this.itemHeight, 1090519039);
            }

            int textX = x + 4;
            if (DropdownWidget.this.iconGetter != null) {
               graphics.renderFakeItem(DropdownWidget.this.iconFor(opt), x + 2, iy + (DropdownWidget.this.itemHeight - 16) / 2);
               textX = x + 2 + 18;
            }

            int color = opt.equals(DropdownWidget.this.value) ? ConfigGuiColors.SELECTED : ConfigGuiColors.TEXT;
            if (hover) {
               GuiHelper.renderScrollingText(graphics, font, Component.literal(opt), textX, textRight, iy, DropdownWidget.this.itemHeight, color);
            } else {
               graphics.enableScissor(textX, iy, textRight, iy + DropdownWidget.this.itemHeight);
               graphics.drawString(font, opt, textX, iy + (DropdownWidget.this.itemHeight - 9) / 2 + 1, color);
               graphics.disableScissor();
            }
         }

         if (hasScrollbar) {
            int trackX = x + this.width - 4;
            int thumbH = Math.max(8, this.height * visible / this.filtered.size());
            int thumbY = y + (this.height - thumbH) * this.scrollOffset / this.maxScroll();
            graphics.fill(trackX, y, trackX + 2, y + this.height, -16777216);
            graphics.fill(trackX, thumbY, trackX + 2, thumbY + thumbH, -4539718);
         }
      }

      @Override
      protected void clickContent(double mouseX, double mouseY, int x, int y) {
         int idx = this.scrollOffset + (int)((mouseY - y) / DropdownWidget.this.itemHeight);
         if (idx >= 0 && idx < this.filtered.size()) {
            DropdownWidget.this.select(this.filtered.get(idx));
         }

         this.close();
      }

      @Override
      protected void clickOutside(double mouseX, double mouseY, int button) {
         if (GuiHelper.isMouseOver(
            mouseX, mouseY, DropdownWidget.this.getX(), DropdownWidget.this.getY(), DropdownWidget.this.valueAreaWidth(), DropdownWidget.this.getHeight()
         )) {
            DropdownWidget.this.searchBox.mouseClicked(mouseX, mouseY, button);
         } else {
            this.close();
         }
      }

      @Override
      public boolean popupMouseScrolled(double mouseX, double mouseY, double delta) {
         if (this.filtered.size() <= this.visibleCount()) {
            return false;
         }

         if (!GuiHelper.isMouseOver(mouseX, mouseY, this.x(), this.y(), this.width, this.height)) {
            return false;
         }

         this.scrollOffset = Mth.clamp(this.scrollOffset - (int)Math.signum(delta), 0, this.maxScroll());
         return true;
      }

      @Override
      public boolean popupKeyPressed(int key, int scanCode, int modifiers) {
         if (super.popupKeyPressed(key, scanCode, modifiers)) {
            return true;
         }

         if (key != 257 && key != 335) {
            return DropdownWidget.this.searchBox.keyPressed(key, scanCode, modifiers);
         }

         if (!this.filtered.isEmpty()) {
            DropdownWidget.this.select(this.filtered.contains(DropdownWidget.this.value) ? DropdownWidget.this.value : this.filtered.getFirst());
         }

         this.close();
         return true;
      }

      @Override
      public boolean popupCharTyped(char c, int modifiers) {
         return DropdownWidget.this.searchBox.charTyped(c, modifiers);
      }
   }
}
