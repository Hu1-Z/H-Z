package top.cnpcplus.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import noppes.npcs.client.gui.util.GuiNPCInterface;

abstract class GuiQuestPanel extends GuiNPCInterface {
   private float panelScale = 1.0F;
   private float offsetX;
   private float offsetY;

   GuiQuestPanel() {
      this.drawDefaultBackground = false;
   }

   public void init() {
      super.init();
      this.panelScale = Math.min(1.0F, Math.min((this.width - 12.0F) / this.imageWidth, (this.height - 12.0F) / this.imageHeight));
      this.offsetX = (this.width - this.imageWidth * this.panelScale) / 2.0F - this.guiLeft * this.panelScale;
      this.offsetY = (this.height - this.imageHeight * this.panelScale) / 2.0F - this.guiTop * this.panelScale;
   }

   protected final double panelX(double x) {
      return (x - this.offsetX) / this.panelScale;
   }

   protected final double panelY(double y) {
      return (y - this.offsetY) / this.panelScale;
   }

   public final void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (this.hasSubGui()) {
         graphics.pose().pushPose();
         graphics.pose().translate(0.0F, 0.0F, 60.0F);
         this.getSubGui().render(graphics, mouseX, mouseY, partialTick);
         graphics.pose().popPose();
      } else {
         graphics.fill(0, 0, this.width, this.height, -1728053248);
         graphics.pose().pushPose();
         graphics.pose().translate(this.offsetX, this.offsetY, 0.0F);
         graphics.pose().scale(this.panelScale, this.panelScale, 1.0F);
         this.renderPanel(graphics, (int)Math.floor(this.panelX(mouseX)), (int)Math.floor(this.panelY(mouseY)), partialTick);
         graphics.pose().popPose();
      }
   }

   protected void renderPanel(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      int x = this.guiLeft;
      int y = this.guiTop;
      int right = x + this.imageWidth;
      int bottom = y + this.imageHeight;
      graphics.fill(x, y, right, bottom, -14671840);
      graphics.fill(x + 1, y + 1, right - 1, bottom - 1, -11184811);
      graphics.fill(x + 1, y + 1, right - 2, bottom - 2, -1);
      graphics.fill(x + 3, y + 3, right - 3, bottom - 3, -3750202);
      graphics.fill(x + 4, bottom - 34, right - 4, bottom - 4, -4934476);
      graphics.hLine(x + 4, right - 5, bottom - 35, -6710887);
      super.render(graphics, mouseX, mouseY, partialTick);
   }

   public boolean mouseClicked(double x, double y, int button) {
      if (this.hasSubGui()) {
         this.getSubGui().mouseClicked(x, y, button);
         return true;
      } else {
         return super.mouseClicked(this.panelX(x), this.panelY(y), button);
      }
   }

   public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
      if (this.hasSubGui()) {
         this.getSubGui().mouseDragged(x, y, button, dx, dy);
         return true;
      } else {
         return super.mouseDragged(this.panelX(x), this.panelY(y), button, dx / this.panelScale, dy / this.panelScale);
      }
   }

   public boolean mouseReleased(double x, double y, int button) {
      if (this.hasSubGui()) {
         this.getSubGui().mouseReleased(x, y, button);
         return true;
      } else {
         return super.mouseReleased(this.panelX(x), this.panelY(y), button);
      }
   }

   public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
      if (this.hasSubGui()) {
         this.getSubGui().mouseScrolled(x, y, horizontal, vertical);
         return true;
      } else {
         return super.mouseScrolled(this.panelX(x), this.panelY(y), horizontal, vertical);
      }
   }
}
