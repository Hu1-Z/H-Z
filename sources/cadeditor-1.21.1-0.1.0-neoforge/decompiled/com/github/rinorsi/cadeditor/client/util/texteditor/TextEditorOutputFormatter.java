package com.github.rinorsi.cadeditor.client.util.texteditor;

import com.github.franckyi.guapi.api.GuapiHelper;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.network.chat.MutableComponent;

public class TextEditorOutputFormatter {
   private final MutableComponent rootText;
   private int currentFormattingIndex;
   private int previousTextIndex;
   private List<Formatting> currentFormattings;

   public TextEditorOutputFormatter(MutableComponent rootText) {
      this.rootText = rootText;
   }

   public void format(String text, int firstCharacterIndex, List<Formatting> formattings) {
      this.initFormattingsForIndex(formattings, firstCharacterIndex);

      int currentTextIndex;
      for (currentTextIndex = 1; currentTextIndex <= text.length(); currentTextIndex++) {
         this.currentFormattingIndex++;
         List<Formatting> changedFormattings = this.getChangedFormattingsForCurrentIndex(formattings);
         if (!changedFormattings.isEmpty()) {
            this.appendText(text.substring(this.previousTextIndex, currentTextIndex));
            changedFormattings.forEach(formatting -> {
               if (formatting.getStart() == this.currentFormattingIndex) {
                  this.currentFormattings.add(formatting);
               } else {
                  this.currentFormattings.remove(formatting);
               }
            });
            this.previousTextIndex = currentTextIndex;
         }
      }

      if (this.previousTextIndex != currentTextIndex - 1) {
         this.appendText(text.substring(this.previousTextIndex, currentTextIndex - 1));
      }
   }

   private void initFormattingsForIndex(List<Formatting> formattings, int index) {
      this.currentFormattingIndex = index;
      this.currentFormattings = formattings.stream()
         .filter(formatting -> formatting.getStart() <= this.currentFormattingIndex && formatting.getEnd() > this.currentFormattingIndex)
         .collect(Collectors.toList());
   }

   private List<Formatting> getChangedFormattingsForCurrentIndex(List<Formatting> formattings) {
      return formattings.stream()
         .filter(formatting -> formatting.getStart() == this.currentFormattingIndex || formatting.getEnd() == this.currentFormattingIndex)
         .toList();
   }

   private void appendText(String s) {
      MutableComponent text = GuapiHelper.text(s);
      this.currentFormattings.forEach(formatting -> formatting.apply(text));
      this.rootText.append(text);
   }

   public MutableComponent getText() {
      return this.rootText;
   }
}
