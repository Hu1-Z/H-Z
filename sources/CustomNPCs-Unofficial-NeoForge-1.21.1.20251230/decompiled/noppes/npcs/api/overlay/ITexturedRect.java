package noppes.npcs.api.overlay;

public interface ITexturedRect extends IOverlayComponent {
   String getTexture();

   ITexturedRect setTexture(String var1);

   int getWidth();

   ITexturedRect setWidth(int var1);

   int getHeight();

   ITexturedRect setHeight(int var1);

   float[] getUV();

   ITexturedRect setUV(float var1, float var2, float var3, float var4);

   ITexturedRect setRGB(float var1, float var2, float var3, float var4);

   float[] getRGB();

   int getTextureX();

   int getTextureY();

   int getTextureMaxX();

   int getTextureMaxY();

   ITexturedRect setTextureOffset(int var1, int var2);

   ITexturedRect setTextureMaxSize(int var1, int var2);
}
