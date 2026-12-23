package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.StringEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;

public class ItemProfileCategoryModel extends ItemEditorCategoryModel {
   private StringEntryModel nameEntry;
   private StringEntryModel uuidEntry;

   public ItemProfileCategoryModel(ItemEditorModel editor) {
      super(ModTexts.gui("profile"), editor);
   }

   @Override
   protected void setupEntries() {
      String name = "";
      String uuid = "";
      CompoundTag data = this.getData();
      if (data != null && data.contains("components", 10)) {
         CompoundTag components = data.getCompound("components");
         if (components.contains("minecraft:profile", 10)) {
            CompoundTag profile = components.getCompound("minecraft:profile");
            if (profile.contains("name", 8)) {
               name = profile.getString("name");
            }

            if (profile.contains("id", 8)) {
               uuid = profile.getString("id");
            }
         }
      }

      this.nameEntry = new StringEntryModel(this, ModTexts.gui("player_name"), name, v -> {});
      this.uuidEntry = new StringEntryModel(this, ModTexts.gui("uuid"), uuid, v -> {});
      this.getEntries().add(this.nameEntry);
      this.getEntries().add(this.uuidEntry);
   }

   @Override
   public int getEntryListStart() {
      return -1;
   }

   @Override
   public void apply() {
      super.apply();
      String name = this.nameEntry.getValue() == null ? "" : this.nameEntry.getValue().trim();
      String uuid = this.uuidEntry.getValue() == null ? "" : this.uuidEntry.getValue().trim();
      CompoundTag data = this.getData();
      if (data != null) {
         CompoundTag components = data.contains("components", 10) ? data.getCompound("components") : new CompoundTag();
         if (name.isEmpty() && uuid.isEmpty()) {
            components.remove("minecraft:profile");
         } else {
            CompoundTag profile = new CompoundTag();
            if (!name.isEmpty()) {
               profile.putString("name", name);
            }

            if (!uuid.isEmpty()) {
               profile.putString("id", uuid);
            }

            components.put("minecraft:profile", profile);
         }

         if (!data.contains("components", 10) && !components.isEmpty()) {
            data.put("components", components);
         }
      }
   }
}
