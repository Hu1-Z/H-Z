package com.github.rinorsi.cadeditor.client.screen.view.selection;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Button;
import com.github.franckyi.guapi.api.node.EnumButton;
import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ListSelectionFilter;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.mvc.ListSelectionElementMVC;
import com.github.rinorsi.cadeditor.client.screen.view.ScreenView;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class ListSelectionScreenView extends ScreenView {
   private ListView<ListSelectionElementModel> listView;
   private TextField searchField;
   private EnumButton<ListSelectionFilter> filterButton;
   private Button loadAllButton;

   @Override
   protected Node createEditor() {
      return GuapiHelper.hBox(
         editor -> {
            editor.add(GuapiHelper.vBox(), 1);
            editor.add(
               GuapiHelper.vBox(
                  center -> {
                     center.add(GuapiHelper.hBox(row -> {
                        this.filterButton = GuapiHelper.enumButton();
                        this.filterButton.setVisible(false);
                        this.filterButton.setMinWidth(0);
                        this.filterButton.setPrefWidth(0);
                        this.filterButton.setMaxWidth(0);
                        row.add(this.filterButton);
                        row.add(this.searchField = GuapiHelper.textField().placeholder(ModTexts.SEARCH), 1);
                        row.add(this.loadAllButton = GuapiHelper.button(ModTexts.LOAD_ALL));
                        row.spacing(5);
                     }));
                     center.add(
                        this.listView = GuapiHelper.listView(ListSelectionElementModel.class, 25)
                           .renderer(item -> GuapiHelper.mvc(ListSelectionElementMVC.INSTANCE, item))
                           .padding(5)
                           .childrenFocusable(),
                        1
                     );
                     center.spacing(5).fillWidth();
                  }
               ),
               4
            );
            editor.add(GuapiHelper.vBox(), 1);
            editor.spacing(10).fillHeight();
         }
      );
   }

   public ListView<ListSelectionElementModel> getListView() {
      return this.listView;
   }

   public TextField getSearchField() {
      return this.searchField;
   }

   public EnumButton<ListSelectionFilter> getFilterButton() {
      return this.filterButton;
   }

   public Button getLoadAllButton() {
      return this.loadAllButton;
   }
}
