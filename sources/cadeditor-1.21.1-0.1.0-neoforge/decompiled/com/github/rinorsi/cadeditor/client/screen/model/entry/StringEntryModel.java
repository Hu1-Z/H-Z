package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;

public class StringEntryModel extends ValueEntryModel<String> {
   private String placeholder;

   public StringEntryModel(CategoryModel category, MutableComponent label, String value, Consumer<String> action) {
      super(category, label, value, action);
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.STRING;
   }

   public String getPlaceholder() {
      return this.placeholder;
   }

   public void setPlaceholder(String placeholder) {
      this.placeholder = placeholder;
   }
}
