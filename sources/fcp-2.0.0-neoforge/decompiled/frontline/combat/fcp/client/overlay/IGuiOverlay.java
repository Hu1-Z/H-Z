package frontline.combat.fcp.client.overlay;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;

@FunctionalInterface
public interface IGuiOverlay extends Layer {
   void render(Gui var1, GuiGraphics var2, float var3, int var4, int var5);

   default void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
      this.render(Minecraft.getInstance().gui, guiGraphics, deltaTracker.getGameTimeDeltaPartialTick(true), guiGraphics.guiWidth(), guiGraphics.guiHeight());
   }
}
