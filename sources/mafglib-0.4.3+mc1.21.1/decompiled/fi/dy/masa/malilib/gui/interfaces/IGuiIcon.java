package fi.dy.masa.malilib.gui.interfaces;

import net.minecraft.resources.ResourceLocation;

public interface IGuiIcon {
   int getWidth();

   int getHeight();

   int getU();

   int getV();

   void renderAt(int var1, int var2, float var3, boolean var4, boolean var5);

   ResourceLocation getTexture();
}
