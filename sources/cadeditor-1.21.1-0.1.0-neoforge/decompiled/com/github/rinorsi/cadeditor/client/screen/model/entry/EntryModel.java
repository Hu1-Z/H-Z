package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.guapi.api.mvc.Model;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;

public abstract class EntryModel implements Model {
   private final CategoryModel category;
   private final BooleanProperty validProperty = BooleanProperty.create(true);
   private final IntegerProperty listIndexProperty = IntegerProperty.create(-1);
   private final IntegerProperty listSizeProperty = IntegerProperty.create(-1);

   protected EntryModel(CategoryModel category) {
      this.category = category;
   }

   public CategoryModel getCategory() {
      return this.category;
   }

   public boolean isValid() {
      return this.validProperty().getValue();
   }

   public BooleanProperty validProperty() {
      return this.validProperty;
   }

   public void setValid(boolean value) {
      this.validProperty().setValue(value);
   }

   public int getListIndex() {
      return this.listIndexProperty().getValue();
   }

   public IntegerProperty listIndexProperty() {
      return this.listIndexProperty;
   }

   public void setListIndex(int value) {
      this.listIndexProperty().setValue(value);
   }

   public boolean isResetable() {
      return true;
   }

   public int getListSize() {
      return this.listSizeProperty().getValue();
   }

   public IntegerProperty listSizeProperty() {
      return this.listSizeProperty;
   }

   public void setListSize(int value) {
      this.listSizeProperty().setValue(value);
   }

   public abstract void apply();

   public boolean isDeletable() {
      return true;
   }

   public void reset() {
   }

   public abstract EntryModel.Type getType();

   public enum Type {
      STRING,
      NUMBER,
      TEXT,
      ENUM,
      ACTION,
      ADD_LIST_ENTRY,
      BOOLEAN,
      ITEM,
      ENTITY,
      ENCHANTMENT,
      HIDE_FLAG,
      ATTRIBUTE_MODIFIER,
      SELECTION,
      FILTERED_SELECTION,
      SELECTION_POTION,
      POTION_EFFECT,
      FOOD_EFFECT,
      ARMOR_COLOR,
      FIREWORK_COLOR,
      VAULT_ITEM,
      VAULT_ENTITY,
      ENTITY_EQUIPMENT,
      CONTAINER_SLOT,
      TOOL_RULE,
      MAP_DECORATION,
      FOOD_USING_CONVERTS_TO,
      WRITABLE_BOOK_PAGES,
      VILLAGER_TRADE_ITEMS,
      VILLAGER_TRADE_VALUES,
      VILLAGER_TRADE;
   }
}
