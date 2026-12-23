package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import net.minecraft.world.item.ItemStack;

public interface ItemView extends Control {
   default ItemStack getItem() {
      return this.itemProperty().getValue();
   }

   ObjectProperty<ItemStack> itemProperty();

   default void setItem(ItemStack value) {
      this.itemProperty().setValue(value);
   }

   default boolean isDrawDecorations() {
      return this.drawDecorationsProperty().getValue();
   }

   BooleanProperty drawDecorationsProperty();

   default void setDrawDecorations(boolean value) {
      this.drawDecorationsProperty().setValue(value);
   }

   default boolean isDrawTooltip() {
      return this.drawTooltipProperty().getValue();
   }

   BooleanProperty drawTooltipProperty();

   default void setDrawTooltip(boolean value) {
      this.drawTooltipProperty().setValue(value);
   }
}
