package bin.cnpcplus.mixin.quest;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.ServerEventsHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import top.cnpcplus.quest.QuestAreaKillContext;
import top.cnpcplus.quest.TeamKillShare;

@Mixin(value = ServerEventsHandler.class, remap = false)
public abstract class MixinServerEventsHandlerTeamKill {
   @Invoker("doQuest")
   protected abstract void cnpcplus$doQuest(Player var1, LivingEntity var2, boolean var3);

   @WrapMethod(method = "doQuest")
   private void cnpcplus$shareToTeam(Player player, LivingEntity entity, boolean all, Operation<Void> original) {
      if (all || !TeamKillShare.alreadyHandled(entity, player)) {
         if (all) {
            TeamKillShare.begin(entity);
         }

         TeamKillShare.markHandled(entity, player);
         QuestAreaKillContext.push(entity);

         try {
            if (all && !player.level().isClientSide && player.getTeam() != null) {
               for (ServerPlayer mate : player.getServer().getPlayerList().getPlayers()) {
                  if (mate != player && mate.getTeam() == player.getTeam()) {
                     this.cnpcplus$doQuest(mate, entity, false);
                  }
               }
            }

            original.call(new Object[]{player, entity, all});
         } finally {
            QuestAreaKillContext.pop();
         }
      }
   }
}
