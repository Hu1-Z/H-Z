package dev.lootchest.admin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public final class SoundPadData extends SavedData {
   public static final int MAX_VOLUME = 300;
   private static final Factory<SoundPadData> FACTORY = new Factory(SoundPadData::new, SoundPadData::load, null);
   private static final String SELECTIONS = "_selections";
   private final Map<String, SoundPadData.Settings> settings = new HashMap<>();
   private CompoundTag selections = new CompoundTag();

   static SoundPadData get(MinecraftServer var0) {
      return (SoundPadData)var0.overworld().getDataStorage().computeIfAbsent(FACTORY, "lootchestadmin_soundpad");
   }

   SoundPadData.Settings get(String var1) {
      return this.settings.getOrDefault(var1, SoundPadData.Settings.DEFAULT);
   }

   void set(String var1, SoundPadData.Settings var2) {
      this.settings.put(var1, var2);
      this.setDirty();
   }

   String selection(UUID var1) {
      String var2 = var1.toString();
      return this.selections.contains(var2, 8) ? this.selections.getString(var2) : this.selections.getCompound(var2).getString("sound");
   }

   boolean isLoopSelected(UUID var1) {
      return this.selections.getCompound(var1.toString()).getBoolean("loop");
   }

   void select(UUID var1, String var2, boolean var3) {
      String var4 = var1.toString();
      if (var2 == null) {
         this.selections.remove(var4);
      } else {
         CompoundTag var5 = new CompoundTag();
         var5.putString("sound", var2);
         var5.putBoolean("loop", var3);
         this.selections.put(var4, var5);
      }

      this.setDirty();
   }

   private static SoundPadData load(CompoundTag var0, Provider var1) {
      SoundPadData var2 = new SoundPadData();
      var2.selections = var0.getCompound("_selections").copy();

      for (String var4 : var0.getAllKeys()) {
         if (!var4.equals("_selections")) {
            var2.settings.put(var4, SoundPadData.Settings.read(var0.getCompound(var4)));
         }
      }

      return var2;
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      this.settings.forEach((var1x, var2x) -> var1.put(var1x, var2x.write()));
      var1.put("_selections", this.selections.copy());
      return var1;
   }

   record Settings(int volume, int delay) {
      private static final SoundPadData.Settings DEFAULT = new SoundPadData.Settings(80, 0);

      Settings(int volume, int delay) {
         volume = Math.clamp(volume, 0, 300);
         delay = Math.clamp(delay, 0, 300);
         this.volume = volume;
         this.delay = delay;
      }

      static SoundPadData.Settings read(CompoundTag var0) {
         return new SoundPadData.Settings(var0.contains("volume", 3) ? var0.getInt("volume") : DEFAULT.volume, var0.getInt("delay"));
      }

      CompoundTag write() {
         CompoundTag var1 = new CompoundTag();
         var1.putInt("volume", this.volume);
         var1.putInt("delay", this.delay);
         return var1;
      }
   }
}
