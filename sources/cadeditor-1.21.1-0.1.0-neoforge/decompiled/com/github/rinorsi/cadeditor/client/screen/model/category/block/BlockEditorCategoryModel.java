package com.github.rinorsi.cadeditor.client.screen.model.category.block;

import com.github.rinorsi.cadeditor.client.context.BlockEditorContext;
import com.github.rinorsi.cadeditor.client.screen.model.BlockEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.EditorCategoryModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public abstract class BlockEditorCategoryModel extends EditorCategoryModel {
   public BlockEditorCategoryModel(Component name, BlockEditorModel editor) {
      super(name, editor);
   }

   public BlockEditorContext getContext() {
      return (BlockEditorContext)super.getContext();
   }

   protected <T extends Comparable<T>> void updateState(Property<T> property, T value) {
      this.getContext().updateBlockState(property, value);
   }

   protected BlockState getBlockState() {
      return this.getContext().getBlockState();
   }

   protected CompoundTag getData() {
      return this.getContext().getTag();
   }
}
