package com.github.rinorsi.cadeditor.client.screen.skin;

import com.github.franckyi.guapi.base.theme.vanilla.delegate.VanillaTextAreaSkinDelegate;
import com.github.rinorsi.cadeditor.client.screen.widget.SyntaxHighlightingTextArea;
import com.github.rinorsi.cadeditor.client.util.texteditor.SNBTSyntaxHighlighter;
import com.github.rinorsi.cadeditor.client.util.texteditor.SyntaxHighlightingPalette;
import com.github.rinorsi.cadeditor.client.util.texteditor.SyntaxHighlightingPreset;
import com.github.rinorsi.cadeditor.mixin.MultiLineEditBoxMixin;
import com.github.rinorsi.cadeditor.mixin.MultilineTextFieldMixin;
import com.github.rinorsi.cadeditor.mixin.MultilineTextFieldStringViewAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SyntaxHighlightingTextAreaSkinDelegate extends VanillaTextAreaSkinDelegate<SyntaxHighlightingTextArea> {
   private static final int CURSOR_INSERT_WIDTH = 1;
   private static final int CURSOR_INSERT_COLOR = -3092272;
   private static final String CURSOR_APPEND_CHARACTER = "_";
   private static final int TEXT_COLOR = -2039584;
   private static final int PLACEHOLDER_TEXT_COLOR = -855638017;
   private static final int SELECTION_COLOR = 1728053247;
   private static final int ERROR_TEXT_COLOR = -39322;
   private static final int TOKEN_ADVANCE_PADDING = 2;
   private static final int LINE_SPACING = 2;
   private final SyntaxHighlightingTextArea node;
   private final MultilineTextField textField;
   private final Font font;
   private long focusedTimestamp = Util.getMillis();

   public SyntaxHighlightingTextAreaSkinDelegate(SyntaxHighlightingTextArea node) {
      super(node);
      this.node = node;
      this.textField = ((MultiLineEditBoxMixin)this).getTextField();
      this.font = Minecraft.getInstance().font;
   }

   protected void renderContents(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
      String fullText = this.textField.value();
      SNBTSyntaxHighlighter highlighter = this.node.getHighlighter();
      highlighter.setSource(fullText);
      SyntaxHighlightingPalette palette = SyntaxHighlightingPreset.resolveCurrent().palette();
      if (fullText.isEmpty() && !this.isFocused()) {
         Component placeholder = this.node.getPlaceholder();
         if (placeholder == null) {
            placeholder = Component.empty();
         }

         graphics.drawWordWrap(
            this.font,
            placeholder,
            this.getX() + this.innerPadding(),
            this.getY() + this.innerPadding(),
            this.getWidth() - this.totalInnerPadding(),
            -855638017
         );
      } else {
         int cursorIndex = this.textField.cursor();
         boolean shouldBlink = this.isFocused() && (Util.getMillis() - this.focusedTimestamp) / 300L % 2L == 0L;
         boolean cursorInText = cursorIndex < fullText.length();
         int errorCursor = this.node.getErrorCursor();
         int caretX = this.getX() + this.innerPadding();
         int caretY = this.getY() + this.innerPadding();
         int lineY = this.getY() + this.innerPadding();
         int baseX = this.getX() + this.innerPadding();
         int lineHeightWithSpacing = 9 + 2;

         for (Object view : this.textField.iterateLines()) {
            int lineStart = beginIndex(view);
            int lineEnd = Math.min(fullText.length(), endIndex(view));
            boolean visible = this.withinContentAreaTopBottom(lineY, lineY + 9);
            if (shouldBlink && cursorInText && cursorIndex >= lineStart && cursorIndex <= lineEnd) {
               if (visible) {
                  caretX = this.drawSegment(graphics, fullText, highlighter, palette, lineStart, cursorIndex, baseX, lineY);
                  graphics.fill(caretX, lineY - 1, caretX + 1, lineY + 1 + 9, -3092272);
                  caretX = this.drawSegment(graphics, fullText, highlighter, palette, cursorIndex, lineEnd, caretX, lineY);
                  caretY = lineY;
               }
            } else {
               if (visible) {
                  caretX = this.drawSegment(graphics, fullText, highlighter, palette, lineStart, lineEnd, baseX, lineY);
               }

               caretY = lineY;
            }

            lineY += lineHeightWithSpacing;
         }

         if (shouldBlink && !cursorInText && this.withinContentAreaTopBottom(caretY, caretY + 9)) {
            graphics.drawString(this.font, "_", caretX, caretY, -3092272);
         }

         if (this.textField.hasSelection()) {
            Object selected = this.textField.getSelected();
            int selectionBaseX = this.getX() + this.innerPadding();
            int selectionY = this.getY() + this.innerPadding();
            int selectionAnchor = ((MultilineTextFieldMixin)this.textField).getSelectCursor();
            int selectionStart = Math.min(cursorIndex, selectionAnchor);
            int selectionEnd = Math.max(cursorIndex, selectionAnchor);

            for (Object line : this.textField.iterateLines()) {
               if (beginIndex(selected) > endIndex(line)) {
                  selectionY += lineHeightWithSpacing;
               } else {
                  if (beginIndex(line) > endIndex(selected)) {
                     break;
                  }

                  if (this.withinContentAreaTopBottom(selectionY, selectionY + 9)) {
                     int lineStart = beginIndex(line);
                     int lineEnd = Math.min(fullText.length(), endIndex(line));
                     int from = Math.max(selectionStart, lineStart);
                     int to = Math.min(selectionEnd, lineEnd);
                     int startX = selectionBaseX + this.font.width(fullText.substring(lineStart, from));
                     int endX = endIndex(selected) > lineEnd
                        ? this.getX() + this.getWidth() - this.innerPadding()
                        : selectionBaseX + this.font.width(fullText.substring(lineStart, to));
                     graphics.fill(startX, selectionY - 1, endX, selectionY + 1 + 9, 1728053247);
                  }

                  selectionY += lineHeightWithSpacing;
               }
            }
         }

         this.renderErrorOverlay(graphics, fullText, errorCursor, baseX, lineHeightWithSpacing);
      }
   }

   private void renderErrorOverlay(GuiGraphics graphics, String fullText, int errorCursor, int baseX, int lineHeightWithSpacing) {
      if (errorCursor >= 0 && errorCursor < fullText.length()) {
         int lineY = this.getY() + this.innerPadding();
         boolean highlightRest = false;

         for (Object view : this.textField.iterateLines()) {
            int lineStart = beginIndex(view);
            int lineEnd = Math.min(fullText.length(), endIndex(view));
            int drawStart = -1;
            if (!highlightRest) {
               if (errorCursor <= lineEnd && errorCursor >= lineStart) {
                  drawStart = errorCursor;
                  highlightRest = true;
               }
            } else {
               drawStart = lineStart;
            }

            if (drawStart >= 0 && this.withinContentAreaTopBottom(lineY, lineY + 9)) {
               int startX = baseX + this.font.width(fullText.substring(lineStart, drawStart));
               String segment = fullText.substring(drawStart, lineEnd);
               graphics.drawString(this.font, segment, startX, lineY, -39322);
            }

            lineY += lineHeightWithSpacing;
         }
      }
   }

   private int drawSegment(
      GuiGraphics graphics, String fullText, SNBTSyntaxHighlighter highlighter, SyntaxHighlightingPalette palette, int start, int end, int x, int y
   ) {
      int cursor = x;
      int index = start;

      for (SNBTSyntaxHighlighter.Token token : highlighter.getTokens()) {
         if (token.end() > start) {
            if (token.start() >= end) {
               break;
            }

            if (index < Math.min(token.start(), end)) {
               int plainEnd = Math.min(token.start(), end);
               cursor = this.drawPlain(graphics, fullText.substring(index, plainEnd), cursor, y);
               index = plainEnd;
            }

            int colouredStart = Math.max(token.start(), start);
            int colouredEnd = Math.min(token.end(), end);
            if (colouredEnd > colouredStart) {
               cursor = this.drawColored(graphics, fullText.substring(colouredStart, colouredEnd), cursor, y, palette.colour(token.type()));
               index = colouredEnd;
            }
         }
      }

      if (index < end) {
         cursor = this.drawPlain(graphics, fullText.substring(index, end), cursor, y);
      }

      return cursor;
   }

   private int drawPlain(GuiGraphics graphics, String text, int x, int y) {
      if (text.isEmpty()) {
         return x;
      }

      int renderedX = graphics.drawString(this.font, text, x, y, -2039584);
      return this.clampCursorPosition(x, renderedX);
   }

   private int drawColored(GuiGraphics graphics, String text, int x, int y, ChatFormatting colour) {
      if (text.isEmpty()) {
         return x;
      }

      Integer rgb = colour.getColor();
      int colourValue = rgb != null ? rgb : -2039584;
      int renderedX = graphics.drawString(this.font, text, x, y, colourValue);
      return this.clampCursorPosition(x, renderedX);
   }

   public void setFocused(boolean focused) {
      super.setFocused(focused);
      if (focused) {
         this.focusedTimestamp = Util.getMillis();
      }
   }

   private int clampCursorPosition(int start, int renderedEnd) {
      int adjusted = renderedEnd - 3 + 2;
      int maxX = this.getX() + this.getWidth() - this.innerPadding();
      if (adjusted > maxX) {
         adjusted = maxX;
      }

      if (adjusted < start) {
         adjusted = start;
      }

      return adjusted;
   }

   private static int beginIndex(Object view) {
      return ((MultilineTextFieldStringViewAccessor)view).cadeditor$beginIndex();
   }

   private static int endIndex(Object view) {
      return ((MultilineTextFieldStringViewAccessor)view).cadeditor$endIndex();
   }

   @Override
   public boolean mouseClicked(double d, double e, int i) {
      if (this.withinContentAreaPoint(d, e) && i == 0) {
         ((MultiLineEditBoxMixin)this).getTextField().setSelecting(Screen.hasShiftDown());
         double adjustedY = this.adjustMouseY(e);
         ((MultiLineEditBoxMixin)this).invokeSeekCursorScreen(d, adjustedY);
         return true;
      } else {
         return super.mouseClicked(d, e, i);
      }
   }

   public boolean mouseDragged(double d, double e, int button, double dx, double dy) {
      return super.mouseDragged(d, this.adjustMouseY(e), button, dx, dy);
   }

   private double adjustMouseY(double screenY) {
      double contentTop = this.getY() + this.innerPadding();
      double local = screenY - contentTop;
      if (local <= 0.0) {
         return screenY;
      }

      double perLine = 9 + 2;
      if (perLine <= 0.0) {
         return screenY;
      }

      int lineIndex = (int)Math.floor(local / perLine);
      if (lineIndex < 0) {
         lineIndex = 0;
      }

      double offsetWithinLine = local - lineIndex * perLine;
      if (offsetWithinLine < 0.0) {
         offsetWithinLine = 0.0;
      }

      if (offsetWithinLine > 9.0) {
         offsetWithinLine = 9.0;
      }

      double adjustedLocal = lineIndex * 9 + offsetWithinLine;
      return contentTop + adjustedLocal;
   }
}
