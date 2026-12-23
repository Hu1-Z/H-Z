package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

public class ItemOminousBottleCategoryModel extends ItemEditorCategoryModel {
   private static final int MIN_AMPLIFIER = 0;
   private static final int MAX_AMPLIFIER = 4;
   private int amplifier;
   private IntegerEntryModel amplifierEntry;

   public ItemOminousBottleCategoryModel(ItemEditorModel editor) {
      super(ModTexts.OMINOUS_BOTTLE, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      this.amplifier = stack.get(DataComponents.OMINOUS_BOTTLE_AMPLIFIER) != null ? (Integer)stack.get(DataComponents.OMINOUS_BOTTLE_AMPLIFIER) : 0;
      this.amplifierEntry = new IntegerEntryModel(
         this,
         ModTexts.OMINOUS_BOTTLE_AMPLIFIER,
         this.amplifier,
         value -> this.amplifier = value == null ? 0 : value,
         value -> value != null && value >= 0 && value <= 4
      );
      this.getEntries().add(this.amplifierEntry);
   }

   @Override
   public void apply() {
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      int sanitized = Math.max(0, Math.min(4, this.amplifier));
      this.amplifier = sanitized;
      if (sanitized <= 0) {
         stack.remove(DataComponents.OMINOUS_BOTTLE_AMPLIFIER);
      } else {
         stack.set(DataComponents.OMINOUS_BOTTLE_AMPLIFIER, sanitized);
      }
   }
}
