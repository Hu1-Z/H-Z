package dev.lootchest.admin;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

final class ToolData extends SavedData {
   private static final Factory<ToolData> FACTORY = new Factory(ToolData::new, ToolData::load, null);
   ResourceLocation item;

   static ToolData get(MinecraftServer var0) {
      return (ToolData)var0.overworld().getDataStorage().computeIfAbsent(FACTORY, "lootchestadmin_tool");
   }

   private static ToolData load(CompoundTag var0, Provider var1) {
      ToolData var2 = new ToolData();
      var2.item = ResourceLocation.tryParse(var0.getString("item"));
      if (var0.getString("item").isEmpty()) {
         var2.item = null;
      }

      return var2;
   }

   void choose(ResourceLocation var1) {
      this.item = var1;
      this.setDirty();
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      if (this.item != null) {
         var1.putString("item", this.item.toString());
      }

      return var1;
   }
}
