package com.github.rinorsi.cadeditor.client.util.texteditor;

public interface TextEditorActionHandler {
   void removeColorFormatting();

   void addColorFormatting(String var1);

   void addStyleFormatting(StyleType var1);

   default boolean supportsColorFormatting() {
      return true;
   }

   default boolean supportsColorReset() {
      return true;
   }

   default boolean supportsStyleFormatting() {
      return true;
   }

   default boolean supportsCustomColorPicker() {
      return true;
   }
}
