package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableBooleanValue;
import com.github.franckyi.databindings.api.ObservableIntegerValue;
import com.github.franckyi.databindings.api.ObservableList;
import com.github.franckyi.databindings.api.ObservableObjectValue;
import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.guapi.api.EventTarget;
import com.github.franckyi.guapi.api.Renderable;
import com.github.franckyi.guapi.api.event.MouseEvent;
import com.github.franckyi.guapi.api.util.Insets;
import com.github.franckyi.guapi.api.util.ScreenEventType;
import net.minecraft.network.chat.Component;

public interface Node extends ScreenEventHandler, Renderable, EventTarget {
   int DEFAULT_BACKGROUND_COLOR = Color.fromRGBA(0, 0, 0, 0);
   int INFINITE_SIZE = Integer.MAX_VALUE;
   int COMPUTED_SIZE = -1;
   int NONE = -1;

   default int getX() {
      return this.xProperty().getValue();
   }

   IntegerProperty xProperty();

   default void setX(int value) {
      this.xProperty().setValue(value);
   }

   default int getY() {
      return this.yProperty().getValue();
   }

   IntegerProperty yProperty();

   default void setY(int value) {
      this.yProperty().setValue(value);
   }

   default int getWidth() {
      return this.widthProperty().getValue();
   }

   IntegerProperty widthProperty();

   default void setWidth(int value) {
      this.widthProperty().setValue(value);
   }

   default int getHeight() {
      return this.heightProperty().getValue();
   }

   IntegerProperty heightProperty();

   default void setHeight(int value) {
      this.heightProperty().setValue(value);
   }

   default int getMinWidth() {
      return this.minWidthProperty().getValue();
   }

   IntegerProperty minWidthProperty();

   default void setMinWidth(int value) {
      this.minWidthProperty().setValue(value);
   }

   default int getMinHeight() {
      return this.minHeightProperty().getValue();
   }

   IntegerProperty minHeightProperty();

   default void setMinHeight(int value) {
      this.minHeightProperty().setValue(value);
   }

   default int getPrefWidth() {
      return this.prefWidthProperty().getValue();
   }

   IntegerProperty prefWidthProperty();

   default void setPrefWidth(int value) {
      this.prefWidthProperty().setValue(value);
   }

   default int getPrefHeight() {
      return this.prefHeightProperty().getValue();
   }

   IntegerProperty prefHeightProperty();

   default void setPrefHeight(int value) {
      this.prefHeightProperty().setValue(value);
   }

   default int getMaxWidth() {
      return this.maxWidthProperty().getValue();
   }

   IntegerProperty maxWidthProperty();

   default void setMaxWidth(int value) {
      this.maxWidthProperty().setValue(value);
   }

   default int getMaxHeight() {
      return this.maxHeightProperty().getValue();
   }

   IntegerProperty maxHeightProperty();

   default void setMaxHeight(int value) {
      this.maxHeightProperty().setValue(value);
   }

   default int getParentPrefWidth() {
      return this.parentPrefWidthProperty().getValue();
   }

   IntegerProperty parentPrefWidthProperty();

   default void setParentPrefWidth(int value) {
      this.parentPrefWidthProperty().setValue(value);
   }

   default int getParentPrefHeight() {
      return this.parentPrefHeightProperty().getValue();
   }

   IntegerProperty parentPrefHeightProperty();

   default void setParentPrefHeight(int value) {
      this.parentPrefHeightProperty().setValue(value);
   }

   default int getComputedWidth() {
      return this.computedWidthProperty().getValue();
   }

   ObservableIntegerValue computedWidthProperty();

   default int getComputedHeight() {
      return this.computedHeightProperty().getValue();
   }

   ObservableIntegerValue computedHeightProperty();

   default int getBackgroundColor() {
      return this.backgroundColorProperty().getValue();
   }

   IntegerProperty backgroundColorProperty();

   default void setBackgroundColor(int value) {
      this.backgroundColorProperty().setValue(value);
   }

   default Insets getPadding() {
      return this.paddingProperty().getValue();
   }

   ObjectProperty<Insets> paddingProperty();

   default void setPadding(Insets value) {
      this.paddingProperty().setValue(value);
   }

   ObservableList<Component> getTooltip();

   default Parent getParent() {
      return this.parentProperty().getValue();
   }

   ObjectProperty<Parent> parentProperty();

   default void setParent(Parent value) {
      this.parentProperty().setValue(value);
   }

   default Scene getScene() {
      return this.sceneProperty().getValue();
   }

   ObservableObjectValue<Scene> sceneProperty();

   default boolean isVisible() {
      return this.visibleProperty().getValue();
   }

   BooleanProperty visibleProperty();

   default void setVisible(boolean value) {
      this.visibleProperty().setValue(value);
   }

   default boolean isDisable() {
      return this.disableProperty().getValue();
   }

   BooleanProperty disableProperty();

   default void setDisable(boolean value) {
      this.disableProperty().setValue(value);
   }

   default boolean isDisabled() {
      return this.disabledProperty().getValue();
   }

   ObservableBooleanValue disabledProperty();

   default boolean isRoot() {
      return this.rootProperty().getValue();
   }

   ObservableBooleanValue rootProperty();

   default boolean isFocused() {
      return this.focusedProperty().getValue();
   }

   ObservableBooleanValue focusedProperty();

   default boolean isHovered() {
      return this.hoveredProperty().getValue();
   }

   ObservableBooleanValue hoveredProperty();

   <E extends MouseEvent> void handleMouseEvent(ScreenEventType<E> var1, E var2);

   default int getLeft() {
      return this.getX();
   }

   default int getTop() {
      return this.getY();
   }

   default int getRight() {
      return this.getX() + this.getWidth();
   }

   default int getBottom() {
      return this.getY() + this.getHeight();
   }

   default boolean inBounds(double x, double y) {
      return x >= this.getLeft() && x <= this.getRight() && y >= this.getTop() && y <= this.getBottom();
   }

   boolean checkRender();

   void shouldComputeSize();

   default void askFocus() {
      this.getScene().askFocus(this);
   }
}
