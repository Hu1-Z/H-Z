package com.github.rinorsi.cadeditor.client.screen.model;

import com.github.rinorsi.cadeditor.client.ModScreenHandler;
import com.github.rinorsi.cadeditor.client.context.EditorContext;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.EditorCategoryModel;
import com.github.rinorsi.cadeditor.common.EditorType;
import java.util.List;

public abstract class StandardEditorModel extends CategoryEntryScreenModel<EditorCategoryModel> implements EditorModel {
   private final EditorContext<?> context;

   public StandardEditorModel(EditorContext<?> context) {
      this.context = context;
   }

   @Override
   public void apply() {
      List<EditorCategoryModel> snapshot = List.copyOf(this.getCategories());
      snapshot.forEach(CategoryModel::apply);
   }

   @Override
   public void update() {
      EditorModel.super.update();
   }

   @Override
   public EditorContext<?> getContext() {
      return this.context;
   }

   @Override
   public void save() {
      EditorModel.super.save();
      ModScreenHandler.openEditor(EditorType.STANDARD, this.getContext(), true);
   }
}
