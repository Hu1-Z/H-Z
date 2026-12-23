package bin.cnpcplus.quest;

import java.util.HashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.PlayerQuestData;
import noppes.npcs.controllers.data.QuestData;
import noppes.npcs.quests.QuestKill;

public final class TeamKillShare {
   private TeamKillShare() {
   }

   public static void share(Player killer, LivingEntity entity, String entityName) {
      if (killer != null && entity != null && entityName != null) {
         if (killer.level() != null && !killer.level().isClientSide) {
            PlayerTeam team = killer.getTeam();
            if (team != null) {
               MinecraftServer server = killer.getServer();
               if (server != null && server.getPlayerList() != null) {
                  String displayName = entity.getName() == null ? null : entity.getName().getString();

                  for (ServerPlayer mate : server.getPlayerList().getPlayers()) {
                     if (mate != null && mate != killer && mate.getTeam() == team) {
                        addKill(mate, entityName, displayName);
                     }
                  }
               }
            }
         }
      }
   }

   private static void addKill(ServerPlayer mate, String entityName, String displayName) {
      PlayerData pdata = PlayerData.get(mate);
      if (pdata != null && pdata.questData != null) {
         PlayerQuestData questData = pdata.questData;
         boolean changed = false;

         for (QuestData data : questData.activeQuests.values()) {
            if (data != null && data.quest != null && (data.quest.type == 2 || data.quest.type == 4) && data.quest.questInterface instanceof QuestKill quest) {
               String name = entityName;
               if (displayName != null && quest.targets.containsKey(displayName)) {
                  name = displayName;
               } else if (!quest.targets.containsKey(name)) {
                  continue;
               }

               Integer target = (Integer)quest.targets.get(name);
               if (target != null) {
                  HashMap<String, Integer> killed = quest.getKilled(data);
                  int amount = killed.containsKey(name) ? killed.get(name) : 0;
                  if (amount < target) {
                     killed.put(name, amount + 1);
                     quest.setKilled(data, killed);
                     changed = true;
                  }
               }
            }
         }

         if (changed) {
            questData.checkQuestCompletion(mate, 2);
            questData.checkQuestCompletion(mate, 4);
            pdata.updateClient = true;
         }
      }
   }
}
