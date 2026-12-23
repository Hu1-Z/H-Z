package top.cnpcplus.wand;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public final class WandFreezeState extends SavedData {
   private long epoch;

   public static WandFreezeState get(MinecraftServer server) {
      return (WandFreezeState)server.overworld()
         .getDataStorage()
         .computeIfAbsent(new Factory(WandFreezeState::new, WandFreezeState::load), "cnpcplus_wand_freeze");
   }

   public long epoch() {
      return this.epoch;
   }

   public void clearIndividual() {
      this.epoch++;
      this.setDirty();
   }

   public static WandFreezeState load(CompoundTag tag, Provider registries) {
      WandFreezeState state = new WandFreezeState();
      state.epoch = tag.getLong("Epoch");
      return state;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      tag.putLong("Epoch", this.epoch);
      return tag;
   }
}
