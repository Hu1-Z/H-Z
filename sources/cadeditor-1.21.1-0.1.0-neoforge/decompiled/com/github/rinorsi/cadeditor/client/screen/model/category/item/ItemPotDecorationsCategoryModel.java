package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.PotDecorationEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.PotDecorations;

public class ItemPotDecorationsCategoryModel extends ItemEditorCategoryModel {
   private PotDecorationEntryModel backEntry;
   private PotDecorationEntryModel leftEntry;
   private PotDecorationEntryModel rightEntry;
   private PotDecorationEntryModel frontEntry;

   public ItemPotDecorationsCategoryModel(ItemEditorModel editor) {
      super(ModTexts.POT_DECORATIONS, editor);
   }

   @Override
   protected void setupEntries() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      PotDecorations decorations = (PotDecorations)stack.get(DataComponents.POT_DECORATIONS);
      if (decorations == null) {
         decorations = PotDecorations.EMPTY;
      }

      this.backEntry = this.createEntry(ModTexts.POT_BACK, decorations.back());
      this.leftEntry = this.createEntry(ModTexts.POT_LEFT, decorations.left());
      this.rightEntry = this.createEntry(ModTexts.POT_RIGHT, decorations.right());
      this.frontEntry = this.createEntry(ModTexts.POT_FRONT, decorations.front());
      this.getEntries().add(this.backEntry);
      this.getEntries().add(this.leftEntry);
      this.getEntries().add(this.rightEntry);
      this.getEntries().add(this.frontEntry);
   }

   private PotDecorationEntryModel createEntry(MutableComponent label, Optional<Item> optionalItem) {
      ItemStack stack = optionalItem.<ItemStack>map(ItemStack::new).orElse(ItemStack.EMPTY);
      return new PotDecorationEntryModel(this, label, stack);
   }

   @Override
   public void apply() {
      super.apply();
      Optional<Item> back = this.toItem(this.backEntry);
      Optional<Item> left = this.toItem(this.leftEntry);
      Optional<Item> right = this.toItem(this.rightEntry);
      Optional<Item> front = this.toItem(this.frontEntry);
      PotDecorations decorations = new PotDecorations(back, left, right, front);
      ItemStack stack = this.getParent().getContext().getItemStack();
      if (decorations.equals(PotDecorations.EMPTY)) {
         stack.remove(DataComponents.POT_DECORATIONS);
      } else {
         stack.set(DataComponents.POT_DECORATIONS, decorations);
      }

      this.cleanComponentTag();
   }

   private Optional<Item> toItem(PotDecorationEntryModel entry) {
      ItemStack stack = entry.getItemStack();
      if (stack.isEmpty()) {
         entry.setValid(true);
         return Optional.empty();
      } else {
         entry.setValid(true);
         return Optional.of(stack.getItem());
      }
   }

   private void cleanComponentTag() {
      CompoundTag data = this.getData();
      if (data != null && data.contains("components")) {
         CompoundTag components = data.getCompound("components");
         components.remove("minecraft:pot_decorations");
         if (components.isEmpty()) {
            data.remove("components");
         }
      }
   }
}
