package com.github.rinorsi.cadeditor.client.screen.model.category.entity;

import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.VillagerProfessionSelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.VillagerTypeSelectionEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;

public class EntityVillagerDataCategoryModel extends EntityCategoryModel {
   private static final String VILLAGER_DATA_TAG = "VillagerData";
   private String professionId = "minecraft:none";
   private String typeId = "minecraft:plains";
   private int level = 1;

   public EntityVillagerDataCategoryModel(EntityEditorModel editor) {
      super(ModTexts.VILLAGER_DATA, editor);
   }

   @Override
   protected void setupEntries() {
      CompoundTag data = this.getData();
      CompoundTag villagerData = data.contains("VillagerData", 10) ? data.getCompound("VillagerData") : new CompoundTag();
      this.professionId = normalizeId(villagerData.getString("profession"), "minecraft:none");
      this.typeId = normalizeId(villagerData.getString("type"), "minecraft:plains");
      this.level = villagerData.contains("level", 3) ? villagerData.getInt("level") : 1;
      this.getEntries()
         .add(
            new VillagerProfessionSelectionEntryModel(
               this, ModTexts.VILLAGER_PROFESSION, this.professionId, value -> this.professionId = normalizeId(value, "minecraft:none")
            )
         );
      this.getEntries()
         .add(new VillagerTypeSelectionEntryModel(this, ModTexts.VILLAGER_TYPE, this.typeId, value -> this.typeId = normalizeId(value, "minecraft:plains")));
      this.getEntries()
         .add(
            new IntegerEntryModel(
               this, ModTexts.VILLAGER_LEVEL, clampLevel(this.level), value -> this.level = clampLevel(value), value -> value >= 1 && value <= 5
            )
         );
   }

   @Override
   public void apply() {
      super.apply();
      this.writeVillagerData();
   }

   private void writeVillagerData() {
      CompoundTag data = this.getData();
      CompoundTag villagerData = data.contains("VillagerData", 10) ? data.getCompound("VillagerData") : new CompoundTag();
      villagerData.putString("profession", normalizeId(this.professionId, "minecraft:none"));
      villagerData.putString("type", normalizeId(this.typeId, "minecraft:plains"));
      villagerData.putInt("level", clampLevel(this.level));
      data.put("VillagerData", villagerData);
   }

   private static String normalizeId(String value, String defaultValue) {
      String result = value != null && !value.isBlank() ? value : defaultValue;
      if (!result.contains(":")) {
         result = "minecraft:" + result;
      }

      return result;
   }

   private static int clampLevel(int level) {
      if (level < 1) {
         return 1;
      } else {
         return level > 5 ? 5 : level;
      }
   }
}
