package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableBooleanValue;
import com.github.franckyi.databindings.api.ObservableList;
import com.github.franckyi.databindings.api.StringProperty;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;

public interface TextField extends Labeled {
   default String getText() {
      return this.textProperty().getValue();
   }

   StringProperty textProperty();

   default void setText(String value) {
      this.textProperty().setValue(value);
   }

   default int getMaxLength() {
      return this.maxLengthProperty().getValue();
   }

   IntegerProperty maxLengthProperty();

   default void setMaxLength(int value) {
      this.maxLengthProperty().setValue(value);
   }

   default Predicate<String> getValidator() {
      return this.validatorProperty().getValue();
   }

   ObjectProperty<Predicate<String>> validatorProperty();

   default void setValidator(Predicate<String> value) {
      this.validatorProperty().setValue(value);
   }

   default boolean isValidationForced() {
      return this.validationForcedProperty().getValue();
   }

   BooleanProperty validationForcedProperty();

   default void setValidationForced(boolean value) {
      this.validationForcedProperty().setValue(value);
   }

   default boolean isValid() {
      return this.validProperty().getValue();
   }

   ObservableBooleanValue validProperty();

   default TextField.TextRenderer getTextRenderer() {
      return this.textRendererProperty().getValue();
   }

   ObjectProperty<TextField.TextRenderer> textRendererProperty();

   default void setTextRenderer(TextField.TextRenderer value) {
      this.textRendererProperty().setValue(value);
   }

   default int getCursorPosition() {
      return this.cursorPositionProperty().getValue();
   }

   IntegerProperty cursorPositionProperty();

   default void setCursorPosition(int value) {
      this.cursorPositionProperty().setValue(value);
   }

   default int getHighlightPosition() {
      return this.highlightPositionProperty().getValue();
   }

   IntegerProperty highlightPositionProperty();

   default void setHighlightPosition(int value) {
      this.highlightPositionProperty().setValue(value);
   }

   ObjectProperty<TextField.TextFieldEventListener> onTextUpdateProperty();

   default TextField.TextFieldEventListener getOnTextUpdate() {
      return this.onTextUpdateProperty().getValue();
   }

   default void setOnTextUpdate(TextField.TextFieldEventListener listener) {
      this.onTextUpdateProperty().setValue(listener);
   }

   default void onTextUpdate(int oldCursorPos, int oldHighlightPos, String oldText, int newCursorPos, String newText) {
      TextField.TextFieldEventListener listener = this.getOnTextUpdate();
      if (listener != null) {
         listener.handle(oldCursorPos, oldHighlightPos, oldText, newCursorPos, newText);
      }
   }

   ObservableList<String> getSuggestions();

   default boolean isSuggested() {
      return this.suggestedProperty().getValue();
   }

   ObservableBooleanValue suggestedProperty();

   default Component getPlaceholder() {
      return this.placeholderProperty().getValue();
   }

   ObjectProperty<Component> placeholderProperty();

   default void setPlaceholder(Component value) {
      this.placeholderProperty().setValue(value);
   }

   @FunctionalInterface
   interface TextFieldEventListener {
      void handle(int var1, int var2, String var3, int var4, String var5);
   }

   @FunctionalInterface
   interface TextRenderer {
      Component render(String var1, int var2);
   }
}
