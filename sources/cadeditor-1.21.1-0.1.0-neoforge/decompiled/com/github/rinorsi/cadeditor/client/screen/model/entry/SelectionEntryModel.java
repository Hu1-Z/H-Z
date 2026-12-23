package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;

public abstract class SelectionEntryModel extends StringEntryModel {
   public SelectionEntryModel(CategoryModel category, MutableComponent label, String value, Consumer<String> action) {
      super(category, label, value, action);
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.SELECTION;
   }

   public abstract List<String> getSuggestions();

   public abstract MutableComponent getSelectionScreenTitle();

   public abstract List<? extends ListSelectionElementModel> getSelectionItems();
}
