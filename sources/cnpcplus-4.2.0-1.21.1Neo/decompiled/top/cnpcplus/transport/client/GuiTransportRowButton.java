package top.cnpcplus.transport.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;
import top.cnpcplus.transport.TransportPanelStyle;

public class GuiTransportRowButton extends GuiButtonNop {
   public String entryName = "";

   public GuiTransportRowButton(IGuiInterface gui, int id, int x, int y, int w, int h) {
      super(gui, id, x, y, w, h, "");
   }

   public boolean contains(int mouseX, int mouseY) {
      return mouseX >= this.getX() && mouseX < this.getX() + this.getWidth() && mouseY >= this.getY() && mouseY < this.getY() + this.getHeight();
   }

   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (this.shown && this.visible) {
         ITransportPanelUI panel = (ITransportPanelUI)this.gui;
         boolean selected = this.entryName != null && this.entryName.equals(panel.cnpcplus$getSelected());
         if (!this.active) {
            Font font = Minecraft.getInstance().font;
            int x = this.getX();
            int y = this.getY();
            int w = this.getWidth();
            int h = this.getHeight();
            graphics.fill(x, y, x + w, y + h, -10855846);
            graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, -13619152);
            graphics.drawString(font, font.plainSubstrByWidth(panel.cnpcplus$getDisplay(this.entryName), w - 12), x + 6, y + (h - 9) / 2, -5592406, false);
         } else {
            if (mouseX >= this.getX() && mouseX < this.getX() + this.getWidth() && mouseY >= this.getY() && mouseY < this.getY() + this.getHeight()) {
               boolean hovered = true;
            } else {
               boolean hovered = false;
            }

            PoseStack pose = graphics.pose();
            pose.pushPose();
            pose.translate(this.getX(), this.getY(), 0.0F);
            pose.scale(this.getWidth() / 372.0F, this.getHeight() / 64.0F, 1.0F);
            graphics.blit(selected ? TransportAssets.ROW_BG : TransportAssets.ROW_NORMAL, 0, 0, 0.0F, 0.0F, 372, 64, 372, 64);
            pose.popPose();
            Font font = Minecraft.getInstance().font;
            CompoundTag meta = panel.cnpcplus$getMeta(this.entryName);
            String iconName = "";
            int iconPct = 100;
            if (meta != null) {
               iconName = selected ? meta.getString("IconSel") : meta.getString("Icon");
               iconPct = meta.getInt("IconSize");
            }

            if (iconPct < 25 || iconPct > 400) {
               iconPct = 100;
            }

            CompoundTag style = TransportClientCache.panel();
            int offX = TransportPanelStyle.rowX(style);
            int offY = TransportPanelStyle.rowY(style);
            int textPct = 100;
            int textColor = TransportPanelStyle.rowColor(style);
            if (meta != null) {
               int c = meta.getInt("TextColor");
               if (c >= 0) {
                  textColor = c & 16777215;
               }

               int s = meta.getInt("TextSize");
               if (s > 0) {
                  textPct = s;
               }
            }

            int rowSize = TransportPanelStyle.rowSize(style);
            if (textPct != 100) {
               rowSize = Math.max(6, Math.min(48, Math.round(rowSize * textPct / 100.0F)));
            }

            int iconSize = Math.min(40, this.getHeight() - 8);
            iconSize = Math.max(4, Math.round(iconSize * iconPct / 100.0F));
            int iconX = this.getX() + 10 + offX;
            int iconY = this.getY() + (this.getHeight() - iconSize) / 2 + offY;
            GuiTransportRowButton.ResourceLocationHolder.drawIcon(graphics, iconX, iconY, iconSize, iconName);
            int color = textColor | 0xFF000000;
            String text = panel.cnpcplus$getDisplay(this.entryName);
            if (text == null) {
               text = "";
            }

            int textX = iconX + iconSize + 10;
            float rowScale = this.getWidth() / 372.0F;
            float textScale = rowScale * rowSize / 9.0F;
            int textY = this.getY() + Math.round((this.getHeight() - 9.0F * textScale) / 2.0F) + offY;
            TransportText.drawStyled(
               graphics, font, text, meta == null ? "" : meta.getString("NameSpans"), textX, textY, Math.round(9.0F * textScale), color, 0
            );
         }
      }
   }

   private static final class ResourceLocationHolder {
      static void drawIcon(GuiGraphics g, int x, int y, int size, String name) {
         ResourceLocation rl = TransportAssets.icon(name);
         PoseStack pose = g.pose();
         pose.pushPose();
         pose.translate(x, y, 0.0F);
         float s = (float)size / (name != null && !name.isEmpty() ? 256 : 32);
         pose.scale(s, s, 1.0F);
         int tex = name != null && !name.isEmpty() ? 256 : 32;
         g.blit(rl, 0, 0, 0.0F, 0.0F, tex, tex, tex, tex);
         pose.popPose();
      }
   }
}
