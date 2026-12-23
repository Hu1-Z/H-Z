package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.gui.widgets.WidgetSchematicBrowser;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetDirectoryEntry;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntry;
import java.io.File;
import javax.annotation.Nullable;

public abstract class GuiSchematicBrowserBase extends GuiListBase<DirectoryEntry, WidgetDirectoryEntry, WidgetSchematicBrowser> {
   public GuiSchematicBrowserBase(int browserX, int browserY) {
      super(browserX, browserY);
   }

   protected WidgetSchematicBrowser createListWidget(int listX, int listY) {
      return new WidgetSchematicBrowser(listX, listY, 100, 100, this, this.getSelectionListener());
   }

   public abstract String getBrowserContext();

   public abstract File getDefaultDirectory();

   @Nullable
   protected ISelectionListener<DirectoryEntry> getSelectionListener() {
      return null;
   }

   protected int getBrowserWidth() {
      return this.width - 20;
   }

   protected int getBrowserHeight() {
      return this.height - 70;
   }

   public int getMaxInfoHeight() {
      return this.getBrowserHeight();
   }
}
