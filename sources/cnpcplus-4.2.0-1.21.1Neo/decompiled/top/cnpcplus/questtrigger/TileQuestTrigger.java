package top.cnpcplus.questtrigger;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import noppes.npcs.controllers.PlayerQuestController;
import noppes.npcs.controllers.QuestController;
import noppes.npcs.controllers.data.Quest;

public class TileQuestTrigger extends BlockEntity {
   public static final String TAG = "TriggerData";
   public int mode;
   public int interval = 20;
   public int areaMode;
   public int sizeX = 3;
   public int sizeY = 3;
   public int sizeZ = 3;
   public int radius = 3;
   public int questId = -1;
   private boolean prevPowered;
   private int counter;

   public TileQuestTrigger(BlockPos pos, BlockState state) {
      super(ModRegistry.TILE_QUEST_TRIGGER.get(), pos, state);
   }

   public static void tick(Level level, BlockPos pos, BlockState state, TileQuestTrigger tile) {
      if (tile.mode == 0) {
         boolean powered = level.hasNeighborSignal(pos);
         if (powered && !tile.prevPowered) {
            tile.trigger();
         }

         tile.prevPowered = powered;
      } else if (++tile.counter >= tile.interval) {
         tile.counter = 0;
         tile.trigger();
      }
   }

   private void trigger() {
      if (this.level != null && !this.level.isClientSide && this.questId > 0) {
         Quest quest = (Quest)QuestController.instance.quests.get(this.questId);
         if (quest != null) {
            double radiusCheck = Math.max(0, this.radius) + 0.5;
            AABB box = this.areaMode == 1
               ? new AABB(this.worldPosition).inflate(radiusCheck)
               : new AABB(this.worldPosition).inflate(this.sizeX, this.sizeY, this.sizeZ);
            double cx = this.worldPosition.getX() + 0.5;
            double cy = this.worldPosition.getY() + 0.5;
            double cz = this.worldPosition.getZ() + 0.5;

            for (Player player : this.level.getEntitiesOfClass(Player.class, box)) {
               if ((this.areaMode != 1 || !(player.distanceToSqr(cx, cy, cz) > radiusCheck * radiusCheck))
                  && PlayerQuestController.canQuestBeAccepted(player, this.questId)) {
                  PlayerQuestController.addActiveQuest(quest, player);
               }
            }
         }
      }
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      CompoundTag data = new CompoundTag();
      data.putInt("mode", this.mode);
      data.putInt("interval", this.interval);
      data.putInt("areaMode", this.areaMode);
      data.putInt("sizeX", this.sizeX);
      data.putInt("sizeY", this.sizeY);
      data.putInt("sizeZ", this.sizeZ);
      data.putInt("radius", this.radius);
      data.putInt("questId", this.questId);
      tag.put("TriggerData", data);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      CompoundTag data = tag.getCompound("TriggerData");
      this.mode = data.getInt("mode") == 0 ? 0 : 1;
      this.interval = Math.max(1, Math.min(600, data.getInt("interval")));
      this.areaMode = data.getInt("areaMode") == 0 ? 0 : 1;
      this.sizeX = Math.max(0, Math.min(100, data.getInt("sizeX")));
      this.sizeY = Math.max(0, Math.min(100, data.getInt("sizeY")));
      this.sizeZ = Math.max(0, Math.min(100, data.getInt("sizeZ")));
      this.radius = Math.max(0, Math.min(100, data.getInt("radius")));
      this.questId = data.getInt("questId");
   }
}
