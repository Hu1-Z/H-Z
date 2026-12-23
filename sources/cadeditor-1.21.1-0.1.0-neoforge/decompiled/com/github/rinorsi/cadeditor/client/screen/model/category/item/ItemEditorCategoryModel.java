package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.EditorCategoryModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

public abstract class ItemEditorCategoryModel extends EditorCategoryModel {
   protected ItemEditorCategoryModel(Component name, ItemEditorModel parent) {
      super(name, parent);
   }

   public ItemEditorModel getParent() {
      return (ItemEditorModel)super.getParent();
   }

   protected CompoundTag getData() {
      return this.getContext().getTag();
   }

   protected CompoundTag getTag() {
      return this.getData().getCompound("tag");
   }

   protected CompoundTag getSubTag(String name) {
      return this.getTag().getCompound(name);
   }

   protected CompoundTag getOrCreateTag() {
      if (!this.getData().contains("tag", 10)) {
         CompoundTag tag = new CompoundTag();
         this.getData().put("tag", tag);
         return tag;
      } else {
         return this.getTag();
      }
   }

   protected CompoundTag getOrCreateSubTag(String name) {
      if (!this.getOrCreateTag().contains(name, 10)) {
         CompoundTag tag = new CompoundTag();
         this.getTag().put(name, tag);
         return tag;
      } else {
         return this.getSubTag(name);
      }
   }
}
