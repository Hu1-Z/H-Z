package com.concorddeco.client;

import com.concorddeco.client.workbench.BlockPreview;
import com.concorddeco.client.workbench.Catalog;
import com.concorddeco.init.Category;
import com.concorddeco.init.ModBlocks;
import com.concorddeco.menu.WorkbenchMenu;
import com.concorddeco.network.WorkbenchNetwork;
import com.concorddeco.platform.Ids;
import com.concorddeco.platform.Recipes;
import com.concorddeco.recipe.ModRecipes;
import com.concorddeco.util.RecipeMatcher;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;

public class WorkbenchScreen extends AbstractContainerScreen<WorkbenchMenu> {
   private static final int WIDTH = 352;
   private static final int HEIGHT = 232;
   private static final ResourceLocation CRAFTING_TABLE = Ids.parse("textures/gui/container/crafting_table.png");
   private static final ResourceLocation CREATIVE_TABS = Ids.parse("textures/gui/container/creative_inventory/tabs.png");
   private static final int TAB_WIDTH = 26;
   private static final int TAB_HEIGHT = 32;
   private static final int TAB_SPACING = 27;
   private static final int LIST_LEFT = 8;
   private static final int LIST_TOP = 36;
   private static final int LIST_WIDTH = 108;
   private static final int ROW_HEIGHT = 18;
   private static final int ROWS = 10;
   private static final int SCROLLBAR_LEFT = 119;
   private static final int SCROLLER_WIDTH = 12;
   private static final int SCROLLER_HEIGHT = 15;
   private static final int RIGHT = 142;
   private static final int PREVIEW_TOP = 34;
   private static final int PREVIEW_RIGHT = 232;
   private static final int PREVIEW_BOTTOM = 132;
   private static final int GRID_LEFT = 238;
   private static final int GRID_TOP = 38;
   private static final int RESULT_LEFT = 318;
   private static final int RESULT_TOP = 52;
   private static final int BUTTON_TOP = 118;
   private static final int LABEL = 4210752;
   private static final int PANEL = -3750202;
   private static final int SLOT = -7631989;
   private static final int SHADOW = -13158601;
   private static final int LIGHT = -1;
   private static final int UNAVAILABLE = 10493984;
   private static final int HOVER = -2130706433;
   private static final long STATUS_MILLIS = 4000L;
   private final BlockPreview preview = new BlockPreview();
   private Catalog catalog;
   private List<Catalog.Entry> visible = List.of();
   @Nullable
   private Category category;
   @Nullable
   private Catalog.Entry selected;
   private int recipeIndex;
   private int scroll;
   private boolean draggingScrollbar;
   private boolean draggingPreview;
   private EditBox search;
   private Button craftOne;
   private Button craftAll;
   private Button previousRecipe;
   private Button nextRecipe;
   private Component status = Component.empty();
   private long statusTime;

   public WorkbenchScreen(WorkbenchMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.imageWidth = 352;
      this.imageHeight = 232;
   }

   protected void init() {
      super.init();
      if (this.catalog == null) {
         this.catalog = new Catalog(this.minecraft.level.getRecipeManager(), this.minecraft.level.registryAccess());
      }

      this.catalog.refresh(this.minecraft.player.getInventory());
      String query = this.search == null ? "" : this.search.getValue();
      this.search = new EditBox(this.font, this.leftPos + 8 + 1, this.topPos + 20, 123, 12, Component.translatable("screen.concord_deco.workbench.search"));
      this.search.setHint(Component.translatable("screen.concord_deco.workbench.search_hint").withStyle(ChatFormatting.GRAY));
      this.search.setValue(query);
      this.search.setResponder(value -> this.refilter());
      this.addRenderableWidget(this.search);
      this.craftOne = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("screen.concord_deco.workbench.craft"), button -> this.craft(Screen.hasShiftDown()))
            .bounds(this.leftPos + 238, this.topPos + 118, 60, 16)
            .tooltip(Tooltip.create(Component.translatable("screen.concord_deco.workbench.craft_hint")))
            .build()
      );
      this.craftAll = (Button)this.addRenderableWidget(
         Button.builder(Component.empty(), button -> this.craft(true)).bounds(this.leftPos + 238 + 62, this.topPos + 118, 44, 16).build()
      );
      this.previousRecipe = (Button)this.addRenderableWidget(
         Button.builder(Component.literal("<"), button -> this.changeRecipe(-1)).bounds(this.leftPos + 300, this.topPos + 21, 12, 12).build()
      );
      this.nextRecipe = (Button)this.addRenderableWidget(
         Button.builder(Component.literal(">"), button -> this.changeRecipe(1)).bounds(this.leftPos + 334, this.topPos + 21, 12, 12).build()
      );
      this.refilter();
      if (this.selected == null && !this.visible.isEmpty()) {
         this.select(this.visible.get(0));
      }

      this.updateButtons();
   }

   protected void containerTick() {
      super.containerTick();
      this.catalog.refresh(this.minecraft.player.getInventory());
      this.updateButtons();
   }

   private void refilter() {
      this.visible = this.catalog.filter(this.category, this.search == null ? "" : this.search.getValue());
      this.scroll = Math.max(0, Math.min(this.scroll, this.maxScroll()));
   }

   private void select(Catalog.Entry entry) {
      if (entry != this.selected) {
         this.selected = entry;
         this.recipeIndex = 0;
         this.preview.reset();
         this.updateButtons();
      }
   }

   @Nullable
   private CraftingRecipe recipe() {
      return this.selected != null && !this.selected.recipes().isEmpty()
         ? this.selected.recipes().get(Math.floorMod(this.recipeIndex, this.selected.recipes().size()))
         : null;
   }

   private void changeRecipe(int delta) {
      this.recipeIndex += delta;
      this.updateButtons();
   }

   private void craft(boolean all) {
      CraftingRecipe recipe = this.recipe();
      int affordable = recipe == null ? 0 : this.catalog.affordable(recipe);
      if (affordable > 0) {
         WorkbenchNetwork.craft(this.catalog.id(recipe), all ? affordable : 1);
      }
   }

   private void updateButtons() {
      if (this.craftOne != null) {
         CraftingRecipe recipe = this.recipe();
         int affordable = recipe == null ? 0 : this.catalog.affordable(recipe);
         this.craftOne.active = affordable > 0;
         this.craftAll.active = affordable > 1;
         this.craftAll.setMessage(Component.translatable("screen.concord_deco.workbench.craft_all", new Object[]{affordable}));
         boolean several = this.selected != null && this.selected.recipes().size() > 1;
         this.previousRecipe.visible = several;
         this.nextRecipe.visible = several;
      }
   }

   public static void handleCraftResponse(Component response) {
      if (Minecraft.getInstance().screen instanceof WorkbenchScreen screen) {
         screen.status = response;
         screen.statusTime = Util.getMillis();
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      this.renderHoverTooltips(graphics, mouseX, mouseY);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      this.renderTabs(graphics, false);
      panel(graphics, x, y, 352, 232);
      this.renderTabs(graphics, true);
      recessed(graphics, x + 8 - 1, y + 36 - 1, 110, 182, -7631989);
      recessed(graphics, x + 142 - 1, y + 34 - 1, 92, 100, -16777216);
      this.renderList(graphics, mouseX, mouseY);
      this.renderRecipe(graphics, mouseX, mouseY);
      this.renderInventoryFrame(graphics);
      if (this.selected != null) {
         if (this.selected.block() != null) {
            this.preview.render(graphics, this.selected.block(), x + 142, y + 34, x + 232, y + 132);
         } else {
            this.preview.render(graphics, this.selected.stack(), x + 142, y + 34, x + 232, y + 132);
         }
      }
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, this.title, 8, 6, 4210752, false);
      graphics.drawString(this.font, this.playerInventoryTitle, 163, 139, 4210752, false);
      if (this.selected != null) {
         Component name = this.selected.stack().getHoverName();
         graphics.drawString(this.font, this.font.plainSubstrByWidth(name.getString(), 150), 142, 23, 4210752, false);
      }

      if (this.selected != null && this.selected.recipes().size() > 1) {
         String index = Math.floorMod(this.recipeIndex, this.selected.recipes().size()) + 1 + "/" + this.selected.recipes().size();
         graphics.drawString(this.font, index, 323 - this.font.width(index) / 2, 23, 4210752, false);
      }

      this.renderRecipeText(graphics);
   }

   private void renderTabs(GuiGraphics graphics, boolean selectedOnly) {
      List<Category> tabs = this.tabs();

      for (int index = 0; index < tabs.size(); index++) {
         Category tab = tabs.get(index);
         boolean active = tab == this.category;
         if (active == selectedOnly) {
            int left = this.leftPos + index * 27;
            int top = this.topPos - 28;
            RenderSystem.enableBlend();
            graphics.blit(CREATIVE_TABS, left, top, index == 0 ? 0 : 26, active ? 32 : 0, 26, 32);
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 100.0F);
            graphics.renderItem(tab == null ? new ItemStack(ModBlocks.VRSTK) : this.catalog.iconOf(tab), left + 5, top + 9);
            graphics.pose().popPose();
         }
      }
   }

   private int tabAt(double mouseX, double mouseY) {
      int count = this.tabs().size();

      for (int index = 0; index < count; index++) {
         int left = this.leftPos + index * 27;
         if (inside(mouseX, mouseY, left + 3, this.topPos - 28 + 3, 21, 24)) {
            return index;
         }
      }

      return -1;
   }

   private void renderList(GuiGraphics graphics, int mouseX, int mouseY) {
      int x = this.leftPos + 8;
      int y = this.topPos + 36;

      for (int row = 0; row < 10; row++) {
         int index = this.scroll + row;
         if (index >= this.visible.size()) {
            break;
         }

         Catalog.Entry entry = this.visible.get(index);
         int top = y + row * 18;
         if (entry == this.selected) {
            graphics.fill(x, top, x + 108, top + 18, -9474193);
            frame(graphics, x, top, x + 108, top + 18, -1);
         } else if (inside(mouseX, mouseY, x, top, 108, 18)) {
            graphics.fill(x, top, x + 108, top + 18, -2130706433);
         }

         graphics.renderItem(entry.stack(), x + 1, top + 1);
         String name = this.font.plainSubstrByWidth(entry.stack().getHoverName().getString(), 86);
         int colour = this.catalog.craftable(entry) ? 16777215 : (entry.recipes().isEmpty() ? 5921370 : 13684944);
         graphics.drawString(this.font, name, x + 19, top + 5, colour, colour == 16777215);
      }

      if (this.visible.isEmpty()) {
         Component empty = Component.translatable("screen.concord_deco.workbench.no_results");
         graphics.drawString(this.font, empty, x + (108 - this.font.width(empty)) / 2, y + 8, 16777215, true);
      }

      int trackLeft = this.leftPos + 119;
      int trackHeight = 180;
      recessed(graphics, trackLeft - 1, y - 1, 14, trackHeight + 2, -7631989);
      int range = trackHeight - 15;
      int thumbTop = y + (this.maxScroll() > 0 ? range * this.scroll / this.maxScroll() : 0);
      graphics.blit(CREATIVE_TABS, trackLeft, thumbTop, this.maxScroll() > 0 ? 232 : 244, 0, 12, 15);
   }

   private void renderRecipe(GuiGraphics graphics, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;

      for (int cell = 0; cell < 9; cell++) {
         slotFrame(graphics, x + 238 + cell % 3 * 18, y + 38 + cell / 3 * 18);
      }

      graphics.blit(CRAFTING_TABLE, x + 238 + 56, y + 38 + 19, 89, 34, 24, 17);
      graphics.blit(CRAFTING_TABLE, x + 318, y + 52, 119, 30, 26, 26);
      CraftingRecipe recipe = this.recipe();
      if (this.selected != null) {
         ItemStack result = recipe == null ? this.selected.stack() : recipe.getResultItem(this.minecraft.level.registryAccess());
         graphics.renderItem(result, x + 318 + 5, y + 52 + 5);
         graphics.renderItemDecorations(this.font, result, x + 318 + 5, y + 52 + 5);
         if (inside(mouseX, mouseY, x + 318 + 5, y + 52 + 5, 16, 16)) {
            graphics.fill(x + 318 + 5, y + 52 + 5, x + 318 + 21, y + 52 + 21, -2130706433);
         }

         if (recipe != null) {
            List<ItemStack> main = this.minecraft.player.getInventory().items;
            Ingredient[] grid = grid(recipe);

            for (int cell = 0; cell < 9; cell++) {
               Ingredient ingredient = grid[cell];
               if (ingredient != null && !ingredient.isEmpty()) {
                  int left = x + 238 + cell % 3 * 18;
                  int top = y + 38 + cell / 3 * 18;
                  if (RecipeMatcher.available(ingredient, main) < needed(grid, ingredient)) {
                     graphics.fill(left + 1, top + 1, left + 17, top + 17, 822018048);
                  }

                  graphics.renderItem(cycle(ingredient), left + 1, top + 1);
                  if (inside(mouseX, mouseY, left + 1, top + 1, 16, 16)) {
                     graphics.fill(left + 1, top + 1, left + 17, top + 17, -2130706433);
                  }
               }
            }
         }
      }
   }

   private boolean isAged(ItemStack stack) {
      return this.minecraft != null
         && this.minecraft.level != null
         && Recipes.all(this.minecraft.level.getRecipeManager(), ModRecipes.AGING_TYPE.get())
            .stream()
            .anyMatch(aging -> aging.getResultItem(this.minecraft.level.registryAccess()).is(stack.getItem()));
   }

   private void renderRecipeText(GuiGraphics graphics) {
      CraftingRecipe recipe = this.recipe();
      if (this.selected != null) {
         Component line;
         int colour;
         if (recipe == null) {
            line = Component.translatable(
               this.isAged(this.selected.stack()) ? "screen.concord_deco.workbench.aged" : "screen.concord_deco.workbench.recipe_unavailable"
            );
            colour = 4210752;
         } else if (this.catalog.affordable(recipe) > 0) {
            line = Component.translatable("screen.concord_deco.workbench.craftable", new Object[]{this.catalog.affordable(recipe)});
            colour = 4210752;
         } else {
            line = Component.translatable("screen.concord_deco.workbench.not_craftable");
            colour = 10493984;
         }

         graphics.drawString(this.font, line, 238, 96, colour, false);
         if (!this.status.getString().isEmpty() && Util.getMillis() - this.statusTime < 4000L) {
            graphics.drawString(this.font, this.font.plainSubstrByWidth(this.status.getString(), 108), 238, 107, 4210752, false);
         }
      }
   }

   private void renderInventoryFrame(GuiGraphics graphics) {
      for (Slot slot : ((WorkbenchMenu)this.menu).slots) {
         slotFrame(graphics, this.leftPos + slot.x - 1, this.topPos + slot.y - 1);
      }
   }

   private void renderHoverTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
      int tab = this.tabAt(mouseX, mouseY);
      if (tab >= 0) {
         graphics.renderTooltip(this.font, categoryName(this.tabs().get(tab)), mouseX, mouseY);
      } else {
         int row = this.listRowAt(mouseX, mouseY);
         if (row >= 0) {
            graphics.renderTooltip(this.font, this.visible.get(row).stack(), mouseX, mouseY);
         } else {
            CraftingRecipe recipe = this.recipe();
            if (recipe != null) {
               Ingredient[] grid = grid(recipe);

               for (int cell = 0; cell < 9; cell++) {
                  int left = this.leftPos + 238 + cell % 3 * 18;
                  int top = this.topPos + 38 + cell / 3 * 18;
                  Ingredient ingredient = grid[cell];
                  if (ingredient != null && !ingredient.isEmpty() && inside(mouseX, mouseY, left, top, 18, 18)) {
                     ItemStack shown = cycle(ingredient);
                     List<Component> lines = new ArrayList<>(Screen.getTooltipFromItem(this.minecraft, shown));
                     int have = RecipeMatcher.available(ingredient, this.minecraft.player.getInventory().items);
                     int need = needed(grid, ingredient);
                     lines.add(
                        Component.translatable("screen.concord_deco.workbench.have_need", new Object[]{have, need})
                           .withStyle(have >= need ? ChatFormatting.GREEN : ChatFormatting.RED)
                     );
                     graphics.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
                     return;
                  }
               }

               if (inside(mouseX, mouseY, this.leftPos + 318, this.topPos + 52, 26, 26)) {
                  graphics.renderTooltip(this.font, recipe.getResultItem(this.minecraft.level.registryAccess()), mouseX, mouseY);
               }
            }
         }
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         if (!this.search.isMouseOver(mouseX, mouseY)) {
            this.search.setFocused(false);
         }

         int tab = this.tabAt(mouseX, mouseY);
         if (tab >= 0) {
            this.category = this.tabs().get(tab);
            this.scroll = 0;
            this.refilter();
            playClick();
            return true;
         }

         int row = this.listRowAt(mouseX, mouseY);
         if (row >= 0) {
            this.select(this.visible.get(row));
            playClick();
            return true;
         }

         if (this.maxScroll() > 0 && inside(mouseX, mouseY, this.leftPos + 119, this.topPos + 36, 12, 180)) {
            this.draggingScrollbar = true;
            this.scrollTo(mouseY);
            return true;
         }

         if (inside(mouseX, mouseY, this.leftPos + 142, this.topPos + 34, 90, 98)) {
            this.draggingPreview = true;
            return true;
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (this.draggingScrollbar) {
         this.scrollTo(mouseY);
         return true;
      } else if (this.draggingPreview) {
         this.preview.drag(dragX, dragY);
         return true;
      } else {
         return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.draggingScrollbar = false;
      this.draggingPreview = false;
      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
      if (inside(mouseX, mouseY, this.leftPos + 8, this.topPos + 36, 123, 180)) {
         this.scroll = Math.max(0, Math.min(this.maxScroll(), this.scroll - (int)Math.signum(delta)));
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, scrollX, delta);
      }
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return keyCode != 256 && this.search.isFocused()
         ? this.search.keyPressed(keyCode, scanCode, modifiers) || this.search.canConsumeInput()
         : super.keyPressed(keyCode, scanCode, modifiers);
   }

   private List<Category> tabs() {
      List<Category> tabs = new ArrayList<>();
      tabs.add(null);

      for (Category tab : Category.values()) {
         if (this.catalog.hasAny(tab)) {
            tabs.add(tab);
         }
      }

      return tabs;
   }

   private static Component categoryName(@Nullable Category category) {
      return Component.translatable("category.concord_deco." + (category == null ? "all" : category.folder()));
   }

   private int listRowAt(double mouseX, double mouseY) {
      if (!inside(mouseX, mouseY, this.leftPos + 8, this.topPos + 36, 108, 180)) {
         return -1;
      }

      int index = this.scroll + (int)(mouseY - this.topPos - 36.0) / 18;
      return index < this.visible.size() ? index : -1;
   }

   private int maxScroll() {
      return Math.max(0, this.visible.size() - 10);
   }

   private void scrollTo(double mouseY) {
      double fraction = (mouseY - this.topPos - 36.0 - 7.5) / 165.0;
      this.scroll = (int)Math.round(Math.max(0.0, Math.min(1.0, fraction)) * this.maxScroll());
   }

   private static Ingredient[] grid(CraftingRecipe recipe) {
      Ingredient[] grid = new Ingredient[9];
      List<Ingredient> ingredients = recipe.getIngredients();
      if (recipe instanceof ShapedRecipe shaped) {
         int offsetX = (3 - shaped.getWidth()) / 2;
         int offsetY = (3 - shaped.getHeight()) / 2;

         for (int row = 0; row < shaped.getHeight(); row++) {
            for (int column = 0; column < shaped.getWidth(); column++) {
               grid[(row + offsetY) * 3 + column + offsetX] = ingredients.get(row * shaped.getWidth() + column);
            }
         }
      } else {
         for (int i = 0; i < Math.min(9, ingredients.size()); i++) {
            grid[i] = ingredients.get(i);
         }
      }

      return grid;
   }

   private static int needed(Ingredient[] grid, Ingredient ingredient) {
      int count = 0;

      for (Ingredient cell : grid) {
         if (cell != null && !cell.isEmpty() && sameItems(cell, ingredient)) {
            count++;
         }
      }

      return count;
   }

   private static boolean sameItems(Ingredient first, Ingredient second) {
      ItemStack[] a = first.getItems();
      ItemStack[] b = second.getItems();
      if (a.length != b.length) {
         return false;
      }

      for (int i = 0; i < a.length; i++) {
         if (!ItemStack.isSameItemSameComponents(a[i], b[i])) {
            return false;
         }
      }

      return true;
   }

   private static ItemStack cycle(Ingredient ingredient) {
      ItemStack[] items = ingredient.getItems();
      return items.length == 0 ? ItemStack.EMPTY : items[(int)(Util.getMillis() / 1000L % items.length)];
   }

   private static void slotFrame(GuiGraphics graphics, int x, int y) {
      recessed(graphics, x, y, 18, 18, -7631989);
   }

   private static void recessed(GuiGraphics graphics, int x, int y, int width, int height, int fill) {
      graphics.fill(x, y, x + width, y + height, fill);
      graphics.fill(x, y, x + width - 1, y + 1, -13158601);
      graphics.fill(x, y, x + 1, y + height - 1, -13158601);
      graphics.fill(x + 1, y + height - 1, x + width, y + height, -1);
      graphics.fill(x + width - 1, y + 1, x + width, y + height, -1);
   }

   private static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
      int edge = 4;
      int texture = 256;
      int right = 176 - edge;
      int bottom = 166 - edge;
      graphics.fill(x + edge, y + edge, x + width - edge, y + height - edge, -3750202);
      graphics.blit(CRAFTING_TABLE, x, y, 0, 0, edge, edge);
      graphics.blit(CRAFTING_TABLE, x + width - edge, y, right, 0, edge, edge);
      graphics.blit(CRAFTING_TABLE, x, y + height - edge, 0, bottom, edge, edge);
      graphics.blit(CRAFTING_TABLE, x + width - edge, y + height - edge, right, bottom, edge, edge);
      graphics.blit(CRAFTING_TABLE, x + edge, y, width - 2 * edge, edge, 10.0F, 0.0F, 1, edge, texture, texture);
      graphics.blit(CRAFTING_TABLE, x + edge, y + height - edge, width - 2 * edge, edge, 10.0F, bottom, 1, edge, texture, texture);
      graphics.blit(CRAFTING_TABLE, x, y + edge, edge, height - 2 * edge, 0.0F, 10.0F, edge, 1, texture, texture);
      graphics.blit(CRAFTING_TABLE, x + width - edge, y + edge, edge, height - 2 * edge, right, 10.0F, edge, 1, texture, texture);
   }

   private static void frame(GuiGraphics graphics, int left, int top, int right, int bottom, int colour) {
      graphics.fill(left, top, right, top + 1, colour);
      graphics.fill(left, bottom - 1, right, bottom, colour);
      graphics.fill(left, top, left + 1, bottom, colour);
      graphics.fill(right - 1, top, right, bottom, colour);
   }

   private static boolean inside(double mouseX, double mouseY, int left, int top, int width, int height) {
      return mouseX >= left && mouseX < left + width && mouseY >= top && mouseY < top + height;
   }

   private static void playClick() {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
   }
}
