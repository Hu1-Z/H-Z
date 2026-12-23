package fi.dy.masa.malilib.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.config.IConfigInteger;
import fi.dy.masa.malilib.gui.interfaces.IDialogHandler;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldListener;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.awt.Color;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.FastColor.ABGR32;
import org.apache.commons.lang3.math.Fraction;
import org.apache.commons.lang3.tuple.Pair;

public class GuiColorEditorHSV extends GuiDialogBase {
   protected final IConfigInteger config;
   @Nullable
   protected final IDialogHandler dialogHandler;
   @Nullable
   protected GuiColorEditorHSV.Element clickedElement;
   @Nullable
   protected GuiColorEditorHSV.Element currentTextInputElement;
   protected GuiTextFieldGeneric textFieldFullColor;
   protected GuiTextFieldGeneric textFieldH;
   protected GuiTextFieldGeneric textFieldS;
   protected GuiTextFieldGeneric textFieldV;
   protected GuiTextFieldGeneric textFieldR;
   protected GuiTextFieldGeneric textFieldG;
   protected GuiTextFieldGeneric textFieldB;
   protected GuiTextFieldGeneric textFieldA;
   protected boolean mouseDown;
   protected int color;
   protected int xHS;
   protected int yHS;
   protected int xHFullSV;
   protected int xH;
   protected int yH;
   protected int sizeHS;
   protected int widthHFullSV;
   protected int widthSlider;
   protected int heightSlider;
   protected int gapSlider;
   protected float relH;
   protected float relS;
   protected float relV;
   protected float relR;
   protected float relG;
   protected float relB;
   protected float relA;
   private Pair<ResourceLocation, DynamicTexture> dynamicTexture = null;

   public GuiColorEditorHSV(IConfigInteger config, @Nullable IDialogHandler dialogHandler, Screen parent) {
      this.config = config;
      this.dialogHandler = dialogHandler;
      if (this.dialogHandler == null) {
         this.setParent(parent);
      }

      this.title = StringUtils.translate("malilib.gui.title.color_editor");
      this.setWidthAndHeight(300, 180);
      this.centerOnScreen();
      this.init(this.mc, this.dialogWidth, this.dialogHeight);
   }

   @Override
   public void setPosition(int left, int top) {
      super.setPosition(left, top);
      this.xHS = this.dialogLeft + 6;
      this.yHS = this.dialogTop + 24;
      this.xH = this.dialogLeft + 160;
      this.yH = this.dialogTop + 24;
      this.xHFullSV = this.xHS + 110;
      this.sizeHS = 102;
      this.widthHFullSV = 16;
      this.widthSlider = 90;
      this.heightSlider = 12;
      this.gapSlider = 6;
   }

   @Override
   public void initGui() {
      this.clearElements();
      int xLabel = this.dialogLeft + 148;
      int xTextField = xLabel + 110;
      int y = this.dialogTop + 24;
      y += this.createComponentElements(xTextField, y, xLabel, GuiColorEditorHSV.Element.H);
      y += this.createComponentElements(xTextField, y, xLabel, GuiColorEditorHSV.Element.S);
      y += this.createComponentElements(xTextField, y, xLabel, GuiColorEditorHSV.Element.V);
      y += this.createComponentElements(xTextField, y, xLabel, GuiColorEditorHSV.Element.R);
      y += this.createComponentElements(xTextField, y, xLabel, GuiColorEditorHSV.Element.G);
      y += this.createComponentElements(xTextField, y, xLabel, GuiColorEditorHSV.Element.B);
      y += this.createComponentElements(xTextField, y, xLabel, GuiColorEditorHSV.Element.A);
      this.addLabel(this.xH - 26, y + 3, 12, 12, 16777215, "HEX:");
      this.textFieldFullColor = new GuiTextFieldGeneric(this.xH, y + 1, 68, 14, this.textRenderer);
      this.textFieldFullColor.setMaxLength(12);
      this.addTextField(this.textFieldFullColor, new GuiColorEditorHSV.TextFieldListener(null, this));
      this.setColor(this.config.getIntegerValue());
   }

   protected int createComponentElements(int x, int y, int xLabel, GuiColorEditorHSV.Element element) {
      GuiColorEditorHSV.TextFieldListener listener = new GuiColorEditorHSV.TextFieldListener(element, this);
      GuiTextFieldInteger textField = new GuiTextFieldInteger(x, y, 32, 12, this.textRenderer);
      switch (element) {
         case H:
            this.textFieldH = textField;
            break;
         case S:
            this.textFieldS = textField;
            break;
         case V:
            this.textFieldV = textField;
            break;
         case R:
            this.textFieldR = textField;
            break;
         case G:
            this.textFieldG = textField;
            break;
         case B:
            this.textFieldB = textField;
            break;
         case A:
            this.textFieldA = textField;
      }

      this.addLabel(xLabel, y, 12, 12, 16777215, element.name() + ":");
      this.addTextField(textField, listener);
      return this.heightSlider + this.gapSlider;
   }

   public void removed() {
      this.config.setIntegerValue(this.color);
      this.clearDynamicTexture();
      super.removed();
   }

   @Override
   public void render(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks) {
      if (this.getParent() != null) {
         this.getParent().render(drawContext, mouseX, mouseY, partialTicks);
      }

      super.render(drawContext, mouseX, mouseY, partialTicks);
      if (this.mouseDown && this.clickedElement != null) {
         this.updateColorFromMouseInput(this.clickedElement, mouseX, mouseY);
      }

      this.drawColorSelector();
   }

   @Override
   protected void drawScreenBackground(int mouseX, int mouseY) {
      RenderUtils.drawOutlinedBox(this.dialogLeft, this.dialogTop, this.dialogWidth, this.dialogHeight, -16777216, -6710887);
   }

   @Override
   protected void drawTitle(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks) {
      this.drawStringWithShadow(drawContext, this.title, this.dialogLeft + 10, this.dialogTop + 6, -1);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return this.onKeyTyped(keyCode, scanCode, modifiers);
   }

   @Override
   public boolean onKeyTyped(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256 && this.dialogHandler != null) {
         this.dialogHandler.closeDialog();
         return true;
      } else {
         return super.onKeyTyped(keyCode, scanCode, modifiers);
      }
   }

   @Override
   public boolean onMouseClicked(int mouseX, int mouseY, int mouseButton) {
      this.clickedElement = this.getHoveredElement(mouseX, mouseY);
      if (this.clickedElement != null) {
         this.mouseDown = true;
         this.updateColorFromMouseInput(this.clickedElement, mouseX, mouseY);
      }

      return super.onMouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public boolean onMouseReleased(int mouseX, int mouseY, int mouseButton) {
      this.mouseDown = false;
      this.clickedElement = null;
      return super.onMouseReleased(mouseX, mouseY, mouseButton);
   }

   protected float[] getCurrentColorHSV() {
      return this.getColorHSV(this.color);
   }

   protected float[] getColorHSV(int color) {
      int r = color >>> 16 & 0xFF;
      int g = color >>> 8 & 0xFF;
      int b = color & 0xFF;
      float[] hsv = new float[3];
      Color.RGBtoHSB(r, g, b, hsv);
      return hsv;
   }

   protected void setColor(int color) {
      this.color = color;
      this.relA = ((color & 0xFF000000) >>> 24) / 255.0F;
      this.setHSVFromRGB(color);
      this.setRGBFromHSV();
      this.currentTextInputElement = null;
   }

   protected void setHSVFromRGB() {
      this.setHSVFromRGB(this.relR, this.relG, this.relB);
   }

   protected void setHSVFromRGB(float r, float g, float b) {
      float[] hsv = new float[3];
      int ri = (int)(r * 255.0F);
      int gi = (int)(g * 255.0F);
      int bi = (int)(b * 255.0F);
      int ai = (int)(this.relA * 255.0F);
      Color.RGBtoHSB(ri, gi, bi, hsv);
      this.relH = hsv[0];
      this.relS = hsv[1];
      this.relV = hsv[2];
      this.color = ai << 24 | ri << 16 | gi << 8 | bi;
      this.updateTextFieldsHSV(this.relH, this.relS, this.relV);
   }

   protected void setHSVFromRGB(int rgb) {
      float[] hsv = this.getColorHSV(rgb);
      this.relH = hsv[0];
      this.relS = hsv[1];
      this.relV = hsv[2];
      this.updateTextFieldsHSV(this.relH, this.relS, this.relV);
   }

   protected void setRGBFromHSV() {
      this.setRGBFromHSV(this.relH, this.relS, this.relV);
   }

   protected void setRGBFromHSV(float h, float s, float v) {
      int rgb = Color.HSBtoRGB(h, s, v);
      int ai = (int)(this.relA * 255.0F);
      this.color = ai << 24 | rgb & 16777215;
      this.relR = (rgb >>> 16 & 0xFF) / 255.0F;
      this.relG = (rgb >>> 8 & 0xFF) / 255.0F;
      this.relB = (rgb & 0xFF) / 255.0F;
      this.updateTextFieldsRGB();
   }

   protected void updateColorFromMouseInput(GuiColorEditorHSV.Element element, int mouseX, int mouseY) {
      if (element == GuiColorEditorHSV.Element.SV) {
         mouseX = Mth.clamp(mouseX, this.xHS, this.xHS + this.sizeHS);
         mouseY = Mth.clamp(mouseY, this.yHS, this.yHS + this.sizeHS);
         int relX = mouseX - this.xHS;
         int relY = mouseY - this.yHS;
         float saturation = 1.0F - (float)relY / this.sizeHS;
         float value = (float)relX / this.sizeHS;
         this.relS = saturation;
         this.relV = value;
         this.setRGBFromHSV();
         this.updateTextField(GuiColorEditorHSV.Element.S);
         this.updateTextField(GuiColorEditorHSV.Element.V);
      } else if (element == GuiColorEditorHSV.Element.H_FULL_SV) {
         mouseY = Mth.clamp(mouseY, this.yHS, this.yHS + this.sizeHS);
         int relY = mouseY - this.yHS;
         float hue = 1.0F - (float)relY / this.sizeHS;
         this.relH = hue;
         this.setRGBFromHSV();
         this.updateTextField(GuiColorEditorHSV.Element.H);
      } else {
         mouseX = Mth.clamp(mouseX, this.xH, this.xH + this.widthSlider);
         int relX = mouseX - this.xH;
         float relVal = (float)relX / this.widthSlider;
         switch (element) {
            case H:
               this.relH = relVal;
               this.setRGBFromHSV();
               this.updateTextField(GuiColorEditorHSV.Element.H);
               break;
            case S:
               this.relS = relVal;
               this.setRGBFromHSV();
               this.updateTextField(GuiColorEditorHSV.Element.S);
               break;
            case V:
               this.relV = relVal;
               this.setRGBFromHSV();
               this.updateTextField(GuiColorEditorHSV.Element.V);
               break;
            case R:
               this.relR = relVal;
               this.setHSVFromRGB();
               this.updateTextField(GuiColorEditorHSV.Element.R);
               break;
            case G:
               this.relG = relVal;
               this.setHSVFromRGB();
               this.updateTextField(GuiColorEditorHSV.Element.G);
               break;
            case B:
               this.relB = relVal;
               this.setHSVFromRGB();
               this.updateTextField(GuiColorEditorHSV.Element.B);
               break;
            case A:
               this.relA = relVal;
               this.setHSVFromRGB();
               this.updateTextField(GuiColorEditorHSV.Element.A);
         }
      }
   }

   protected void updateTextFieldsHSV(float h, float s, float v) {
      this.updateTextField(GuiColorEditorHSV.Element.HEX);
      this.updateTextField(GuiColorEditorHSV.Element.H);
      this.updateTextField(GuiColorEditorHSV.Element.S);
      this.updateTextField(GuiColorEditorHSV.Element.V);
   }

   protected void updateTextFieldsRGB() {
      this.updateTextField(GuiColorEditorHSV.Element.HEX);
      this.updateTextField(GuiColorEditorHSV.Element.R);
      this.updateTextField(GuiColorEditorHSV.Element.G);
      this.updateTextField(GuiColorEditorHSV.Element.B);
      this.updateTextField(GuiColorEditorHSV.Element.A);
   }

   protected void updateTextField(GuiColorEditorHSV.Element type) {
      if (this.currentTextInputElement != type) {
         switch (type) {
            case H:
               this.textFieldH.setValue(String.valueOf((int)(this.relH * 360.0F)));
               break;
            case S:
               this.textFieldS.setValue(String.valueOf((int)(this.relS * 100.0F)));
               break;
            case V:
               this.textFieldV.setValue(String.valueOf((int)(this.relV * 100.0F)));
               break;
            case R:
               this.textFieldR.setValue(String.valueOf((int)(this.relR * 255.0F)));
               break;
            case G:
               this.textFieldG.setValue(String.valueOf((int)(this.relG * 255.0F)));
               break;
            case B:
               this.textFieldB.setValue(String.valueOf((int)(this.relB * 255.0F)));
               break;
            case A:
               this.textFieldA.setValue(String.valueOf((int)(this.relA * 255.0F)));
            case SV:
            case H_FULL_SV:
            default:
               break;
            case HEX:
               this.textFieldFullColor.setValue(String.format("#%08X", this.color));
         }
      }
   }

   protected void drawColorSelector() {
      int x = this.xH - 1;
      int y = this.yH - 1;
      int w = this.widthSlider + 2;
      int h = this.heightSlider + 2;
      int z = 0;
      int yd = this.heightSlider + this.gapSlider;
      int cx = this.xHS;
      int cy = this.yHS + this.sizeHS + 8;
      int cw = 32;
      int ch = 32;
      RenderUtils.drawOutline(x, y, w, h, -1056964609);
      y += yd;
      RenderUtils.drawOutline(x, y, w, h, -1056964609);
      y += yd;
      RenderUtils.drawOutline(x, y, w, h, -1056964609);
      y += yd;
      RenderUtils.drawOutline(x, y, w, h, -1056964609);
      y += yd;
      RenderUtils.drawOutline(x, y, w, h, -1056964609);
      y += yd;
      RenderUtils.drawOutline(x, y, w, h, -1056964609);
      y += yd;
      RenderUtils.drawOutline(x, y, w, h, -1056964609);
      x = this.xHS;
      y = this.yHS;
      w = this.sizeHS;
      h = this.sizeHS;
      RenderUtils.drawOutline(x - 1, y - 1, w + 2, h + 2, -1056964609);
      RenderUtils.drawOutline(cx - 1, cy - 1, cw + 2, ch + 2, -1056964609);
      RenderUtils.drawOutline(this.xHFullSV, y - 1, this.widthHFullSV, this.sizeHS + 2, -1056964609);
      Tesselator tessellator = Tesselator.getInstance();
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      BufferBuilder buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      RenderUtils.setupBlend();
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.generateDynamicTextureForHSVSelector();
      RenderSystem.setShaderTexture(0, (ResourceLocation)this.dynamicTexture.getLeft());
      buffer.addVertex(x, y, z).setUv(0.0F, 0.0F);
      buffer.addVertex(x, y + h, z).setUv(0.0F, 1.0F);
      buffer.addVertex(x + w, y + h, z).setUv(1.0F, 1.0F);
      buffer.addVertex(x + w, y, z).setUv(1.0F, 0.0F);

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var25) {
      }

      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      buffer = tessellator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      int r = (int)(this.relR * 255.0F);
      int g = (int)(this.relG * 255.0F);
      int b = (int)(this.relB * 255.0F);
      int a = 255;
      int c = 255;
      buffer.addVertex(cx, cy, z).setColor(r, g, b, a);
      buffer.addVertex(cx, cy + ch, z).setColor(r, g, b, a);
      buffer.addVertex(cx + cw, cy + ch, z).setColor(r, g, b, a);
      buffer.addVertex(cx + cw, cy, z).setColor(r, g, b, a);
      int yt = y + (int)((1.0F - this.relS) * h);
      buffer.addVertex(x - 1, yt, z).setColor(c, c, c, a);
      buffer.addVertex(x - 1, yt + 1, z).setColor(c, c, c, a);
      buffer.addVertex(x + w + 1, yt + 1, z).setColor(c, c, c, a);
      buffer.addVertex(x + w + 1, yt, z).setColor(c, c, c, a);
      int xt = x + (int)(this.relV * w);
      buffer.addVertex(xt, y - 1, z).setColor(c, c, c, a);
      buffer.addVertex(xt, y + h + 1, z).setColor(c, c, c, a);
      buffer.addVertex(xt + 1, y + h + 1, z).setColor(c, c, c, a);
      buffer.addVertex(xt + 1, y - 1, z).setColor(c, c, c, a);
      x = this.xH;
      w = this.widthSlider;
      h = this.heightSlider;
      yd = this.heightSlider + this.gapSlider;
      renderHueBarVertical(this.xHFullSV + 1, this.yHS, z, this.widthHFullSV - 2, this.sizeHS, 1.0F, 1.0F, buffer);
      renderBarMarkerVerticalBar(this.xHFullSV, this.yHS, z, this.widthHFullSV, this.sizeHS, this.relH, buffer);
      renderHueBarHorizontal(x, y, z, w, h, this.relS, this.relV, buffer);
      renderBarMarkerHorizontalBar(x, y, z, w, h, this.relH, buffer);
      y += yd;
      int color1 = Color.HSBtoRGB(this.relH, 0.0F, this.relV);
      int color2 = Color.HSBtoRGB(this.relH, 1.0F, this.relV);
      renderGradientColorBar(x, y, z, w, h, color1, color2, buffer);
      renderBarMarkerHorizontalBar(x, y, z, w, h, this.relS, buffer);
      y += yd;
      color1 = Color.HSBtoRGB(this.relH, this.relS, 0.0F);
      color2 = Color.HSBtoRGB(this.relH, this.relS, 1.0F);
      renderGradientColorBar(x, y, z, w, h, color1, color2, buffer);
      renderBarMarkerHorizontalBar(x, y, z, w, h, this.relV, buffer);
      y += yd;
      color1 = this.color & -16711681 | 0xFF000000;
      color2 = this.color | -65536;
      renderGradientColorBar(x, y, z, w, h, color1, color2, buffer);
      renderBarMarkerHorizontalBar(x, y, z, w, h, r / 255.0F, buffer);
      y += yd;
      color1 = this.color & -65281 | 0xFF000000;
      color2 = this.color | -16711936;
      renderGradientColorBar(x, y, z, w, h, color1, color2, buffer);
      renderBarMarkerHorizontalBar(x, y, z, w, h, g / 255.0F, buffer);
      y += yd;
      color1 = this.color & -256 | 0xFF000000;
      color2 = this.color | -16776961;
      renderGradientColorBar(x, y, z, w, h, color1, color2, buffer);
      renderBarMarkerHorizontalBar(x, y, z, w, h, b / 255.0F, buffer);
      y += yd;
      a = (int)(this.relA * 255.0F);
      color1 = this.color & 16777215;
      color2 = this.color | 0xFF000000;
      renderGradientColorBar(x, y, z, w, h, color1, color2, buffer);
      renderBarMarkerHorizontalBar(x, y, z, w, h, a / 255.0F, buffer);
      y += yd;

      try {
         MeshData builtBuffer = buffer.buildOrThrow();
         BufferUploader.drawWithShader(builtBuffer);
         builtBuffer.close();
      } catch (Exception var24) {
      }

      RenderSystem.disableBlend();
   }

   @Deprecated
   private int[] getColorPairForSelector() {
      int color1 = Color.HSBtoRGB(this.relH, 0.0F, 0.0F);
      int color2 = Color.HSBtoRGB(this.relH, 1.0F, 0.0F);
      int color3 = Color.HSBtoRGB(this.relH, 0.0F, 1.0F);
      int color4 = Color.HSBtoRGB(this.relH, 1.0F, 1.0F);
      return new int[]{color1, color2, color3, color4};
   }

   private void generateDynamicTextureForHSVSelector() {
      int sizeW = 256;
      int sizeH = 256;
      if (this.dynamicTexture == null) {
         this.dynamicTexture = Pair.of(ResourceLocation.fromNamespaceAndPath("malilib", UUID.randomUUID().toString()), new DynamicTexture(256, 256, false));
         this.mc.getTextureManager().register((ResourceLocation)this.dynamicTexture.getLeft(), (AbstractTexture)this.dynamicTexture.getRight());
      }

      try {
         NativeImage image = new NativeImage(256, 256, false);

         try {
            for (int x = 0; x < 256; x++) {
               float brightness = Fraction.getFraction(x, 256).floatValue();

               for (int y = 0; y < 256; y++) {
                  float saturation = Fraction.getFraction(y, 256).floatValue();
                  image.setPixelRGBA(x, 255 - y, ABGR32.fromArgb32(Color.HSBtoRGB(this.relH, saturation, brightness)));
               }
            }

            ((DynamicTexture)this.dynamicTexture.getRight()).setPixels(image);
            ((DynamicTexture)this.dynamicTexture.getRight()).upload();
         } catch (Throwable var9) {
            try {
               image.close();
            } catch (Throwable var8) {
               var9.addSuppressed(var8);
            }

            throw var9;
         }

         image.close();
      } catch (Throwable err) {
         MaLiLib.LOGGER.error("GuiColorEditorHSV: generate native image failed; {}", err.getLocalizedMessage());
      }
   }

   private void clearDynamicTexture() {
      if (this.dynamicTexture != null) {
         ResourceLocation id = (ResourceLocation)this.dynamicTexture.getLeft();
         this.mc.getTextureManager().release(id);
         ((DynamicTexture)this.dynamicTexture.getRight()).close();
         this.dynamicTexture = null;
      }
   }

   public static void renderGradientColorBar(int x, int y, float z, int width, int height, int colorStart, int colorEnd, BufferBuilder buffer) {
      int a1 = colorStart >>> 24 & 0xFF;
      int r1 = colorStart >>> 16 & 0xFF;
      int g1 = colorStart >>> 8 & 0xFF;
      int b1 = colorStart & 0xFF;
      int a2 = colorEnd >>> 24 & 0xFF;
      int r2 = colorEnd >>> 16 & 0xFF;
      int g2 = colorEnd >>> 8 & 0xFF;
      int b2 = colorEnd & 0xFF;
      buffer.addVertex(x, y, z).setColor(r1, g1, b1, a1);
      buffer.addVertex(x, y + height, z).setColor(r1, g1, b1, a1);
      buffer.addVertex(x + width, y + height, z).setColor(r2, g2, b2, a2);
      buffer.addVertex(x + width, y, z).setColor(r2, g2, b2, a2);
   }

   public static void renderHueBarHorizontal(int x, int y, float z, int width, int height, float saturation, float value, BufferBuilder buffer) {
      renderHueBar(x, y, z, 0, height, width / 6, 0, saturation, value, buffer);
   }

   public static void renderHueBarVertical(int x, int y, float z, int width, int height, float saturation, float value, BufferBuilder buffer) {
      y = y + height - height / 6;
      renderHueBar(x, y, z, width, 0, 0, height / 6, saturation, value, buffer);
   }

   public static void renderHueBar(
      int x, int y, float z, int width, int height, int segmentWidth, int segmentHeight, float saturation, float value, BufferBuilder buffer
   ) {
      int color1 = Color.HSBtoRGB(0.0F, saturation, value);
      int color2 = Color.HSBtoRGB(0.16666667F, saturation, value);
      renderHueBarSegment(x, y, z, width, height, segmentWidth, segmentHeight, color1, color2, buffer);
      x += segmentWidth;
      y -= segmentHeight;
      color1 = Color.HSBtoRGB(0.16666667F, saturation, value);
      color2 = Color.HSBtoRGB(0.33333334F, saturation, value);
      renderHueBarSegment(x, y, z, width, height, segmentWidth, segmentHeight, color1, color2, buffer);
      x += segmentWidth;
      y -= segmentHeight;
      color1 = Color.HSBtoRGB(0.33333334F, saturation, value);
      color2 = Color.HSBtoRGB(0.5F, saturation, value);
      renderHueBarSegment(x, y, z, width, height, segmentWidth, segmentHeight, color1, color2, buffer);
      x += segmentWidth;
      y -= segmentHeight;
      color1 = Color.HSBtoRGB(0.5F, saturation, value);
      color2 = Color.HSBtoRGB(0.6666667F, saturation, value);
      renderHueBarSegment(x, y, z, width, height, segmentWidth, segmentHeight, color1, color2, buffer);
      x += segmentWidth;
      y -= segmentHeight;
      color1 = Color.HSBtoRGB(0.6666667F, saturation, value);
      color2 = Color.HSBtoRGB(0.8333333F, saturation, value);
      renderHueBarSegment(x, y, z, width, height, segmentWidth, segmentHeight, color1, color2, buffer);
      x += segmentWidth;
      y -= segmentHeight;
      color1 = Color.HSBtoRGB(0.8333333F, saturation, value);
      color2 = Color.HSBtoRGB(1.0F, saturation, value);
      renderHueBarSegment(x, y, z, width, height, segmentWidth, segmentHeight, color1, color2, buffer);
   }

   public static void renderHueBarSegment(
      int x, int y, float z, int width, int height, int segmentWidth, int segmentHeight, int color1, int color2, BufferBuilder buffer
   ) {
      int r1 = color1 >>> 16 & 0xFF;
      int g1 = color1 >>> 8 & 0xFF;
      int b1 = color1 & 0xFF;
      int r2 = color2 >>> 16 & 0xFF;
      int g2 = color2 >>> 8 & 0xFF;
      int b2 = color2 & 0xFF;
      int a = 255;
      buffer.addVertex(x, y + segmentHeight, z).setColor(r1, g1, b1, a);
      buffer.addVertex(x + width, y + height + segmentHeight, z).setColor(r1, g1, b1, a);
      buffer.addVertex(x + width + segmentWidth, y + height, z).setColor(r2, g2, b2, a);
      buffer.addVertex(x + segmentWidth, y, z).setColor(r2, g2, b2, a);
   }

   public static void renderHSSelector(int xStart, int yStart, float z, int width, int height, float hue, BufferBuilder buffer) {
      int x2 = xStart + width;

      for (int y = yStart; y <= yStart + height; y++) {
         float saturation = 1.0F - (float)(y - yStart) / height;
         int color1 = Color.HSBtoRGB(hue, saturation, 0.0F);
         int color2 = Color.HSBtoRGB(hue, saturation, 1.0F);
         int r1 = color1 >>> 16 & 0xFF;
         int g1 = color1 >>> 8 & 0xFF;
         int b1 = color1 & 0xFF;
         int r2 = color2 >>> 16 & 0xFF;
         int g2 = color2 >>> 8 & 0xFF;
         int b2 = color2 & 0xFF;
         int a = 255;
         buffer.addVertex(xStart, y, z).setColor(r1, g1, b1, a);
         buffer.addVertex(x2, y, z).setColor(r2, g2, b2, a);
      }
   }

   public static void renderBarMarkerHorizontalBar(int x, int y, float z, int barWidth, int barHeight, float value, BufferBuilder buffer) {
      x += (int)(barWidth * value);
      int s = 2;
      int c = 255;
      buffer.addVertex(x - s, y - s, z).setColor(c, c, c, c);
      buffer.addVertex(x, y + s, z).setColor(c, c, c, c);
      buffer.addVertex(x, y + s, z).setColor(c, c, c, c);
      buffer.addVertex(x + s, y - s, z).setColor(c, c, c, c);
      y += barHeight;
      buffer.addVertex(x - s, y + s, z).setColor(c, c, c, c);
      buffer.addVertex(x + s, y + s, z).setColor(c, c, c, c);
      buffer.addVertex(x, y - s, z).setColor(c, c, c, c);
      buffer.addVertex(x, y - s, z).setColor(c, c, c, c);
   }

   public static void renderBarMarkerVerticalBar(int x, int y, float z, int barWidth, int barHeight, float value, BufferBuilder buffer) {
      y += (int)(barHeight * (1.0F - value));
      int s = 2;
      int c = 255;
      buffer.addVertex(x - s, y - s, z).setColor(c, c, c, c);
      buffer.addVertex(x - s, y + s, z).setColor(c, c, c, c);
      buffer.addVertex(x + s, y, z).setColor(c, c, c, c);
      buffer.addVertex(x + s, y, z).setColor(c, c, c, c);
      x += barWidth;
      buffer.addVertex(x + s, y - s, z).setColor(c, c, c, c);
      buffer.addVertex(x - s, y, z).setColor(c, c, c, c);
      buffer.addVertex(x - s, y, z).setColor(c, c, c, c);
      buffer.addVertex(x + s, y + s, z).setColor(c, c, c, c);
   }

   @Nullable
   protected GuiColorEditorHSV.Element getHoveredElement(int mouseX, int mouseY) {
      if (mouseX >= this.xHS && mouseX <= this.xHS + this.sizeHS && mouseY >= this.yHS && mouseY <= this.yHS + this.sizeHS) {
         return GuiColorEditorHSV.Element.SV;
      }

      if (mouseX >= this.xHFullSV && mouseX <= this.xHFullSV + this.widthHFullSV && mouseY >= this.yHS && mouseY <= this.yHS + this.sizeHS) {
         return GuiColorEditorHSV.Element.H_FULL_SV;
      }

      if (mouseX >= this.xH && mouseX <= this.xH + this.widthSlider) {
         int h = this.heightSlider + this.gapSlider;
         if (mouseY >= this.yH && mouseY <= this.yH + h * 7 - this.gapSlider) {
            int relY = mouseY - this.yH;
            int index = relY / h;
            if (index < 7 && relY % h < this.heightSlider) {
               return GuiColorEditorHSV.Element.values()[index];
            }
         }
      }

      return null;
   }

   protected enum Element {
      H,
      S,
      V,
      R,
      G,
      B,
      A,
      SV,
      H_FULL_SV,
      HEX;
   }

   protected static class TextFieldListener implements ITextFieldListener<GuiTextFieldGeneric> {
      protected final GuiColorEditorHSV gui;
      @Nullable
      protected final GuiColorEditorHSV.Element type;

      protected TextFieldListener(@Nullable GuiColorEditorHSV.Element type, GuiColorEditorHSV gui) {
         this.gui = gui;
         this.type = type;
      }

      public boolean onTextChange(GuiTextFieldGeneric textField) {
         int colorOld = this.gui.color;
         if (this.type == null) {
            this.gui.currentTextInputElement = GuiColorEditorHSV.Element.HEX;
            this.gui.setColor(StringUtils.getColor(textField.getValue(), colorOld));
         } else {
            try {
               int val = Integer.parseInt(textField.getValue());
               float[] hsv = this.gui.getCurrentColorHSV();
               int colorNew;
               switch (this.type) {
                  case H:
                     val = Mth.clamp(val, 0, 360);
                     float h = val / 360.0F;
                     colorNew = Color.HSBtoRGB(h, hsv[1], hsv[2]);
                     break;
                  case S:
                     val = Mth.clamp(val, 0, 100);
                     float s = val / 100.0F;
                     colorNew = Color.HSBtoRGB(hsv[0], s, hsv[2]);
                     break;
                  case V:
                     val = Mth.clamp(val, 0, 100);
                     float v = val / 100.0F;
                     colorNew = Color.HSBtoRGB(hsv[0], hsv[1], v);
                     break;
                  case R:
                     val = Mth.clamp(val, 0, 255);
                     colorNew = colorOld & 65535 | val << 16;
                     break;
                  case G:
                     val = Mth.clamp(val, 0, 255);
                     colorNew = colorOld & 16711935 | val << 8;
                     break;
                  case B:
                     val = Mth.clamp(val, 0, 255);
                     colorNew = colorOld & 16776960 | val;
                     break;
                  case A:
                     val = Mth.clamp(val, 0, 255);
                     colorNew = colorOld & 16777215 | val << 24;
                     break;
                  default:
                     return false;
               }

               if (colorNew != colorOld) {
                  this.gui.currentTextInputElement = this.type;
                  this.gui.setColor(colorNew);
               }

               return true;
            } catch (Exception var9) {
            }
         }

         return false;
      }
   }
}
