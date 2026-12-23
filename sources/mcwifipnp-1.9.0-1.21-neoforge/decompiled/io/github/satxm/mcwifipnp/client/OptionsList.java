package io.github.satxm.mcwifipnp.client;

import com.google.common.collect.ImmutableList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class OptionsList extends ContainerObjectSelectionList<OptionsList.Entry> {
   public static final int COLUMN_WIDTH = 150;
   public static final int GAP = 10;
   public final Screen screen;
   public final Font font;

   public OptionsList(Minecraft minecraft, int width, HeaderAndFooterLayout layout, Screen screen, Font font) {
      super(minecraft, width, layout.getContentHeight(), layout.getHeaderHeight(), 25);
      this.centerListVertically = false;
      this.screen = screen;
      this.font = font;
   }

   public void add(AbstractWidget widgets) {
      this.add(widgets, null);
   }

   public void add(AbstractWidget left, @Nullable AbstractWidget right) {
      this.addEntry(new OptionsList.Entry(left, right));
   }

   public void add(Component labelLeft, AbstractWidget left) {
      this.addEntry(new OptionsList.LabeledEntry(labelLeft, left, null, null));
   }

   public void add(Component labelLeft, AbstractWidget left, Component labelRight, AbstractWidget right) {
      this.addEntry(new OptionsList.LabeledEntry(labelLeft, left, labelRight, right));
   }

   public int getRowWidth() {
      return 340;
   }

   protected class Entry extends net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry<OptionsList.Entry> {
      protected final List<AbstractWidget> children;
      protected static final int X_OFFSET = 160;

      Entry(AbstractWidget left, @Nullable AbstractWidget right) {
         this.children = right == null ? ImmutableList.of(left) : ImmutableList.of(left, right);
      }

      public void render(
         GuiGraphics p_281311_, int x, int y, int p_94499_, int p_94500_, int p_94501_, int p_94502_, int p_94503_, boolean p_94504_, float p_94505_
      ) {
         int xStart = OptionsList.this.screen.width / 2 - 150 - 5;

         for (AbstractWidget abstractwidget : this.children) {
            abstractwidget.setPosition(xStart, y);
            abstractwidget.render(p_281311_, p_94502_, p_94503_, p_94505_);
            xStart += 160;
         }
      }

      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      public List<? extends NarratableEntry> narratables() {
         return this.children;
      }
   }

   protected class LabeledEntry extends OptionsList.Entry {
      protected final AbstractWidget left;
      protected final AbstractWidget right;
      protected final Component labelLeft;
      protected final Component labelRight;

      LabeledEntry(Component labelLeft, AbstractWidget left, Component labelRight, AbstractWidget right) {
         super(left, right);
         this.left = left;
         this.right = right;
         this.labelLeft = labelLeft;
         this.labelRight = labelRight;
      }

      @Override
      public void render(
         GuiGraphics guiGraphics, int x, int y, int p_94499_, int p_94500_, int p_94501_, int p_94502_, int p_94503_, boolean p_94504_, float p_94505_
      ) {
         int xStart = OptionsList.this.screen.width / 2 - 150 - 5;
         guiGraphics.drawString(OptionsList.this.font, this.labelLeft, xStart, y + (this.left.getHeight() - 9) / 2, 16777215);
         if (this.right == null) {
            xStart += 160;
         }

         this.left.setPosition(xStart + (150 - this.left.getWidth()), y);
         this.left.render(guiGraphics, p_94502_, p_94503_, p_94505_);
         if (this.right != null) {
            xStart += 160;
            guiGraphics.drawString(OptionsList.this.font, this.labelRight, xStart, y + (this.right.getHeight() - 9) / 2, 16777215);
            this.right.setPosition(xStart + (150 - this.right.getWidth()), y);
            this.right.render(guiGraphics, p_94502_, p_94503_, p_94505_);
         }
      }
   }
}
