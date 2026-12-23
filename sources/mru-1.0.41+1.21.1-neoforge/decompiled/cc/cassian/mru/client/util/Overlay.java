package cc.cassian.mru.client.util;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

public interface Overlay {
   void render(GuiGraphics var1, DeltaTracker var2);
}
