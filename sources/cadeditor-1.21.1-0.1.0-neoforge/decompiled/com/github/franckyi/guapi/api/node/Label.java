package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.guapi.api.util.Align;

public interface Label extends Labeled {
   default Align getTextAlign() {
      return this.textAlignProperty().getValue();
   }

   ObjectProperty<Align> textAlignProperty();

   default void setTextAlign(Align value) {
      this.textAlignProperty().setValue(value);
   }

   default boolean hasShadow() {
      return this.shadowProperty().getValue();
   }

   BooleanProperty shadowProperty();

   default void setShadow(boolean value) {
      this.shadowProperty().setValue(value);
   }
}
