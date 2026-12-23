package com.moulberry.axiom;

import com.moulberry.axiom.screen.SwitchBuilderToolScreen;
import com.moulberry.axiom.screen.SwitchHotbarScreen;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class ContextMenuManager {
   private static final ContextMenuManager INSTANCE = new ContextMenuManager();
   private int lastScreenWidth;
   private int lastScreenHeight = 0;
   private class_437 activeScreen;

   public static ContextMenuManager getInstance() {
      return INSTANCE;
   }

   public void open(class_437 screen) {
      if (this.activeScreen == null) {
         class_310.method_1551().field_1729.method_1610();
      }

      class_310.method_1551().field_1690.field_1904.method_23481(false);
      class_310.method_1551().field_1690.field_1886.method_23481(false);
      this.activeScreen = screen;
      this.activeScreen.method_25423(class_310.method_1551(), this.lastScreenWidth, this.lastScreenHeight);
   }

   public void close() {
      if (this.activeScreen != null) {
         this.activeScreen.method_25419();
         this.activeScreen = null;
         class_310.method_1551().field_1729.method_1612();
      }
   }

   public boolean isActive() {
      return this.activeScreen != null;
   }

   public class_437 getActiveScreen() {
      return this.activeScreen;
   }

   public void slotSelected(int index) {
      if (this.activeScreen instanceof SwitchHotbarScreen switchHotbarScreen) {
         switchHotbarScreen.slotSelected(index);
      }

      if (this.activeScreen instanceof SwitchBuilderToolScreen switchBuilderToolScreen) {
         switchBuilderToolScreen.slotSelected(index);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      return this.activeScreen.method_25401(mouseX, mouseY, scrollX, scrollY);
   }

   public void mouseClicked(double mx, double my, int button) {
      this.activeScreen.method_25402(mx, my, button);
   }

   public void mouseReleased(double mx, double my, int button) {
      this.activeScreen.method_25406(mx, my, button);
   }

   public void mouseDragged(double mx, double my, int button, double dx, double dy) {
      this.activeScreen.method_25403(mx, my, button, dx, dy);
   }

   public void mouseMoved(double mx, double my) {
      this.activeScreen.method_16014(mx, my);
   }

   public void render(class_332 guiGraphics, int screenWidth, int screenHeight, float partialTick) {
      if (this.activeScreen != null) {
         if (this.lastScreenWidth != screenWidth || this.lastScreenHeight != screenHeight) {
            this.activeScreen.method_25410(class_310.method_1551(), screenWidth, screenHeight);
         }

         class_310 client = class_310.method_1551();
         int mx = (int)(client.field_1729.method_1603() * client.method_22683().method_4486() / client.method_22683().method_4480());
         int my = (int)(client.field_1729.method_1604() * client.method_22683().method_4502() / client.method_22683().method_4507());
         this.activeScreen.method_25394(guiGraphics, mx, my, partialTick);
      }

      this.lastScreenWidth = screenWidth;
      this.lastScreenHeight = screenHeight;
   }
}
