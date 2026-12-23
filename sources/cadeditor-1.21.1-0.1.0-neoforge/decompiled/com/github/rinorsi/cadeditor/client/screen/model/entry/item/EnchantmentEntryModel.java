package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.context.ItemEditorContext;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemEditorCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.SelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

public class EnchantmentEntryModel extends SelectionEntryModel {
   private final IntegerProperty levelProperty;
   private final BiConsumer<String, Integer> action;
   protected int defaultLevel;

   public EnchantmentEntryModel(CategoryModel category, String id, int level, BiConsumer<String, Integer> action) {
      super(category, null, id, null);
      this.levelProperty = IntegerProperty.create(level);
      this.action = action;
      this.defaultLevel = level;
   }

   public int getLevel() {
      return this.levelProperty().getValue();
   }

   public IntegerProperty levelProperty() {
      return this.levelProperty;
   }

   public void setLevel(int value) {
      this.levelProperty().setValue(value);
   }

   @Override
   public void apply() {
      this.action.accept(this.getValue(), this.getLevel());
      this.defaultValue = this.getValue();
      this.defaultLevel = this.getLevel();
   }

   @Override
   public void reset() {
      super.reset();
      this.setLevel(this.defaultLevel);
   }

   public ItemEditorCategoryModel getCategory() {
      return (ItemEditorCategoryModel)super.getCategory();
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.ENCHANTMENT;
   }

   @Override
   public List<String> getSuggestions() {
      return ClientCache.getEnchantmentSuggestions();
   }

   @Override
   public MutableComponent getSelectionScreenTitle() {
      return ModTexts.ENCHANTMENT;
   }

   @Override
   public List<? extends ListSelectionElementModel> getSelectionItems() {
      ItemStack target = null;
      ItemEditorModel ctxParent = this.getCategory() != null ? this.getCategory().getParent() : null;
      ItemEditorContext ctx = ctxParent != null ? ctxParent.getContext() : null;
      if (ctx != null) {
         target = ctx.getItemStack();
      }

      return target != null && !target.isEmpty()
         ? ClientCache.getSortedEnchantmentSelectionItems(target)
         : ClientCache.getSortedEnchantmentSelectionItems(ItemStack.EMPTY);
   }
}
