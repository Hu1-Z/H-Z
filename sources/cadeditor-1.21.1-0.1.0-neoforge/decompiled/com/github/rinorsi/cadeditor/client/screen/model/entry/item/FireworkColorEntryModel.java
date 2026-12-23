package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;

public class FireworkColorEntryModel extends IntegerEntryModel {
   private final Runnable removeAction;

   public FireworkColorEntryModel(CategoryModel category, MutableComponent label, int color, Consumer<Integer> action, Runnable removeAction) {
      super(category, label, color, action, value -> true);
      this.removeAction = removeAction;
   }

   public void remove() {
      if (this.removeAction != null) {
         this.removeAction.run();
      }
   }

   public boolean hasCustomColor() {
      return this.getValue() != Integer.MIN_VALUE;
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.FIREWORK_COLOR;
   }
}
