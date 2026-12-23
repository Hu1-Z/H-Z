package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.BlockIndexManager;
import com.vinlanx.explosionoverhaul.ExplosionOverhaul;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.ObjectSelectionList.Entry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class BlacklistScreen extends Screen {
   private static final int NAV_WIDTH = 160;
   private static final int PADDING = 12;
   private static final int HEADER_HEIGHT = 48;
   private static final int FOOTER_HEIGHT = 64;
   private static final int SEARCH_WIDTH = 200;
   private static final int INPUT_WIDTH = 240;
   private static final int BUTTON_HEIGHT = 20;
   private static final int SPACING = 4;
   private final Screen parent;
   private BlacklistScreen.BlacklistList widget;
   private EditBox inputField;
   private Button addButton;
   private EditBox searchField;
   private Button backButton;
   private Button resetButton;
   private Button infoButton;
   private CycleButton<Boolean> defaultToggle;
   private final LinkedHashSet<String> persistedEntries = new LinkedHashSet<>();
   private final Map<String, ExplosionOverhaul.ExplosionSourceMode> persistedSourceModes = new HashMap<>();
   private final Set<String> defaultEntries = new LinkedHashSet<>();
   private boolean showDefaults = false;
   private final EnumMap<BlacklistScreen.BlacklistCategory, Button> categoryButtons = new EnumMap<>(BlacklistScreen.BlacklistCategory.class);
   private BlacklistScreen.BlacklistCategory currentCategory = BlacklistScreen.BlacklistCategory.EXPLOSION;
   private List<String> suggestions = Collections.emptyList();
   private List<String> registryCache = new ArrayList<>();

   public BlacklistScreen(Screen parent) {
      super(Component.translatable("title.explosionoverhaul.blacklist"));
      this.parent = parent;
   }

   protected void init() {
      this.categoryButtons.clear();
      this.setupLayout();
      this.addNavigation();
      this.addTopControls();
      this.addInputArea();
      this.updateCache();
      this.loadCurrentCategoryEntries();
   }

   private void setupLayout() {
      int listTop = 48;
      int listBottom = this.height - 64;
      int listWidth = this.width - 160 - 24;
      int listLeft = 172;
      this.widget = new BlacklistScreen.BlacklistList(this.minecraft, listWidth, listBottom - listTop, listTop, listBottom, 24);
      this.widget.setX(listLeft);
      this.addRenderableWidget(this.widget);
   }

   private void addNavigation() {
      int buttonY = 48;

      for (BlacklistScreen.BlacklistCategory category : BlacklistScreen.BlacklistCategory.values()) {
         Button button = Button.builder(this.formatCategoryLabel(category), b -> this.selectCategory(category))
            .pos(12, buttonY)
            .size(160, 20)
            .tooltip(Tooltip.create(Component.translatable(category.getTooltipKey())))
            .build();
         this.categoryButtons.put(category, button);
         this.addRenderableWidget(button);
         buttonY += 24;
      }
   }

   private void addTopControls() {
      int listLeft = 172;
      this.backButton = Button.builder(Component.translatable("gui.back"), b -> this.onClose()).pos(12, 12).size(80, 20).build();
      this.addRenderableWidget(this.backButton);
      this.searchField = new EditBox(this.font, listLeft, 26, 200, 18, Component.empty());
      this.searchField.setHint(Component.translatable("option.explosionoverhaul.blacklist_search"));
      this.searchField.setResponder(s -> this.refreshList());
      this.addRenderableWidget(this.searchField);
      this.resetButton = Button.builder(Component.translatable("option.explosionoverhaul.reset_list"), this::onResetClicked)
         .pos(this.width - 250, 12)
         .size(60, 20)
         .tooltip(Tooltip.create(Component.translatable("tooltip.explosionoverhaul.reset_list")))
         .build();
      this.addRenderableWidget(this.resetButton);
      this.defaultToggle = CycleButton.onOffBuilder(this.showDefaults)
         .withTooltip(value -> Tooltip.create(Component.translatable("tooltip.explosionoverhaul.show_defaults")))
         .create(this.width - 180, 12, 168, 20, Component.translatable("option.explosionoverhaul.show_defaults"), (btn, value) -> {
            this.showDefaults = value;
            this.refreshList();
         });
      this.addRenderableWidget(this.defaultToggle);
   }

   private void addInputArea() {
      int y = this.height - 28;
      this.inputField = new EditBox(this.font, (this.width - 240) / 2, y, 240, 18, Component.empty());
      this.inputField.setMaxLength(128);
      this.inputField.setHint(Component.translatable("option.explosionoverhaul.blacklist_input"));
      this.inputField.setResponder(this::updateSuggestions);
      this.addRenderableWidget(this.inputField);
      this.addButton = Button.builder(Component.translatable("option.explosionoverhaul.blacklist_add"), b -> this.addCurrentInput())
         .pos(this.inputField.getX() + 240 + 8, this.inputField.getY() - 1)
         .size(80, 20)
         .build();
      this.addRenderableWidget(this.addButton);
      this.infoButton = Button.builder(Component.translatable("option.explosionoverhaul.blacklist_info"), b -> {})
         .pos(this.addButton.getX() + 80 + 4, this.addButton.getY())
         .size(40, 20)
         .tooltip(Tooltip.create(Component.translatable("tooltip.explosionoverhaul.blacklist_info")))
         .build();
      this.infoButton.visible = this.currentCategory == BlacklistScreen.BlacklistCategory.SOURCES;
      this.addRenderableWidget(this.infoButton);
   }

   private void onResetClicked(Button b) {
      if (hasShiftDown()) {
         List<String> defaults = this.currentCategory.loadDefaults();
         this.currentCategory.saveEntries(defaults);
         this.persistedEntries.clear();
         this.persistedEntries.addAll(defaults);
         if (this.currentCategory == BlacklistScreen.BlacklistCategory.SOURCES) {
            this.persistedSourceModes.clear();
            this.save();
         }

         this.refreshList();
         this.displayStatus(Component.translatable("message.explosionoverhaul.list_reset"));
      }
   }

   private void updateCache() {
      Set<String> uniqueRegistry = new LinkedHashSet<>();
      if (this.currentCategory == BlacklistScreen.BlacklistCategory.SOURCES) {
         uniqueRegistry.add("generic");
         BuiltInRegistries.ENTITY_TYPE.keySet().stream().map(ResourceLocation::toString).forEach(uniqueRegistry::add);
         BuiltInRegistries.BLOCK.keySet().stream().map(ResourceLocation::toString).forEach(uniqueRegistry::add);
         BuiltInRegistries.ITEM.keySet().stream().map(ResourceLocation::toString).forEach(uniqueRegistry::add);
      } else {
         BuiltInRegistries.BLOCK.keySet().stream().map(ResourceLocation::toString).forEach(uniqueRegistry::add);
      }

      this.registryCache = new ArrayList<>(uniqueRegistry);
   }

   private void loadCurrentCategoryEntries() {
      this.persistedEntries.clear();
      this.persistedEntries.addAll(this.currentCategory.loadEntries());
      if (this.currentCategory == BlacklistScreen.BlacklistCategory.SOURCES) {
         this.persistedSourceModes.clear();
         this.persistedSourceModes.putAll(ExplosionOverhaul.getSourceModes());
      }

      this.defaultEntries.clear();
      this.defaultEntries.addAll(this.currentCategory.loadDefaults());
      this.refreshList();
   }

   private void selectCategory(BlacklistScreen.BlacklistCategory category) {
      if (this.currentCategory != category) {
         this.currentCategory = category;
         this.updateCache();
         this.loadCurrentCategoryEntries();
         this.updateCategoryButtons();
         if (this.infoButton != null) {
            this.infoButton.visible = this.currentCategory == BlacklistScreen.BlacklistCategory.SOURCES;
         }

         if (this.inputField != null) {
            this.inputField.setValue("");
            this.updateSuggestions("");
            this.inputField
               .setHint(
                  Component.translatable(
                     this.currentCategory == BlacklistScreen.BlacklistCategory.SOURCES
                        ? "option.explosionoverhaul.blacklist_input_entities"
                        : "option.explosionoverhaul.blacklist_input"
                  )
               );
         }
      }
   }

   private void updateCategoryButtons() {
      this.categoryButtons.forEach((category, button) -> button.setMessage(this.formatCategoryLabel(category)));
   }

   private Component formatCategoryLabel(BlacklistScreen.BlacklistCategory category) {
      Component label = Component.translatable(category.getLabelKey());
      return (Component)(category == this.currentCategory ? Component.literal("▶ ").append(label) : label);
   }

   private void refreshList() {
      String query = this.searchField == null ? "" : this.searchField.getValue().trim().toLowerCase(Locale.ROOT);
      boolean hasQuery = !query.isEmpty();
      List<BlacklistScreen.BlacklistEntry> entries = new ArrayList<>();

      for (String id : this.persistedEntries) {
         boolean isDefault = this.defaultEntries.contains(id);
         if ((hasQuery || this.showDefaults || !isDefault) && (!hasQuery || id.toLowerCase(Locale.ROOT).contains(query))) {
            entries.add(new BlacklistScreen.BlacklistEntry(id, isDefault));
         }
      }

      this.widget.rebuild(entries);
   }

   private void addCurrentInput() {
      String raw = this.inputField.getValue().trim().toLowerCase(Locale.ROOT);
      if (!raw.isEmpty()) {
         String normalized;
         if (raw.equals("generic")) {
            normalized = "generic";
         } else {
            ResourceLocation id = ResourceLocation.tryParse(raw.contains(":") ? raw : "minecraft:" + raw);
            if (id == null) {
               this.displayStatus(Component.translatable("message.explosionoverhaul.invalid_id"));
               return;
            }

            normalized = id.toString();
         }

         if (!this.persistedEntries.add(normalized)) {
            this.displayStatus(Component.translatable("message.explosionoverhaul.duplicate_entry"));
         } else {
            if (this.currentCategory == BlacklistScreen.BlacklistCategory.SOURCES) {
               this.persistedSourceModes.put(normalized, ExplosionOverhaul.ExplosionSourceMode.DEFAULT);
            }

            this.save();
            this.inputField.setValue("");
            this.updateSuggestions("");
            this.refreshList();
         }
      }
   }

   private void removeEntry(String id) {
      if (this.persistedEntries.remove(id)) {
         if (this.currentCategory == BlacklistScreen.BlacklistCategory.SOURCES) {
            this.persistedSourceModes.remove(id);
         }

         this.save();
         this.refreshList();
      }
   }

   private void save() {
      if (this.currentCategory == BlacklistScreen.BlacklistCategory.SOURCES) {
         Map<String, ExplosionOverhaul.ExplosionSourceMode> toSave = new HashMap<>();

         for (String id : this.persistedEntries) {
            toSave.put(id, this.persistedSourceModes.getOrDefault(id, ExplosionOverhaul.ExplosionSourceMode.DEFAULT));
         }

         ExplosionOverhaul.setSourceModes(toSave);
      } else {
         this.currentCategory.saveEntries(new ArrayList<>(this.persistedEntries));
      }
   }

   private void updateSuggestions(String current) {
      String query = current.trim().toLowerCase(Locale.ROOT);
      if (query.isEmpty()) {
         this.suggestions = Collections.emptyList();
      } else {
         this.suggestions = this.registryCache.stream().filter(name -> name.startsWith(query)).limit(12L).collect(Collectors.toList());
      }
   }

   private void displayStatus(Component message) {
      if (this.minecraft != null && this.minecraft.gui != null) {
         this.minecraft.gui.setOverlayMessage(message, false);
      }
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.inputField.isFocused() || keyCode != 257 && keyCode != 335) {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }

      this.addCurrentInput();
      return true;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      this.renderBackground(graphics, mouseX, mouseY, delta);
      graphics.drawString(this.font, this.title, this.width / 2 - this.font.width(this.title) / 2, 16, 16777215, false);
      this.widget.render(graphics, mouseX, mouseY, delta);
      super.render(graphics, mouseX, mouseY, delta);
      this.inputField.render(graphics, mouseX, mouseY, delta);
      this.renderSuggestions(graphics, mouseX, mouseY);
   }

   private void renderSuggestions(GuiGraphics graphics, int mouseX, int mouseY) {
      if (!this.suggestions.isEmpty() && this.inputField.isFocused()) {
         int x = this.inputField.getX();
         int y = this.inputField.getY() - this.suggestions.size() * 12 - 4;
         int width = this.inputField.getWidth();
         int line = 0;

         for (String s : this.suggestions) {
            int yy = y + line * 12;
            graphics.fill(x, yy, x + width, yy + 12, -1442840576);
            graphics.drawString(this.font, s, x + 4, yy + 2, 14737632, false);
            line++;
         }
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.inputField.isFocused() && !this.suggestions.isEmpty()) {
         int x = this.inputField.getX();
         int y = this.inputField.getY() - this.suggestions.size() * 12 - 4;
         int width = this.inputField.getWidth();

         for (int i = 0; i < this.suggestions.size(); i++) {
            int yy = y + i * 12;
            if (mouseX >= x && mouseX <= x + width && mouseY >= yy && mouseY <= yy + 12) {
               this.inputField.setValue(this.suggestions.get(i));
               this.inputField.setCursorPosition(this.inputField.getValue().length());
               this.updateSuggestions(this.inputField.getValue());
               return true;
            }
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public void onClose() {
      this.save();
      this.minecraft.setScreen(this.parent);
   }

   private enum BlacklistCategory {
      EXPLOSION(
         "option.explosionoverhaul.blacklist_category_explosion",
         "tooltip.explosionoverhaul.blacklist_category_explosion",
         ExplosionOverhaul::getExplosionBlacklistList,
         ExplosionOverhaul::getDefaultExplosionBlacklist,
         ExplosionOverhaul::setExplosionBlacklistFromList
      ),
      GLASS(
         "option.explosionoverhaul.blacklist_category_glass",
         "tooltip.explosionoverhaul.blacklist_category_glass",
         BlockIndexManager::getReinforcedGlassBlacklist,
         BlockIndexManager::getDefaultReinforcedGlassBlacklist,
         BlockIndexManager::setReinforcedGlassBlacklistFromList
      ),
      SOURCES(
         "option.explosionoverhaul.blacklist_category_sources",
         "tooltip.explosionoverhaul.blacklist_category_sources",
         () -> new ArrayList<>(ExplosionOverhaul.getSourceModes().keySet()),
         ArrayList::new,
         list -> {}
      );

      private final String labelKey;
      private final String tooltipKey;
      private final Supplier<List<String>> entriesSupplier;
      private final Supplier<List<String>> defaultsSupplier;
      private final Consumer<List<String>> saveAction;

      BlacklistCategory(
         String labelKey, String tooltipKey, Supplier<List<String>> entriesSupplier, Supplier<List<String>> defaultsSupplier, Consumer<List<String>> saveAction
      ) {
         this.labelKey = labelKey;
         this.tooltipKey = tooltipKey;
         this.entriesSupplier = entriesSupplier;
         this.defaultsSupplier = defaultsSupplier;
         this.saveAction = saveAction;
      }

      String getLabelKey() {
         return this.labelKey;
      }

      String getTooltipKey() {
         return this.tooltipKey;
      }

      List<String> loadEntries() {
         return this.entriesSupplier.get();
      }

      List<String> loadDefaults() {
         return this.defaultsSupplier.get();
      }

      void saveEntries(List<String> entries) {
         this.saveAction.accept(entries);
      }
   }

   private class BlacklistEntry extends Entry<BlacklistScreen.BlacklistEntry> {
      private final String id;
      private final boolean isDefault;
      private final Button removeButton;
      private CycleButton<ExplosionOverhaul.ExplosionSourceMode> modeButton;
      private ItemStack icon;
      private int lastX;
      private int lastY;
      private int lastRowWidth;
      private int lastRowHeight;

      BlacklistEntry(String id, boolean isDefault) {
         this.id = id;
         this.isDefault = isDefault;
         if (BlacklistScreen.this.currentCategory == BlacklistScreen.BlacklistCategory.SOURCES) {
            if (id.equals("generic")) {
               this.icon = new ItemStack(Items.TNT);
            } else {
               ResourceLocation rl = ResourceLocation.tryParse(id);
               ItemStack stack = ItemStack.EMPTY;
               if (rl != null) {
                  stack = new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(rl));
                  if (stack.isEmpty()) {
                     stack = new ItemStack(
                        (ItemLike)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(rl.getNamespace(), rl.getPath() + "_spawn_egg"))
                     );
                  }

                  if (stack.isEmpty()) {
                     Block b = (Block)BuiltInRegistries.BLOCK.get(rl);
                     if (b != Blocks.AIR) {
                        stack = new ItemStack(b.asItem());
                     }
                  }
               }

               this.icon = stack.isEmpty() ? new ItemStack(Items.TNT) : stack;
            }

            ExplosionOverhaul.ExplosionSourceMode currentMode = BlacklistScreen.this.persistedSourceModes
               .getOrDefault(id, ExplosionOverhaul.ExplosionSourceMode.DEFAULT);
            String entryId = id;
            this.modeButton = CycleButton.builder(m -> Component.translatable("option.explosionoverhaul.sourcemode_" + m.name().toLowerCase(Locale.ROOT)))
               .withValues(ExplosionOverhaul.ExplosionSourceMode.values())
               .withInitialValue(currentMode)
               .withTooltip(m -> Tooltip.create(Component.translatable("tooltip.explosionoverhaul.sourcemode_" + m.name().toLowerCase(Locale.ROOT))))
               .create(0, 0, 150, 20, Component.empty(), (btn, value) -> {
                  BlacklistScreen.this.persistedSourceModes.put(entryId, value);
                  BlacklistScreen.this.save();
               });
         } else {
            Block block = (Block)BuiltInRegistries.BLOCK.get(ResourceLocation.tryParse(id));
            ItemStack stack = block != null && block != Blocks.AIR ? new ItemStack(block.asItem()) : ItemStack.EMPTY;
            if (stack.isEmpty()) {
               stack = new ItemStack(Items.BARRIER);
            }

            this.icon = stack;
         }

         this.removeButton = Button.builder(Component.literal("✕"), bx -> BlacklistScreen.this.removeEntry(this.id)).pos(0, 0).size(20, 20).build();
      }

      public Component getNarration() {
         return Component.literal(this.id);
      }

      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         if (this.modeButton != null && this.modeButton.mouseClicked(mouseX, mouseY, button)) {
            return true;
         } else {
            int btnX = this.lastX + this.lastRowWidth - 26;
            int btnY = this.lastY + (this.lastRowHeight - 20) / 2;
            if (mouseX >= btnX && mouseX <= btnX + 20 && mouseY >= btnY && mouseY <= btnY + 20) {
               BlacklistScreen.this.removeEntry(this.id);
               return true;
            } else {
               return super.mouseClicked(mouseX, mouseY, button);
            }
         }
      }

      public void render(GuiGraphics graphics, int index, int y, int x, int rowWidth, int rowHeight, int mouseX, int mouseY, boolean hovered, float delta) {
         this.lastX = x;
         this.lastY = y;
         this.lastRowWidth = rowWidth;
         this.lastRowHeight = rowHeight;
         int iconX = x + 6;
         int iconY = y + (rowHeight - 16) / 2;

         try {
            graphics.renderItem(this.icon, iconX, iconY);
         } catch (Throwable t) {
            this.icon = new ItemStack(Items.BARRIER);
            graphics.renderItem(this.icon, iconX, iconY);
         }

         int textX = iconX + 22;
         int color = this.isDefault ? -5197648 : -1;
         graphics.drawString(BlacklistScreen.this.font, this.id, textX, y + (rowHeight - 8) / 2, color, false);
         if (this.modeButton != null) {
            int modeX = x + rowWidth - 180;
            this.modeButton.setPosition(modeX, y + (rowHeight - 20) / 2);
            this.modeButton.render(graphics, mouseX, mouseY, delta);
         }

         int btnX = x + rowWidth - 26;
         this.removeButton.setPosition(btnX, y + (rowHeight - 20) / 2);
         this.removeButton.render(graphics, mouseX, mouseY, delta);
      }
   }

   private class BlacklistList extends ObjectSelectionList<BlacklistScreen.BlacklistEntry> {
      public BlacklistList(Minecraft mc, int width, int height, int top, int bottom, int itemHeight) {
         super(mc, width, height, top, itemHeight);
      }

      void rebuild(List<BlacklistScreen.BlacklistEntry> entries) {
         this.replaceEntries(entries);
      }

      public int getRowWidth() {
         return this.width - 12;
      }

      protected int scrollBarX() {
         return this.getRowLeft() + this.getRowWidth();
      }

      public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
         return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }
   }
}
