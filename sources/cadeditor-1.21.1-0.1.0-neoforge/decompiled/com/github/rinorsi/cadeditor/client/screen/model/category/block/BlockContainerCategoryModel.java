package com.github.rinorsi.cadeditor.client.screen.model.category.block;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.BlockEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.StringEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.TextEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component.Serializer;

public class BlockContainerCategoryModel extends BlockEditorCategoryModel {
   public BlockContainerCategoryModel(BlockEditorModel editor) {
      super(ModTexts.CONTAINER, editor);
   }

   @Override
   protected void setupEntries() {
      this.getEntries()
         .addAll(
            new TextEntryModel(this, ModTexts.CUSTOM_NAME, this.getCustomName(), this::setCustomName),
            new StringEntryModel(this, ModTexts.LOCK_CODE, this.getData().getString("Lock"), this::setLockCode)
         );
   }

   private MutableComponent getCustomName() {
      String s = this.getData().getString("CustomName");
      if (s.isEmpty()) {
         return null;
      }

      Component component = Serializer.fromJson(s, ClientUtil.registryAccess());
      return component == null ? null : component.copy();
   }

   private void setCustomName(MutableComponent value) {
      if (value != null && !value.getString().isEmpty()) {
         this.getData().putString("CustomName", Serializer.toJson(value, ClientUtil.registryAccess()));
      } else if (this.getData().getString("CustomName").isEmpty()) {
         this.getData().remove("CustomName");
      } else {
         this.getData().putString("CustomName", "");
      }
   }

   private void setLockCode(String value) {
      if (value != null && !value.isEmpty()) {
         this.getData().putString("Lock", value);
      } else {
         this.getData().remove("Lock");
      }
   }
}
