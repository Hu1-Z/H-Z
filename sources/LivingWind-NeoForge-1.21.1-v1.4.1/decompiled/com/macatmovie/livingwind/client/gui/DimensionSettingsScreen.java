package com.macatmovie.livingwind.client.gui;

import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import com.macatmovie.livingwind.wind.WindDimensionSettings;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;

public final class DimensionSettingsScreen extends Screen {
   private final Screen parent;
   private final Map<String, WindDimensionSettings.Mode> overrides = new LinkedHashMap<>();
   private final List<String> known = new ArrayList<>();
   private final List<String> matches = new ArrayList<>();
   private final List<Button> dynamicButtons = new ArrayList<>();
   private WindDimensionSettings.Mode fallback;
   private EditBox input;
   private Button fallbackButton;
   private Button installedButton;
   private int left;
   private int panelWidth;
   private double scroll;
   private boolean installedOnly = true;
   private boolean draggingScrollbar;
   private String completion;

   public DimensionSettingsScreen(Screen parent) {
      super(Component.literal("Dimension Settings"));
      this.parent = parent;
      this.fallback = (WindDimensionSettings.Mode)WindConfig.DEFAULT_DIMENSION_MODE.get();

      for (String raw : (List)WindConfig.DIMENSION_BLACKLIST.get()) {
         String id = raw.trim().toLowerCase(Locale.ROOT);
         if (WindDimensionBlacklist.validId(id)) {
            this.overrides.put(id, WindDimensionSettings.Mode.DISABLED);
         }
      }

      for (String entry : (List)WindConfig.DIMENSION_MODES.get()) {
         if (WindDimensionSettings.validEntry(entry)) {
            int eq = entry.lastIndexOf(61);
            this.overrides
               .put(
                  entry.substring(0, eq).trim().toLowerCase(Locale.ROOT),
                  WindDimensionSettings.Mode.valueOf(entry.substring(eq + 1).trim().toUpperCase(Locale.ROOT))
               );
         }
      }
   }

   private Map<String, WindDimensionSettings.Mode> defaults() {
      Map<String, WindDimensionSettings.Mode> builtins = new LinkedHashMap<>();
      builtins.put("minecraft:overworld", this.fallback);
      builtins.put("minecraft:the_nether", WindDimensionSettings.legacyNetherMode());
      builtins.put("minecraft:the_end", WindDimensionSettings.legacyEndMode());
      WindDimensionSettings.BUILTIN_MOD_MODES.entrySet().stream().sorted(Entry.comparingByKey()).forEach(e -> builtins.put(e.getKey(), e.getValue()));
      return builtins;
   }

   private boolean isInstalled(String id) {
      String namespace = id.substring(0, id.indexOf(58));
      return "minecraft".equals(namespace) || ModList.get().isLoaded(namespace);
   }

   protected void init() {
      this.panelWidth = Math.min(460, this.width - 32);
      this.left = (this.width - this.panelWidth) / 2;
      this.known.clear();
      if (this.minecraft.getConnection() != null) {
         this.minecraft.getConnection().levels().forEach(key -> this.known.add(key.location().toString()));
      }

      this.known.sort(Comparator.naturalOrder());
      this.input = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.left, 37, this.panelWidth - 75, 20, Component.literal("Dimension ID")));
      this.input.setMaxLength(160);
      this.input.setHint(Component.literal("modid:dimension"));
      this.input.setResponder(v -> this.updateSuggestions());
      this.addRenderableWidget(Button.builder(Component.literal("Add"), b -> this.addInput()).bounds(this.left + this.panelWidth - 70, 37, 70, 20).build());
      this.fallbackButton = (Button)this.addRenderableWidget(
         Button.builder(Component.literal(this.fallback.name()), b -> {
               this.fallback = next(this.fallback);
               this.fallbackButton.setMessage(Component.literal(this.fallback.name()));
               this.rebuildRows();
            })
            .bounds(this.left + this.panelWidth - 145, 175, 145, 20)
            .tooltip(Tooltip.create(Component.literal("Wind behavior for dimensions without a custom mode or built-in preset.")))
            .build()
      );
      this.installedButton = (Button)this.addRenderableWidget(Button.builder(Component.literal(this.installedOnly ? "Installed Only" : "All"), b -> {
         this.installedOnly = !this.installedOnly;
         b.setMessage(Component.literal(this.installedOnly ? "Installed Only" : "All"));
         b.setTooltip(this.installedTooltip());
         this.scroll = 0.0;
         this.rebuildRows();
      }).tooltip(this.installedTooltip()).bounds(this.left + this.panelWidth - 118, 201, 118, 20).build());
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.save()).bounds(this.width / 2 - 75, this.height - 28, 150, 20).build());
      this.updateSuggestions();
      this.setInitialFocus(this.input);
   }

   private Tooltip installedTooltip() {
      return Tooltip.create(
         Component.literal(
            this.installedOnly
               ? "Showing only installed built-in presets; custom dimensions stay visible"
               : "Showing every dimension entry, including presets for uninstalled mods"
         )
      );
   }

   private static WindDimensionSettings.Mode next(WindDimensionSettings.Mode old) {
      WindDimensionSettings.Mode[] modes = WindDimensionSettings.Mode.values();
      return modes[(old.ordinal() + 1) % modes.length];
   }

   private void addInput() {
      String id = this.input.getValue().trim().toLowerCase(Locale.ROOT);
      if (WindDimensionBlacklist.validId(id)) {
         this.add(id);
      }
   }

   private void add(String id) {
      if (!this.defaults().containsKey(id)) {
         this.overrides.putIfAbsent(id, this.fallback);
      }

      this.input.setValue("");
      this.scroll = 0.0;
      this.updateSuggestions();
   }

   private void updateSuggestions() {
      if (this.input != null) {
         this.matches.clear();
         String query = this.input.getValue().trim().toLowerCase(Locale.ROOT);

         for (String id : this.known) {
            if (!this.defaults().containsKey(id) && !this.overrides.containsKey(id) && (query.isEmpty() || id.startsWith(query))) {
               this.matches.add(id);
            }
         }

         for (String id : this.known) {
            if (!this.defaults().containsKey(id) && !this.overrides.containsKey(id) && !id.startsWith(query) && id.contains(query)) {
               this.matches.add(id);
            }
         }

         this.completion = null;

         for (String id : this.matches) {
            if (!query.isEmpty() && id.startsWith(query) && id.length() > query.length()) {
               this.completion = id;
               break;
            }
         }

         this.input.setSuggestion(this.completion == null ? null : this.completion.substring(Math.min(query.length(), this.completion.length())));
         this.rebuildRows();
      }
   }

   private List<String> sortedIds() {
      Map<String, WindDimensionSettings.Mode> defaults = this.defaults();
      List<String> ids = new ArrayList<>();

      for (String id : defaults.keySet()) {
         if (!this.installedOnly || this.isInstalled(id) || this.overrides.containsKey(id)) {
            ids.add(id);
         }
      }

      List<String> customs = new ArrayList<>(this.overrides.keySet());
      customs.removeAll(defaults.keySet());
      customs.sort(Comparator.naturalOrder());
      ids.addAll(customs);
      return ids;
   }

   private WindDimensionSettings.Mode value(String id) {
      return this.overrides.getOrDefault(id, this.defaults().getOrDefault(id, this.fallback));
   }

   private void rebuildRows() {
      for (Button b : this.dynamicButtons) {
         this.removeWidget(b);
      }

      this.dynamicButtons.clear();

      for (int i = 0; i < Math.min(4, this.matches.size()); i++) {
         String id = this.matches.get(i);
         this.dynamicButtons
            .add(
               (Button)this.addRenderableWidget(
                  Button.builder(Component.literal(id), b -> this.add(id)).bounds(this.left, 81 + i * 21, this.panelWidth, 20).build()
               )
            );
      }

      List<String> ids = this.sortedIds();
      this.scroll = Math.max(0.0, Math.min(this.maxScroll(), this.scroll));
      int start = (int)(this.scroll / 24.0);
      int visible = Math.max(0, (this.height - 267) / 24);

      for (int i = start; i < Math.min(ids.size(), start + visible + 2); i++) {
         String id = ids.get(i);
         int y = 223 + i * 24 - (int)this.scroll;
         if (y >= 221 && y + 20 <= this.height - 38) {
            Button modeButton = Button.builder(Component.literal(this.value(id).name()), b -> {
                  WindDimensionSettings.Mode changed = next(this.value(id));
                  if (this.defaults().containsKey(id) && changed == this.defaults().get(id)) {
                     this.overrides.remove(id);
                  } else {
                     this.overrides.put(id, changed);
                  }

                  b.setMessage(Component.literal(changed.name()));
               })
               .tooltip(Tooltip.create(Component.literal("Click to cycle wind mode; edited entries are saved as custom overrides.")))
               .bounds(this.left + this.panelWidth - 165, y, 134, 20)
               .build();
            this.dynamicButtons.add((Button)this.addRenderableWidget(modeButton));
            OnPress reset = b -> {
               this.overrides.remove(id);
               this.scroll = Math.max(0.0, Math.min(this.maxScroll(), this.scroll));
               this.updateSuggestions();
            };
            this.dynamicButtons
               .add(
                  (Button)this.addRenderableWidget(
                     this.defaults().containsKey(id)
                        ? new RestoreDefaultButton(this.left + this.panelWidth - 25, y, 23, 20, reset, "Restore built-in wind mode")
                        : Button.builder(Component.literal("×"), reset)
                           .tooltip(Tooltip.create(Component.literal("Remove custom dimension")))
                           .bounds(this.left + this.panelWidth - 25, y, 23, 20)
                           .build()
                  )
               );
         }
      }
   }

   private double maxScroll() {
      return Math.max(0, this.sortedIds().size() * 24 - Math.max(1, this.height - 267));
   }

   private void save() {
      List<String> encoded = new ArrayList<>();

      for (Entry<String, WindDimensionSettings.Mode> e : this.overrides.entrySet()) {
         WindDimensionSettings.Mode builtin = this.defaults().get(e.getKey());
         if (builtin != e.getValue()) {
            encoded.add(e.getKey() + "=" + e.getValue().name());
         }
      }

      WindConfig.DIMENSION_MODES.set(encoded);
      WindConfig.DIMENSION_MODES.save();
      WindConfig.DEFAULT_DIMENSION_MODE.set(this.fallback);
      WindConfig.DEFAULT_DIMENSION_MODE.save();
      WindConfig.DIMENSION_BLACKLIST.set(List.of());
      WindConfig.DIMENSION_BLACKLIST.save();
      this.minecraft.setScreen(this.parent);
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   public boolean keyPressed(int key, int scanCode, int modifiers) {
      if (key == 258 && this.completion != null && this.input.isFocused()) {
         this.input.setValue(this.completion);
         return true;
      } else if (key == 257 && this.input.isFocused()) {
         this.addInput();
         return true;
      } else {
         return super.keyPressed(key, scanCode, modifiers);
      }
   }

   public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
      if (y >= 221.0 && y < this.height - 38) {
         this.scroll = Math.max(0.0, Math.min(this.maxScroll(), this.scroll - vertical * 48.0));
         this.rebuildRows();
         return true;
      } else {
         return super.mouseScrolled(x, y, horizontal, vertical);
      }
   }

   private void scrollTo(double y) {
      int track = Math.max(1, this.height - 259);
      int thumb = Math.max(18, (int)(track * Math.min(1.0, (double)track / Math.max(track, this.sortedIds().size() * 24))));
      this.scroll = Math.max(0.0, Math.min(this.maxScroll(), (y - 221.0 - thumb / 2.0) / Math.max(1.0, track - thumb) * this.maxScroll()));
      this.rebuildRows();
   }

   public boolean mouseClicked(double x, double y, int button) {
      int bx = this.left + this.panelWidth + 5;
      if (button == 0 && x >= bx - 3 && x < bx + 10 && y >= 221.0 && y < this.height - 38 && this.maxScroll() > 0.0) {
         this.draggingScrollbar = true;
         this.scrollTo(y);
         return true;
      } else {
         return super.mouseClicked(x, y, button);
      }
   }

   public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
      if (this.draggingScrollbar && button == 0) {
         this.scrollTo(y);
         return true;
      } else {
         return super.mouseDragged(x, y, button, dx, dy);
      }
   }

   public boolean mouseReleased(double x, double y, int button) {
      if (button == 0) {
         this.draggingScrollbar = false;
      }

      return super.mouseReleased(x, y, button);
   }

   public void render(GuiGraphics g, int mx, int my, float pt) {
      super.render(g, mx, my, pt);
      g.drawCenteredString(this.font, this.title, this.width / 2, 13, 16777215);
      g.drawString(this.font, "Search server dimensions or enter an ID", this.left, 65, 11184810, false);
      if (this.matches.isEmpty()) {
         g.drawString(this.font, "No matching dimensions; manual IDs are accepted.", this.left, 87, 11184810, false);
      }

      g.drawString(this.font, "Default Wind Mode:", this.left, 181, 14737632, false);
      g.drawString(this.font, "Dimension modes (yellow = default, green = edited):", this.left, 207, 16777215, false);
      List<String> ids = this.sortedIds();

      for (int i = (int)(this.scroll / 24.0); i < ids.size(); i++) {
         int y = 223 + i * 24 - (int)this.scroll;
         if (y >= 221 && y + 20 <= this.height - 38) {
            String id = ids.get(i);
            boolean modified = this.overrides.containsKey(id);
            g.fill(this.left, y, this.left + this.panelWidth - 170, y + 20, modified ? 1613770800 : -2141171680);
            g.drawString(this.font, this.font.plainSubstrByWidth(id, this.panelWidth - 184), this.left + 6, y + 6, modified ? 8969608 : 16768341, false);
         }
      }

      int track = Math.max(1, this.height - 259);
      int x = this.left + this.panelWidth + 5;
      g.fill(x, 221, x + 6, 221 + track, 1614823488);
      int thumb = Math.max(18, (int)(track * Math.min(1.0, (double)track / Math.max(track, ids.size() * 24))));
      int sy = 221 + (this.maxScroll() == 0.0 ? 0 : (int)((track - thumb) * this.scroll / this.maxScroll()));
      g.fill(x, sy, x + 6, Math.min(221 + track, sy + thumb), -4144960);
   }
}
