package com.tacz.guns.resource.pojo.data.loot;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

public record LootTableInjection(List<ResourceLocation> lootTables, LootTable lootTable) {
   public static LootTableInjection fromJson(ResourceLocation fileId, JsonElement element) {
      JsonObject object = GsonHelper.convertToJsonObject(element, "loot injection");
      List<ResourceLocation> lootTables = readLootTables(fileId, object);
      if (!object.has("pools")) {
         throw new JsonParseException("Loot injection " + fileId + " must define pools");
      } else {
         return new LootTableInjection(lootTables, (LootTable)LootTable.DIRECT_CODEC.parse(JsonOps.INSTANCE, object).getOrThrow());
      }
   }

   private static List<ResourceLocation> readLootTables(ResourceLocation fileId, JsonObject object) {
      List<ResourceLocation> lootTables = new ArrayList<>();
      if (object.has("loot_tables")) {
         for (JsonElement table : GsonHelper.getAsJsonArray(object, "loot_tables")) {
            lootTables.add(ResourceLocation.parse(GsonHelper.convertToString(table, "loot table")));
         }
      } else {
         if (!object.has("loot_table")) {
            throw new JsonParseException("Loot injection " + fileId + " must define loot_table or loot_tables");
         }

         lootTables.add(ResourceLocation.parse(GsonHelper.getAsString(object, "loot_table")));
      }

      return List.copyOf(lootTables);
   }

   public List<ItemStack> createStacks(LootContext context) {
      List<ItemStack> stacks = new ArrayList<>();
      this.lootTable.getRandomItemsRaw(context, stacks::add);
      return stacks;
   }
}
