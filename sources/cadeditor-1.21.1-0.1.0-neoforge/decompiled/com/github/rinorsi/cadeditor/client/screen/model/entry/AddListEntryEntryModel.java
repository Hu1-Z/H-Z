package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import java.util.Objects;
import net.minecraft.network.chat.Component;

public class AddListEntryEntryModel extends EntryModel {
   private final Component tooltip;
   private final Runnable action;

   public AddListEntryEntryModel(CategoryModel category, Component tooltip) {
      this(category, tooltip, null);
   }

   public AddListEntryEntryModel(CategoryModel category, Component tooltip, Runnable action) {
      super(category);
      this.tooltip = Objects.requireNonNull(tooltip);
      this.action = action;
   }

   public Component getTooltip() {
      return this.tooltip;
   }

   public Runnable getAction() {
      return this.action == null ? this.getCategory()::addEntryInList : this.action;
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
      return EntryModel.Type.ADD_LIST_ENTRY;
   }
}
