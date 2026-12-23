package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.StringEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.LootTableSelectionEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SeededContainerLoot;
import net.minecraft.world.level.storage.loot.LootTable;

public class ItemContainerLootCategoryModel extends ItemEditorCategoryModel {
   private LootTableSelectionEntryModel tableIdEntry;
   private StringEntryModel seedEntry;

   public ItemContainerLootCategoryModel(ItemEditorModel parent) {
      super(ModTexts.CONTAINER_LOOT, parent);
   }

   @Override
   protected void setupEntries() {
      String tableId = "";
      String seed = "";
      CompoundTag data = this.getData();
      if (data != null && data.contains("components", 10)) {
         CompoundTag components = data.getCompound("components");
         if (components.contains("minecraft:container_loot", 10)) {
            CompoundTag loot = components.getCompound("minecraft:container_loot");
            if (loot.contains("loot_table", 8)) {
               tableId = loot.getString("loot_table");
            }

            if (loot.contains("seed", 4)) {
               seed = Long.toString(loot.getLong("seed"));
            }
         }
      }

      this.tableIdEntry = new LootTableSelectionEntryModel(this, tableId, v -> {});
      this.seedEntry = new StringEntryModel(this, ModTexts.SEED, seed, v -> {});
      this.getEntries().add(this.tableIdEntry);
      this.getEntries().add(this.seedEntry);
   }

   @Override
   public int getEntryListStart() {
      return -1;
   }

   @Override
   public void apply() {
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      String idRaw = Optional.ofNullable(this.tableIdEntry.getValue()).orElse("").trim();
      String seedRaw = Optional.ofNullable(this.seedEntry.getValue()).orElse("").trim();
      if (idRaw.isEmpty()) {
         CompoundTag data = this.getData();
         if (data != null && data.contains("components", 10)) {
            CompoundTag components = data.getCompound("components");
            components.remove("minecraft:container_loot");
            components.remove("!minecraft:container_loot");
            components.put("!minecraft:container", new CompoundTag());
            if (components.isEmpty()) {
               data.remove("components");
            }
         }

         stack.remove(DataComponents.CONTAINER_LOOT);
         this.tableIdEntry.setValid(true);
         this.seedEntry.setValid(true);
      } else {
         try {
            ResourceLocation id = ResourceLocation.parse(idRaw);
            CompoundTag loot = new CompoundTag();
            loot.putString("loot_table", id.toString());
            long seedValue = 0L;
            boolean hasSeed = false;
            if (!seedRaw.isEmpty()) {
               seedValue = Long.parseLong(seedRaw);
               hasSeed = true;
            }

            CompoundTag data = this.getData();
            if (data != null) {
               if (!data.contains("components", 10)) {
                  data.put("components", new CompoundTag());
               }

               CompoundTag components = data.getCompound("components");
               if (hasSeed) {
                  loot.putLong("seed", seedValue);
               }

               components.put("minecraft:container_loot", loot);
               components.remove("minecraft:container");
               components.put("!minecraft:container", new CompoundTag());
               if (components.isEmpty()) {
                  data.remove("components");
               }
            }

            ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, id);
            SeededContainerLoot seeded = new SeededContainerLoot(key, hasSeed ? seedValue : 0L);
            stack.set(DataComponents.CONTAINER_LOOT, seeded);
            stack.remove(DataComponents.CONTAINER);
            this.tableIdEntry.setValid(true);
            this.seedEntry.setValid(true);
         } catch (Exception ex) {
            this.tableIdEntry.setValid(false);
            this.seedEntry.setValid(false);
         }
      }
   }
}
