package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.rinorsi.cadeditor.client.screen.model.entry.AddListEntryEntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.AddListEntryEntryView;

public class AddListEntryEntryController extends EntryController<AddListEntryEntryModel, AddListEntryEntryView> {
   public AddListEntryEntryController(AddListEntryEntryModel model, AddListEntryEntryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      super.bind();
      int entryHeight = this.getModel().getCategory().getEntryHeight();
      int buttonHeight = Math.min(entryHeight, 32);
      this.getView().getRoot().setMinHeight(entryHeight);
      this.getView().getRoot().setPrefHeight(entryHeight);
      this.getView().getContentContainer().setPrefHeight(buttonHeight);
      this.getView().getContentContainer().setMinHeight(buttonHeight);
      this.getView().getButton().getTooltip().add(this.getModel().getTooltip());
      this.getView().getButton().onAction(this.getModel().getAction());
   }
}
