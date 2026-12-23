package com.github.rinorsi.cadeditor.client.screen.model.category.block;

import com.github.rinorsi.cadeditor.client.screen.model.BlockEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.TextEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;

public class BlockEntityDataCategoryModel extends BlockEditorCategoryModel {
   private TextEntryModel rawEditor;

   public BlockEntityDataCategoryModel(BlockEditorModel parent) {
      super(ModTexts.gui("block_entity_data"), parent);
   }

   @Override
   protected void setupEntries() {
      String initial = this.getParent().getContext().getTag() == null ? "{}" : this.getParent().getContext().getTag().toString();
      this.rawEditor = new TextEntryModel(this, ModTexts.gui("block_entity_data"), Component.literal(initial), v -> {});
      this.getEntries().add(this.rawEditor);
   }

   @Override
   public int getEntryListStart() {
      return -1;
   }

   @Override
   public void apply() {
      super.apply();
      String raw = this.rawEditor.getValue() == null ? "{}" : this.rawEditor.getValue().getString();

      try {
         this.getParent().getContext().setTag(TagParser.parseTag(raw));
         this.rawEditor.setValid(true);
      } catch (CommandSyntaxException e) {
         this.rawEditor.setValid(false);
      }
   }
}
