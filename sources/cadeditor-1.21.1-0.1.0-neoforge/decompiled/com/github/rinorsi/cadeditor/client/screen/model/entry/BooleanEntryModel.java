package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;

public class BooleanEntryModel extends ValueEntryModel<Boolean> {
   public BooleanEntryModel(CategoryModel category, MutableComponent label, boolean value, Consumer<Boolean> action) {
      super(category, label, value, action);
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.BOOLEAN;
   }
}
