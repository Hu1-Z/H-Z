package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.franckyi.databindings.api.ObservableList;
import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.rinorsi.cadeditor.client.screen.model.entry.TextEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.TextEntryView;
import com.github.rinorsi.cadeditor.client.util.texteditor.ColorFormatting;
import com.github.rinorsi.cadeditor.client.util.texteditor.Formatting;
import com.github.rinorsi.cadeditor.client.util.texteditor.StyleFormatting;
import com.github.rinorsi.cadeditor.client.util.texteditor.StyleType;
import com.github.rinorsi.cadeditor.client.util.texteditor.TextEditorActionHandler;
import com.github.rinorsi.cadeditor.client.util.texteditor.TextEditorInputParser;
import com.github.rinorsi.cadeditor.client.util.texteditor.TextEditorOutputFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class TextEntryController extends ValueEntryController<TextEntryModel, TextEntryView> implements TextEditorActionHandler {
   private final ObservableList<Formatting> formattings = ObservableList.create();
   private boolean isResettingModel;

   public TextEntryController(TextEntryModel model, TextEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getTextField().setText(this.model.getValue().getString());
      this.view.getTextField().setTextRenderer(this::renderText);
      this.view.getTextField().focusedProperty().addListener(this::onTextFieldFocus);
      this.view.getTextField().setOnTextUpdate(this::onTextUpdate);
      this.view.getTextField().textProperty().addListener(this::updateModel);
      this.formattings.addListener(this::updateModel);
      this.view.getTextField().validProperty().addListener(this.model::setValid);
      this.initFormattings(this.model.getValue());
      this.model.resetDefaultValue();
      this.model.setOnApply(this::updateModel);
   }

   private void updateModel() {
      if (!this.isResettingModel) {
         this.model.setValue(this.createText());
      }
   }

   @Override
   protected void resetModel() {
      super.resetModel();
      this.isResettingModel = true;
      this.view.getTextField().setText(this.model.getValue().getString());
      this.initFormattings(this.model.getValue());
      this.isResettingModel = false;
   }

   private void onTextUpdate(int oldCursorPos, int oldHighlightPos, String oldText, int newCursorPos, String newText) {
      int oldLength = oldText.length();
      int newLength = newText.length();
      int amount = newLength - oldLength;
      if (amount != 0) {
         if (oldCursorPos == oldHighlightPos && oldCursorPos != newCursorPos) {
            this.formattings.removeIf(formatting -> {
               if (oldCursorPos <= formatting.getStart()) {
                  formatting.setStart(formatting.getStart() + amount);
                  formatting.setEnd(formatting.getEnd() + amount);
               } else if (oldCursorPos > formatting.getStart() && oldCursorPos <= formatting.getEnd()) {
                  formatting.setEnd(formatting.getEnd() + amount);
               }

               return formatting.getStart() >= formatting.getEnd();
            });
         } else {
            int pos = Math.min(oldCursorPos, oldHighlightPos);
            this.formattings.removeIf(formatting -> {
               if (pos < formatting.getStart()) {
                  formatting.setStart(formatting.getStart() + amount);
                  formatting.setEnd(formatting.getEnd() + amount);
               } else if (pos >= formatting.getStart() && pos <= formatting.getEnd()) {
                  formatting.setEnd(formatting.getEnd() + amount);
               }

               return formatting.getStart() >= formatting.getEnd();
            });
         }
      }
   }

   private Component renderText(String str, int firstCharacterIndex) {
      if (!str.isEmpty()) {
         TextEditorOutputFormatter formatter = new TextEditorOutputFormatter(GuapiHelper.text().append(GuapiHelper.text("")));
         formatter.format(str, firstCharacterIndex, this.formattings);
         return formatter.getText();
      } else {
         return GuapiHelper.EMPTY_TEXT;
      }
   }

   private MutableComponent createText() {
      TextEditorOutputFormatter formatter = new TextEditorOutputFormatter(GuapiHelper.text().append(GuapiHelper.text("")));
      formatter.format(this.view.getTextField().getText(), 0, this.formattings);
      return formatter.getText();
   }

   private void initFormattings(MutableComponent text) {
      TextEditorInputParser parser = new TextEditorInputParser();
      parser.parse(text);
      this.formattings.setAll(parser.getFormattings());
   }

   private void onTextFieldFocus(boolean focused) {
      if (focused) {
         this.model.getCategory().getParent().setActiveTextEditor(this);
      } else if (this.model.getCategory().getParent().getActiveTextEditor() == this) {
         this.model.getCategory().getParent().setActiveTextEditor(null);
      }
   }

   @Override
   public void removeColorFormatting() {
      int i = this.view.getTextField().getCursorPosition();
      int j = this.view.getTextField().getHighlightPosition();
      if (i != j) {
         this.resizeOtherColorFormattings(new ColorFormatting(Math.min(i, j), Math.max(i, j), null), false);
      }
   }

   @Override
   public void addColorFormatting(String color) {
      int i = this.view.getTextField().getCursorPosition();
      int j = this.view.getTextField().getHighlightPosition();
      if (i != j) {
         ColorFormatting formatting = new ColorFormatting(Math.min(i, j), Math.max(i, j), color);
         if (!this.formattings.contains(formatting)) {
            this.mergeIdenticalFormattings(ColorFormatting.class, other -> other.getColor().equals(color), formatting);
            this.resizeOtherColorFormattings(formatting, true);
         }
      }
   }

   @Override
   public void addStyleFormatting(StyleType target) {
      int i = this.view.getTextField().getCursorPosition();
      int j = this.view.getTextField().getHighlightPosition();
      if (i != j) {
         StyleFormatting formatting = new StyleFormatting(Math.min(i, j), Math.max(i, j), target);
         if (this.formattings.contains(formatting)) {
            this.formattings.remove(formatting);
         } else {
            Optional<StyleFormatting> surrounding = this.getSurroundingStyleFormatting(formatting);
            if (surrounding.isPresent()) {
               this.removeStyleFormatting(formatting, surrounding.get());
            } else {
               this.mergeIdenticalFormattings(StyleFormatting.class, other -> other.getType().equals(target), formatting);
               this.formattings.add(formatting);
            }
         }
      }
   }

   private <T extends Formatting> void mergeIdenticalFormattings(Class<T> formattingClass, Predicate<T> identicalPredicate, T formatting) {
      Iterator<Formatting> it = this.formattings.iterator();

      while (it.hasNext()) {
         Formatting f = it.next();
         if (formattingClass.isInstance(f)) {
            T other = (T)formattingClass.cast(f);
            if (identicalPredicate.test(other)) {
               boolean remove = false;
               if (other.getEnd() >= formatting.getStart() && other.getEnd() <= formatting.getEnd()) {
                  remove = true;
                  if (other.getStart() < formatting.getStart()) {
                     formatting.setStart(other.getStart());
                  }
               }

               if (other.getStart() >= formatting.getStart() && other.getStart() <= formatting.getEnd()) {
                  remove = true;
                  if (other.getEnd() > formatting.getEnd()) {
                     formatting.setEnd(other.getEnd());
                  }
               }

               if (remove) {
                  it.remove();
               }
            }
         }
      }
   }

   private void resizeOtherColorFormattings(ColorFormatting formatting, boolean add) {
      List<Formatting> addedFormattings = new ArrayList<>();
      if (add) {
         addedFormattings.add(formatting);
      }

      Iterator<Formatting> it = this.formattings.iterator();

      while (it.hasNext()) {
         Formatting f = it.next();
         if (f instanceof ColorFormatting other && !other.getColor().equals(formatting.getColor())) {
            if (formatting.getStart() <= other.getStart() && formatting.getEnd() >= other.getEnd()) {
               it.remove();
            } else {
               if (formatting.getStart() <= other.getStart() && formatting.getEnd() > other.getStart() && formatting.getEnd() <= other.getEnd()) {
                  other.setStart(formatting.getEnd());
               }

               if (formatting.getEnd() >= other.getEnd() && formatting.getStart() < other.getEnd() && formatting.getStart() >= other.getStart()) {
                  other.setEnd(formatting.getStart());
               }

               if (formatting.getStart() >= other.getStart() && formatting.getEnd() > other.getStart() && formatting.getEnd() <= other.getEnd()) {
                  addedFormattings.add(new ColorFormatting(formatting.getEnd(), other.getEnd(), other.getColor()));
                  other.setEnd(formatting.getStart());
               }

               if (other.getStart() >= other.getEnd()) {
                  it.remove();
               }
            }
         }
      }

      this.formattings.addAll(addedFormattings);
   }

   private Optional<StyleFormatting> getSurroundingStyleFormatting(StyleFormatting formatting) {
      return this.formattings
         .stream()
         .filter(StyleFormatting.class::isInstance)
         .map(StyleFormatting.class::cast)
         .filter(other -> other.getType().equals(formatting.getType()))
         .filter(other -> formatting.getStart() >= other.getStart() && formatting.getEnd() <= other.getEnd())
         .findFirst();
   }

   private void removeStyleFormatting(StyleFormatting formatting, StyleFormatting other) {
      if (formatting.getStart() == other.getStart()) {
         other.setStart(formatting.getEnd());
      } else if (formatting.getEnd() == other.getEnd()) {
         other.setEnd(formatting.getStart());
      } else {
         int otherEnd = other.getEnd();
         other.setEnd(formatting.getStart());
         formatting.setStart(formatting.getEnd());
         formatting.setEnd(otherEnd);
         this.formattings.add(formatting);
      }
   }
}
