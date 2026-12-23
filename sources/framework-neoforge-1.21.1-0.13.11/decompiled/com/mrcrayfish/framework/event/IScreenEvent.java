package com.mrcrayfish.framework.event;

import com.mrcrayfish.framework.api.event.IFrameworkEvent;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public interface IScreenEvent extends IFrameworkEvent {
   @FunctionalInterface
   interface AfterDraw extends IScreenEvent {
      void handle(Screen var1, GuiGraphics var2, int var3, int var4, float var5);
   }

   @FunctionalInterface
   interface AfterDrawContainerBackground extends IScreenEvent {
      void handle(AbstractContainerScreen<?> var1, GuiGraphics var2, int var3, int var4);
   }

   @FunctionalInterface
   interface BeforeDraw extends IScreenEvent {
      void handle(Screen var1, GuiGraphics var2, int var3, int var4, float var5);
   }

   @FunctionalInterface
   interface Closed extends IScreenEvent {
      void handle(Screen var1);
   }

   @FunctionalInterface
   interface Init extends IScreenEvent {
      void handle(Screen var1);
   }

   interface ModifyWidgets extends IScreenEvent {
      void handle(Screen var1, List<AbstractWidget> var2, Consumer<AbstractWidget> var3, Consumer<AbstractWidget> var4);
   }

   @FunctionalInterface
   interface Opened extends IScreenEvent {
      void handle(Screen var1);
   }
}
