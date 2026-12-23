package com.github.rinorsi.cadeditor.client.screen.widget;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.guapi.base.node.TextAreaImpl;
import com.github.rinorsi.cadeditor.client.screen.skin.SyntaxHighlightingTextAreaSkin;
import com.github.rinorsi.cadeditor.client.util.texteditor.SNBTSyntaxHighlighter;

public class SyntaxHighlightingTextArea extends TextAreaImpl {
   private final SNBTSyntaxHighlighter highlighter = new SNBTSyntaxHighlighter();
   private final IntegerProperty errorCursorProperty = IntegerProperty.create(-1);

   public SyntaxHighlightingTextArea() {
      this("");
   }

   public SyntaxHighlightingTextArea(String value) {
      super(value);
      this.highlighter.setSource(value);
      this.textProperty().addListener(this.highlighter::setSource);
      this.skin = new SyntaxHighlightingTextAreaSkin(this);
   }

   @Override
   protected Class<?> getType() {
      return SyntaxHighlightingTextArea.class;
   }

   public SNBTSyntaxHighlighter getHighlighter() {
      return this.highlighter;
   }

   public IntegerProperty errorCursorProperty() {
      return this.errorCursorProperty;
   }

   public int getErrorCursor() {
      return this.errorCursorProperty.getValue();
   }
}
