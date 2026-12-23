package top.npcpathfindinglegacy.pathfinding;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public final class DefaultPathfinding extends SavedData {
   public static final String REQUEST_KEY = "NPC_SetDefaultPathfinding";
   public static final String SYNC_KEY = "NPC_DefaultPathfindingMode";
   private int mode;

   public int mode() {
      return this.mode;
   }

   public void setMode(int value) {
      if (value >= 0 && value <= 7) {
         if (this.mode != value) {
            this.mode = value;
            this.setDirty();
         }
      } else {
         throw new IllegalArgumentException("Default pathfinding mode must be 0..7");
      }
   }

   public static DefaultPathfinding get(ServerLevel level) {
      return (DefaultPathfinding)level.getServer()
         .overworld()
         .getDataStorage()
         .computeIfAbsent(new Factory(DefaultPathfinding::new, (tag, registries) -> load(tag)), "npcpathfindinglegacy_defaults");
   }

   public static DefaultPathfinding load(CompoundTag tag) {
      DefaultPathfinding data = new DefaultPathfinding();
      int stored = tag.getInt("PathfindingMode");
      data.mode = stored >= 0 && stored <= 7 ? stored : 0;
      return data;
   }

   public CompoundTag save(CompoundTag tag) {
      tag.putInt("PathfindingMode", this.mode);
      return tag;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      tag.putInt("PathfindingMode", this.mode);
      return tag;
   }
}
