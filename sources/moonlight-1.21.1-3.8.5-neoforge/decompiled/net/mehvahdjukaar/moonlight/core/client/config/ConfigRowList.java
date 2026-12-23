package net.mehvahdjukaar.moonlight.core.client.config;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class ConfigRowList extends ContainerObjectSelectionList<ConfigRow> {
   private boolean drawFooterSeparator = true;
   private int rowWidth = 280;

   public ConfigRowList(Minecraft minecraft, int width, int height, int y, int itemHeight) {
      super(minecraft, width, height, y, itemHeight);
   }

   public void setRows(List<ConfigRow> rows) {
      this.clearEntries();

      for (ConfigRow row : rows) {
         this.addEntry(row);
      }

      this.clampScrollAmount();
   }

   @Nullable
   ConfigRow getHovered(double mouseX, double mouseY) {
      return !this.isMouseOver(mouseX, mouseY) ? null : this.getEntryAtPosition(mouseX, mouseY);
   }

   private int rowHeight(int index) {
      return ((ConfigRow)this.children().get(index)).height(this.itemHeight);
   }

   protected int getRowTop(int index) {
      int top = this.getY() + 4 - (int)this.getScrollAmount() + this.headerHeight;

      for (int i = 0; i < index; i++) {
         top += this.rowHeight(i);
      }

      return top;
   }

   protected int getRowBottom(int index) {
      return this.getRowTop(index) + this.rowHeight(index);
   }

   protected int getMaxPosition() {
      int height = this.headerHeight;

      for (int i = 0; i < this.getItemCount(); i++) {
         height += this.rowHeight(i);
      }

      return height;
   }

   @Nullable
   protected ConfigRow getEntryAtPosition(double mouseX, double mouseY) {
      int center = this.getX() + this.width / 2;
      int halfRow = this.getRowWidth() / 2;
      if (!(mouseX < center - halfRow) && !(mouseX > center + halfRow)) {
         int y = Mth.floor(mouseY - this.getY()) - this.headerHeight + (int)this.getScrollAmount() - 4;
         if (y < 0) {
            return null;
         }

         for (int i = 0; i < this.getItemCount(); i++) {
            y -= this.rowHeight(i);
            if (y < 0) {
               return (ConfigRow)this.children().get(i);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   protected void renderListItems(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      int left = this.getRowLeft();
      int width = this.getRowWidth();
      int top = this.getRowTop(0);

      for (int i = 0; i < this.getItemCount(); i++) {
         int height = this.rowHeight(i);
         if (top + height >= this.getY() && top <= this.getBottom()) {
            this.renderItem(graphics, mouseX, mouseY, partialTick, i, left, top, width, height - 4);
         }

         top += height;
      }
   }

   public int getRowWidth() {
      return this.rowWidth;
   }

   void setRowWidth(int rowWidth) {
      this.rowWidth = rowWidth;
   }

   protected int getScrollbarPosition() {
      return this.getX() + this.width / 2 + this.getRowWidth() / 2 + 6;
   }

   void setTopPadding(int padding) {
      this.setRenderHeader(padding > 0, Math.max(0, padding));
   }

   void setDrawFooterSeparator(boolean draw) {
      this.drawFooterSeparator = draw;
   }

   protected void renderListSeparators(GuiGraphics graphics) {
      if (this.drawFooterSeparator) {
         GuiHelper.renderFooterSeparator(graphics, this.getX(), this.getBottom(), this.getWidth());
      }
   }
}
