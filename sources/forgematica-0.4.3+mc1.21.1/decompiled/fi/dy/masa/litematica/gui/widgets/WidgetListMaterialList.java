package fi.dy.masa.litematica.gui.widgets;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.litematica.gui.GuiMaterialList;
import fi.dy.masa.litematica.gui.Icons;
import fi.dy.masa.litematica.materials.MaterialListEntry;
import fi.dy.masa.litematica.materials.MaterialListSorter;
import fi.dy.masa.malilib.gui.LeftRight;
import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import fi.dy.masa.malilib.gui.widgets.WidgetSearchBar;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class WidgetListMaterialList extends WidgetListBase<MaterialListEntry, WidgetMaterialListEntry> {
   private static int lastScrollbarPosition;
   private final GuiMaterialList gui;
   private final MaterialListSorter sorter;
   private boolean scrollbarRestored;

   public WidgetListMaterialList(int x, int y, int width, int height, GuiMaterialList parent) {
      super(x, y, width, height, null);
      this.browserEntryHeight = 22;
      this.gui = parent;
      this.widgetSearchBar = new WidgetSearchBar(x + 2, y + 8, width - 16, 14, 0, Icons.FILE_ICON_SEARCH, LeftRight.RIGHT);
      this.widgetSearchBar.setZLevel(1);
      this.sorter = new MaterialListSorter(parent.getMaterialList());
      this.shouldSortList = true;
   }

   public void drawContents(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks) {
      super.drawContents(drawContext, mouseX, mouseY, partialTicks);
      lastScrollbarPosition = this.scrollBar.getValue();
   }

   protected void offsetSelectionOrScrollbar(int amount, boolean changeSelection) {
      super.offsetSelectionOrScrollbar(amount, changeSelection);
      lastScrollbarPosition = this.scrollBar.getValue();
   }

   protected WidgetMaterialListEntry createHeaderWidget(int x, int y, int listIndexStart, int usableHeight, int usedHeight) {
      int height = this.browserEntryHeight;
      return usedHeight + height > usableHeight ? null : this.createListEntryWidget(x, y, listIndexStart, true, (MaterialListEntry)null);
   }

   protected Collection<MaterialListEntry> getAllEntries() {
      return this.gui.getMaterialList().getMaterialsFiltered(true);
   }

   protected Comparator<MaterialListEntry> getComparator() {
      return this.sorter;
   }

   protected List<String> getEntryStringsForFilter(MaterialListEntry entry) {
      ItemStack stack = entry.getStack();
      ResourceLocation rl = BuiltInRegistries.ITEM.getKey(stack.getItem());
      return rl != null
         ? ImmutableList.of(stack.getHoverName().getString().toLowerCase(), rl.toString().toLowerCase())
         : ImmutableList.of(stack.getHoverName().getString().toLowerCase());
   }

   protected void refreshBrowserEntries() {
      super.refreshBrowserEntries();
      if (!this.scrollbarRestored && lastScrollbarPosition <= this.scrollBar.getMaxValue()) {
         this.scrollBar.setValue(lastScrollbarPosition);
         this.scrollbarRestored = true;
         this.reCreateListEntryWidgets();
      }
   }

   protected WidgetMaterialListEntry createListEntryWidget(int x, int y, int listIndex, boolean isOdd, @Nullable MaterialListEntry entry) {
      return new WidgetMaterialListEntry(
         x, y, this.browserEntryWidth, this.getBrowserEntryHeightFor(entry), isOdd, this.gui.getMaterialList(), entry, listIndex, this
      );
   }
}
