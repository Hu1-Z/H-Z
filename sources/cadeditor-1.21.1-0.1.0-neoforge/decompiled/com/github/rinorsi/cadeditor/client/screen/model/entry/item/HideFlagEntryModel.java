package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.item.ItemHideFlagsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;

public class HideFlagEntryModel extends BooleanEntryModel {
   private final ItemHideFlagsCategoryModel.HideFlag hideFlag;

   public HideFlagEntryModel(CategoryModel category, ItemHideFlagsCategoryModel.HideFlag hideFlag, boolean value, Consumer<Boolean> action) {
      super(category, getHideFlagLabel(hideFlag), value, action);
      this.hideFlag = hideFlag;
      this.withWeight(2);
   }

   private static MutableComponent getHideFlagLabel(ItemHideFlagsCategoryModel.HideFlag hideFlag) {
      MutableComponent label = ModTexts.hide(hideFlag.getName());
      if (hideFlag == ItemHideFlagsCategoryModel.HideFlag.OTHER) {
         label.append(GuapiHelper.text("*"));
      }

      return label;
   }

   public ItemHideFlagsCategoryModel.HideFlag getHideFlag() {
      return this.hideFlag;
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.HIDE_FLAG;
   }

   public void syncValue(boolean value) {
      this.setValue(value);
      this.defaultValue = value;
   }
}
