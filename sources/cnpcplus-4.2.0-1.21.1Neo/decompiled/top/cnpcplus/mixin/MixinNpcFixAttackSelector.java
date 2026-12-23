package top.cnpcplus.mixin;

import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.ai.selector.NPCAttackSelector;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.ai.NpcAiOptimizerAccess;
import top.cnpcplus.ai.NpcControlAccess;
import top.cnpcplus.ai.PursuitLimit;

@Mixin(value = NPCAttackSelector.class, remap = false)
public abstract class MixinNpcFixAttackSelector {
   @Shadow(remap = false)
   private EntityNPCInterface npc;

   @Inject(method = "isEntityApplicable", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$cheapReject(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
      if (entity == null || !((NpcControlAccess)this.npc).cnpcplus$isDisengaging() && !PursuitLimit.outside(this.npc, entity)) {
         if (NpcAiOptimizerAccess.enabled() && this.npc != null && entity != null && entity != this.npc && entity.isAlive()) {
            int maxRange = NpcAiOptimizerAccess.maxAggroRange();
            if (maxRange > 0 && !this.npc.isInRange(entity, maxRange)) {
               cir.setReturnValue(false);
            }
         }
      } else {
         cir.setReturnValue(false);
      }
   }
}
