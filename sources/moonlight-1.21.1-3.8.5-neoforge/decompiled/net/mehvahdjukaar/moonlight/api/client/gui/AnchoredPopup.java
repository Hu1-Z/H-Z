package net.mehvahdjukaar.moonlight.api.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public abstract class AnchoredPopup implements Popup {
   protected static final int MARGIN = 2;
   protected final AbstractWidget anchor;
   protected int width;
   protected int height;
   @Nullable
   private OverlayLayer layer;

   protected AnchoredPopup(AbstractWidget anchor, int width, int height) {
      this.anchor = anchor;
      this.width = width;
      this.height = height;
   }

   public void open() {
      if (Minecraft.getInstance().screen instanceof PopupHost host) {
         this.layer = host.getOverlayLayer();
         this.onOpened();
         this.layer.open(this);
      }
   }

   public void close() {
      if (this.layer != null) {
         this.layer.close(this);
      }
   }

   public boolean isOpen() {
      return this.layer != null;
   }

   protected void onOpened() {
   }

   @Override
   public void onPopupClosed() {
      this.layer = null;
   }

   protected int x() {
      int screenW = Minecraft.getInstance().getWindow().getGuiScaledWidth();
      return Mth.clamp(this.anchor.getX() + this.anchor.getWidth() - this.width, 2, screenW - this.width - 2);
   }

   protected int y() {
      int screenH = Minecraft.getInstance().getWindow().getGuiScaledHeight();
      int below = this.anchor.getY() + this.anchor.getHeight();
      return below + this.height + 2 <= screenH ? below : Math.max(2, this.anchor.getY() - this.height);
   }

   protected abstract void renderContent(GuiGraphics var1, int var2, int var3, int var4, int var5);

   protected abstract void clickContent(double var1, double var3, int var5, int var6);

   protected void clickOutside(double mouseX, double mouseY, int button) {
      this.close();
   }

   @Override
   public void renderPopup(GuiGraphics graphics, int mouseX, int mouseY) {
      int x = this.x();
      int y = this.y();
      graphics.pose().pushPose();
      graphics.pose().translate(0.0F, 0.0F, 200.0F);
      graphics.fill(x, y, x + this.width, y + this.height, -15724528);
      this.renderContent(graphics, x, y, mouseX, mouseY);
      graphics.renderOutline(x, y, this.width, this.height, -1);
      graphics.pose().popPose();
   }

   @Override
   public boolean popupMouseClicked(double mouseX, double mouseY, int button) {
      int x = this.x();
      int y = this.y();
      if (GuiHelper.isMouseOver(mouseX, mouseY, x, y, this.width, this.height)) {
         if (button == 0) {
            this.clickContent(mouseX, mouseY, x, y);
         }
      } else {
         this.clickOutside(mouseX, mouseY, button);
      }

      return true;
   }

   @Override
   public boolean popupKeyPressed(int key, int scanCode, int modifiers) {
      if (key != 256) {
         return false;
      }

      this.close();
      return true;
   }
}
