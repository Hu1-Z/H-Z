package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.rinorsi.cadeditor.client.screen.model.entry.LabeledEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.LabeledEntryView;

public abstract class LabeledEntryController<M extends LabeledEntryModel, V extends LabeledEntryView> extends EntryController<M, V> {
   public LabeledEntryController(M model, V view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getLabel().labelProperty().bind(this.model.labelProperty());
      if (this.view.getLabel().getParent() == this.view.getRoot()) {
         int labelWeight = this.model.getLabelWeight();
         if (labelWeight <= 0) {
            this.view.getRoot().getChildren().remove(this.view.getLabel());
         } else {
            this.view.getRoot().setWeight(this.view.getLabel(), labelWeight);
         }
      }
   }
}
