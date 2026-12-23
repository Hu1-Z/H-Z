package com.github.rinorsi.cadeditor.client.screen.controller.selection;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.rinorsi.cadeditor.client.ClientConfiguration;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ListSelectionFilter;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ListSelectionScreenModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.SelectableListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.view.selection.ListSelectionScreenView;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;

public class ListSelectionScreenController extends AbstractController<ListSelectionScreenModel, ListSelectionScreenView> {
   private ListSelectionFilter activeFilter;
   private boolean showAllItems;

   public ListSelectionScreenController(ListSelectionScreenModel model, ListSelectionScreenView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      this.view.getHeaderLabel().setLabel(ModTexts.title(ModTexts.choose(this.model.getTitle())));
      this.view.getSearchField().textProperty().addListener(this::filter);
      this.setupFilterButton();
      this.setupLoadAllButton();
      if (this.model.isMultiSelect()) {
         this.model.getElements().forEach(item -> this.initializeSelectableItem(item));
      } else {
         this.model.getElements().forEach(item -> {
            if (item.getId().toString().equals(this.model.getInitialValue())) {
               this.view.getListView().setFocusedElement(item);
            }
         });
         this.view.getListView().focusedElementProperty().addListener(this::refreshButton);
      }

      this.view.getCancelButton().onAction(Guapi.getScreenHandler()::hideScene);
      if (this.model.isMultiSelect()) {
         this.view
            .getDoneButton()
            .onAction(
               () -> {
                  if (this.model.getMultiAction() != null) {
                     List<ResourceLocation> selectedIds = this.model
                        .getElements()
                        .stream()
                        .filter(SelectableListSelectionElementModel.class::isInstance)
                        .map(SelectableListSelectionElementModel.class::cast)
                        .filter(SelectableListSelectionElementModel::isSelected)
                        .map(item -> ((ListSelectionElementModel)item).getId())
                        .collect(Collectors.toCollection(() -> new ArrayList<>()));
                     this.model.getMultiAction().accept(selectedIds);
                  }

                  Guapi.getScreenHandler().hideScene();
               }
            );
      } else {
         this.view.getDoneButton().onAction(() -> {
            this.model.getAction().accept(this.view.getListView().getFocusedElement().getId().toString());
            Guapi.getScreenHandler().hideScene();
         });
      }

      this.refreshButton();
      this.filter("");
   }

   private void setupFilterButton() {
      List<ListSelectionFilter> filters = this.model.getFilters();
      if (filters != null && !filters.isEmpty()) {
         this.view.getFilterButton().setVisible(true);
         this.view.getFilterButton().setMinWidth(80);
         this.view.getFilterButton().setPrefWidth(100);
         this.view.getFilterButton().setMaxWidth(140);
         this.view.getFilterButton().getValues().setAll(filters);
         this.view.getFilterButton().setTextFactory(ListSelectionFilter::label);
         Optional<ListSelectionFilter> initial = filters.stream().filter(filter -> filter.getId().equals(this.model.getInitialFilterId())).findFirst();
         this.activeFilter = initial.orElse(filters.get(0));
         this.view.getFilterButton().setValue(this.activeFilter);
         this.view.getFilterButton().valueProperty().addListener(() -> {
            this.activeFilter = this.view.getFilterButton().getValue();
            this.filter(this.view.getSearchField().getText());
         });
      } else {
         this.view.getFilterButton().setVisible(false);
         this.view.getFilterButton().setMinWidth(0);
         this.view.getFilterButton().setPrefWidth(0);
         this.view.getFilterButton().setMaxWidth(0);
      }
   }

   private void setupLoadAllButton() {
      this.view.getLoadAllButton().setLabel(ModTexts.LOAD_ALL);
      this.view.getLoadAllButton().onAction(() -> {
         this.showAllItems = true;
         this.view.getLoadAllButton().setLabel(ModTexts.SHOWING_ALL);
         this.view.getLoadAllButton().setDisable(true);
         this.filter(this.view.getSearchField().getText());
      });
   }

   private void filter(String filter) {
      Stream<? extends ListSelectionElementModel> stream = this.model
         .getElements()
         .stream()
         .filter(item -> this.activeFilter == null || this.activeFilter.test(item))
         .filter(item -> item.matches(filter));
      if (!this.showAllItems) {
         stream = stream.limit(ClientConfiguration.INSTANCE.getSelectionScreenMaxItems());
      }

      this.view.getListView().getItems().setAll(stream.toList());
      this.refreshButton();
   }

   private void refreshButton() {
      if (this.model.isMultiSelect()) {
         this.view.getDoneButton().setDisable(false);
      } else {
         this.view.getDoneButton().setDisable(this.view.getListView().getFocusedElement() == null);
      }
   }

   private void initializeSelectableItem(ListSelectionElementModel item) {
      if (item instanceof SelectableListSelectionElementModel selectable) {
         ResourceLocation id = item.getId();
         selectable.setSelected(this.model.getInitiallySelected().contains(id));
         selectable.selectedProperty().addListener(this::refreshButton);
      }
   }
}
