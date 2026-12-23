package com.github.rinorsi.cadeditor.client.screen.view;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.api.node.Node;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.mvc.CategoryMVC;
import com.github.rinorsi.cadeditor.client.screen.mvc.EntryMVC;

public abstract class CategoryEntryScreenView extends ScreenView {
   private ListView<CategoryModel> categoryList;
   private ListView<EntryModel> entryList;

   @Override
   protected Node createEditor() {
      return GuapiHelper.hBox(
         editor -> {
            editor.add(
               this.categoryList = GuapiHelper.listView(
                  CategoryModel.class, left -> left.itemHeight(20).padding(5).renderer(item -> GuapiHelper.mvc(CategoryMVC.INSTANCE, item))
               ),
               1
            );
            editor.add(
               this.entryList = GuapiHelper.listView(
                  EntryModel.class, right -> right.itemHeight(25).padding(5).renderer(item -> GuapiHelper.mvc(EntryMVC.INSTANCE, item))
               ),
               2
            );
            editor.spacing(10).fillHeight();
         }
      );
   }

   public ListView<CategoryModel> getCategoryList() {
      return this.categoryList;
   }

   public ListView<EntryModel> getEntryList() {
      return this.entryList;
   }
}
