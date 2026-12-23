package noppes.npcs.client.overlay;

import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.client.gui.GuiGraphics;
import noppes.npcs.api.overlay.ILabel;
import noppes.npcs.api.overlay.IOverlay;
import noppes.npcs.api.overlay.IOverlayComponent;
import noppes.npcs.api.overlay.IRenderItemOverlay;
import noppes.npcs.api.overlay.ITexturedRect;

public class Overlay {
   private final Queue<IOverlayRenderComponent> components = new ArrayDeque<>();
   private final int linkSide;

   public Overlay(IOverlay overlay) {
      this.linkSide = overlay.getLinkSide();

      for (IOverlayComponent component : overlay.getComponents()) {
         if (component instanceof ILabel) {
            this.components.add(new OverlayLabelComponent((ILabel)component));
         } else if (component instanceof IRenderItemOverlay) {
            this.components.add(new OverlayRenderItemComponent((IRenderItemOverlay)component));
         } else if (component instanceof ITexturedRect) {
            this.components.add(new OverlayTexturedRectComponent((ITexturedRect)component));
         }
      }
   }

   public void render(GuiGraphics graphics) {
      graphics.pose().pushPose();

      for (IOverlayRenderComponent component : this.components) {
         component.render(graphics, this.linkSide);
      }

      graphics.pose().popPose();
   }
}
