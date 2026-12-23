package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.rinorsi.cadeditor.client.screen.model.entry.ActionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.ActionEntryView;

public class ActionEntryController extends EntryController<ActionEntryModel, ActionEntryView> {
   public ActionEntryController(ActionEntryModel model, ActionEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      this.view.getButton().setLabel(this.model.getLabel());
      this.view.getButton().onAction(this.model.getAction());
   }
}
