package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemTrimCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.SelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;

public class TrimMaterialSelectionEntryModel extends SelectionEntryModel {
   public TrimMaterialSelectionEntryModel(ItemTrimCategoryModel category, String value, Consumer<String> action) {
      super(category, ModTexts.TRIM_MATERIAL, value, action);
   }

   @Override
   public List<String> getSuggestions() {
      return ClientCache.getTrimMaterialSuggestions();
   }

   @Override
   public MutableComponent getSelectionScreenTitle() {
      return ModTexts.TRIM_MATERIAL;
   }

   @Override
   public List<? extends ListSelectionElementModel> getSelectionItems() {
      return ClientCache.getTrimMaterialSelectionItems();
   }
}
