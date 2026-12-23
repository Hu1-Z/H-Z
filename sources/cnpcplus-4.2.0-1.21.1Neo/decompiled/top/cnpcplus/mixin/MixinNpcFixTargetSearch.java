package top.cnpcplus.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import noppes.npcs.ai.target.NpcNearestAttackableTargetGoal;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.ai.NpcAiOptimizerAccess;

@Mixin(value = NearestAttackableTargetGoal.class, remap = false)
public abstract class MixinNpcFixTargetSearch {
   @Unique
   private EntityNPCInterface cnpcplus$testNpc() {
      if (!(this instanceof NpcNearestAttackableTargetGoal)) {
         return null;
      } else if (this instanceof TargetGoalAccessor accessor) {
         return accessor.customnpcsaioptimizer$getMob() instanceof EntityNPCInterface npc ? npc : null;
      } else {
         return null;
      }
   }

   @Inject(method = "canUse", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$skipImpossibleSearch(CallbackInfoReturnable<Boolean> cir) {
      if (NpcAiOptimizerAccess.enabled()) {
         EntityNPCInterface npc = this.cnpcplus$testNpc();
         if (npc != null && npc.level() != null && !npc.level().isClientSide && npc.isAlive()) {
            if (npc.getTarget() == null) {
               if (npc.level() instanceof ServerLevel level) {
                  if (npc.stats != null && npc.advanced != null) {
                     if (!npc.advanced.attackOtherFactions) {
                        if (npc.job == null || npc.job.getType() != 3) {
                           if (npc.role == null || npc.role.getType() != 6) {
                              int aggro = npc.stats.aggroRange;
                              if (aggro > 0) {
                                 for (ServerPlayer player : level.players()) {
                                    if (player.isAlive() && npc.isInRange(player, aggro)) {
                                       return;
                                    }
                                 }
                              }

                              cir.setReturnValue(false);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
