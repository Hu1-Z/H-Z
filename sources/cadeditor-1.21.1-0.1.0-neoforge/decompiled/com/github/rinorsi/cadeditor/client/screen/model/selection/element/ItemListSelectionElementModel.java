package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class ItemListSelectionElementModel extends ListSelectionElementModel {
   private final Supplier<ItemStack> itemSupplier;

   public ItemListSelectionElementModel(String name, ResourceLocation id, Supplier<ItemStack> itemSupplier) {
      super(name, id);
      Objects.requireNonNull(itemSupplier, "itemSupplier");
      this.itemSupplier = () -> {
         ItemStack stack = itemSupplier.get();
         return stack == null ? ItemStack.EMPTY : stack;
      };
   }

   public ItemListSelectionElementModel(String name, ResourceLocation id, ItemStack itemStack) {
      this(name, id, () -> itemStack == null ? ItemStack.EMPTY : itemStack.copy());
   }

   public ItemStack getItem() {
      return this.itemSupplier.get();
   }

   @Override
   public ListSelectionElementModel.Type getType() {
      return ListSelectionElementModel.Type.ITEM;
   }
}
