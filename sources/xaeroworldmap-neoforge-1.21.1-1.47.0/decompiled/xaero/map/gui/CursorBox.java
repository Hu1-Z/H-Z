package xaero.map.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import xaero.lib.client.gui.widget.Tooltip;

@Deprecated
public class CursorBox extends Tooltip {
   public CursorBox(String code) {
      super(code);
   }

   public CursorBox(String code, Style codeStyle) {
      super(code, codeStyle);
   }

   public CursorBox(String code, Style codeStyle, boolean flippedByDefault) {
      super(code, codeStyle, flippedByDefault);
   }

   public CursorBox(Component directText) {
      super(directText);
   }

   public CursorBox(Component directText, boolean flippedByDefault) {
      super(directText, flippedByDefault);
   }

   public CursorBox(int size) {
      super(size);
   }
}
