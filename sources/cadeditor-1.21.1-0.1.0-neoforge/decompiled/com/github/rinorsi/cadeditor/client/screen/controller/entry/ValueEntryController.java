package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.rinorsi.cadeditor.client.screen.model.entry.ValueEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.LabeledEntryView;

public abstract class ValueEntryController<M extends ValueEntryModel<?>, V extends LabeledEntryView> extends LabeledEntryController<M, V> {
   public ValueEntryController(M model, V view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getResetButton().disableProperty().bind(this.model.valueChangedProperty().not());
   }
}
