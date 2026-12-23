package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableObjectValue;
import com.github.franckyi.guapi.api.Renderable;
import com.github.franckyi.guapi.api.util.Insets;
import java.util.function.Consumer;

public interface Scene extends ScreenEventHandler, Parent, Renderable {
   default Node getRoot() {
      return this.rootProperty().getValue();
   }

   ObjectProperty<Node> rootProperty();

   default void setRoot(Node value) {
      this.rootProperty().setValue(value);
   }

   default boolean isFullScreen() {
      return this.fullScreenProperty().getValue();
   }

   BooleanProperty fullScreenProperty();

   default void setFullScreen(boolean value) {
      this.fullScreenProperty().setValue(value);
   }

   default int getWidth() {
      return this.widthProperty().getValue();
   }

   IntegerProperty widthProperty();

   default int getHeight() {
      return this.heightProperty().getValue();
   }

   IntegerProperty heightProperty();

   default Insets getPadding() {
      return this.paddingProperty().getValue();
   }

   ObjectProperty<Insets> paddingProperty();

   default void setPadding(Insets value) {
      this.paddingProperty().setValue(value);
   }

   default boolean isTexturedBackground() {
      return this.texturedBackgroundProperty().getValue();
   }

   BooleanProperty texturedBackgroundProperty();

   default void setTexturedBackground(boolean value) {
      this.texturedBackgroundProperty().setValue(value);
   }

   default boolean isCloseOnEsc() {
      return this.closeOnEscProperty().getValue();
   }

   BooleanProperty closeOnEscProperty();

   default void setCloseOnEsc(boolean value) {
      this.closeOnEscProperty().setValue(value);
   }

   default Node getFocused() {
      return this.focusedProperty().getValue();
   }

   ObservableObjectValue<Node> focusedProperty();

   void askFocus(Node var1);

   default Node getHovered() {
      return this.hoveredProperty().getValue();
   }

   ObservableObjectValue<Node> hoveredProperty();

   void tick();

   void show();

   void onShow(Consumer<Scene> var1);

   void hide();

   void onHide(Consumer<Scene> var1);
}
