package top.cnpcplus.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;
import top.cnpcplus.bossbar.BossBarSettings;

public class SubGuiColorWheel extends GuiBasic implements ITextfieldListener {
   private static final int RADIUS = 56;
   private final IntConsumer accept;
   protected int rgb;
   private float hue;
   private float saturation;
   private float value;
   private boolean updatingFields;
   private int dragging;
   private ResourceLocation wheel;

   public SubGuiColorWheel(int color, IntConsumer accept) {
      this.accept = accept;
      this.rgb = color & 16777215;
      this.fromRgb();
      this.imageWidth = 296;
      this.imageHeight = 236;
      this.setBackground("menubg.png");
   }

   public void init() {
      super.init();
      String[] names = new String[]{"R", "G", "B"};

      for (int i = 0; i < 3; i++) {
         int channel = i;
         int y = this.guiTop + 72 + i * 23;
         this.addLabel(new GuiLabel(10 + i, names[i], this.guiLeft + 154, y + 5));
         GuiTextFieldNop field = new GuiTextFieldNop(10 + i, this, this.guiLeft + 170, y, 48, 20, Integer.toString(this.rgb >> 16 - i * 8 & 0xFF));
         field.setNumbersOnly().setMinMaxDefault(0, 255, this.rgb >> 16 - i * 8 & 0xFF);
         field.setMaxLength(3);
         field.setResponder(text -> this.editChannel(channel, text));
         this.addTextField(field);
      }

      this.addButton(new GuiButtonNop(this, 1, this.guiLeft + 98, this.guiTop + 208, 100, 20, "gui.done"));
      if (this.wheel == null) {
         this.createWheel();
      }
   }

   private void editChannel(int channel, String text) {
      if (!this.updatingFields) {
         try {
            int number = Integer.parseInt(text);
            if (number < 0 || number > 255) {
               return;
            }

            int shift = 16 - channel * 8;
            this.rgb = this.rgb & ~(255 << shift) | number << shift;
            this.fromRgb();
         } catch (NumberFormatException var5) {
         }
      }
   }

   private void fromRgb() {
      float[] hsv = BossBarSettings.rgbToHsv(this.rgb);
      if (hsv[1] > 0.0F) {
         this.hue = hsv[0];
      }

      if (hsv[2] > 0.0F) {
         this.saturation = hsv[1];
      }

      this.value = hsv[2];
   }

   private void fromHsv() {
      this.rgb = BossBarSettings.hsvToRgb(this.hue, this.saturation, this.value);
      this.updatingFields = true;

      try {
         for (int i = 0; i < 3; i++) {
            this.getTextField(10 + i).setValue(Integer.toString(this.rgb >> 16 - i * 8 & 0xFF));
         }
      } finally {
         this.updatingFields = false;
      }
   }

   private void createWheel() {
      int size = 112;
      NativeImage image = new NativeImage(size, size, false);
      DynamicTexture texture = null;

      try {
         for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
               double dx = x + 0.5 - 56.0;
               double dy = y + 0.5 - 56.0;
               float distance = (float)Math.hypot(dx, dy);
               float h = (float)(Math.atan2(dy, dx) / (Math.PI * 2));
               int color = BossBarSettings.hsvToRgb(h, distance / 56.0F, 1.0F);
               int alpha = Math.round(Math.max(0.0F, Math.min(1.0F, 56.0F - distance)) * 255.0F);
               image.setPixelRGBA(x, y, alpha << 24 | (color & 0xFF) << 16 | color & 0xFF00 | color >> 16);
            }
         }

         texture = new DynamicTexture(image);
         this.wheel = this.minecraft.getTextureManager().register("cnpcplus_color_wheel", texture);
      } catch (RuntimeException | Error e) {
         if (texture == null) {
            image.close();
         } else {
            texture.close();
         }

         throw e;
      }
   }

   public boolean mouseClicked(double x, double y, int button) {
      if (button == 0) {
         if (Math.hypot(x - (this.guiLeft + 72), y - (this.guiTop + 118)) <= 56.0) {
            this.dragging = 1;
         } else if (x >= this.guiLeft + 244 && x < this.guiLeft + 264 && y >= this.guiTop + 72 && y <= this.guiTop + 138) {
            this.dragging = 2;
         }

         if (this.dragging != 0) {
            this.pick(x, y);
            return true;
         }
      }

      return super.mouseClicked(x, y, button);
   }

   public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
      if (button == 0 && this.dragging != 0) {
         this.pick(x, y);
         return true;
      } else {
         return super.mouseDragged(x, y, button, dx, dy);
      }
   }

   public boolean mouseReleased(double x, double y, int button) {
      if (button == 0 && this.dragging != 0) {
         this.pick(x, y);
         this.dragging = 0;
         return true;
      } else {
         return super.mouseReleased(x, y, button);
      }
   }

   private void pick(double x, double y) {
      if (this.dragging == 1) {
         double dx = x - (this.guiLeft + 72);
         double dy = y - (this.guiTop + 118);
         this.hue = (float)(Math.atan2(dy, dx) / (Math.PI * 2));
         this.saturation = (float)Math.min(1.0, Math.hypot(dx, dy) / 56.0);
      } else {
         this.value = (float)Math.max(0.0, Math.min(1.0, 1.0 - (y - (this.guiTop + 72)) / 66.0));
      }

      this.fromHsv();
   }

   public void unFocused(GuiTextFieldNop field) {
      this.editChannel(field.id - 10, field.getValue());
      field.setValue(Integer.toString(this.rgb >> 16 - (field.id - 10) * 8 & 0xFF));
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 1) {
         this.close();
      }
   }

   public void save() {
      try {
         if (this.accept != null) {
            this.accept.accept(this.rgb);
         }
      } finally {
         this.releaseWheel();
      }
   }

   private void releaseWheel() {
      this.dragging = 0;
      if (this.wheel != null) {
         ResourceLocation released = this.wheel;
         this.wheel = null;
         this.minecraft.getTextureManager().release(released);
      }
   }

   public void removed() {
      this.releaseWheel();
      super.removed();
   }

   public void render(GuiGraphics g, int mx, int my, float partialTicks) {
      super.render(g, mx, my, partialTicks);
      if (!this.hasSubGui()) {
         g.drawString(this.font, I18n.get("gui.color", new Object[0]), this.guiLeft + 12, this.guiTop + 12, 2105376, false);
         g.drawString(this.font, I18n.get("gui.color", new Object[0]), this.guiLeft + 16, this.guiTop + 42, 2105376, false);
         if (this.wheel != null) {
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(this.value, this.value, this.value, 1.0F);

            try {
               g.blit(this.wheel, this.guiLeft + 16, this.guiTop + 62, 0.0F, 0.0F, 112, 112, 112, 112);
            } finally {
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }

         double angle = this.hue * Math.PI * 2.0;
         int px = this.guiLeft + 72 + Math.round((float)Math.cos(angle) * this.saturation * 56.0F);
         int py = this.guiTop + 118 + Math.round((float)Math.sin(angle) * this.saturation * 56.0F);
         g.fill(px - 3, py - 3, px + 4, py + 4, -15724528);
         g.fill(px - 2, py - 2, px + 3, py + 3, -1);
         g.fill(px - 1, py - 1, px + 2, py + 2, 0xFF000000 | this.rgb);
         g.drawString(this.font, I18n.get("cnpcplus.bossbar.brightness", new Object[0]), this.guiLeft + 232, this.guiTop + 58, 2105376, false);

         for (int row = 0; row <= 66; row++) {
            g.fill(
               this.guiLeft + 246,
               this.guiTop + 72 + row,
               this.guiLeft + 262,
               this.guiTop + 73 + row,
               0xFF000000 | BossBarSettings.hsvToRgb(this.hue, this.saturation, 1.0F - row / 66.0F)
            );
         }

         int vy = this.guiTop + 72 + Math.round((1.0F - this.value) * 66.0F);
         g.fill(this.guiLeft + 243, vy - 1, this.guiLeft + 265, vy + 2, -1);
         g.drawString(this.font, String.format("#%06X", this.rgb), this.guiLeft + 154, this.guiTop + 154, 2105376, false);
         g.fill(this.guiLeft + 57, this.guiTop + 184, this.guiLeft + 239, this.guiTop + 195, 0xFF000000 | this.rgb);
      }
   }
}
