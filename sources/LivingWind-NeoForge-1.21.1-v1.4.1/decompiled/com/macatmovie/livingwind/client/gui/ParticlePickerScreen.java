package com.macatmovie.livingwind.client.gui;

import com.macatmovie.livingwind.client.BuiltinParticleBlacklist;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class ParticlePickerScreen extends Screen {
   private static final int ROW_HEIGHT = 20;
   private static final int ROW_GAP = 2;
   private static final int SCROLL_STEP_ROWS = 3;
   private final Screen parent;
   private final Set<String> selected;
   private final Consumer<String> onSelect;
   private final Predicate<String> builtinActive;
   private final List<String> allParticles = new ArrayList<>();
   private final List<String> filtered = new ArrayList<>();
   private EditBox search;
   private int listLeft;
   private int listRight;
   private int listTop;
   private int listBottom;
   private double scrollAmount;
   private String completionCandidate;

   public ParticlePickerScreen(Screen parent, Set<String> selected, Consumer<String> onSelect) {
      this(parent, selected, onSelect, Component.translatable("livingwind.config.particlePicker.title"));
   }

   public ParticlePickerScreen(Screen parent, Set<String> selected, Consumer<String> onSelect, Component title) {
      this(parent, selected, onSelect, title, BuiltinParticleBlacklist::contains);
   }

   public ParticlePickerScreen(Screen parent, Set<String> selected, Consumer<String> onSelect, Component title, Predicate<String> builtinActive) {
      super(title);
      this.builtinActive = builtinActive;
      this.parent = parent;
      this.selected = new HashSet<>(selected);
      this.onSelect = onSelect;
   }

   protected void init() {
      this.allParticles.clear();

      for (ResourceLocation id : BuiltInRegistries.PARTICLE_TYPE.keySet()) {
         this.allParticles.add(id.toString());
      }

      this.allParticles.sort(Comparator.naturalOrder());
      int panelWidth = Math.min(380, Math.max(220, this.width - 30));
      this.listLeft = (this.width - panelWidth) / 2;
      this.listRight = this.listLeft + panelWidth;
      this.listTop = 61;
      this.listBottom = Math.max(this.listTop + 40, this.height - 45);
      this.search = (EditBox)this.addRenderableWidget(
         new EditBox(this.font, this.listLeft, 34, panelWidth, 20, Component.translatable("livingwind.config.particlePicker.search"))
      );
      this.search.setMaxLength(160);
      this.search.setHint(Component.translatable("livingwind.config.particlePicker.searchHint"));
      this.search.setResponder(ignored -> {
         this.scrollAmount = 0.0;
         this.refreshResults();
      });
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(this.width / 2 - 75, this.height - 27, 150, 20).build()
      );
      this.refreshResults();
      this.setInitialFocus(this.search);
   }

   private void refreshResults() {
      String query = this.normalizedQuery();
      this.filtered.clear();
      if (query.isEmpty()) {
         this.filtered.addAll(this.allParticles);
      } else {
         for (String id : this.allParticles) {
            if (id.toLowerCase(Locale.ROOT).startsWith(query)) {
               this.filtered.add(id);
            }
         }

         for (String id : this.allParticles) {
            String lowered = id.toLowerCase(Locale.ROOT);
            if (!lowered.startsWith(query) && lowered.contains(query)) {
               this.filtered.add(id);
            }
         }
      }

      this.updateCompletionSuggestion();
      this.clampScroll();
   }

   private String normalizedQuery() {
      return this.search == null ? "" : this.search.getValue().trim().toLowerCase(Locale.ROOT);
   }

   private void updateCompletionSuggestion() {
      this.completionCandidate = null;
      if (this.search != null) {
         String raw = this.search.getValue();
         String query = raw.trim().toLowerCase(Locale.ROOT);
         if (query.isEmpty()) {
            this.search.setSuggestion(null);
         } else {
            for (String id : this.filtered) {
               String lowered = id.toLowerCase(Locale.ROOT);
               if (lowered.startsWith(query) && id.length() > raw.length()) {
                  this.completionCandidate = id;
                  this.search.setSuggestion(id.substring(raw.length()));
                  return;
               }
            }

            this.search.setSuggestion(null);
         }
      }
   }

   private void acceptCompletion() {
      if (this.completionCandidate != null && this.search != null) {
         this.search.setValue(this.completionCandidate);
         this.search.setCursorPosition(this.completionCandidate.length());
         this.search.setHighlightPos(this.completionCandidate.length());
         this.refreshResults();
      }
   }

   private double maxScroll() {
      int stride = 22;
      int contentHeight = this.filtered.size() * stride;
      return Math.max(0.0, contentHeight - (this.listBottom - this.listTop));
   }

   private void clampScroll() {
      this.scrollAmount = Mth.clamp(this.scrollAmount, 0.0, this.maxScroll());
   }

   private int indexAt(double mouseX, double mouseY) {
      if (!(mouseX < this.listLeft) && !(mouseX >= this.listRight - 7) && !(mouseY < this.listTop) && !(mouseY >= this.listBottom)) {
         int stride = 22;
         int index = (int)((mouseY - this.listTop + this.scrollAmount) / stride);
         if (index >= 0 && index < this.filtered.size()) {
            double rowYWithin = mouseY - this.listTop + this.scrollAmount - index * stride;
            return rowYWithin < 20.0 ? index : -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private void selectIndex(int index) {
      if (index >= 0 && index < this.filtered.size()) {
         String id = this.filtered.get(index);
         if (!this.isBuiltinActive(id)) {
            if (this.selected.add(id)) {
               this.onSelect.accept(id);
            }
         }
      }
   }

   private boolean isBuiltinActive(String id) {
      return this.builtinActive.test(id);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         int index = this.indexAt(mouseX, mouseY);
         if (index >= 0) {
            this.selectIndex(index);
            return true;
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (mouseX >= this.listLeft && mouseX <= this.listRight && mouseY >= this.listTop && mouseY <= this.listBottom) {
         this.scrollAmount -= scrollY * 22.0 * 3.0;
         this.clampScroll();
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
      }
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 258 && this.search != null && this.search.isFocused() && this.completionCandidate != null) {
         this.acceptCompletion();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 16777215);
      graphics.enableScissor(this.listLeft, this.listTop, this.listRight, this.listBottom);
      int stride = 22;
      int first = Math.max(0, (int)(this.scrollAmount / stride));
      int visibleRows = (this.listBottom - this.listTop) / stride + 2;
      int last = Math.min(this.filtered.size(), first + visibleRows);

      for (int i = first; i < last; i++) {
         int y = this.listTop + i * stride - (int)this.scrollAmount;
         boolean hovered = mouseX >= this.listLeft && mouseX < this.listRight - 7 && mouseY >= y && mouseY < y + 20;
         boolean builtin = this.isBuiltinActive(this.filtered.get(i));
         boolean alreadySelected = builtin || this.selected.contains(this.filtered.get(i));
         int bg = builtin ? -2141171680 : (alreadySelected ? -2144317392 : (hovered ? -2142220208 : 1613770800));
         graphics.fill(this.listLeft, y, this.listRight - 7, y + 20, bg);
         graphics.drawString(
            this.font,
            Component.literal((alreadySelected ? "✓  " : "+  ") + this.filtered.get(i)),
            this.listLeft + 6,
            y + 6,
            builtin ? 16768341 : (alreadySelected ? 8969608 : 16777215),
            false
         );
      }

      graphics.disableScissor();
      this.drawScrollbar(graphics);
      Component resultText = Component.translatable("livingwind.config.particlePicker.resultsScrollable", new Object[]{this.filtered.size()});
      graphics.drawString(this.font, resultText, this.listLeft, this.listBottom + 5, 11579568, false);
      if (this.completionCandidate != null && this.search != null && this.search.isFocused()) {
         Component tabHint = Component.translatable("livingwind.config.particlePicker.tabHint");
         graphics.drawString(this.font, tabHint, this.listRight - this.font.width(tabHint), this.listBottom + 5, 8421504, false);
      }
   }

   private void drawScrollbar(GuiGraphics graphics) {
      double max = this.maxScroll();
      if (!(max <= 0.0)) {
         int trackLeft = this.listRight - 5;
         int trackRight = this.listRight - 1;
         int trackHeight = this.listBottom - this.listTop;
         int stride = 22;
         int contentHeight = Math.max(trackHeight, this.filtered.size() * stride);
         int thumbHeight = Math.max(16, (int)((double)trackHeight * trackHeight / contentHeight));
         int thumbTravel = trackHeight - thumbHeight;
         int thumbY = this.listTop + (int)(thumbTravel * (this.scrollAmount / max));
         graphics.fill(trackLeft, this.listTop, trackRight, this.listBottom, 1614823488);
         graphics.fill(trackLeft, thumbY, trackRight, thumbY + thumbHeight, -4144960);
      }
   }
}
