package com.github.rinorsi.cadeditor.client.screen.controller;

import com.github.franckyi.databindings.api.event.ObservableListChangeEvent;
import com.github.franckyi.databindings.api.event.ObservableListChangeListener;
import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.rinorsi.cadeditor.client.screen.model.CategoryEntryScreenModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.view.CategoryEntryScreenView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Collection;

public abstract class CategoryEntryScreenController<M extends CategoryEntryScreenModel<?>, V extends CategoryEntryScreenView> extends AbstractController<M, V> {
   private final ObservableListChangeListener<EntryModel> listener = this::onSelectedCategoryEntryChange;

   public CategoryEntryScreenController(M model, V view) {
      super(model, view);
   }

   @Override
   public void bind() {
      this.updateCategoryList();
      this.updateEntryList(null, this.model.getSelectedCategory());
      this.model.getCategories().addListener(this::updateCategoryList);
      this.model.selectedCategoryProperty().addListener(this::updateEntryList);
      this.model.validProperty().addListener(this::updateDoneButton);
      this.view.getDoneButton().onAction(this.model::update);
      this.view.getCancelButton().onAction(Guapi.getScreenHandler()::hideScene);
   }

   private void updateCategoryList() {
      this.view.getCategoryList().getItems().setAll((Collection<? extends CategoryModel>)this.model.getCategories());
   }

   private void updateEntryList(CategoryModel oldValue, CategoryModel newValue) {
      if (oldValue != null) {
         oldValue.getEntries().removeListener(this.listener);
      }

      if (newValue != null) {
         this.model.getSelectedCategory().getEntries().addListener(this.listener);
         this.onSelectedCategoryEntryChange(null);
      }
   }

   private void onSelectedCategoryEntryChange(ObservableListChangeEvent<? extends EntryModel> event) {
      this.view.getEntryList().getItems().setAll(this.model.getSelectedCategory().getEntries());
      this.view.getEntryList().setItemHeight(this.model.getSelectedCategory().getEntryHeight());
   }

   protected void updateDoneButton() {
      this.view.getDoneButton().setDisable(!this.model.isValid());
      if (!this.model.isValid()) {
         this.view.getDoneButton().getTooltip().setAll(ModTexts.FIX_ERRORS);
      } else {
         this.view.getDoneButton().getTooltip().clear();
      }
   }
}
