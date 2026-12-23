package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.rinorsi.cadeditor.client.screen.model.entry.EnumEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EnumEntryView;

public class EnumEntryController<E> extends ValueEntryController<EnumEntryModel<E>, EnumEntryView<E>> {
   public EnumEntryController(EnumEntryModel<E> model, EnumEntryView<E> view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getButton().getValues().setAll(this.model.getValues());
      if (this.model.getTextFactory() != null) {
         this.view.getButton().setTextFactory(this.model.getTextFactory());
      }

      this.view.getButton().valueProperty().addListener(this.model::setValue);
      this.model.valueProperty().addListener(this.view.getButton()::setValue);
      this.view.getButton().setValue(this.model.getValue());
   }
}
