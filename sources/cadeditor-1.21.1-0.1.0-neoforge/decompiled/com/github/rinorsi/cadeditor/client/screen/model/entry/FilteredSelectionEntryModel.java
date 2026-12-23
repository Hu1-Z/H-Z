package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ListSelectionFilter;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;

public abstract class FilteredSelectionEntryModel extends SelectionEntryModel {
   protected FilteredSelectionEntryModel(CategoryModel category, MutableComponent label, String value, Consumer<String> action) {
      super(category, label, value, action);
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.FILTERED_SELECTION;
   }

   public abstract List<ListSelectionFilter> getFilters();

   public String getInitialFilterId() {
      return null;
   }
}
