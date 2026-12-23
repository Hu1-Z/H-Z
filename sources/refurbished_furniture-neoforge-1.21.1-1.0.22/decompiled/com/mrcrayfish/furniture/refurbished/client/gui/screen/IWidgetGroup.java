package com.mrcrayfish.furniture.refurbished.client.gui.screen;

import java.util.List;
import net.minecraft.client.gui.components.events.GuiEventListener;

public interface IWidgetGroup {
   List<GuiEventListener> getWidgets();
}
