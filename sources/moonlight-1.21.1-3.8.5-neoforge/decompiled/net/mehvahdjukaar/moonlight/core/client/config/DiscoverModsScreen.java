package net.mehvahdjukaar.moonlight.core.client.config;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.mehvahdjukaar.moonlight.api.client.gui.Icon;
import net.mehvahdjukaar.moonlight.api.client.gui.ModCatalogAPI;
import net.mehvahdjukaar.moonlight.api.client.gui.ModIconCache;
import net.mehvahdjukaar.moonlight.api.client.gui.MoonlightIcons;
import net.mehvahdjukaar.moonlight.api.client.gui.misc.ConfigGuiColors;
import net.mehvahdjukaar.moonlight.api.client.gui.widget.SearchBoxWidget;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.core.client.RemoteImagesCache;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class DiscoverModsScreen extends Screen {
   private static final int MAX_CONTENT_W = 320;
   private static final int ROW_H = 48;
   private static final int SECTION_H = 18;
   private static final int ROW_INNER_PAD = 8;
   private static final int LINE_SPACING = 11;
   private static final int MAX_DESC_LINES = 2;
   private final Screen parent;
   private final List<ModCatalogAPI.Catalog> catalogs;
   private final List<DiscoverModsScreen.Item> items = new ArrayList<>();
   private LoadingDotsWidget loadingWidget;
   private String searchQuery = "";
   private int builtModCount = -1;
   private double scroll;
   private int maxScroll;
   private int contentTop;
   private int contentBottom;
   private int rowX;
   private int contentW;

   public DiscoverModsScreen(Screen parent) {
      this(parent, ModCatalogAPI.getCatalogs());
   }

   private DiscoverModsScreen(Screen parent, List<ModCatalogAPI.Catalog> catalogs) {
      super(createTitle(catalogs));
      this.parent = parent;
      this.catalogs = catalogs;
   }

   private static Component createTitle(List<ModCatalogAPI.Catalog> catalogs) {
      return catalogs.size() == 1
         ? Component.translatable("gui.moonlight.config.discover_title_by", new Object[]{catalogs.getFirst().author()})
         : Component.translatable("gui.moonlight.config.discover_title");
   }

   protected void init() {
      for (ModCatalogAPI.Catalog c : this.catalogs) {
         c.onScreenOpened();
      }

      this.builtModCount = -1;
      this.items.clear();
      this.loadingWidget = new LoadingDotsWidget(this.font, Component.translatable("gui.moonlight.config.discover_loading"));
      this.addRenderableWidget(new SearchBoxWidget(this.font, (this.width - 110) / 2, 21, this.searchQuery, query -> {
         this.searchQuery = query;
         this.scroll = 0.0;
         this.builtModCount = -1;
      }));
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, b -> this.onClose()).bounds(this.width / 2 - 100, this.height - 28, 200, 20).build());
   }

   private int modCount() {
      int count = 0;

      for (ModCatalogAPI.Catalog c : this.catalogs) {
         count += c.mods().size();
      }

      return count;
   }

   private boolean anyLoading() {
      for (ModCatalogAPI.Catalog c : this.catalogs) {
         if (c.isLoading()) {
            return true;
         }
      }

      return false;
   }

   private void buildItems() {
      this.items.clear();
      this.contentW = Math.min(this.width - 48, 320);
      int textWidth = this.contentW - 48 - 8;
      boolean sections = this.catalogs.size() > 1;
      String query = this.searchQuery.trim().toLowerCase(Locale.ROOT);

      for (ModCatalogAPI.Catalog catalog : this.catalogs) {
         boolean sectionAdded = false;

         for (ModCatalogAPI.Entry e : catalog.mods()) {
            boolean matchesSearch = query.isEmpty() || e.modId().contains(query) || e.name().toLowerCase(Locale.ROOT).contains(query);
            if (matchesSearch) {
               if (sections && !sectionAdded) {
                  this.items.add(new DiscoverModsScreen.Section(Component.translatable("gui.moonlight.config.discover_by", new Object[]{catalog.author()})));
                  sectionAdded = true;
               }

               boolean installed = PlatHelper.isModLoaded(e.modId());
               List<FormattedCharSequence> desc = e.description().isBlank() ? List.of() : this.font.split(Component.literal(e.description()), textWidth);
               if (desc.size() > 2) {
                  desc = desc.subList(0, 2);
               }

               this.items.add(new DiscoverModsScreen.Row(e, installed, desc));
            }
         }
      }

      this.builtModCount = this.modCount();
   }

   private void computeLayout() {
      this.contentTop = 44;
      this.contentBottom = this.height - 36;
      this.rowX = (this.width - this.contentW) / 2;
      int totalHeight = this.totalHeight() + 16;
      this.maxScroll = Math.max(0, totalHeight - (this.contentBottom - this.contentTop));
      this.scroll = Mth.clamp(this.scroll, 0.0, this.maxScroll);
   }

   private int totalHeight() {
      int h = 0;

      for (DiscoverModsScreen.Item item : this.items) {
         h += item.height() + 4;
      }

      return Math.max(0, h - 4);
   }

   private int itemY(int index) {
      int y = this.contentTop + 8 - (int)this.scroll;

      for (int i = 0; i < index; i++) {
         y += this.items.get(i).height() + 4;
      }

      return y;
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderBackground(graphics, mouseX, mouseY, partialTick);
      GuiHelper.renderHeaderBar(graphics, this.width, 44);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 7, ConfigGuiColors.TITLE);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      int mods = this.modCount();
      if (mods > 0 && mods != this.builtModCount) {
         this.buildItems();
      }

      this.computeLayout();
      GuiHelper.renderListBackground(graphics, this.contentTop, this.contentBottom, this.width, this.scroll);
      if (mods > 0 && !this.items.isEmpty()) {
         this.renderItems(graphics, mouseX, mouseY);
      } else if (mods > 0) {
         this.renderCenteredMessage(graphics, Component.translatable("gui.moonlight.config.discover_no_results"));
      } else if (!this.anyLoading()) {
         this.renderCenteredMessage(graphics, Component.translatable("gui.moonlight.config.discover_offline"));
      } else {
         this.loadingWidget.setPosition(0, this.contentTop);
         this.loadingWidget.setSize(this.width, this.contentBottom - this.contentTop);
         this.loadingWidget.render(graphics, mouseX, mouseY, partialTick);
      }

      GuiHelper.renderFooterSeparator(graphics, 0, this.contentBottom, this.width);
   }

   private void renderCenteredMessage(GuiGraphics graphics, Component message) {
      graphics.drawCenteredString(this.font, message, this.width / 2, (this.contentTop + this.contentBottom) / 2 - 9 / 2, ConfigGuiColors.DESCRIPTION);
   }

   private void renderItems(GuiGraphics graphics, int mouseX, int mouseY) {
      boolean inViewport = mouseY >= this.contentTop && mouseY < this.contentBottom;
      graphics.enableScissor(0, this.contentTop, this.width, this.contentBottom);
      int y = this.contentTop + 8 - (int)this.scroll;

      for (DiscoverModsScreen.Item item : this.items) {
         int h = item.height();
         if (y + h >= this.contentTop && y <= this.contentBottom) {
            if (item instanceof DiscoverModsScreen.Section section) {
               this.renderSection(graphics, section, y);
            } else if (item instanceof DiscoverModsScreen.Row row) {
               boolean hover = inViewport && GuiHelper.isMouseOver(mouseX, mouseY, this.rowX, y, this.contentW, h);
               this.renderRow(graphics, row, y, hover);
            }
         }

         y += h + 4;
      }

      graphics.disableScissor();
      GuiHelper.renderScrollbar(graphics, this.contentTop, this.contentBottom, this.width, this.scroll, this.maxScroll);
   }

   private void renderSection(GuiGraphics graphics, DiscoverModsScreen.Section section, int y) {
      int textY = y + 18 - 9 - 2;
      graphics.drawString(this.font, section.title(), this.rowX, textY, ConfigGuiColors.DESCRIPTION);
      GuiHelper.renderSeparator(graphics, this.rowX, textY + 9 + 1, this.contentW);
   }

   private void renderRow(GuiGraphics graphics, DiscoverModsScreen.Row row, int y, boolean hover) {
      graphics.fill(this.rowX, y, this.rowX + this.contentW, y + 48, hover ? -13882324 : -15000805);
      graphics.renderOutline(this.rowX, y, this.contentW, 48, hover ? ConfigGuiColors.TILE_OUTLINE_HOVER : -16777216);
      boolean installed = row.installed();
      int iconX = this.rowX + 8;
      int iconY = y + 8;
      this.renderIcon(graphics, row, iconX, iconY, installed);
      int textX = iconX + 32 + 8;
      int textRight = this.rowX + this.contentW - 8;
      int nameRight = installed ? textRight - 12 : textRight;
      int nameColor = installed ? ConfigGuiColors.TEXT : ConfigGuiColors.DESCRIPTION;
      GuiHelper.renderScrollingText(graphics, this.font, Component.literal(row.mod().name()), textX, nameRight, y + 6, 11, nameColor);
      int descColor = installed ? ConfigGuiColors.DESCRIPTION : ConfigGuiColors.DISABLED;
      int descY = y + 6 + 11;

      for (FormattedCharSequence line : row.descLines()) {
         graphics.drawString(this.font, line, textX, descY, descColor);
         descY += 11;
      }

      if (installed) {
         graphics.blitSprite(MoonlightIcons.YES, textRight - 10, y + 7, 10, 10);
      }
   }

   private void renderIcon(GuiGraphics graphics, DiscoverModsScreen.Row row, int iconX, int iconY, boolean installed) {
      Icon icon = ModIconCache.get(row.mod().modId());
      if (icon == null && row.mod().iconUrl() != null) {
         icon = RemoteImagesCache.get(row.mod().modId(), row.mod().iconUrl());
      }

      if (icon != null) {
         if (!installed) {
            RenderSystem.enableBlend();
            graphics.setColor(1.0F, 1.0F, 1.0F, 0.35F);
         }

         graphics.blit(icon.texture(), iconX, iconY, 32, 32, 0.0F, 0.0F, icon.width(), icon.height(), icon.width(), icon.height());
         if (!installed) {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
         }
      } else {
         this.renderFallbackIcon(graphics, row, iconX, iconY, installed);
      }
   }

   private void renderFallbackIcon(GuiGraphics graphics, DiscoverModsScreen.Row row, int iconX, int iconY, boolean installed) {
      GuiHelper.renderInitialTile(
         graphics,
         this.font,
         row.mod().name(),
         iconX,
         iconY,
         32,
         installed ? -13619152 : -13882324,
         installed ? ConfigGuiColors.initialLetterColor(row.mod().name()) : ConfigGuiColors.DISABLED,
         MoonlightIcons.CONFIG
      );
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (this.maxScroll > 0) {
         this.scroll = Mth.clamp(this.scroll - scrollY * 24.0, 0.0, this.maxScroll);
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0 && mouseY >= this.contentTop && mouseY < this.contentBottom) {
         DiscoverModsScreen.Row clicked = this.rowAt(mouseX, mouseY);
         if (clicked != null && this.openModPage(clicked.mod())) {
            return true;
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   @Nullable
   private DiscoverModsScreen.Row rowAt(double mouseX, double mouseY) {
      if (!(mouseX < this.rowX) && !(mouseX >= this.rowX + this.contentW)) {
         for (int i = 0; i < this.items.size(); i++) {
            DiscoverModsScreen.Item item = this.items.get(i);
            if (item instanceof DiscoverModsScreen.Row row) {
               int y = this.itemY(i);
               if (mouseY >= y && mouseY < y + row.height()) {
                  return row;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private boolean openModPage(ModCatalogAPI.Entry entry) {
      String url = entry.firstPageUrl();
      if (url == null) {
         return false;
      }

      GuiHelper.playClickSound();
      this.handleComponentClicked(Style.EMPTY.withClickEvent(new ClickEvent(Action.OPEN_URL, url)));
      return true;
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   private sealed interface Item permits DiscoverModsScreen.Section, DiscoverModsScreen.Row {
      int height();
   }

   private record Row(ModCatalogAPI.Entry mod, boolean installed, List<FormattedCharSequence> descLines) implements DiscoverModsScreen.Item {
      @Override
      public int height() {
         return 48;
      }
   }

   private record Section(Component title) implements DiscoverModsScreen.Item {
      @Override
      public int height() {
         return 18;
      }
   }
}
