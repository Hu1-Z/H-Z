package com.mrcrayfish.framework.api.client.screen.widget;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mrcrayfish.framework.api.client.screen.widget.layout.Border;
import com.mrcrayfish.framework.api.client.screen.widget.layout.Padding;
import com.mrcrayfish.framework.client.ClientUtils;
import com.mrcrayfish.framework.platform.ClientServices;
import com.mrcrayfish.framework.util.Utils;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList.Entry;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class FrameworkSelectionList extends ObjectSelectionList<FrameworkSelectionList.Item> {
   public static final ResourceLocation DEFAULT_BACKGROUND = Utils.rl("widget/selection_list/background");
   public static final FrameworkSelectionList.ItemSprites DEFAULT_ITEM_SPRITE = FrameworkSelectionList.ItemSprites.builder()
      .setEnabledSelected(Utils.rl("widget/selection_list/item_enabled_selected"))
      .setEnabledHoveredSelected(Utils.rl("widget/selection_list/item_enabled_selected"))
      .build();
   public static final Padding DEFAULT_LIST_PADDING = Padding.of(4);
   public static final Border DEFAULT_LIST_BORDER = Border.of(0);
   public static final FrameworkSelectionList.ScrollerSprites DEFAULT_SCROLLER_SPRITE = FrameworkSelectionList.ScrollerSprites.of(
      ResourceLocation.withDefaultNamespace("widget/scroller")
   );
   public static final ResourceLocation DEFAULT_SCROLL_BAR_BACKGROUND = ResourceLocation.withDefaultNamespace("widget/scroller_background");
   public static final Padding DEFAULT_SCROLL_BAR_PADDING = Padding.of(0);
   public static final Border DEFAULT_SCROLL_BAR_BORDER = Border.of(0);
   public static final Padding DEFAULT_SCROLL_BAR_CONTAINER_PADDING = Padding.of(0);
   public static final int DEFAULT_SCROLL_BAR_SPACING = 4;
   public static final int DEFAULT_SCROLLER_WIDTH = 6;
   public static final int DEFAULT_MIN_SCROLLER_HEIGHT = 32;
   public static final int DEFAULT_ITEM_HEIGHT = 20;
   public static final int DEFAULT_ITEM_SPACING = 0;
   @Nullable
   protected FrameworkSelectionList.ItemSprites itemSprites;
   protected int itemSpacing;
   @Nullable
   protected ResourceLocation listBackground;
   protected Border listBorder = Border.ZERO;
   protected Padding listPadding = Padding.ZERO;
   protected boolean scrolling;
   protected boolean scrollBarAlwaysVisible;
   protected int scrollBarSpacing;
   protected FrameworkSelectionList.ScrollBarStyle scrollBarStyle = FrameworkSelectionList.ScrollBarStyle.DETACHED;
   protected int scrollerWidth = 6;
   protected int minScrollerHeight = 32;
   @Nullable
   protected FrameworkSelectionList.ScrollerSprites scrollerSprites;
   @Nullable
   protected ResourceLocation scrollBarBackground;
   protected Border scrollBarBorder = Border.ZERO;
   protected Padding scrollBarPadding = Padding.ZERO;
   protected Padding scrollBarContainerPadding = Padding.ZERO;
   @Nullable
   protected Supplier<Boolean> activeSupplier;

   protected FrameworkSelectionList(int width, int height, int x, int y, int itemHeight) {
      super(Minecraft.getInstance(), width, height, y, itemHeight);
      this.setPosition(x, y);
   }

   private FrameworkSelectionList(
      int x,
      int y,
      int width,
      int height,
      int itemHeight,
      @Nullable FrameworkSelectionList.ItemSprites itemSprites,
      int itemSpacing,
      @Nullable ResourceLocation listBackground,
      Border listBorder,
      Padding listPadding,
      boolean scrollBarAlwaysVisible,
      int scrollBarSpacing,
      FrameworkSelectionList.ScrollBarStyle scrollBarStyle,
      @Nullable FrameworkSelectionList.ScrollerSprites scrollerSprites,
      int scrollerWidth,
      int minScrollerHeight,
      @Nullable ResourceLocation scrollBarBackground,
      Border scrollBarBorder,
      Padding scrollBarPadding,
      Padding scrollBarContainerPadding,
      @Nullable Supplier<Boolean> activeSupplier,
      @Nullable Consumer<Consumer<FrameworkSelectionList.Item>> itemsSupplier
   ) {
      this(width, height, x, y, itemHeight);
      this.itemSprites = itemSprites;
      this.itemSpacing = itemSpacing;
      this.listBackground = listBackground;
      this.listBorder = listBorder;
      this.listPadding = listPadding;
      this.scrollBarAlwaysVisible = scrollBarAlwaysVisible;
      this.scrollBarSpacing = scrollBarSpacing;
      this.scrollBarStyle = scrollBarStyle;
      this.scrollerSprites = scrollerSprites;
      this.scrollerWidth = scrollerWidth;
      this.minScrollerHeight = minScrollerHeight;
      this.scrollBarBackground = scrollBarBackground;
      this.scrollBarBorder = scrollBarBorder;
      this.scrollBarPadding = scrollBarPadding;
      this.scrollBarContainerPadding = scrollBarContainerPadding;
      this.activeSupplier = activeSupplier;
      if (itemsSupplier != null) {
         itemsSupplier.accept(this::addItem);
      }
   }

   public void setPosition(int x, int y) {
      super.setPosition(x, y);
      this.setSize(this.width, this.height);
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight() && mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth();
   }

   public int getRowWidth() {
      return this.getRowRight() - this.getRowLeft();
   }

   public int getRowLeft() {
      return this.getX() + this.listBorder.left() + this.listPadding.left();
   }

   public int getRowRight() {
      if (this.getMaxScroll() <= 0 && !this.scrollBarAlwaysVisible) {
         return this.getX() + this.getWidth() - this.listPadding.right() - this.listBorder.right();
      }

      int scrollBarArea = switch (this.scrollBarStyle) {
         case DETACHED -> this.listPadding.right()
            + this.listBorder.right()
            + this.scrollBarSpacing
            + this.scrollBarContainerPadding.left()
            + this.scrollBarBorder.left()
            + this.scrollBarPadding.left()
            + this.scrollerWidth
            + this.scrollBarPadding.right()
            + this.scrollBarBorder.right()
            + this.scrollBarContainerPadding.right();
         case MERGED -> this.scrollBarSpacing
            + this.scrollBarContainerPadding.left()
            + this.scrollBarBorder.left()
            + this.scrollBarPadding.left()
            + this.scrollerWidth
            + this.scrollBarPadding.right()
            + this.scrollBarBorder.right()
            + this.scrollBarContainerPadding.right()
            + this.listPadding.right()
            + this.listBorder.right();
      };
      return this.getX() + this.getWidth() - scrollBarArea;
   }

   protected int getRowTop(int index) {
      return this.getY() + this.listBorder.top() + this.listPadding.top() - (int)this.getScrollAmount() + index * this.itemHeight + index * this.itemSpacing;
   }

   protected int getScrollbarPosition() {
      int offset = switch (this.scrollBarStyle) {
         case DETACHED -> this.scrollerWidth + this.scrollBarPadding.right() + this.scrollBarBorder.right() + this.scrollBarContainerPadding.right();
         case MERGED -> this.scrollerWidth
            + this.scrollBarPadding.right()
            + this.scrollBarBorder.right()
            + this.scrollBarContainerPadding.right()
            + this.listPadding.right()
            + this.listBorder.right();
      };
      return this.getX() + this.getWidth() - offset;
   }

   protected int getScrollbarHeight() {
      int scrollAreaHeight = this.getScrollAreaHeight();
      int scrollBarHeight = (int)((float)Mth.square(scrollAreaHeight) / this.getMaxPosition());
      return Mth.clamp(scrollBarHeight, this.minScrollerHeight, scrollAreaHeight);
   }

   protected int getScrollAreaHeight() {
      int offset = switch (this.scrollBarStyle) {
         case DETACHED -> this.scrollBarContainerPadding.top()
            + this.scrollBarBorder.top()
            + this.scrollBarPadding.top()
            + this.scrollBarPadding.bottom()
            + this.scrollBarBorder.bottom()
            + this.scrollBarContainerPadding.bottom();
         case MERGED -> this.listBorder.top()
            + this.listPadding.top()
            + this.scrollBarContainerPadding.top()
            + this.scrollBarBorder.top()
            + this.scrollBarPadding.top()
            + this.scrollBarPadding.bottom()
            + this.scrollBarBorder.bottom()
            + this.scrollBarContainerPadding.bottom()
            + this.listPadding.bottom()
            + this.listBorder.bottom();
      };
      return this.getHeight() - offset;
   }

   protected int getScrollAreaTop() {
      int offset = switch (this.scrollBarStyle) {
         case DETACHED -> this.scrollBarContainerPadding.top() + this.scrollBarBorder.top() + this.scrollBarPadding.top();
         case MERGED -> this.listBorder.top()
            + this.listPadding.top()
            + this.scrollBarContainerPadding.top()
            + this.scrollBarBorder.top()
            + this.scrollBarPadding.top();
      };
      return this.getY() + offset;
   }

   public int getMaxScroll() {
      return Math.max(
         0, this.getMaxPosition() - this.height + this.listBorder.top() + this.listPadding.top() + this.listPadding.bottom() + this.listBorder.bottom()
      );
   }

   protected int getMaxPosition() {
      return this.getItemCount() * (this.itemHeight + this.itemSpacing) - this.itemSpacing;
   }

   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (this.activeSupplier != null) {
         this.active = this.activeSupplier.get();
      }

      this.renderListBackground(graphics, mouseX, mouseY, partialTick);
      this.renderListItems(graphics, mouseX, mouseY, partialTick);
      this.renderScrollBar(graphics, mouseX, mouseY, partialTick);
   }

   protected int getListBackgroundWidth() {
      return switch (this.scrollBarStyle) {
         case DETACHED -> this.listBorder.left() + this.listPadding.left() + this.getRowWidth() + this.listPadding.right() + this.listBorder.right();
         case MERGED -> this.getWidth();
      };
   }

   protected int getListBackgroundHeight() {
      return this.getHeight();
   }

   protected void renderListBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (this.listBackground != null) {
         RenderSystem.enableBlend();
         RenderSystem.enableDepthTest();
         graphics.blitSprite(this.listBackground, this.getX(), this.getY(), this.getListBackgroundWidth(), this.getListBackgroundHeight());
         RenderSystem.disableBlend();
      }
   }

   protected void renderScrollBar(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      int maxScroll = this.getMaxScroll();
      if (maxScroll > 0 || this.scrollBarAlwaysVisible) {
         if (this.scrollBarBackground != null) {
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            int scrollBarTop = this.getY();
            if (this.scrollBarStyle == FrameworkSelectionList.ScrollBarStyle.MERGED) {
               scrollBarTop += this.listBorder.top() + this.listPadding.top() + this.scrollBarContainerPadding.top();
            }

            int scrollBarLeft = this.getScrollbarPosition() - this.scrollBarPadding.left() - this.scrollBarBorder.left();
            int scrollBarAreaWidth = this.scrollBarBorder.left()
               + this.scrollBarPadding.left()
               + this.scrollerWidth
               + this.scrollBarPadding.right()
               + this.scrollBarBorder.right();
            int scrollBarAreaHeight = this.getHeight() - this.scrollBarContainerPadding.top() - this.scrollBarContainerPadding.bottom();
            if (this.scrollBarStyle == FrameworkSelectionList.ScrollBarStyle.MERGED) {
               scrollBarAreaHeight -= this.listBorder.top() + this.listPadding.top() + this.listPadding.bottom() + this.listBorder.bottom();
            }

            graphics.blitSprite(this.scrollBarBackground, scrollBarLeft, scrollBarTop, scrollBarAreaWidth, scrollBarAreaHeight);
            RenderSystem.disableBlend();
         }

         boolean scrollBarEnabled = maxScroll > 0 && this.isActive();
         int scrollBarStart = this.getScrollbarPosition();
         int scrollBarEnd = scrollBarStart + this.scrollerWidth;
         int scrollBarHeight = this.getScrollbarHeight();
         int scrollBarTop = (int)(
            this.getScrollAreaTop() + (this.getScrollAreaHeight() - this.getScrollbarHeight()) * (this.getScrollAmount() / Math.max(maxScroll, 1))
         );
         boolean scrollBarHovered = ClientUtils.isPointInArea(mouseX, mouseY, scrollBarStart, scrollBarTop, this.scrollerWidth, scrollBarHeight);
         if (this.scrollerSprites != null) {
            ResourceLocation sprite = this.scrollerSprites.get(scrollBarEnabled, scrollBarHovered, this.scrolling);
            if (sprite != null) {
               RenderSystem.enableBlend();
               RenderSystem.enableDepthTest();
               graphics.setColor(1.0F, 1.0F, 1.0F, this.active ? 1.0F : 0.5F);
               graphics.blitSprite(sprite, scrollBarStart, scrollBarTop, scrollBarEnd - scrollBarStart, scrollBarHeight);
               graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.disableBlend();
            }
         } else {
            int scrollBarColour = scrollBarHovered ? -13423059 : -12107714;
            graphics.fill(scrollBarStart, scrollBarTop, scrollBarEnd, scrollBarTop + scrollBarHeight, scrollBarColour);
         }
      }
   }

   protected void renderListItems(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      graphics.enableScissor(
         this.getRowLeft(), this.getY() + this.listBorder.top(), this.getRowRight(), this.getY() + this.getHeight() - this.listBorder.bottom()
      );
      int rowLeft = this.getRowLeft();
      int rowWidth = this.getRowWidth();
      int rowHeight = this.itemHeight;
      int rowCount = this.getItemCount();
      int startIndex = Math.max(0, (int)((this.getScrollAmount() - this.listPadding.top()) / (rowHeight + this.itemSpacing)));

      for (int i = startIndex; i < rowCount; i++) {
         int rowTop = this.getRowTop(i);
         if (rowTop > this.getY() + this.getHeight()) {
            break;
         }

         boolean hovered = !this.scrolling && ClientUtils.isPointInArea(mouseX, mouseY, rowLeft, rowTop, rowWidth, rowHeight);
         boolean selected = this.isSelectedItem(i);
         FrameworkSelectionList.Item item = (FrameworkSelectionList.Item)this.getEntry(i);
         item.setHovered(hovered);
         item.renderBackground(this.itemSprites, graphics, i, rowLeft, rowTop, rowWidth, rowHeight, mouseX, mouseY, hovered, selected);
         item.render(graphics, i, rowTop, rowLeft, rowWidth, rowHeight, mouseX, mouseY, selected, partialTick);
      }

      graphics.disableScissor();
   }

   protected void renderSelection(GuiGraphics graphics, int top, int rowWidth, int rowHeight, int outlineColour, int innerColour) {
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.active && this.isValidMouseClick(button)) {
         this.updateScrollingState(mouseX, mouseY, button);
         if (!this.isMouseOver(mouseX, mouseY)) {
            return false;
         }

         FrameworkSelectionList.Item item = this.getEntry(mouseX, mouseY);
         if (item != null && item.mouseClicked(mouseX, mouseY, button)) {
            FrameworkSelectionList.Item focused = (FrameworkSelectionList.Item)this.getFocused();
            if (focused != item && focused instanceof ContainerEventHandler handler) {
               handler.setFocused(null);
            }

            this.setFocused(item);
            this.setDragging(true);
            return true;
         } else {
            return this.scrolling;
         }
      } else {
         return false;
      }
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.scrolling = false;
      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
      if (button == 0) {
         if (this.getFocused() != null
            && this.isDragging()
            && ((FrameworkSelectionList.Item)this.getFocused()).mouseDragged(mouseX, mouseY, button, deltaX, deltaY)) {
            return true;
         }

         if (this.scrolling) {
            double unitsPerScroll = (double)this.getMaxScroll() / Math.max(1, this.getScrollAreaHeight() - this.getScrollbarHeight());
            this.setScrollAmount(this.getScrollAmount() + deltaY * unitsPerScroll);
            return true;
         }
      }

      return false;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
      return this.active && super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
   }

   public void addItem(FrameworkSelectionList.Item item) {
      super.addEntry(item);
   }

   @Nullable
   public FrameworkSelectionList.Item removeItem(int index) {
      if (index >= 0 && index < this.children().size()) {
         FrameworkSelectionList.Item removed = (FrameworkSelectionList.Item)super.remove(index);
         if (removed != null) {
            this.clampScrollAmount();
         }

         return removed;
      } else {
         return null;
      }
   }

   public boolean removeItem(FrameworkSelectionList.Item item) {
      boolean result = super.removeEntry(item);
      if (result) {
         this.clampScrollAmount();
      }

      return result;
   }

   public void removeIf(Predicate<? super FrameworkSelectionList.Item> predicate) {
      if (this.children().removeIf(predicate)) {
         this.clampScrollAmount();
      }
   }

   public FrameworkSelectionList.Item getEntry(double mouseX, double mouseY) {
      int contentLeft = this.getX() + this.listBorder.left() + this.listPadding.left();
      int contentTop = this.getY() + this.listBorder.top();
      int contentWidth = this.getRowWidth();
      int contentHeight = this.getHeight() - this.listBorder.top() - this.listBorder.bottom();
      if (ClientUtils.isPointInArea((int)mouseX, (int)mouseY, contentLeft, contentTop, contentWidth, contentHeight)) {
         int rowLeft = this.getRowLeft();
         int rowWidth = this.getRowWidth();
         int rowHeight = this.itemHeight;
         int rowCount = this.getItemCount();
         int startIndex = Math.max(0, (int)((this.getScrollAmount() - this.listPadding.top()) / (rowHeight + this.itemSpacing)));

         for (int i = startIndex; i < rowCount; i++) {
            int rowTop = this.getRowTop(i);
            if (rowTop > this.getY() + this.getHeight()) {
               break;
            }

            if (ClientUtils.isPointInArea((int)mouseX, (int)mouseY, rowLeft, rowTop, rowWidth, rowHeight)) {
               return (FrameworkSelectionList.Item)this.getEntry(i);
            }
         }
      }

      return null;
   }

   protected void updateScrollingState(double mouseX, double mouseY, int button) {
      this.scrolling = this.getMaxScroll() > 0
         && button == 0
         && ClientUtils.isPointInArea(
            (int)mouseX, (int)mouseY, this.getScrollbarPosition(), this.getScrollAreaTop(), this.scrollerWidth, this.getScrollAreaHeight()
         );
      ClientServices.CLIENT.setScrollingState(this, this.scrolling);
   }

   @Nullable
   public FrameworkSelectionList.Item getSelected() {
      FrameworkSelectionList.Item selected = (FrameworkSelectionList.Item)super.getSelected();
      return selected != null && selected.isSelectable() ? selected : null;
   }

   public void setSelected(@Nullable FrameworkSelectionList.Item item) {
      if (item == null || item.isSelectable()) {
         super.setSelected(item);
      }
   }

   public static FrameworkSelectionList.Builder builder() {
      return new FrameworkSelectionList.Builder();
   }

   public static class Builder {
      private int x;
      private int y;
      private int width = 100;
      private int height = 100;
      private int itemHeight = 20;
      @Nullable
      private FrameworkSelectionList.ItemSprites itemSprites = FrameworkSelectionList.DEFAULT_ITEM_SPRITE;
      private int itemSpacing = 0;
      @Nullable
      private ResourceLocation listBackground = FrameworkSelectionList.DEFAULT_BACKGROUND;
      private Border listBorder = FrameworkSelectionList.DEFAULT_LIST_BORDER;
      private Padding listPadding = FrameworkSelectionList.DEFAULT_LIST_PADDING;
      private boolean scrollBarAlwaysVisible;
      private int scrollBarSpacing = 4;
      private FrameworkSelectionList.ScrollBarStyle scrollBarStyle = FrameworkSelectionList.ScrollBarStyle.DETACHED;
      @Nullable
      private FrameworkSelectionList.ScrollerSprites scrollerSprites = FrameworkSelectionList.DEFAULT_SCROLLER_SPRITE;
      private int scrollerWidth = 6;
      private int minScrollerHeight = 32;
      @Nullable
      private ResourceLocation scrollBarBackground = FrameworkSelectionList.DEFAULT_SCROLL_BAR_BACKGROUND;
      private Border scrollBarBorder = FrameworkSelectionList.DEFAULT_SCROLL_BAR_BORDER;
      private Padding scrollBarPadding = FrameworkSelectionList.DEFAULT_SCROLL_BAR_PADDING;
      private Padding scrollBarContainerPadding = FrameworkSelectionList.DEFAULT_SCROLL_BAR_CONTAINER_PADDING;
      @Nullable
      private Supplier<Boolean> activeSupplier;
      @Nullable
      private Consumer<Consumer<FrameworkSelectionList.Item>> itemsSupplier;

      private Builder() {
      }

      public FrameworkSelectionList build() {
         return new FrameworkSelectionList(
            this.x,
            this.y,
            this.width,
            this.height,
            this.itemHeight,
            this.itemSprites,
            this.itemSpacing,
            this.listBackground,
            this.listBorder,
            this.listPadding,
            this.scrollBarAlwaysVisible,
            this.scrollBarSpacing,
            this.scrollBarStyle,
            this.scrollerSprites,
            this.scrollerWidth,
            this.minScrollerHeight,
            this.scrollBarBackground,
            this.scrollBarBorder,
            this.scrollBarPadding,
            this.scrollBarContainerPadding,
            this.activeSupplier,
            this.itemsSupplier
         );
      }

      public FrameworkSelectionList.Builder setX(int x) {
         this.x = x;
         return this;
      }

      public FrameworkSelectionList.Builder setY(int y) {
         this.y = y;
         return this;
      }

      public FrameworkSelectionList.Builder setPosition(int x, int y) {
         this.x = x;
         this.y = y;
         return this;
      }

      public FrameworkSelectionList.Builder setWidth(int width) {
         this.width = width;
         return this;
      }

      public FrameworkSelectionList.Builder setHeight(int height) {
         this.height = height;
         return this;
      }

      public FrameworkSelectionList.Builder setSize(int width, int height) {
         this.width = width;
         this.height = height;
         return this;
      }

      public FrameworkSelectionList.Builder setItemHeight(int height) {
         this.itemHeight = height;
         return this;
      }

      public FrameworkSelectionList.Builder setItemSprites(@Nullable FrameworkSelectionList.ItemSprites sprites) {
         this.itemSprites = sprites;
         return this;
      }

      public FrameworkSelectionList.Builder noItemSprites() {
         this.itemSprites = null;
         return this;
      }

      public FrameworkSelectionList.Builder setItemSpacing(int spacing) {
         this.itemSpacing = spacing;
         return this;
      }

      public FrameworkSelectionList.Builder setListBackground(@Nullable ResourceLocation texture) {
         this.listBackground = texture;
         return this;
      }

      public FrameworkSelectionList.Builder noListBackground() {
         this.listBackground = null;
         return this;
      }

      public FrameworkSelectionList.Builder setListBorder(Border border) {
         this.listBorder = border;
         return this;
      }

      public FrameworkSelectionList.Builder setListPadding(Padding padding) {
         this.listPadding = padding;
         return this;
      }

      public FrameworkSelectionList.Builder setScrollBarAlwaysVisible(boolean alwaysVisible) {
         this.scrollBarAlwaysVisible = alwaysVisible;
         return this;
      }

      public FrameworkSelectionList.Builder setScrollBarSpacing(int spacing) {
         this.scrollBarSpacing = spacing;
         return this;
      }

      public FrameworkSelectionList.Builder setScrollBarStyle(FrameworkSelectionList.ScrollBarStyle style) {
         this.scrollBarStyle = style;
         return this;
      }

      public FrameworkSelectionList.Builder setScrollerSprites(@Nullable FrameworkSelectionList.ScrollerSprites sprites) {
         this.scrollerSprites = sprites;
         return this;
      }

      public FrameworkSelectionList.Builder setScrollerWidth(int width) {
         this.scrollerWidth = width;
         return this;
      }

      public FrameworkSelectionList.Builder setMinScrollerHeight(int minHeight) {
         this.minScrollerHeight = minHeight;
         return this;
      }

      public FrameworkSelectionList.Builder setScrollBarBackground(@Nullable ResourceLocation texture) {
         this.scrollBarBackground = texture;
         return this;
      }

      public FrameworkSelectionList.Builder setScrollBarBorder(Border border) {
         this.scrollBarBorder = border;
         return this;
      }

      public FrameworkSelectionList.Builder setScrollBarPadding(Padding padding) {
         this.scrollBarPadding = padding;
         return this;
      }

      public FrameworkSelectionList.Builder setScrollBarContainerPadding(Padding padding) {
         this.scrollBarContainerPadding = padding;
         return this;
      }

      public FrameworkSelectionList.Builder setDependent(Supplier<Boolean> active) {
         this.activeSupplier = active;
         return this;
      }

      public FrameworkSelectionList.Builder setInitialItems(Consumer<Consumer<FrameworkSelectionList.Item>> items) {
         this.itemsSupplier = items;
         return this;
      }
   }

   public abstract static class Item extends Entry<FrameworkSelectionList.Item> {
      private boolean hovered;

      protected abstract void renderContent(
         GuiGraphics var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, boolean var9, boolean var10, float var11
      );

      private void setHovered(boolean hovered) {
         this.hovered = hovered;
      }

      public boolean isSelectable() {
         return true;
      }

      public Component getNarration() {
         return CommonComponents.EMPTY;
      }

      public final void render(
         GuiGraphics graphics, int index, int y, int x, int width, int height, int mouseX, int mouseY, boolean selected, float partialTick
      ) {
         this.renderContent(graphics, index, x, y, width, height, mouseX, mouseY, this.hovered, selected, partialTick);
      }

      protected void renderBackground(
         @Nullable FrameworkSelectionList.ItemSprites sprites,
         GuiGraphics graphics,
         int index,
         int x,
         int y,
         int width,
         int height,
         int mouseX,
         int mouseY,
         boolean hovered,
         boolean selected
      ) {
         if (sprites != null) {
            ResourceLocation sprite = sprites.getSprite(true, hovered, selected);
            if (sprite != null) {
               graphics.blitSprite(sprite, x, y, width, height);
            }
         }
      }
   }

   public static final class ItemSprites {
      private final ImmutableMap<Integer, ResourceLocation> map;

      private ItemSprites(
         @Nullable ResourceLocation enabled,
         @Nullable ResourceLocation disabled,
         @Nullable ResourceLocation enabledHovered,
         @Nullable ResourceLocation disabledHovered,
         @Nullable ResourceLocation enabledSelected,
         @Nullable ResourceLocation disabledSelected,
         @Nullable ResourceLocation enabledHoveredSelected,
         @Nullable ResourceLocation disabledHoveredSelected
      ) {
         com.google.common.collect.ImmutableMap.Builder<Integer, ResourceLocation> builder = ImmutableMap.builder();
         if (disabled != null) {
            builder.put(this.calculateKey(false, false, false), disabled);
         }

         if (enabled != null) {
            builder.put(this.calculateKey(true, false, false), enabled);
         }

         if (disabledHovered != null) {
            builder.put(this.calculateKey(false, true, false), disabledHovered);
         }

         if (enabledHovered != null) {
            builder.put(this.calculateKey(true, true, false), enabledHovered);
         }

         if (disabledSelected != null) {
            builder.put(this.calculateKey(false, false, true), disabledSelected);
         }

         if (enabledSelected != null) {
            builder.put(this.calculateKey(true, false, true), enabledSelected);
         }

         if (disabledHoveredSelected != null) {
            builder.put(this.calculateKey(false, true, true), disabledHoveredSelected);
         }

         if (enabledHoveredSelected != null) {
            builder.put(this.calculateKey(true, true, true), enabledHoveredSelected);
         }

         this.map = builder.build();
      }

      private int calculateKey(boolean enabled, boolean hovered, boolean selected) {
         int key = 0;
         if (enabled) {
            key |= 1;
         }

         if (hovered) {
            key |= 2;
         }

         if (selected) {
            key |= 4;
         }

         return key;
      }

      @Nullable
      public ResourceLocation getSprite(boolean enabled, boolean hovered, boolean selected) {
         return (ResourceLocation)this.map.get(this.calculateKey(enabled, hovered, selected));
      }

      public static FrameworkSelectionList.ItemSprites of(@Nullable ResourceLocation all) {
         return new FrameworkSelectionList.ItemSprites(all, all, all, all, all, all, all, all);
      }

      public static FrameworkSelectionList.ItemSprites of(
         @Nullable ResourceLocation enabled, @Nullable ResourceLocation disabled, @Nullable ResourceLocation enabledSelected
      ) {
         return new FrameworkSelectionList.ItemSprites(enabled, disabled, enabled, disabled, enabledSelected, disabled, enabledSelected, disabled);
      }

      public static FrameworkSelectionList.ItemSprites.Builder builder() {
         return new FrameworkSelectionList.ItemSprites.Builder();
      }

      public static class Builder {
         @Nullable
         private ResourceLocation enabled;
         @Nullable
         private ResourceLocation disabled;
         @Nullable
         private ResourceLocation enabledHovered;
         @Nullable
         private ResourceLocation disabledHovered;
         @Nullable
         private ResourceLocation enabledSelected;
         @Nullable
         private ResourceLocation disabledSelected;
         @Nullable
         private ResourceLocation enabledHoveredSelected;
         @Nullable
         private ResourceLocation disabledHoveredSelected;

         public FrameworkSelectionList.ItemSprites build() {
            return new FrameworkSelectionList.ItemSprites(
               this.enabled,
               this.disabled,
               this.enabledHovered,
               this.disabledHovered,
               this.enabledSelected,
               this.disabledSelected,
               this.enabledHoveredSelected,
               this.disabledHoveredSelected
            );
         }

         public FrameworkSelectionList.ItemSprites.Builder setEnabled(@Nullable ResourceLocation texture) {
            this.enabled = texture;
            return this;
         }

         public FrameworkSelectionList.ItemSprites.Builder setDisabled(@Nullable ResourceLocation texture) {
            this.disabled = texture;
            return this;
         }

         public FrameworkSelectionList.ItemSprites.Builder setEnabledHovered(@Nullable ResourceLocation texture) {
            this.enabledHovered = texture;
            return this;
         }

         public FrameworkSelectionList.ItemSprites.Builder setDisabledHovered(@Nullable ResourceLocation texture) {
            this.disabledHovered = texture;
            return this;
         }

         public FrameworkSelectionList.ItemSprites.Builder setEnabledSelected(@Nullable ResourceLocation texture) {
            this.enabledSelected = texture;
            return this;
         }

         public FrameworkSelectionList.ItemSprites.Builder setDisabledSelected(@Nullable ResourceLocation texture) {
            this.disabledSelected = texture;
            return this;
         }

         public FrameworkSelectionList.ItemSprites.Builder setEnabledHoveredSelected(@Nullable ResourceLocation texture) {
            this.enabledHoveredSelected = texture;
            return this;
         }

         public FrameworkSelectionList.ItemSprites.Builder setDisabledHoveredSelected(@Nullable ResourceLocation texture) {
            this.disabledHoveredSelected = texture;
            return this;
         }
      }
   }

   public enum ScrollBarStyle {
      DETACHED,
      MERGED;
   }

   public static final class ScrollerSprites {
      private final ResourceLocation enabled;
      @Nullable
      private final ResourceLocation disabled;
      private final ResourceLocation hovered;
      private final ResourceLocation dragging;

      private ScrollerSprites(ResourceLocation enabled, @Nullable ResourceLocation disabled, ResourceLocation hovered, ResourceLocation dragging) {
         this.enabled = enabled;
         this.disabled = disabled;
         this.hovered = hovered;
         this.dragging = dragging;
      }

      public static FrameworkSelectionList.ScrollerSprites of(ResourceLocation all) {
         return new FrameworkSelectionList.ScrollerSprites(all, all, all, all);
      }

      public static FrameworkSelectionList.ScrollerSprites of(ResourceLocation enabled, ResourceLocation disabled, ResourceLocation hovered) {
         return new FrameworkSelectionList.ScrollerSprites(enabled, disabled, hovered, hovered);
      }

      public static FrameworkSelectionList.ScrollerSprites of(
         ResourceLocation enabled, ResourceLocation disabled, ResourceLocation hovered, ResourceLocation dragging
      ) {
         return new FrameworkSelectionList.ScrollerSprites(enabled, disabled, hovered, dragging);
      }

      @Nullable
      public ResourceLocation get(boolean enabled, boolean hovered, boolean dragging) {
         if (!enabled) {
            return this.disabled;
         } else if (hovered) {
            return this.hovered;
         } else {
            return dragging ? this.dragging : this.enabled;
         }
      }
   }
}
