package com.github.rinorsi.cadeditor.client.screen.model;

import com.github.rinorsi.cadeditor.client.context.BlockEditorContext;
import com.github.rinorsi.cadeditor.client.screen.model.category.block.BlockContainerCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.block.BlockContainerGridCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.block.BlockContainerLootCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.block.BlockStateCategoryModel;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;

public class BlockEditorModel extends StandardEditorModel {
   public BlockEditorModel(BlockEditorContext context) {
      super(context);
   }

   public BlockEditorContext getContext() {
      return (BlockEditorContext)super.getContext();
   }

   @Override
   protected void setupCategories() {
      if (!this.getContext().getBlockState().getProperties().isEmpty()) {
         this.getCategories().add(new BlockStateCategoryModel(this));
      }

      if (this.getContext().getBlockEntity() instanceof BaseContainerBlockEntity) {
         this.getCategories().add(new BlockContainerCategoryModel(this));
         this.getCategories().add(new BlockContainerGridCategoryModel(this));
         this.getCategories().add(new BlockContainerLootCategoryModel(this));
      }
   }
}
