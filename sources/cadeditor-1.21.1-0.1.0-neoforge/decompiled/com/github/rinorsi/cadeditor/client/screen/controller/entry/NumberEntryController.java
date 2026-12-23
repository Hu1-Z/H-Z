package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.rinorsi.cadeditor.client.screen.model.entry.NumberEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.NumberEntryView;
import java.util.Objects;

public class NumberEntryController<N extends Number> extends ValueEntryController<NumberEntryModel<N>, NumberEntryView> {
   public NumberEntryController(NumberEntryModel<N> model, NumberEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view
         .getTextField()
         .setValidator(this.getModel().getTextPredicate().and(s -> this.getModel().validate(this.getModel().getToNumberFunction().apply(s))));
      this.view.getTextField().textProperty().addListener(value -> {
         if (this.view.getTextField().isValid()) {
            this.model.setValue(this.getModel().getToNumberFunction().apply(value));
            this.model.setValid(true);
         }
      });
      this.model.valueProperty().addListener(value -> this.view.getTextField().setText(this.model.getToStringFunction().apply((N)value)));
      this.view.getTextField().setText(this.model.getToStringFunction().apply(this.model.getValue()));
      this.view.getTextField().validProperty().addListener(this.model::setValid);
      this.view.getTextField().onKeyPress(event -> {
         if (!event.isConsumed()) {
            int keyCode = event.getKeyCode();
            if (keyCode == 265 || keyCode == 264) {
               String currentText = this.view.getTextField().getText();
               if (this.model.getTextPredicate().test(currentText)) {
                  N currentValue;
                  try {
                     currentValue = this.model.getToNumberFunction().apply(currentText);
                  } catch (Exception e) {
                     return;
                  }

                  double step = this.model.getArrowStep();
                  if (event.isShiftKeyDown()) {
                     step = this.model.getArrowStepShift();
                  } else if (event.isControlKeyDown()) {
                     step = this.model.getArrowStepCtrl();
                  }

                  if (keyCode == 264) {
                     step = -step;
                  }

                  N newValue = this.model.offsetValue(currentValue, step);
                  if (this.model.validate(newValue) && !Objects.equals(newValue, currentValue)) {
                     this.model.setValue(newValue);
                     event.consume();
                  }
               }
            }
         }
      });
   }
}
