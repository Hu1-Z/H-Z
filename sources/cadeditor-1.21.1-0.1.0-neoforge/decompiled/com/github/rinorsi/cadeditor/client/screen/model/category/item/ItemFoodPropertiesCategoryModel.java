package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.FloatEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.FoodUsingConvertsToEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class ItemFoodPropertiesCategoryModel extends ItemEditorCategoryModel {
   private final FoodComponentState state;

   public ItemFoodPropertiesCategoryModel(ItemEditorModel editor) {
      super(ModTexts.gui("food_basics"), editor);
      this.state = editor.getFoodState();
   }

   @Override
   protected void setupEntries() {
      this.getEntries().add(new IntegerEntryModel(this, ModTexts.gui("nutrition"), this.state.getNutrition(), this.state::setNutrition));
      this.getEntries().add(new FloatEntryModel(this, ModTexts.gui("saturation"), this.state.getSaturation(), this.state::setSaturation));
      this.getEntries().add(new BooleanEntryModel(this, ModTexts.gui("always_eat"), this.state.isAlwaysEat(), this.state::setAlwaysEat));
      this.getEntries().add(new FloatEntryModel(this, ModTexts.gui("eat_seconds"), this.state.getEatSeconds(), this.state::setEatSeconds));
      this.getEntries().add(FoodUsingConvertsToEntryModel.create(this, this.state));
   }

   @Override
   public void apply() {
      super.apply();
      this.getParent().applyFoodComponent();
   }
}
