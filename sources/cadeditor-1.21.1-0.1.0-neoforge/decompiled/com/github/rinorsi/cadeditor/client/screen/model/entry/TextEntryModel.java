package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;

public class TextEntryModel extends ValueEntryModel<MutableComponent> {
   private Runnable onApply;
   private boolean deletable = true;

   public TextEntryModel(CategoryModel category, MutableComponent label, MutableComponent value, Consumer<MutableComponent> action) {
      super(category, label, value == null ? GuapiHelper.text() : value, action);
   }

   public Runnable getOnApply() {
      return this.onApply;
   }

   public void setOnApply(Runnable onApply) {
      this.onApply = onApply;
   }

   @Override
   public void apply() {
      if (this.onApply != null) {
         this.onApply.run();
      }

      super.apply();
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.TEXT;
   }

   public void resetDefaultValue() {
      this.defaultValue = this.getValue();
   }

   public void setDeletable(boolean deletable) {
      this.deletable = deletable;
   }

   @Override
   public boolean isDeletable() {
      return this.deletable && super.isDeletable();
   }
}
