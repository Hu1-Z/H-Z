package fi.dy.masa.malilib.gui.widgets;

import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.render.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;

public class WidgetInfoIcon extends WidgetHoverInfo {
   protected final IGuiIcon icon;

   public WidgetInfoIcon(int x, int y, IGuiIcon icon, String key, Object... args) {
      super(x, y, icon.getWidth(), icon.getHeight(), key, args);
      this.icon = icon;
   }

   @Override
   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.bindTexture(this.icon.getTexture());
      this.icon.renderAt(this.x, this.y, this.zLevel, false, selected);
   }
}
