package com.github.rinorsi.cadeditor.client.screen.model;

import com.github.franckyi.databindings.api.ObservableBooleanValue;
import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.Model;
import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.context.EditorContext;
import com.github.rinorsi.cadeditor.common.EditorType;

public interface EditorModel extends Model {
   EditorContext<?> getContext();

   default boolean isValid() {
      return this.validProperty().getValue();
   }

   ObservableBooleanValue validProperty();

   default void changeEditor(EditorType type) {
      this.apply();
      ModScreenHandler.openEditor(type, this.getContext(), true);
   }

   void apply();

   default void save() {
      this.apply();
      this.getContext().update();
   }

   default void update() {
      this.apply();
      this.getContext().update();
      Guapi.getScreenHandler().hideScene();
   }
}
