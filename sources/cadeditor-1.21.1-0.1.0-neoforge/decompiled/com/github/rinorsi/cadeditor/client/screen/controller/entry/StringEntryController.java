package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.rinorsi.cadeditor.client.screen.model.entry.ReadOnlyStringEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.StringEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.StringEntryView;
import net.minecraft.network.chat.Component;

public class StringEntryController<M extends StringEntryModel, V extends StringEntryView> extends ValueEntryController<M, V> {
   public StringEntryController(M model, V view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.model.valueProperty().addListener(this.view.getTextField()::setText);
      this.view.getTextField().validProperty().addListener(this.model::setValid);
      this.view.getTextField().setText(this.model.getValue());
      String placeholder = this.model.getPlaceholder();
      if (placeholder != null) {
         this.view.getTextField().setPlaceholder(Component.literal(placeholder));
      }

      boolean readOnly = this.model instanceof ReadOnlyStringEntryModel;
      this.view.getTextField().textProperty().addListener(value -> {
         if (readOnly) {
            String current = this.model.getValue();
            if (current == null) {
               current = "";
            }

            if (!current.equals(value)) {
               this.view.getTextField().setText(current);
            }
         } else {
            this.model.setValue(value);
         }
      });
      if (readOnly) {
         this.view.getResetButton().setVisible(false);
      }
   }
}
