package bin.cnpcplus.script.client;

import bin.cnpcplus.mixin.script.EditBoxScrollAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;

public final class NativeSearchField extends GuiTextFieldNop {
   public NativeSearchField(int id, Screen screen, int x, int y, int width, String text) {
      super(id, screen, x, y, width, 20, text);
   }

   public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
      if (button == 0 && this.isFocused()) {
         int start = ((EditBoxScrollAccess)this).cnpcplus$displayPos();
         String text = this.getValue();
         Font font = Minecraft.getInstance().font;
         int pixels = (int)Math.floor(x) - this.getX() - 4;
         int end;
         if (pixels < 0) {
            end = text.offsetByCodePoints(start, start == 0 ? 0 : -1);
         } else if (pixels > this.getInnerWidth()) {
            end = start + font.plainSubstrByWidth(text.substring(start), this.getInnerWidth()).length();
            if (end < text.length()) {
               end = text.offsetByCodePoints(end, 1);
            }
         } else {
            end = start + font.plainSubstrByWidth(text.substring(start), pixels).length();
         }

         if (end > 0 && end < text.length() && Character.isLowSurrogate(text.charAt(end))) {
            end--;
         }

         this.setHighlightPos(end);
         return true;
      } else {
         return false;
      }
   }
}
