package com.github.franckyi.guapi.api.theme;

import com.github.franckyi.guapi.api.EventTarget;
import com.github.franckyi.guapi.api.event.ScreenEvent;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.util.ScreenEventType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public interface Skin<N extends Node> extends EventTarget {
   boolean preRender(N var1, GuiGraphics var2, int var3, int var4, float var5);

   void render(N var1, GuiGraphics var2, int var3, int var4, float var5);

   void postRender(N var1, GuiGraphics var2, int var3, int var4, float var5);

   int computeWidth(N var1);

   int computeHeight(N var1);

   <E extends ScreenEvent> void onEvent(ScreenEventType<E> var1, E var2);

   default Minecraft mc() {
      return Minecraft.getInstance();
   }

   default Font font() {
      return this.mc().font;
   }
}
