package fi.dy.masa.malilib.gui.widgets;

import fi.dy.masa.malilib.gui.interfaces.IDirectoryNavigator;
import fi.dy.masa.malilib.gui.interfaces.IFileBrowserIconProvider;
import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.FileNameUtils;
import java.io.File;
import net.minecraft.client.gui.GuiGraphics;

public class WidgetDirectoryEntry extends WidgetListEntryBase<WidgetFileBrowserBase.DirectoryEntry> {
   protected final IDirectoryNavigator navigator;
   protected final WidgetFileBrowserBase.DirectoryEntry entry;
   protected final IFileBrowserIconProvider iconProvider;
   protected final boolean isOdd;

   public WidgetDirectoryEntry(
      int x,
      int y,
      int width,
      int height,
      boolean isOdd,
      WidgetFileBrowserBase.DirectoryEntry entry,
      int listIndex,
      IDirectoryNavigator navigator,
      IFileBrowserIconProvider iconProvider
   ) {
      super(x, y, width, height, entry, listIndex);
      this.isOdd = isOdd;
      this.entry = entry;
      this.navigator = navigator;
      this.iconProvider = iconProvider;
   }

   public WidgetFileBrowserBase.DirectoryEntry getDirectoryEntry() {
      return this.entry;
   }

   @Override
   protected boolean onMouseClickedImpl(int mouseX, int mouseY, int mouseButton) {
      if (this.entry.getType() == WidgetFileBrowserBase.DirectoryEntryType.DIRECTORY) {
         this.navigator.switchToDirectory(new File(this.entry.getDirectory(), this.entry.getName()));
         return true;
      } else {
         return super.onMouseClickedImpl(mouseX, mouseY, mouseButton);
      }
   }

   @Override
   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      if (selected || this.isMouseOver(mouseX, mouseY)) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, 1895825407);
      } else if (this.isOdd) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, 553648127);
      } else {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, 956301311);
      }

      IGuiIcon icon = null;

      icon = switch (this.entry.getType()) {
         case DIRECTORY -> this.iconProvider.getIconDirectory();
         default -> this.iconProvider.getIconForFile(this.entry.getFullPath());
      };
      int iconWidth = icon != null ? icon.getWidth() : 0;
      int xOffset = iconWidth + 2;
      if (icon != null) {
         RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.bindTexture(icon.getTexture());
         icon.renderAt(this.x, this.y + (this.height - icon.getHeight()) / 2, this.zLevel + 10, false, false);
      }

      if (selected) {
         RenderUtils.drawOutline(this.x, this.y, this.width, this.height, -286331154);
      }

      int yOffset = (this.height - this.fontHeight) / 2 + 1;
      this.drawString(this.x + xOffset + 2, this.y + yOffset, -1, this.getDisplayName(), drawContext);
      super.render(mouseX, mouseY, selected, drawContext);
   }

   protected String getDisplayName() {
      return this.entry.getType() == WidgetFileBrowserBase.DirectoryEntryType.DIRECTORY
         ? this.entry.getDisplayName()
         : FileNameUtils.getFileNameWithoutExtension(this.entry.getDisplayName());
   }
}
