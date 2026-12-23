package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.IntegerProperty;

public interface Toggle {
   default boolean isActive() {
      return this.activeProperty().getValue();
   }

   BooleanProperty activeProperty();

   default void setActive(boolean value) {
      this.activeProperty().setValue(value);
   }

   default void toggle() {
      this.activeProperty().toggle();
   }

   default int getBorderColor() {
      return this.borderColorProperty().getValue();
   }

   IntegerProperty borderColorProperty();

   default void setBorderColor(int value) {
      this.borderColorProperty().setValue(value);
   }
}
