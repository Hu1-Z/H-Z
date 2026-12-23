package dev.rilith.swinginglanterns.client.ui.core;

import dev.rilith.swinginglanterns.client.ui.preview.PreviewFrame;
import java.util.List;

public interface UiCanvas {
   int width();

   int height();

   int guiScale();

   float physicalScale();

   boolean supportsZoom();

   void fill(int var1, int var2, int var3, int var4, int var5);

   void gradientV(int var1, int var2, int var3, int var4, int var5, int var6);

   int textWidth(String var1);

   int lineHeight();

   String trim(String var1, int var2);

   List<String> wrap(String var1, int var2);

   void text(String var1, int var2, int var3, int var4, boolean var5);

   void blit(UiTexture var1, int var2, int var3, int var4, int var5, float var6, float var7, int var8, int var9, int var10);

   void item(UiItem var1, int var2, int var3);

   void pushClip(int var1, int var2, int var3, int var4);

   void popClip();

   void push();

   void pop();

   void translate(float var1, float var2);

   void scale(float var1);

   void pushAlpha(float var1);

   void popAlpha();

   void batch(Runnable var1);

   void beginOverlay();

   void endOverlay();

   void cursor(UiCursor var1);

   void preview(PreviewFrame var1, int var2, int var3, int var4, int var5);
}
