package com.github.rinorsi.cadeditor.client.screen.model.category.block;

import com.github.rinorsi.cadeditor.client.screen.model.BlockEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.StringEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.LootTableSelectionEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;

public class BlockContainerLootCategoryModel extends BlockEditorCategoryModel {
   private LootTableSelectionEntryModel tableEntry;
   private StringEntryModel seedEntry;

   public BlockContainerLootCategoryModel(BlockEditorModel parent) {
      super(ModTexts.CONTAINER_LOOT, parent);
   }

   @Override
   protected void setupEntries() {
      CompoundTag tag = this.getData();
      String table = "";
      String seed = "";
      if (tag != null) {
         if (tag.contains("LootTable", 8)) {
            table = tag.getString("LootTable");
         }

         if (tag.contains("LootTableSeed", 4)) {
            seed = Long.toString(tag.getLong("LootTableSeed"));
         }
      }

      this.tableEntry = new LootTableSelectionEntryModel(this, table, v -> {});
      this.seedEntry = new StringEntryModel(this, ModTexts.SEED, seed, v -> {});
      this.getEntries().add(this.tableEntry);
      this.getEntries().add(this.seedEntry);
   }

   @Override
   public void apply() {
      super.apply();
      CompoundTag tag = this.getData();
      if (tag != null) {
         String table = Optional.ofNullable(this.tableEntry.getValue()).orElse("").trim();
         String seedRaw = Optional.ofNullable(this.seedEntry.getValue()).orElse("").trim();
         if (table.isEmpty()) {
            tag.remove("LootTable");
            tag.remove("LootTableSeed");
         } else {
            tag.putString("LootTable", table);
            if (seedRaw.isEmpty()) {
               tag.remove("LootTableSeed");
            } else {
               try {
                  long s = Long.parseLong(seedRaw);
                  tag.putLong("LootTableSeed", s);
               } catch (Exception ex) {
                  this.seedEntry.setValid(false);
                  return;
               }
            }

            if (tag.contains("Items", 9)) {
               tag.remove("Items");
            }
         }
      }
   }
}
