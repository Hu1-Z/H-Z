package dev.rilith.swinginglanterns.client.ui.core;

public interface UiInput {
   void layout(int var1, int var2);

   void render(UiCanvas var1, int var2, int var3);

   void tick();

   boolean mouseDown(double var1, double var3, int var5);

   boolean mouseUp(double var1, double var3, int var5);

   boolean mouseDrag(double var1, double var3, int var5, double var6, double var8);

   boolean scroll(double var1, double var3, double var5, double var7);

   boolean key(int var1, int var2);

   boolean charTyped(int var1);
}
