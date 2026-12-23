package com.github.franckyi.guapi.api;

import com.github.franckyi.guapi.api.node.Scene;
import net.minecraft.client.gui.screens.Screen;

public interface ScreenHandler {
   void showScene(Scene var1);

   void replaceScene(Scene var1);

   void hideScene();

   Screen getGuapiScreen();
}
