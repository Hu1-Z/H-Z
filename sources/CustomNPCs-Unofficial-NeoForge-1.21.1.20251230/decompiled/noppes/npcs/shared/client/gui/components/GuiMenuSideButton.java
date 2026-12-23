package noppes.npcs.shared.client.gui.components;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;

public class GuiMenuSideButton extends GuiButtonNop {
   public static final ResourceLocation resource = new ResourceLocation("customnpcs", "textures/gui/menusidebutton.png");
   public boolean active;

   public GuiMenuSideButton(IGuiInterface gui, int i, int j, int k, String s) {
      this(gui, i, j, k, 200, 20, s);
   }

   public GuiMenuSideButton(IGuiInterface gui, int i, int j, int k, int l, int i1, String s) {
      super(gui, i, j, k, l, i1, s);
   }

   @Override
   public void renderWidget(GuiGraphics graphics, int i, int j, float partialTicks) {
      if (this.visible) {
         Minecraft minecraft = Minecraft.getInstance();
         Font fontrenderer = minecraft.font;
         RenderSystem.setShader(GameRenderer::getPositionTexShader);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.setShaderTexture(0, resource);
         int width = this.width + (this.active ? 2 : 0);
         this.isHovered = i >= this.getX() && j >= this.getY() && i < this.getX() + width && j < this.getY() + this.height;
         int k = this.active ? 0 : (this.isHovered ? 2 : 1);
         graphics.blit(resource, this.getX(), this.getY(), 0, k * 22, width, this.height);
         String text = "";
         float maxWidth = width * 0.75F;
         String displayString = this.getMessage().getString();
         if (fontrenderer.width(displayString) > maxWidth) {
            for (int h = 0; h < displayString.length(); h++) {
               char c = displayString.charAt(h);
               if (fontrenderer.width(text + c) > maxWidth) {
                  break;
               }

               text = text + c;
            }

            text = text + "...";
         } else {
            text = displayString;
         }

         if (this.active) {
            graphics.drawCenteredString(fontrenderer, text, this.getX() + width / 2, this.getY() + (this.height - 8) / 2, 16777120);
         } else if (this.isHovered) {
            graphics.drawCenteredString(fontrenderer, text, this.getX() + width / 2, this.getY() + (this.height - 8) / 2, 16777120);
         } else {
            graphics.drawCenteredString(fontrenderer, text, this.getX() + width / 2, this.getY() + (this.height - 8) / 2, 14737632);
         }
      }
   }

   public boolean mouseClicked(double i, double j, int button) {
      return !this.active ? super.mouseClicked(i, j, button) : false;
   }
}
