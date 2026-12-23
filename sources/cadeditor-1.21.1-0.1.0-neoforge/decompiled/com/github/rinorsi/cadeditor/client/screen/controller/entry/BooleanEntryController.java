package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.BooleanEntryView;
import java.util.Objects;

public class BooleanEntryController<M extends BooleanEntryModel, V extends BooleanEntryView> extends ValueEntryController<M, V> {
   public BooleanEntryController(M model, V view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getCheckBox().setChecked(this.model.getValue());
      this.view.getCheckBox().checkedProperty().addListener(value -> {
         if (!Objects.equals(value, this.model.getValue())) {
            this.model.setValue(value);
            this.model.apply();
         }
      });
      this.model.valueProperty().addListener(this.view.getCheckBox()::setChecked);
   }
}
