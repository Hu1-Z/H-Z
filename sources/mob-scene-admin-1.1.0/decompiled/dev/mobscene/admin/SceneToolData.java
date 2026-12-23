package dev.mobscene.admin;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

final class SceneToolData extends SavedData {
   private static final Factory<SceneToolData> FACTORY = new Factory(SceneToolData::new, SceneToolData::load, null);
   ResourceLocation item;

   static SceneToolData get(MinecraftServer var0) {
      return (SceneToolData)var0.overworld().getDataStorage().computeIfAbsent(FACTORY, "mobsceneadmin_tool");
   }

   private static SceneToolData load(CompoundTag var0, Provider var1) {
      SceneToolData var2 = new SceneToolData();
      if (!var0.getString("item").isEmpty()) {
         var2.item = ResourceLocation.tryParse(var0.getString("item"));
      }

      return var2;
   }

   void select(ResourceLocation var1) {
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
