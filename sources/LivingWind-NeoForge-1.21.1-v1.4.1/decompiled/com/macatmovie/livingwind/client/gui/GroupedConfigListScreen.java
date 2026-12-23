package com.macatmovie.livingwind.client.gui;

import com.macatmovie.livingwind.client.DefaultEntryVisibility;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;

public abstract class GroupedConfigListScreen extends Screen {
   protected static final int TOP = 85;
   protected static final int BOTTOM = 44;
   protected static final int ROW = 24;
   protected final Screen parent;
   protected final int leftOffset = 230;
   protected boolean editDefaults;
   protected double scroll;
   private final Set<String> expanded = new HashSet<>();
   private final List<AbstractWidget> rowWidgets = new ArrayList<>();
   private List<GroupedConfigListScreen.Row> visible = List.of();
   private EditBox search;
   private boolean showDefaults = true;
   private boolean showCustom = true;
   private boolean draggingScrollbar;

   protected GroupedConfigListScreen(Screen parent, String title) {
      super(Component.literal(title));
      this.parent = parent;
   }

   protected abstract List<GroupedConfigListScreen.Entry> entries();

   protected abstract void addEntryWidgets(GroupedConfigListScreen.Entry var1, int var2, int var3);

   protected abstract void onAddEntry();

   protected abstract void onSave();

   protected abstract String helpText();

   protected void beforeRowsChange() {
   }

   protected void addExtraFooter(int left, int y) {
   }

   protected final <T extends AbstractWidget> T addRowWidget(T widget) {
      this.rowWidgets.add(widget);
      return (T)this.addRenderableWidget(widget);
   }

   private static String nameOf(String ns) {
      if ("minecraft".equals(ns)) {
         return "Minecraft";
      } else if ("aether".equals(ns)) {
         return "The Aether";
      } else if ("aether_ii".equals(ns)) {
         return "The Aether II";
      } else {
         return "twilightforest".equals(ns)
            ? "The Twilight Forest"
            : ModList.get().getModContainerById(ns).map(c -> c.getModInfo().getDisplayName()).orElseGet(() -> {
               StringBuilder s = new StringBuilder();

               for (String part : ns.split("[_-]")) {
                  if (!part.isEmpty()) {
                     if (s.length() > 0) {
                        s.append(' ');
                     }

                     s.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
                  }
               }

               return s.toString();
            });
      }
   }

   protected void init() {
      this.clearWidgets();
      this.rowWidgets.clear();
      int left = this.width / 2 - 230;
      String previous = this.search == null ? "" : this.search.getValue();
      this.search = (EditBox)this.addRenderableWidget(new EditBox(this.font, left, 29, 194, 20, Component.literal("Search entries")));
      this.search.setMaxLength(160);
      this.search.setHint(Component.literal("Search mods or IDs..."));
      this.search.setValue(previous);
      this.search.setResponder(v -> {
         this.scroll = 0.0;
         this.rebuildRows();
      });
      this.addRenderableWidget(
         Button.builder(Component.literal(DefaultEntryVisibility.installedOnly() ? "X" : " "), b -> {
               this.beforeRowsChange();
               DefaultEntryVisibility.toggle();
               b.setMessage(Component.literal(DefaultEntryVisibility.installedOnly() ? "X" : " "));
               b.setTooltip(tooltip(DefaultEntryVisibility.installedOnly() ? "Showing installed mods only" : "Showing all mods, including uninstalled"));
               this.scroll = 0.0;
               this.rebuildRows();
            })
            .tooltip(tooltip(DefaultEntryVisibility.installedOnly() ? "Showing installed mods only" : "Showing all mods, including uninstalled"))
            .bounds(left + 214, 29, 20, 20)
            .build()
      );
      this.addRenderableWidget(Button.builder(Component.literal(this.showDefaults ? "X" : " "), b -> {
         this.beforeRowsChange();
         this.showDefaults = !this.showDefaults;
         b.setMessage(Component.literal(this.showDefaults ? "X" : " "));
         b.setTooltip(tooltip(this.showDefaults ? "Showing built-in defaults" : "Hiding unmodified built-in defaults"));
         this.scroll = 0.0;
         this.rebuildRows();
      }).tooltip(tooltip(this.showDefaults ? "Showing built-in defaults" : "Hiding unmodified built-in defaults")).bounds(left + 255, 29, 20, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal(this.showCustom ? "X" : " "), b -> {
         this.beforeRowsChange();
         this.showCustom = !this.showCustom;
         b.setMessage(Component.literal(this.showCustom ? "X" : " "));
         b.setTooltip(tooltip(this.showCustom ? "Showing custom entries and overrides" : "Showing defaults only"));
         this.scroll = 0.0;
         this.rebuildRows();
      }).tooltip(tooltip(this.showCustom ? "Showing custom entries and overrides" : "Showing defaults only")).bounds(left + 296, 29, 20, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal(this.editDefaults ? "Lock Defaults" : "Unlock Defaults"), b -> {
         this.beforeRowsChange();
         this.editDefaults = !this.editDefaults;
         b.setMessage(Component.literal(this.editDefaults ? "Lock Defaults" : "Unlock Defaults"));
         this.rebuildRows();
      }).tooltip(tooltip("Unlock built-in rows to remove or override presets. Your changes can be reset.")).bounds(left + 326, 29, 134, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("Add More..."), b -> {
         this.beforeRowsChange();
         this.onAddEntry();
      }).bounds(left + 116, this.height - 29, 134, 20).build());
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> {
         this.beforeRowsChange();
         this.onSave();
      }).bounds(left + 267, this.height - 29, 134, 20).build());
      this.addExtraFooter(left, this.height - 29);
      this.rebuildRows();
      this.setInitialFocus(this.search);
   }

   private static Tooltip tooltip(String text) {
      return Tooltip.create(Component.literal(text));
   }

   private List<GroupedConfigListScreen.Row> filteredRows() {
      String q = this.search == null ? "" : this.search.getValue().trim().toLowerCase(Locale.ROOT);
      Map<String, List<GroupedConfigListScreen.Entry>> groups = new LinkedHashMap<>();
      List<GroupedConfigListScreen.Entry> source = new ArrayList<>(this.entries());
      source.sort(Comparator.comparing(GroupedConfigListScreen.Entry::id));

      for (GroupedConfigListScreen.Entry entry : source) {
         if (entry.customized() ? this.showCustom : this.showDefaults) {
            String ns = entry.id().contains(":") ? entry.id().substring(0, entry.id().indexOf(58)) : "minecraft";
            if (q.isEmpty() || entry.id().toLowerCase(Locale.ROOT).contains(q) || nameOf(ns).toLowerCase(Locale.ROOT).contains(q)) {
               groups.computeIfAbsent(ns, ignored -> new ArrayList<>()).add(entry);
            }
         }
      }

      List<GroupedConfigListScreen.Row> result = new ArrayList<>();
      List<String> mods = new ArrayList<>(groups.keySet());
      mods.sort((a, b) -> a.equals("minecraft") ? -1 : (b.equals("minecraft") ? 1 : nameOf(a).compareToIgnoreCase(nameOf(b))));

      for (String ns : mods) {
         result.add(new GroupedConfigListScreen.Row(ns, null, groups.get(ns).size()));
         if (this.expanded.contains(ns) || !q.isEmpty()) {
            for (GroupedConfigListScreen.Entry e : groups.get(ns)) {
               result.add(new GroupedConfigListScreen.Row(ns, e, groups.get(ns).size()));
            }
         }
      }

      return result;
   }

   protected final void refreshRows() {
      this.rebuildRows();
   }

   private void rebuildRows() {
      for (AbstractWidget widget : this.rowWidgets) {
         this.removeWidget(widget);
      }

      this.rowWidgets.clear();
      this.visible = this.filteredRows();
      this.scroll = Math.max(0.0, Math.min(this.maxScroll(), this.scroll));
      int start = (int)(this.scroll / 24.0);
      int end = Math.min(this.visible.size(), start + Math.max(1, (this.height - 85 - 44) / 24 + 2));
      int left = this.width / 2 - 230;

      for (int i = start; i < end; i++) {
         GroupedConfigListScreen.Row row = this.visible.get(i);
         int y = 85 + i * 24 - (int)this.scroll;
         if (y >= 85 && y + 20 <= this.height - 44) {
            if (row.entry() == null) {
               String ns = row.mod();
               String symbol = !this.expanded.contains(ns) && (this.search == null || this.search.getValue().isBlank()) ? "▲ " : "▼ ";
               this.addRowWidget(Button.builder(Component.literal(symbol + nameOf(ns) + " (" + row.count() + ")"), b -> {
                  this.beforeRowsChange();
                  if (!this.expanded.add(ns)) {
                     this.expanded.remove(ns);
                  }

                  this.rebuildRows();
               }).tooltip(tooltip("Expand/collapse " + nameOf(ns))).bounds(left, y, 438, 20).build());
            } else {
               this.addEntryWidgets(row.entry(), left, y);
            }
         }
      }
   }

   private double maxScroll() {
      return Math.max(0, this.visible.size() * 24 - Math.max(1, this.height - 85 - 44));
   }

   private void updateScrollFromMouse(double y) {
      int track = Math.max(1, this.height - 85 - 44);
      int thumb = Math.max(18, (int)(track * Math.min(1.0, (double)track / Math.max(track, this.visible.size() * 24))));
      this.scroll = Math.max(0.0, Math.min(this.maxScroll(), (y - 85.0 - thumb / 2.0) / Math.max(1.0, track - thumb) * this.maxScroll()));
      this.beforeRowsChange();
      this.rebuildRows();
   }

   public boolean mouseClicked(double mx, double my, int button) {
      int x = this.width / 2 - 230 + 447;
      if (button == 0 && mx >= x - 3 && mx <= x + 9 && my >= 85.0 && my <= this.height - 44 && this.maxScroll() > 0.0) {
         this.draggingScrollbar = true;
         this.updateScrollFromMouse(my);
         return true;
      } else {
         return super.mouseClicked(mx, my, button);
      }
   }

   public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
      if (this.draggingScrollbar && button == 0) {
         this.updateScrollFromMouse(my);
         return true;
      } else {
         return super.mouseDragged(mx, my, button, dx, dy);
      }
   }

   public boolean mouseReleased(double mx, double my, int button) {
      if (button == 0) {
         this.draggingScrollbar = false;
      }

      return super.mouseReleased(mx, my, button);
   }

   public boolean mouseScrolled(double x, double y, double dx, double dy) {
      if (y >= 85.0 && y < this.height - 44) {
         this.beforeRowsChange();
         this.scroll = Math.max(0.0, Math.min(this.maxScroll(), this.scroll - dy * 24.0 * 3.0));
         this.rebuildRows();
         return true;
      } else {
         return super.mouseScrolled(x, y, dx, dy);
      }
   }

   public void render(GuiGraphics g, int mx, int my, float pt) {
      super.render(g, mx, my, pt);
      int left = this.width / 2 - 230;
      g.drawCenteredString(this.font, this.title, this.width / 2, 12, 16777215);
      g.drawString(this.font, "I", left + 203, 35, 12303291, false);
      g.drawString(this.font, "D", left + 244, 35, 12303291, false);
      g.drawString(this.font, "C", left + 285, 35, 12303291, false);
      g.drawString(this.font, "I: installed   D: defaults   C: custom   |   Yellow: default   Green: customized", left, 54, 11184810, false);
      g.drawString(this.font, this.helpText(), left, 67, 11184810, false);
      int start = (int)(this.scroll / 24.0);
      int end = Math.min(this.visible.size(), start + Math.max(1, (this.height - 85 - 44) / 24 + 2));

      for (int i = start; i < end; i++) {
         GroupedConfigListScreen.Row row = this.visible.get(i);
         int y = 85 + i * 24 - (int)this.scroll;
         if (y >= 85 && y + 20 <= this.height - 44 && row.entry() != null) {
            GroupedConfigListScreen.Entry e = row.entry();
            g.fill(left, y, left + 297, y + 20, e.customized() ? 1613770800 : -2141171680);
            g.drawString(this.font, this.font.plainSubstrByWidth(e.id(), 276), left + 7, y + 6, e.customized() ? 8969608 : 16768341, false);
         }
      }

      int track = Math.max(1, this.height - 85 - 44);
      int x = left + 447;
      g.fill(x, 85, x + 6, 85 + track, 1614823488);
      int thumb = Math.max(18, (int)(track * Math.min(1.0, (double)track / Math.max(track, this.visible.size() * 24))));
      int y = 85 + (this.maxScroll() <= 0.0 ? 0 : (int)((track - thumb) * this.scroll / this.maxScroll()));
      g.fill(x, y, x + 6, Math.min(85 + track, y + thumb), -4144960);
      if (this.visible.isEmpty()) {
         g.drawCenteredString(this.font, "No matching entries", this.width / 2, 95, 11184810);
      }
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   protected record Entry(String id, boolean builtin, boolean customized) {
   }

   private record Row(String mod, GroupedConfigListScreen.Entry entry, int count) {
   }
}
