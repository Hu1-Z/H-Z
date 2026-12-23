package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import net.minecraft.network.chat.Component;

public class ActionEntryModel extends EntryModel {
   private final Component label;
   private final Runnable action;

   public ActionEntryModel(CategoryModel category, Component label, Runnable action) {
      super(category);
      this.label = label;
      this.action = action;
   }

   public Component getLabel() {
      return this.label;
   }

   public Runnable getAction() {
      return this.action;
   }

   @Override
   public boolean isResetable() {
      return false;
   }

   @Override
   public void apply() {
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.ACTION;
   }
}
