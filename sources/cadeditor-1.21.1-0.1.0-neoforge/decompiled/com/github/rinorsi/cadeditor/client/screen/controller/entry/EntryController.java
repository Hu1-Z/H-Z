package com.github.rinorsi.cadeditor.client.screen.controller.entry;

import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.entry.EntryView;

public abstract class EntryController<M extends EntryModel, V extends EntryView> extends AbstractController<M, V> {
   public EntryController(M model, V view) {
      super(model, view);
   }

   @Override
   public void bind() {
      this.view.getUpButton().onAction(() -> this.model.getCategory().moveEntryUp(this.model.getListIndex()));
      this.view.getDownButton().onAction(() -> this.model.getCategory().moveEntryDown(this.model.getListIndex()));
      if (this.model.isDeletable()) {
         this.view.getDeleteButton().onAction(() -> this.model.getCategory().deleteEntry(this.model.getListIndex()));
      } else {
         this.view.disableDeleteButton();
      }

      this.view.getResetButton().setVisible(this.model.isResetable());
      this.view.getResetButton().onAction(this::resetModel);
      this.view.getUpButton().disableProperty().bind(this.model.listIndexProperty().eq(0));
      this.view.getDownButton().disableProperty().bind(this.model.listIndexProperty().eq(this.model.listSizeProperty().substract(1)));
      this.model.listIndexProperty().addListener(this::updateListButtons);
      this.updateListButtons(this.model.getListIndex());
   }

   private void updateListButtons(int listIndex) {
      this.view.setListButtonsVisible(listIndex >= 0);
   }

   protected void resetModel() {
      this.model.reset();
   }
}
