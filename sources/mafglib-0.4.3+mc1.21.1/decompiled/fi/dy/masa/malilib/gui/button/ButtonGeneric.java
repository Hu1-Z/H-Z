package fi.dy.masa.malilib.gui.button;

import com.mojang.blaze3d.systems.RenderSystem;
import fi.dy.masa.malilib.gui.LeftRight;
import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;

public class ButtonGeneric extends ButtonBase {
   @Nullable
   protected final IGuiIcon icon;
   protected LeftRight alignment = LeftRight.LEFT;
   protected boolean textCentered;
   protected boolean renderDefaultBackground = true;

   public ButtonGeneric(int x, int y, int width, boolean rightAlign, String translationKey, Object... args) {
      this(x, y, width, 20, StringUtils.translate(translationKey, args));
      if (rightAlign) {
         this.x = x - this.width;
      }
   }

   public ButtonGeneric(int x, int y, int width, int height, String text, String... hoverStrings) {
      this(x, y, width, height, text, null, hoverStrings);
      this.textCentered = true;
   }

   public ButtonGeneric(int x, int y, int width, int height, String text, IGuiIcon icon, String... hoverStrings) {
      super(x, y, width, height, text);
      this.icon = icon;
      if (width == -1 && icon != null) {
         this.width = this.width + icon.getWidth() + 8;
      }

      if (hoverStrings.length > 0) {
         this.setHoverStrings(hoverStrings);
      }
   }

   public ButtonGeneric(int x, int y, IGuiIcon icon, String... hoverStrings) {
      this(x, y, icon.getWidth(), icon.getHeight(), "", icon, hoverStrings);
      this.setRenderDefaultBackground(false);
   }

   public ButtonGeneric setActionListener(@Nullable IButtonActionListener actionListener) {
      this.actionListener = actionListener;
      return this;
   }

   public ButtonGeneric setTextCentered(boolean centered) {
      this.textCentered = centered;
      return this;
   }

   public ButtonGeneric setIconAlignment(LeftRight alignment) {
      this.alignment = alignment;
      return this;
   }

   public ButtonGeneric setRenderDefaultBackground(boolean render) {
      this.renderDefaultBackground = render;
      return this;
   }

   @Override
   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      if (this.visible) {
         this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
         RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (this.renderDefaultBackground) {
            drawContext.blitSprite(this.getTexture(this.hovered), this.x, this.y, this.width, this.height);
         }

         if (this.icon != null) {
            int offset = this.renderDefaultBackground ? 4 : 0;
            int x = this.alignment == LeftRight.LEFT ? this.x + offset : this.x + this.width - this.icon.getWidth() - offset;
            int y = this.y + (this.height - this.icon.getHeight()) / 2;
            int u = this.icon.getU() + this.getTextureOffset(this.hovered) * this.icon.getWidth();
            this.bindTexture(this.icon.getTexture());
            RenderSystem.enableDepthTest();
            RenderUtils.drawTexturedRect(x, y, u, this.icon.getV(), this.icon.getWidth(), this.icon.getHeight());
            RenderSystem.disableDepthTest();
         }

         if (!org.apache.commons.lang3.StringUtils.isBlank(this.displayString)) {
            int y = this.y + (this.height - 8) / 2;
            int color = 14737632;
            if (!this.enabled) {
               color = 10526880;
            } else if (this.hovered) {
               color = 16777120;
            }

            if (this.textCentered) {
               this.drawCenteredStringWithShadow(this.x + this.width / 2, y, color, this.displayString, drawContext);
            } else {
               int x = this.x + 6;
               if (this.icon != null && this.alignment == LeftRight.LEFT) {
                  x += this.icon.getWidth() + 2;
               }

               this.drawStringWithShadow(x, y, color, this.displayString, drawContext);
            }
         }
      }
   }
}
