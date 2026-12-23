package noppes.npcs.api.wrapper;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.api.overlay.ITexturedRect;

public class OverlayTexturedRectWrapper extends OverlayComponentWrapper implements ITexturedRect {
   private String texture;
   private int width;
   private int height;
   private float[] uv;
   private float[] rgb;
   int textureX;
   int textureY = -1;
   int textureMaxX;
   int textureMaxY = -1;

   public OverlayTexturedRectWrapper(int id, int x, int y, String texture, int width, int height) {
      super(id, x, y);
      this.texture = texture;
      this.width = width;
      this.height = height;
   }

   public OverlayTexturedRectWrapper(int id, int x, int y, String texture, int width, int height, int textureX, int textureY) {
      super(id, x, y);
      this.texture = texture;
      this.width = width;
      this.height = height;
      this.setTextureOffset(textureX, textureY);
   }

   public OverlayTexturedRectWrapper(int id, int x, int y, String texture, int width, int height, int textureX, int textureY, int textureMaxX, int textureMaxY) {
      super(id, x, y);
      this.texture = texture;
      this.width = width;
      this.height = height;
      this.setTextureOffset(textureX, textureY);
      this.setTextureMaxSize(textureMaxX, textureMaxY);
   }

   @Override
   public int getTextureX() {
      return this.textureX;
   }

   @Override
   public int getTextureY() {
      return this.textureY;
   }

   @Override
   public int getTextureMaxX() {
      return this.textureMaxX;
   }

   @Override
   public int getTextureMaxY() {
      return this.textureMaxY;
   }

   @Override
   public ITexturedRect setTextureOffset(int offsetX, int offsetY) {
      this.textureX = offsetX;
      this.textureY = offsetY;
      return this;
   }

   @Override
   public ITexturedRect setTextureMaxSize(int textureMaxX, int textureMaxY) {
      this.textureMaxX = textureMaxX;
      this.textureMaxY = textureMaxY;
      return this;
   }

   @Override
   public String getTexture() {
      return this.texture;
   }

   @Override
   public ITexturedRect setTexture(String texture) {
      this.texture = texture;
      return this;
   }

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public ITexturedRect setWidth(int width) {
      this.width = width;
      return this;
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   @Override
   public ITexturedRect setHeight(int height) {
      this.height = height;
      return this;
   }

   @Override
   public int getType() {
      return 1;
   }

   @Override
   public ITexturedRect setUV(float x1, float y1, float x2, float y2) {
      this.uv = new float[]{x1, y1, x2, y2};
      return this;
   }

   @Override
   public ITexturedRect setRGB(float r, float g, float b, float a) {
      this.rgb = new float[]{r, g, b, a};
      return this;
   }

   @Override
   public float[] getRGB() {
      return this.rgb;
   }

   @Override
   public float[] getUV() {
      return this.uv;
   }

   @Override
   public void toNbt(CompoundTag compound) {
      super.toNbt(compound);
      compound.putString("texture", this.texture);
      compound.putInt("width", this.width);
      compound.putInt("height", this.height);
      if (this.uv != null) {
         int r = (int)(this.uv[0] * 255.0F);
         int g = (int)(this.uv[1] * 255.0F);
         int b = (int)(this.uv[2] * 255.0F);
         int a = (int)(this.uv[3] * 255.0F);
         int rgb = (r << 24) + (g << 16) + (b << 8) + a;
         compound.putInt("u", rgb);
      }

      if (this.rgb != null) {
         int r = (int)(this.rgb[0] * 255.0F);
         int g = (int)(this.rgb[1] * 255.0F);
         int b = (int)(this.rgb[2] * 255.0F);
         int a = (int)(this.rgb[3] * 255.0F);
         int rgb = (r << 24) + (g << 16) + (b << 8) + a;
         compound.putInt("c", rgb);
      }

      if (this.textureX >= 0 && this.textureY >= 0) {
         compound.putIntArray("texPos", new int[]{this.textureX, this.textureY});
      }

      if (this.textureMaxX >= 0 && this.textureMaxY >= 0) {
         compound.putIntArray("texPosMax", new int[]{this.textureMaxX, this.textureMaxY});
      }
   }

   @Override
   public void fromNbt(CompoundTag compound) {
      super.fromNbt(compound);
      this.texture = compound.getString("texture");
      this.width = compound.getInt("width");
      this.height = compound.getInt("height");
      if (compound.contains("c")) {
         int uv = compound.getInt("c");
         this.setRGB((uv >> 24 & 0xFF) / 255.0F, (uv >> 16 & 0xFF) / 255.0F, (uv >> 8 & 0xFF) / 255.0F, (uv & 0xFF) / 255.0F);
      } else {
         this.setRGB(1.0F, 1.0F, 1.0F, 1.0F);
      }

      if (compound.contains("u")) {
         int uv = compound.getInt("u");
         this.setUV((uv >> 24 & 0xFF) / 255.0F, (uv >> 16 & 0xFF) / 255.0F, (uv >> 8 & 0xFF) / 255.0F, (uv & 0xFF) / 255.0F);
      } else {
         this.setUV(0.0F, 0.0F, 1.0F, 1.0F);
      }

      if (compound.contains("texPos")) {
         this.setTextureOffset(compound.getIntArray("texPos")[0], compound.getIntArray("texPos")[1]);
      }

      if (compound.contains("texPosMax")) {
         this.setTextureMaxSize(compound.getIntArray("texPosMax")[0], compound.getIntArray("texPosMax")[1]);
      }
   }
}
