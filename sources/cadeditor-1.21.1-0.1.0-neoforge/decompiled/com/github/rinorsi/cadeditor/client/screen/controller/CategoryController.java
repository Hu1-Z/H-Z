package com.github.rinorsi.cadeditor.client.screen.controller;

import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.view.CategoryView;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;

public class CategoryController extends AbstractController<CategoryModel, CategoryView> {
   public CategoryController(CategoryModel model, CategoryView view) {
      super(model, view);
   }

   @Override
   public void bind() {
      this.model.selectedProperty().addListener(this::updateLabel);
      this.model.validProperty().addListener(this::updateLabel);
      this.view.getLabel().hoveredProperty().addListener(this::updateLabel);
      this.view.getLabel().onAction(() -> this.model.getParent().setSelectedCategory(this.model));
      this.view.getLabel().setLabel(this.model.getName());
      this.updateLabel();
   }

   private void updateLabel() {
      MutableComponent text = this.model.getName().plainCopy();
      if (this.view.getLabel().isHovered()) {
         text.withStyle(ChatFormatting.UNDERLINE);
      }

      if (this.model.isSelected()) {
         text.withStyle(ChatFormatting.BOLD);
         if (this.model.isValid()) {
            text.withStyle(ChatFormatting.YELLOW);
         } else {
            text.withStyle(ChatFormatting.RED);
         }
      } else if (!this.model.isValid()) {
         text.withStyle(ChatFormatting.RED);
      }

      this.view.getLabel().setLabel(text);
   }
}
