package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.ArmorColorEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

public class ItemDyeableCategoryModel extends ItemEditorCategoryModel {
   public ItemDyeableCategoryModel(ItemEditorModel editor) {
      super(ModTexts.ARMOR_COLOR, editor);
   }

   @Override
   protected void setupEntries() {
      this.getEntries().add(new ArmorColorEntryModel(this, this.getColor(), this::setColor));
   }

   private int getColor() {
      DyedItemColor dyed = (DyedItemColor)this.getStack().get(DataComponents.DYED_COLOR);
      return dyed != null ? dyed.rgb() : Integer.MIN_VALUE;
   }

   private void setColor(int value) {
      ItemStack stack = this.getStack();
      if (value == Integer.MIN_VALUE) {
         stack.remove(DataComponents.DYED_COLOR);
      } else {
         stack.set(DataComponents.DYED_COLOR, new DyedItemColor(value, true));
      }
   }

   private ItemStack getStack() {
      return this.getParent().getContext().getItemStack();
   }
}
