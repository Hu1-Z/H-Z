package fi.dy.masa.litematica.gui.widgets;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.Icons;
import fi.dy.masa.litematica.schematic.projects.SchematicProject;
import fi.dy.masa.litematica.schematic.projects.SchematicVersion;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntry;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntryType;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.io.File;
import java.io.FileFilter;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;

public class WidgetSchematicProjectBrowser extends WidgetFileBrowserBase implements ISelectionListener<DirectoryEntry> {
   @Nullable
   private SchematicProject selectedProject;
   private final ISelectionListener<DirectoryEntry> selectionListener;
   protected final int infoWidth;

   public WidgetSchematicProjectBrowser(int x, int y, int width, int height, ISelectionListener<DirectoryEntry> selectionListener) {
      super(x, y, width, height, DataManager.getDirectoryCache(), "version_control", DataManager.getSchematicsBaseDirectory(), null, Icons.DUMMY);
      this.selectionListener = selectionListener;
      this.browserEntryHeight = 14;
      this.infoWidth = 170;
      this.setSelectionListener(this);
   }

   protected File getRootDirectory() {
      return DataManager.getSchematicsBaseDirectory();
   }

   protected FileFilter getFileFilter() {
      return WidgetAreaSelectionBrowser.JSON_FILTER;
   }

   protected int getBrowserWidthForTotalWidth(int width) {
      return super.getBrowserWidthForTotalWidth(width) - this.infoWidth;
   }

   public void onSelectionChange(@Nullable DirectoryEntry entry) {
      if (entry != null) {
         if (entry.getType() == DirectoryEntryType.FILE) {
            this.selectedProject = DataManager.getSchematicProjectsManager().loadProjectFromFile(entry.getFullPath(), false);
         } else {
            this.selectedProject = null;
         }
      }

      this.selectionListener.onSelectionChange(entry);
   }

   protected void drawAdditionalContents(int mouseX, int mouseY, GuiGraphics drawContext) {
      int x = this.posX + this.totalWidth - this.infoWidth + 4;
      int y = this.posY + 4;
      int infoHeight = 100;
      RenderUtils.drawOutlinedBox(x - 4, y - 4, this.infoWidth, infoHeight, -1610612736, -6710887);
      SchematicProject project = this.selectedProject;
      if (project != null) {
         String w = GuiBase.TXT_WHITE;
         String r = GuiBase.TXT_RST;
         int color = -5197648;
         String str = StringUtils.translate("litematica.gui.label.schematic_projects.project", new Object[0]);
         this.drawString(drawContext, str, x, y, color);
         y += 12;
         this.drawString(drawContext, w + project.getName() + r, x + 8, y, color);
         y += 12;
         int versionId = project.getCurrentVersionId();
         String strVer = w + (versionId >= 0 ? String.valueOf(versionId + 1) : "N/A") + r;
         str = StringUtils.translate("litematica.gui.label.schematic_projects.version", new Object[]{strVer, w + project.getVersionCount() + r});
         this.drawString(drawContext, str, x, y, color);
         y += 12;
         SchematicVersion version = project.getCurrentVersion();
         if (version != null) {
            str = StringUtils.translate("litematica.gui.label.schematic_projects.origin", new Object[0]);
            this.drawString(drawContext, str, x, y, color);
            y += 12;
            BlockPos o = project.getOrigin();
            str = String.format("x: %s%d%s, y: %s%d%s, z: %s%d%s", w, o.getX(), r, w, o.getY(), r, w, o.getZ(), r);
            this.drawString(drawContext, str, x + 8, y, color);
         }
      }
   }
}
