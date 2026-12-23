package bin.cnpcplus.mixin.perf;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import noppes.npcs.blocks.tiles.TileWaypoint;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.PlayerQuestData;
import noppes.npcs.controllers.data.QuestData;
import noppes.npcs.quests.QuestLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileWaypoint.class, remap = false)
public abstract class MixinTileWaypointScan {
   @Shadow
   public String name;
   @Shadow
   public int range;
   @Shadow
   private int ticks;
   @Unique
   private Set<UUID> cnpcplus$recent;

   @Unique
   private Set<UUID> cnpcplus$recent() {
      Set<UUID> set = this.cnpcplus$recent;
      if (set == null) {
         set = new HashSet<>();
         this.cnpcplus$recent = set;
      }

      return set;
   }

   @Inject(method = "tick", at = @At("HEAD"), cancellable = true, remap = false)
   private static void cnpcplus$singleQuery(Level level, BlockPos pos, BlockState state, TileWaypoint tile, CallbackInfo ci) {
      if (!level.isClientSide && !tile.name.isEmpty()) {
         MixinTileWaypointScan self = (MixinTileWaypointScan)tile;
         self.ticks--;
         if (self.ticks > 0) {
            ci.cancel();
         } else {
            self.ticks = 10;
            int range = self.range;
            AABB base = new AABB(pos.getCenter(), pos.offset(1, 1, 1).getCenter());
            AABB innerBox = base.inflate(range, range, range);
            AABB outerBox = base.inflate(range + 10, range + 10, range + 10);
            Set<UUID> recent = self.cnpcplus$recent();
            List<Player> outer = level.getEntitiesOfClass(Player.class, outerBox);
            if (outer.isEmpty()) {
               recent.clear();
               ci.cancel();
            } else {
               Set<UUID> stillHere = new HashSet<>(outer.size() * 2);

               for (int i = 0; i < outer.size(); i++) {
                  stillHere.add(outer.get(i).getUUID());
               }

               recent.retainAll(stillHere);

               for (int i = 0; i < outer.size(); i++) {
                  Player player = outer.get(i);
                  if (cnpcplus$inside(player, innerBox) && recent.add(player.getUUID())) {
                     cnpcplus$tryComplete(player, tile);
                  }
               }

               ci.cancel();
            }
         }
      } else {
         ci.cancel();
      }
   }

   @Unique
   private static boolean cnpcplus$inside(Player player, AABB box) {
      return player.getBoundingBox().intersects(box);
   }

   @Unique
   private static void cnpcplus$tryComplete(Player player, TileWaypoint tile) {
      PlayerData pdata = PlayerData.get(player);
      PlayerQuestData playerdata = pdata.questData;

      for (QuestData data : playerdata.activeQuests.values()) {
         if (data.quest.type == 3) {
            QuestLocation quest = (QuestLocation)data.quest.questInterface;
            if (quest.setFound(data, tile.name)) {
               player.sendSystemMessage(Component.translatable(tile.name).append(" ").append(Component.translatable("quest.found")));
               playerdata.checkQuestCompletion(player, 3);
               pdata.updateClient = true;
            }
         }
      }
   }
}
