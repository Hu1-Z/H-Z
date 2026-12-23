package fi.dy.masa.litematica.gui.widgets;

import fi.dy.masa.litematica.schematic.projects.SchematicProject;
import fi.dy.masa.litematica.schematic.projects.SchematicVersion;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

public class WidgetSchematicVersion extends WidgetListEntryBase<SchematicVersion> {
   private final SchematicProject project;
   private final boolean isOdd;

   public WidgetSchematicVersion(int x, int y, int width, int height, boolean isOdd, SchematicVersion entry, int listIndex, SchematicProject project) {
      super(x, y, width, height, entry, listIndex);
      this.project = project;
      this.isOdd = isOdd;
   }

   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      boolean versionSelected = this.project.getCurrentVersion() == this.entry;
      if (selected || versionSelected || this.isMouseOver(mouseX, mouseY)) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, -1603243920);
      } else if (this.isOdd) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, -1609560048);
      } else {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, -1607454672);
      }

      if (versionSelected) {
         RenderUtils.drawOutline(this.x, this.y, this.width, this.height, -2039584);
      }

      String str = StringUtils.translate(
         "litematica.gui.label.schematic_projects.version_entry",
         new Object[]{((SchematicVersion)this.entry).getVersion(), ((SchematicVersion)this.entry).getName()}
      );
      this.drawString(this.x + 4, this.y + 4, -1, str, drawContext);
   }

   public void postRenderHovered(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      List<String> text = new ArrayList<>();
      RenderUtils.drawHoverText(mouseX, mouseY, text, drawContext);
   }
}
