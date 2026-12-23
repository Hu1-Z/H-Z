package fi.dy.masa.litematica.render.infohud;

import fi.dy.masa.malilib.config.HudAlignment;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

public interface IInfoHudRenderer {
   boolean getShouldRenderText(RenderPhase var1);

   default boolean getShouldRenderCustom() {
      return false;
   }

   default boolean shouldRenderInGuis() {
      return false;
   }

   List<String> getText(RenderPhase var1);

   default int render(int xOffset, int yOffset, HudAlignment alignment, GuiGraphics drawContext) {
      return 0;
   }
}
