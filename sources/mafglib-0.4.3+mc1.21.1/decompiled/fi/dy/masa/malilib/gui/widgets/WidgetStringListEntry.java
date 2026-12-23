package fi.dy.masa.malilib.gui.widgets;

import fi.dy.masa.malilib.render.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;

public class WidgetStringListEntry extends WidgetListEntryBase<String> {
   private final boolean isOdd;

   public WidgetStringListEntry(int x, int y, int width, int height, boolean isOdd, String entry, int listIndex) {
      super(x, y, width, height, entry, listIndex);
      this.isOdd = isOdd;
   }

   @Override
   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      if (selected || this.isMouseOver(mouseX, mouseY)) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, -1603243920);
      } else if (this.isOdd) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, -1609560048);
      } else {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, -1607454672);
      }

      if (selected) {
         RenderUtils.drawOutline(this.x, this.y, this.width, this.height, -7286544);
      }

      int yOffset = (this.height - this.fontHeight) / 2 + 1;
      this.drawStringWithShadow(this.x + 2, this.y + yOffset, -1, this.entry, drawContext);
      super.render(mouseX, mouseY, selected, drawContext);
   }
}
