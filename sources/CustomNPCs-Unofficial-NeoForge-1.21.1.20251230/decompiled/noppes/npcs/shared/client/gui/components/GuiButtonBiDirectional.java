package noppes.npcs.shared.client.gui.components;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;

public class GuiButtonBiDirectional extends GuiButtonNop {
   public static final ResourceLocation resource = new ResourceLocation("customnpcs", "textures/gui/arrowbuttons.png");
   private int color = 16777215;
   public static final int UNSET_FG_COLOR = -1;
   protected int packedFGColor = -1;

   public int getFGColor() {
      if (this.packedFGColor != -1) {
         return this.packedFGColor;
      } else {
         return this.active ? 16777215 : 10526880;
      }
   }

   public void setFGColor(int color) {
      this.packedFGColor = color;
   }

   public void clearFGColor() {
      this.packedFGColor = -1;
   }

   public GuiButtonBiDirectional(IGuiInterface gui, int id, int x, int y, int width, int height, String[] arr, int current) {
      super(gui, id, x, y, width, height, arr, current);
   }

   public GuiButtonBiDirectional(IGuiInterface gui, int id, int x, int y, int width, int height, int current, String... arr) {
      super(gui, id, x, y, width, height, arr, current);
   }

   @Override
   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      if (this.visible) {
         boolean hover = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
         boolean hoverL = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + 14 && mouseY < this.getY() + this.height;
         boolean hoverR = !hoverL
            && mouseX >= this.getX() + this.width - 14
            && mouseY >= this.getY()
            && mouseX < this.getX() + this.width
            && mouseY < this.getY() + this.height;
         Minecraft mc = Minecraft.getInstance();
         RenderSystem.setShader(GameRenderer::getPositionTexShader);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.setShaderTexture(0, resource);
         graphics.blit(resource, this.getX(), this.getY(), 0, hoverL ? 40 : 20, 11, 20);
         graphics.blit(resource, this.getX() + this.width - 11, this.getY(), 11, (!hover || hoverL) && !hoverR ? 20 : 40, 11, 20);
         int l = this.color;
         if (this.packedFGColor != 0) {
            l = this.packedFGColor;
         } else if (!this.active) {
            l = 10526880;
         } else if (hover) {
            l = 16777120;
         }

         String text = "";
         float maxWidth = this.width - 36;
         String displayString = this.getMessage().getString();
         if (mc.font.width(displayString) > maxWidth) {
            for (int h = 0; h < displayString.length(); h++) {
               char c = displayString.charAt(h);
               text = text + c;
               if (mc.font.width(text) > maxWidth) {
                  break;
               }
            }

            text = text + "...";
         } else {
            text = displayString;
         }

         if (hover) {
            text = "§n" + text;
         }

         graphics.drawString(mc.font, text, this.getX() + this.width / 2 - mc.font.width(text) / 2, this.getY() + (this.height - 8) / 2, l);
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      int value = this.getValue();
      if (this.isMouseOver(mouseX, mouseY) && this.display != null && this.display.length != 0) {
         boolean hoverL = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + 14 && mouseY < this.getY() + this.height;
         boolean hoverR = !hoverL
            && mouseX >= this.getX() + 14
            && mouseY >= this.getY()
            && mouseX < this.getX() + this.width
            && mouseY < this.getY() + this.height;
         if (hoverR) {
            value = (value + 1) % this.display.length;
         }

         if (hoverL) {
            if (value <= 0) {
               value = this.display.length;
            }

            value--;
         }

         this.setDisplay(value);
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public void onClick(double x, double y) {
      if (!this.gui.hasSubGui()) {
         this.gui.buttonEvent(this);
      }
   }
}
